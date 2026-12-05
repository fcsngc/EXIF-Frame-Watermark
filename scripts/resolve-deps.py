#!/usr/bin/env python3
"""Resolve Maven runtime deps for the Capacitor manual APK build.
Fetches POMs (Google Maven first, then Central), resolves parent properties,
walks compile/runtime deps, downloads AAR/JAR artifacts, extracts classes.jar,
res/ and AndroidManifest.xml for aapt2.
"""
import os, re, sys, subprocess, urllib.request, xml.etree.ElementTree as ET, zipfile, io

BASE = os.path.expanduser("~/workspace/android-apk/manual")
DEPS = os.path.join(BASE, "deps")
os.makedirs(DEPS, exist_ok=True)
UA = {"User-Agent": "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 Chrome/120 Safari/537.36"}

def http(url):
    r = subprocess.run(["curl", "-sSL", "--fail", "--max-time", "30", "-A",
                        "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 Chrome/120 Safari/537.36",
                        url], capture_output=True, timeout=40)
    if r.returncode != 0 or not r.stdout:
        raise RuntimeError(f"curl rc={r.returncode} url={url} err={r.stderr[:200]}")
    return r.stdout

def maven_url(group, art, ver, ext):
    path = group.replace(".", "/") + "/" + art + "/" + ver + "/" + art + "-" + ver + "." + ext
    return ("https://maven.google.com/" + path, "https://repo.maven.apache.org/maven2/" + path)

def fetch_first(urls):
    last = None
    for u in urls:
        try:
            return http(u)
        except Exception as e:
            last = e
    raise RuntimeError(f"fetch failed {urls[0]}: {last}")

def parse_pom(data):
    root = ET.fromstring(data)
    def tag(e, name):
        return e.tag.rsplit("}", 1)[-1] == name
    props = {}
    for p in root.iter():
        if tag(p, "properties"):
            for c in p:
                props[c.tag.rsplit("}", 1)[-1]] = (c.text or "").strip()
    parent = None
    for c in root:
        if tag(c, "parent"):
            d = {x.tag.rsplit("}", 1)[-1]: (x.text or "").strip() for x in c}
            parent = (d.get("groupId"), d.get("artifactId"), d.get("version"))
    deps = []
    mgmt = {}
    for dm in root.iter():
        if tag(dm, "dependencyManagement"):
            for d in dm.iter():
                if tag(d, "dependency"):
                    dd = {x.tag.rsplit("}", 1)[-1]: (x.text or "").strip() for x in d}
                    mgmt[(dd.get("groupId"), dd.get("artifactId"))] = dd.get("version")
    for ds in root.iter():
        if tag(ds, "dependencies"):
            for d in ds:
                if tag(d, "dependency"):
                    dd = {x.tag.rsplit("}", 1)[-1]: (x.text or "").strip() for x in d}
                    deps.append(dd)
    packaging = "jar"
    for c in root:
        if tag(c, "packaging"):
            packaging = (c.text or "jar").strip()
    return {"props": props, "parent": parent, "deps": deps, "mgmt": mgmt, "packaging": packaging}

def subst(s, props):
    if s is None:
        return None
    for _ in range(5):
        m = re.search(r"\$\{([^}]+)\}", s)
        if not m:
            break
        s = s.replace(m.group(0), props.get(m.group(1), m.group(0)))
    return s

POM_CACHE = {}
def get_pom(g, a, v):
    key = (g, a, v)
    if key in POM_CACHE:
        return POM_CACHE[key]
    data = fetch_first(maven_url(g, a, v, "pom"))
    pom = parse_pom(data)
    # resolve parent chain for properties/mgmt
    props = dict(pom["props"]); mgmt = dict(pom["mgmt"])
    parent = pom["parent"]
    for _ in range(4):
        if not parent or not all(parent):
            break
        try:
            pp = get_pom(*parent)
        except Exception as e:
            print(f"  warn: parent {parent} not fetched: {e}")
            break
        for k, val in pp["props"].items():
            props.setdefault(k, val)
        for k, val in pp["mgmt"].items():
            mgmt.setdefault(k, val)
        parent = pp["parent"]
    pom["props"] = props; pom["mgmt"] = mgmt
    POM_CACHE[key] = pom
    return pom

resolved = {}   # (g,a) -> version
queue = []
PRUNE_SUFFIXES = ("-lint", "-samples", "-benchmark", "-testing", "-testing-manifest",
                  "-truth", "-compose", "-compose-samples", "-ktx", "-ktx-lint")
PRUNE_EXACT = {
    ("androidx.lifecycle", "lifecycle-compiler"),
    ("com.squareup", "javapoet"),
    ("com.google.auto", "auto-common"),
    ("androidx.test", "annotation"), ("androidx.test", "core"), ("androidx.test", "monitor"),
    ("androidx.test.services", "storage"),
    ("androidx.emoji2", "emoji2-bundled"), ("androidx.emoji2", "emoji2-emojipicker"),
    ("androidx.emoji2", "emoji2-emojipicker-samples"),
}
def pruned(g, a):
    if (g, a) in PRUNE_EXACT:
        return True
    return a.endswith(PRUNE_SUFFIXES)
def add(g, a, v):
    if pruned(g, a):
        return
    key = (g, a)
    if key in resolved:
        if resolved[key] != v:
            print(f"  version conflict {key}: {resolved[key]} vs {v} (keeping first)")
        return
    resolved[key] = v
    queue.append((g, a, v))

ROOTS = [
    ("androidx.appcompat", "appcompat", "1.7.0"),
    ("androidx.core", "core", "1.15.0"),
    ("androidx.activity", "activity", "1.9.2"),
    ("androidx.fragment", "fragment", "1.8.4"),
    ("androidx.coordinatorlayout", "coordinatorlayout", "1.2.0"),
    ("androidx.webkit", "webkit", "1.12.1"),
    ("androidx.core", "core-splashscreen", "1.0.1"),
    ("org.apache.cordova", "framework", "10.1.1"),
    ("org.jetbrains.kotlin", "kotlin-stdlib", "1.9.25"),
    ("org.jetbrains.kotlin", "kotlin-stdlib-jdk7", "1.9.25"),
    ("org.jetbrains.kotlin", "kotlin-stdlib-jdk8", "1.9.25"),
]
for r in ROOTS:
    add(*r)

i = 0
while i < len(queue):
    g, a, v = queue[i]; i += 1
    print(f"[{i}/{len(queue)}] {g}:{a}:{v}")
    try:
        pom = get_pom(g, a, v)
    except Exception as e:
        print(f"  ERROR pom: {e}")
        continue
    for d in pom["deps"]:
        scope = d.get("scope", "compile")
        if scope not in ("compile", "runtime"):
            continue
        if d.get("optional") == "true":
            continue
        dg, da = subst(d.get("groupId"), pom["props"]), subst(d.get("artifactId"), pom["props"])
        dv = subst(d.get("version"), pom["props"]) or pom["mgmt"].get((dg, da))
        if not dv:
            dv = subst(pom["mgmt"].get((dg, da)), pom["props"])
        if not dv or "${" in (dv or ""):
            print(f"  skip unresolved dep {dg}:{da} version={dv}")
            continue
        if dg in ("junit", "org.mockito", "org.json"):
            continue
        add(dg, da, dv)

print(f"\nResolved {len(resolved)} artifacts:")
for (g, a), v in sorted(resolved.items()):
    print(f"  {g}:{a}:{v}")

# Download + extract
manifest = []
for (g, a), v in sorted(resolved.items()):
    try:
        pom = get_pom(g, a, v)
        packaging = pom["packaging"]
    except Exception:
        packaging = "aar" if g.startswith("androidx") or g.startswith("org.apache.cordova") else "jar"
    ext = "aar" if packaging == "aar" else "jar"
    dest_dir = os.path.join(DEPS, f"{g}__{a}")
    os.makedirs(dest_dir, exist_ok=True)
    data = fetch_first(maven_url(g, a, v, ext))
    art_path = os.path.join(dest_dir, f"{a}-{v}.{ext}")
    open(art_path, "wb").write(data)
    info = {"group": g, "artifact": a, "version": v, "ext": ext, "path": art_path, "has_res": False, "has_manifest": False}
    if ext == "aar":
        z = zipfile.ZipFile(io.BytesIO(data))
        names = z.namelist()
        if "classes.jar" in names:
            open(os.path.join(dest_dir, "classes.jar"), "wb").write(z.read("classes.jar"))
        if "AndroidManifest.xml" in names:
            open(os.path.join(dest_dir, "AndroidManifest.xml"), "wb").write(z.read("AndroidManifest.xml"))
            info["has_manifest"] = True
        res_names = [n for n in names if n.startswith("res/") and not n.endswith("/")]
        if res_names:
            info["has_res"] = True
            for n in res_names:
                p = os.path.join(dest_dir, n)
                os.makedirs(os.path.dirname(p), exist_ok=True)
                open(p, "wb").write(z.read(n))
        # jni libs (none expected for these deps, but keep)
        for n in names:
            if n.startswith("jni/") and not n.endswith("/"):
                p = os.path.join(dest_dir, n)
                os.makedirs(os.path.dirname(p), exist_ok=True)
                open(p, "wb").write(z.read(n))
    manifest.append(info)
    print(f"downloaded {g}:{a}:{v} ({ext}, {len(data)} bytes) res={info['has_res']} manifest={info['has_manifest']}")

import json
json.dump(manifest, open(os.path.join(BASE, "deps-manifest.json"), "w"), indent=2)
print("saved", os.path.join(BASE, "deps-manifest.json"))
