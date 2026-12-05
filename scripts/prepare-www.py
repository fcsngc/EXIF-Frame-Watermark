#!/usr/bin/env python3
"""Prepare vendored www/ for the Capacitor APK from the exported HTML."""
import base64, os, re, subprocess, sys, urllib.request
from PIL import Image
import io

SRC = os.path.expanduser("~/workspace/your_files/exif-frame-watermark/exif-frame-watermark.html")
OUT = os.path.expanduser("~/workspace/android-apk/exif-frame/www")
os.makedirs(OUT, exist_ok=True)
os.makedirs(os.path.join(OUT, "fonts"), exist_ok=True)

html = open(SRC, encoding="utf-8").read()

def fetch(url, dest, ua=None):
    req = urllib.request.Request(url, headers={"User-Agent": ua or "curl/8.0"})
    with urllib.request.urlopen(req, timeout=60) as r, open(dest, "wb") as f:
        f.write(r.read())
    print("downloaded", url, "->", dest, os.path.getsize(dest), "bytes")

# 1. exifr
fetch("https://cdn.jsdelivr.net/npm/exifr@7.1.3/dist/full.umd.js",
      os.path.join(OUT, "exifr.js"))
assert b"exifr" in open(os.path.join(OUT, "exifr.js"), "rb").read()[:200000], "exifr.js looks wrong"

# 2. Google Fonts -> local woff2
css_url = ("https://fonts.googleapis.com/css2?family=Manrope:wght@500;600;700;800"
           "&family=IBM+Plex+Mono:wght@400;500;600&display=swap")
req = urllib.request.Request(css_url, headers={"User-Agent": "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0 Safari/537.36"})
css = urllib.request.urlopen(req, timeout=60).read().decode()
# css contains /* latin */ blocks with url(https://fonts.gstatic.com/...) format('woff2')
urls = sorted(set(re.findall(r"url\((https://fonts\.gstatic\.com/[^)]+\.woff2)\)", css)))
print("font files:", len(urls))
name_map = {}
for i, u in enumerate(urls):
    # derive a stable name from the css block: find the preceding font-family/weight
    name_map[u] = f"f{i}.woff2"
    fetch(u, os.path.join(OUT, "fonts", name_map[u]))
for u, n in name_map.items():
    css = css.replace(u, "fonts/" + n)
open(os.path.join(OUT, "fonts.css"), "w").write(css)
print("fonts.css written,", len(css), "chars")

# 3. Icons: extract data-URI PNGs
def extract_png(pattern, dest):
    m = re.search(pattern, html, re.S)
    assert m, f"pattern not found: {pattern[:40]}"
    data = base64.b64decode(m.group(1))
    open(dest, "wb").write(data)
    im = Image.open(dest)
    print(dest, im.size, im.mode, os.path.getsize(dest), "bytes")
    return im.size

s180 = extract_png(r'rel="apple-touch-icon" href="data:image/png;base64,([^"]+)"',
                   os.path.join(OUT, "icon-180.png"))
s192 = extract_png(r'rel="icon" type="image/png" sizes="192x192" href="data:image/png;base64,([^"]+)"',
                   os.path.join(OUT, "icon-192.png"))
# 512: upscale the 192 source with Lanczos (used for manifest + Android icon source)
src192 = Image.open(os.path.join(OUT, "icon-192.png")).convert("RGBA")
src192.resize((512, 512), Image.LANCZOS).save(os.path.join(OUT, "icon-512.png"))
print("icon-512.png upscaled from 192")

# 4. Rewrite HTML
html2 = html
html2 = html2.replace(
    '<script src="https://cdn.jsdelivr.net/npm/exifr@7.1.3/dist/full.umd.js"></script>',
    '<script src="exifr.js"></script>')
assert 'exifr.js' in html2 and 'cdn.jsdelivr.net' not in html2
# fonts
html2 = re.sub(r'<link rel="preconnect" href="https://fonts\.googleapis\.com">\s*', '', html2)
html2 = html2.replace(
    '<link href="https://fonts.googleapis.com/css2?family=Manrope:wght@500;600;700;800&family=IBM+Plex+Mono:wght@400;500;600&display=swap" rel="stylesheet">',
    '<link rel="stylesheet" href="fonts.css">')
assert 'fonts.googleapis.com' not in html2, "fonts link still present"
# manifest: replace data-uri manifest with file manifest
html2 = re.sub(r'<link rel="manifest" href="data:application/octet-stream;base64,[^"]+">',
               '<link rel="manifest" href="manifest.json">', html2)
assert 'manifest.json' in html2
# icons: replace data-uri icons with files
html2 = re.sub(r'<link rel="apple-touch-icon" href="data:image/png;base64,[^"]+">',
               '<link rel="apple-touch-icon" href="icon-180.png">', html2)
html2 = re.sub(r'<link rel="icon" type="image/png" sizes="192x192" href="data:image/png;base64,[^"]+">',
               '<link rel="icon" type="image/png" sizes="192x192" href="icon-192.png">', html2)
assert 'data:image/png' not in html2, "data-uri icons remain"
# any other external http(s) refs?
ext = sorted(set(re.findall(r'https?://[^"\' )<>]+', html2)))
print("remaining external refs in HTML:", ext)
open(os.path.join(OUT, "index.html"), "w", encoding="utf-8").write(html2)

manifest = """{
  "name": "EXIF Frame & Watermark",
  "short_name": "EXIF Frame",
  "description": "Moldura com EXIF, marca d'água e edição de foto — app para o celular de @flavio_photosx",
  "lang": "pt-BR",
  "start_url": ".",
  "scope": ".",
  "display": "standalone",
  "orientation": "portrait",
  "background_color": "#121110",
  "theme_color": "#1a1714",
  "icons": [
    {"src": "icon-192.png", "sizes": "192x192", "type": "image/png", "purpose": "any maskable"},
    {"src": "icon-512.png", "sizes": "512x512", "type": "image/png", "purpose": "any maskable"},
    {"src": "icon-180.png", "sizes": "180x180", "type": "image/png"}
  ]
}
"""
open(os.path.join(OUT, "manifest.json"), "w").write(manifest)
print("OK. www files:")
subprocess.run(["ls", "-lhR", OUT], check=False)
print("index.html bytes:", os.path.getsize(os.path.join(OUT, "index.html")))
