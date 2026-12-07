#!/usr/bin/env python3
"""Prepare vendored www/ for Capacitor v3 from the FRESH exported HTML (web v24).
- Reuses already-downloaded exifr.js / fonts / icons from www/ (offline).
- Robustly rewrites external CDN/font/manifest/icon refs to local files.
- PATCHES EXIF preservation: captures the original JPEG APP1 (EXIF) segment
  on load, patches Orientation to 1 (pixels are already oriented on canvas),
  and re-inserts the segment into exported JPGs (canvas.toBlob strips EXIF).
  PNG export is untouched. If no EXIF / not JPEG, export is unchanged.
"""
import base64, os, re, sys
from PIL import Image
import io

SRC = os.path.expanduser("~/workspace/your_files/exif-frame-watermark/exif-frame-watermark.html")
OUT = os.path.expanduser("~/workspace/android-apk/exif-frame/www")
os.makedirs(OUT, exist_ok=True)
os.makedirs(os.path.join(OUT, "fonts"), exist_ok=True)

html = open(SRC, encoding="utf-8").read()
print("source html bytes:", len(html))

# --- 0. sanity: existing vendored assets must exist ---
for p in ["exifr.js", "heic2any.min.js", "fonts.css", "icon-180.png", "icon-192.png", "icon-512.png", "manifest.json"]:
    fp = os.path.join(OUT, p)
    assert os.path.exists(fp) and os.path.getsize(fp) > 0, f"missing vendored asset {p}"
    print("vendored ok:", p, os.path.getsize(fp))
assert b"exifr" in open(os.path.join(OUT, "exifr.js"), "rb").read()[:200000]
assert b"HeifDecoder" in open(os.path.join(OUT, "heic2any.min.js"), "rb").read()

# --- 1. icons: if the fresh HTML has different data-uri icons, refresh them ---
def extract_png(pattern, dest):
    m = re.search(pattern, html, re.S)
    if not m:
        print("icon pattern not found, keeping existing", dest); return
    data = base64.b64decode(m.group(1))
    if os.path.exists(dest) and open(dest, "rb").read() == data:
        print("icon unchanged:", dest); return
    open(dest, "wb").write(data)
    print("icon refreshed:", dest, len(data))

extract_png(r'rel="apple-touch-icon" href="data:image/png;base64,([^"]+)"', os.path.join(OUT, "icon-180.png"))
extract_png(r'rel="icon" type="image/png" sizes="192x192" href="data:image/png;base64,([^"]+)"', os.path.join(OUT, "icon-192.png"))
src192 = Image.open(os.path.join(OUT, "icon-192.png")).convert("RGBA")
src192.resize((512, 512), Image.LANCZOS).save(os.path.join(OUT, "icon-512.png"))
print("icon-512.png (re)generated")

# --- 2. rewrite external refs (regex, tolerant) ---
html2 = html
html2 = re.sub(r'<script[^>]*src="https://cdn\.jsdelivr\.net/npm/exifr[^"]*"[^>]*>\s*</script>',
               '<script src="exifr.js"></script>', html2)
assert 'cdn.jsdelivr.net/npm/exifr' not in html2, "exifr CDN still present"
# v75+: heic2any — o APK NUNCA carrega biblioteca de CDN em runtime.
# Caso CDN (qualquer host): reescreve o <script src> para o arquivo local.
html2 = re.sub(r'<script[^>]*src="https?://[^"]*heic2any[^"]*"[^>]*>\s*</script>',
               '<script src="heic2any.min.js"></script>', html2)
# Caso o builder tenha embutido o JS do heic2any INLINE no HTML: trocar
# APENAS o bloco <script> que contem o codigo da biblioteca (marcador
# "HeifDecoder", que nao existe no codigo do app) pela referencia local,
# sem duplicar o carregamento e sem tocar no script principal do app.
def _inline_heic2any(m):
    if 'HeifDecoder' in m.group(0):
        return '<script src="heic2any.min.js"></script>'
    return m.group(0)
html2 = re.sub(r'<script(?![^>]*\bsrc=)[^>]*>.*?</script>', _inline_heic2any, html2, flags=re.S)
assert 'heic2any.min.js' in html2, "heic2any nao referenciado como arquivo local"
assert not re.search(r'https?://[^"\']*heic2any', html2), "heic2any CDN ainda presente"
# v37+: ONNX Runtime (jsDelivr) e o modelo MobileSAM (Hugging Face) sao
# carregados sob demanda em tempo de execucao (lazy load, dentro de
# strings JS) para o desfoque seletivo "Auto" — NAO sao recursos estaticos
# da pagina e devem ser preservados. O check de refs externas abaixo ja
# so conta cargas reais de recurso (script/link/img src, url(), @import).
html2 = re.sub(r'<link rel="preconnect" href="https://fonts\.googleapis\.com">\s*', '', html2)
html2 = re.sub(r'<link[^>]*href="https://fonts\.googleapis\.com/css2[^"]*"[^>]*>',
               '<link rel="stylesheet" href="fonts.css">', html2)
assert 'fonts.googleapis.com' not in html2, "fonts link still present"
html2 = re.sub(r'<link rel="manifest" href="data:application/octet-stream;base64,[^"]+">',
               '<link rel="manifest" href="manifest.json">', html2)
assert 'manifest.json' in html2
html2 = re.sub(r'<link rel="apple-touch-icon" href="data:image/png;base64,[^"]+">',
               '<link rel="apple-touch-icon" href="icon-180.png">', html2)
html2 = re.sub(r'<link rel="icon" type="image/png" sizes="192x192" href="data:image/png;base64,[^"]+">',
               '<link rel="icon" type="image/png" sizes="192x192" href="icon-192.png">', html2)
assert 'rel="apple-touch-icon" href="data:image/png' not in html2, "apple-touch-icon data-uri remains"
assert 'rel="icon" type="image/png" sizes="192x192" href="data:image/png' not in html2, "icon 192 data-uri remains"
# v68+: a palavra "lenzframe" (Perfil e cabecalho) e um PNG embutido como
# data-uri no HTML (img.home-wordmark / img.pf-wordmark) — intencional,
# permanece embutido no index.html; so os icones de link sao extraidos.
# Only resource loads count as external deps (script/link/img src, CSS url/@import).
# xmlns namespace URIs inside the embedded brand SVGs and <a href> links
# (e.g. the Perfil Instagram link) are never fetched by the browser.
ext = sorted(set(
    re.findall(r'<(?:script|link|img)[^>]+(?:src|href)="https?://[^"]+"', html2)
    + re.findall(r'url\(\s*[\'"]?https?://[^)\'"]+', html2)
    + re.findall(r'@import\s+[\'"]https?://[^\'"]+', html2)
))
print("remaining external resource refs in HTML:", ext)
assert not ext, f"external refs remain: {ext}"

# --- 3. EXIF preservation patch ---
# 3a. state fields
old_state = "  exif: { camera:'', lens:'', aperture:'', shutter:'', iso:'', focal:'', focalReal:'', focal35:'', date:'', location:'' }"
assert old_state in html2, "state line not found"
html2 = html2.replace(old_state,
    old_state + ",\n  origExifSegment: null, origIsJpeg: false")

# 3b. pure helper functions, inserted before loadFile's fallback reader
helpers = r'''
// --- Preservacao de EXIF no JPG exportado (canvas.toBlob remove o EXIF) ---
// Captura o segmento APP1 (EXIF) original do JPEG e o reinsere no JPG gerado.
// Orientacao e corrigida para 1: os pixels do canvas ja estao orientados.
function extractApp1Segment(bytes){
  try{
    if(!bytes || bytes.length < 4) return null;
    var v = new DataView(bytes.buffer, bytes.byteOffset, bytes.byteLength);
    if(v.getUint16(0) !== 0xFFD8) return null;
    var off = 2;
    while(off + 4 <= v.byteLength){
      var marker = v.getUint16(off), len = v.getUint16(off + 2);
      if(marker === 0xFFE1 && v.getUint32(off + 4) === 0x45786966){
        var segLen = 2 + len; // marker(2) + length field (inclui a si mesmo)
        if(off + segLen > v.byteLength) return null;
        return patchOrientation(bytes.slice(off, off + segLen));
      }
      if(!len || len < 2) break;
      off += 2 + len;
    }
  }catch(e){}
  return null;
}
function patchOrientation(seg){
  try{
    var out = new Uint8Array(seg); // copia: nao altera o original
    // seg: [FF E1][len 2]["Exif\0\0" 6][TIFF...]; TIFF comeca no byte 10
    if(out.length < 20) return out;
    var tiff = 10;
    var le = out[tiff] === 0x49 && out[tiff+1] === 0x49;
    var dv = new DataView(out.buffer, out.byteOffset, out.byteLength);
    function g16(o){ return dv.getUint16(o, le); }
    function g32(o){ return dv.getUint32(o, le); }
    function s16(o, val){ dv.setUint16(o, val, le); }
    var ifd0 = tiff + g32(tiff + 4);
    if(ifd0 <= tiff || ifd0 + 2 > out.length) return out;
    var n = g16(ifd0);
    for(var i = 0; i < n && i < 200; i++){
      var e = ifd0 + 2 + i * 12;
      if(e + 12 > out.length) break;
      if(g16(e) === 0x0112 && g16(e + 2) === 3 && g32(e + 4) === 1){
        // SHORT, count 1: o valor de 2 bytes ocupa SEMPRE os 2 primeiros
        // bytes do campo de valor (LE e BE) — e o que exifr/PIL leem.
        s16(e + 8, 1);
        break;
      }
    }
  }catch(e){}
  return out;
}
function insertExifIntoJpeg(jpegBytes, segment){
  try{
    if(!jpegBytes || jpegBytes.length < 4 || !segment || !segment.length) return jpegBytes;
    var v = new DataView(jpegBytes.buffer, jpegBytes.byteOffset, jpegBytes.byteLength);
    if(v.getUint16(0) !== 0xFFD8) return jpegBytes;
    // canvas nao gera APP1, mas se ja houver um, nao duplica
    if(jpegBytes[2] === 0xFF && jpegBytes[3] === 0xE1) return jpegBytes;
    var out = new Uint8Array(2 + segment.length + (jpegBytes.length - 2));
    out.set(jpegBytes.subarray(0, 2), 0);
    out.set(segment, 2);
    out.set(jpegBytes.subarray(2), 2 + segment.length);
    return out;
  }catch(e){ return jpegBytes; }
}
'''
anchor = "// Leitor EXIF reserva (sem internet e sem biblioteca externa)"
assert anchor in html2, "fallback anchor not found"
html2 = html2.replace(anchor, helpers + "\n" + anchor, 1)

# 3c. capture segment in loadFile, right after the exif reset line
old_reset = "  state.fileName=file.name||'foto.jpg'; state.fileSize=file.size||0; state.exif={camera:'',lens:'',aperture:'',shutter:'',iso:'',focal:'',focalReal:'',focal35:'',date:'',location:''};"
assert old_reset in html2, "loadFile reset line not found"
html2 = html2.replace(old_reset, old_reset + """
  state.origExifSegment=null; state.origIsJpeg=(file.type==='image/jpeg'||/\\.jpe?g$/i.test(file.name||''));
  try{ if(state.origIsJpeg){ var __buf=await file.slice(0,1024*1024).arrayBuffer(); state.origExifSegment=extractApp1Segment(new Uint8Array(__buf)); } }catch(e){ state.origExifSegment=null; }""", 1)

# 3d. re-insert on export: patch getExportFile's toBlob callback
old_blob = """  try{
    if(canvas.toBlob){ canvas.toBlob(function(blob){ if(blob){cb(blob,name,fmt);return;} try{ cb(dataUrlToBlob(canvas.toDataURL(fmt,qual),fmt),name,fmt); }catch(e){cb(null,name,fmt);} }, fmt, qual); return; }
    throw new Error('no toBlob');
  }catch(e){ cb(null,name,fmt); }"""
assert old_blob in html2, "getExportFile toBlob block not found"
new_blob = """  try{
    if(canvas.toBlob){ canvas.toBlob(async function(blob){ if(blob){
      // JPG: reinsere o EXIF original (o canvas remove o EXIF ao exportar)
      try{
        if(fmt==='image/jpeg' && state.origIsJpeg && state.origExifSegment){
          var __ab=await blob.arrayBuffer(); var __fixed=insertExifIntoJpeg(new Uint8Array(__ab), state.origExifSegment);
          if(__fixed!==null && __fixed.length>0){ blob=new Blob([__fixed], {type:'image/jpeg'}); }
        }
      }catch(e){}
      cb(blob,name,fmt);return;} try{ cb(dataUrlToBlob(canvas.toDataURL(fmt,qual),fmt),name,fmt); }catch(e){cb(null,name,fmt);} }, fmt, qual); return; }
    throw new Error('no toBlob');
  }catch(e){ cb(null,name,fmt); }"""
html2 = html2.replace(old_blob, new_blob, 1)

# sanity: helpers present, no external refs, no syntax breakers
for kw in ["extractApp1Segment", "insertExifIntoJpeg", "patchOrientation", "origExifSegment"]:
    assert kw in html2, f"patch missing {kw}"
open(os.path.join(OUT, "index.html"), "w", encoding="utf-8").write(html2)
print("patched index.html bytes:", len(html2))
print("OK")
