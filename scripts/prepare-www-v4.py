#!/usr/bin/env python3
"""Prepare vendored www/ for Capacitor v3 from the FRESH exported HTML (web v24).
- Reuses already-downloaded exifr.js / fonts / icons from www/ (offline).
- Robustly rewrites external CDN/font/manifest/icon refs to local files.
- PATCHES EXIF preservation: captures the original JPEG APP1 (EXIF) segment
  on load, patches Orientation to 1 (pixels are already oriented on canvas),
  and re-inserts the segment into exported JPGs (canvas.toBlob strips EXIF).
  PNG export is untouched. If no EXIF / not JPEG, export is unchanged.
- V79 (EXP-03/04): captures also APP2 ICC (sRGB only, see
  iccProfileIsSrgb), APP1 XMP (+extensions) and APP13 IPTC, in the
  original segment order; and re-inserts the segments the artifact built
  from HEIC/AVIF/PNG/WebP sources (state.origPreserveSegments).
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
    old_state + ",\n  origExifSegment: null, origIsJpeg: false, origPreserveSegments: null")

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
        return stripThumbnailFromApp1(patchOrientation(bytes.slice(off, off + segLen)));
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
      if(g16(e) === 0x0112 && g32(e + 4) === 1){
        if(g16(e + 2) === 3){
          // SHORT, count 1: o valor de 2 bytes ocupa SEMPRE os 2 primeiros
          // bytes do campo de valor (LE e BE) — e o que exifr/PIL leem.
          s16(e + 8, 1);
        } else if(g16(e + 2) === 4){
          // V81 (EXP-05): LONG, count 1 — reescreve como SHORT=1 (mesmos
          // 12 bytes): tipo 3, count 1, valor 1 nos 2 primeiros bytes.
          s16(e + 2, 3); dv.setUint32(e + 4, 1, le); s16(e + 8, 1); s16(e + 10, 0);
        }
        break;
      }
    }
  }catch(e){}
  return out;
}
// --- V81 (EXP-06): remover o thumbnail obsoleto (IFD1) do TIFF ---
// O segmento APP1 inteiro era copiado, incluindo o thumbnail JPEG embutido
// (IFD1) da foto original sem moldura — galerias que exibem o thumbnail
// EXIF mostrariam a foto sem moldura. Trunca o TIFF no inicio do IFD1
// quando nada referenciado por IFD0/Exif/GPS/Interop vive alem dele (caso
// comum); senao so zera o ponteiro (bytes ficam inalcancaveis). Port
// verbatim de __lfStripThumbnail do artefato.
function stripThumbnailTiff(tiff){
  try{
    if(!tiff||tiff.length<8) return tiff;
    var le=tiff[0]===0x49&&tiff[1]===0x49;
    var be=tiff[0]===0x4D&&tiff[1]===0x4D;
    if(!le&&!be) return tiff;
    var dv=new DataView(tiff.buffer,tiff.byteOffset,tiff.byteLength);
    var g16=function(o){ return dv.getUint16(o,le); };
    var g32=function(o){ return dv.getUint32(o,le); };
    var TSIZE={1:1,2:1,3:2,4:4,5:8,6:1,7:1,8:2,9:4,10:8,11:4,12:8,13:4};
    var ifd0=g32(4);
    if(ifd0<8||ifd0+2>tiff.length) return tiff;
    var n=g16(ifd0);
    if(n<=0||n>200) return tiff;
    var nextOff=ifd0+2+n*12;
    if(nextOff+4>tiff.length) return tiff;
    var ifd1=g32(nextOff);
    if(!ifd1) return tiff; // sem IFD1
    if(ifd1<nextOff+4||ifd1+2>tiff.length) return tiff;
    var m=g16(ifd1);
    if(m<0||m>200) return tiff;
    if(ifd1+2+m*12>tiff.length) return tiff;
    var maxEnd=nextOff+4; // a propria estrutura do IFD0 + ponteiro
    function scanIfd(off, depth){
      if(off<8||off+2>tiff.length) return;
      var k=g16(off);
      if(k<0||k>200) return;
      var end=off+2+k*12+4;
      if(end>tiff.length) return;
      if(end>maxEnd) maxEnd=end;
      for(var i=0;i<k;i++){
        var e=off+2+i*12, tag=g16(e), type=g16(e+2), cnt=g32(e+4);
        var sz=(TSIZE[type]||0)*cnt;
        if(sz>4){
          var vo=g32(e+8);
          if(vo+sz<=tiff.length&&vo+sz>maxEnd) maxEnd=vo+sz;
        }
        if(depth<2&&(tag===0x8769||tag===0x8825||tag===0xA005)&&type===4&&cnt===1){
          scanIfd(g32(e+8), depth+1);
        }
      }
    }
    scanIfd(ifd0, 0);
    var out;
    if(ifd1>=maxEnd){
      out=tiff.slice(0, ifd1); // descarta IFD1 + thumbnail
    } else {
      out=new Uint8Array(tiff); // algo referenciado vive alem do IFD1: so desliga o ponteiro
    }
    var dv2=new DataView(out.buffer,out.byteOffset,out.byteLength);
    dv2.setUint32(nextOff, 0, le);
    return out;
  }catch(e){ return tiff; }
}
function stripThumbnailFromApp1(seg){
  // seg: APP1 [FF E1][len 2]["Exif\\0\\0"][TIFF...] — devolve o segmento
  // com o IFD1 removido e o campo de comprimento corrigido (big-endian).
  try{
    if(!seg||seg.length<20||seg[0]!==0xFF||seg[1]!==0xE1) return seg;
    if(seg[4]!==0x45||seg[5]!==0x78||seg[6]!==0x69||seg[7]!==0x66||seg[8]!==0||seg[9]!==0) return seg;
    var stripped=stripThumbnailTiff(seg.slice(10));
    if(!stripped||stripped.length<8) return seg;
    var out=new Uint8Array(10+stripped.length);
    out.set(seg.subarray(0,10),0);
    out.set(stripped,10);
    var dv=new DataView(out.buffer);
    dv.setUint16(2, out.length-2, false);
    return out;
  }catch(e){ return seg; }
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
// --- V79 (EXP-04): preservacao de ICC / XMP / IPTC ---
// Captura, na ordem original, os segmentos de metadados do JPEG de origem:
// APP1 Exif (com Orientation corrigida), APP1 XMP (+ extensoes), APP2 ICC
// (todos os chunks) e APP13 Photoshop IRB (IPTC). APP0 JFIF nao e copiado
// (o canvas gera o proprio) e comentarios (COM) tambem nao.
// XMP/IPTC sao incluidos: sao metadados do fotografo (autoria, copyright,
// palavras-chave, legenda). Ressalva documentada: o XMP pode trazer as
// configuracoes de edicao do Lightroom; elas so teriam efeito se o JPG
// exportado fosse reimportado no Lightroom (aplicaria a edicao de novo
// sobre o resultado ja editado). E um caso de borda, aceito em favor de
// preservar autoria/copyright.
function extractPreserveSegments(bytes){
  try{
    var out=[];
    if(!bytes || bytes.length < 4) return out;
    var v = new DataView(bytes.buffer, bytes.byteOffset, bytes.byteLength);
    if(v.getUint16(0) !== 0xFFD8) return out;
    var off = 2;
    function isExif(o){ return o + 8 <= v.byteLength && v.getUint32(o + 4) === 0x45786966; }
    function starts(o, s, segEnd){
      if(o + 4 + s.length > segEnd) return false;
      for(var i = 0; i < s.length; i++){ if(v.getUint8(o + 4 + i) !== s.charCodeAt(i)) return false; }
      return true;
    }
    while(off + 4 <= v.byteLength){
      var marker = v.getUint16(off), len = v.getUint16(off + 2);
      if(marker === 0xFFDA) break; // SOS: acabou o cabecalho
      if(!len || len < 2) break;
      var segLen = 2 + len;
      if(off + segLen > v.byteLength) break;
      var segEnd = off + segLen;
      if(marker === 0xFFE1){
        if(isExif(off)) out.push(stripThumbnailFromApp1(patchOrientation(bytes.slice(off, segEnd))));
        else if(starts(off, 'http://ns.adobe.com/xap/1.0/\x00', segEnd) || starts(off, 'http://ns.adobe.com/xmp/extension/\x00', segEnd)) out.push(bytes.slice(off, segEnd));
      }else if(marker === 0xFFE2){
        if(starts(off, 'ICC_PROFILE\x00', segEnd)) out.push(bytes.slice(off, segEnd));
      }else if(marker === 0xFFED){
        if(starts(off, 'Photoshop 3.0\x00', segEnd)) out.push(bytes.slice(off, segEnd));
      }
      off += segLen;
    }
    return out;
  }catch(e){ return []; }
}
function __iccTag(icc, sig){
  try{
    var u32 = function(o){ return ((icc[o]<<24)|(icc[o+1]<<16)|(icc[o+2]<<8)|icc[o+3])>>>0; };
    if(icc.length < 132) return null;
    var n = u32(128);
    if(n > 200) return null;
    for(var i = 0; i < n; i++){
      var e = 132 + i * 12;
      if(e + 12 > icc.length) return null;
      if(icc[e] === sig.charCodeAt(0) && icc[e+1] === sig.charCodeAt(1) && icc[e+2] === sig.charCodeAt(2) && icc[e+3] === sig.charCodeAt(3)){
        return {off: u32(e+4), size: u32(e+8)};
      }
    }
  }catch(e){}
  return null;
}
function __iccXyz(icc, sig){
  var t = __iccTag(icc, sig);
  if(!t || t.size < 20) return null;
  var o = t.off;
  if(o + 20 > icc.length) return null;
  if(icc[o] !== 0x58 || icc[o+1] !== 0x59 || icc[o+2] !== 0x5A || icc[o+3] !== 0x20) return null; // 'XYZ '
  function s15(p){ var v = ((icc[p]<<24)|(icc[p+1]<<16)|(icc[p+2]<<8)|icc[p+3]); return v/65536; }
  return [s15(o+8), s15(o+12), s15(o+16)];
}
function __iccTrcAt(icc, sig, x){
  // Avalia a curva TRC em x (0..1); null se o tipo nao for suportado.
  var t = __iccTag(icc, sig);
  if(!t || t.size < 8) return null;
  var o = t.off;
  if(o + 8 > icc.length) return null;
  function u32(p){ return ((icc[p]<<24)|(icc[p+1]<<16)|(icc[p+2]<<8)|icc[p+3])>>>0; }
  function u16(p){ return (icc[p]<<8)|icc[p+1]; }
  function u16f(p){ return u32(p)/65536; }
  if(icc[o] === 0x63 && icc[o+1] === 0x75 && icc[o+2] === 0x72 && icc[o+3] === 0x76){ // 'curv'
    var cnt = u32(o+8);
    if(cnt === 0) return x;
    if(cnt === 1){
      if(o + 14 > icc.length) return null;
      return Math.pow(x, u16(o+12)/256);
    }
    if(o + 12 + cnt*2 > icc.length) return null;
    var pos = x*(cnt-1), i0 = Math.floor(pos), f = pos - i0;
    var v0 = u16(o+12+i0*2)/65535, v1 = u16(o+12+Math.min(cnt-1, i0+1)*2)/65535;
    return v0 + (v1-v0)*f;
  }
  if(icc[o] === 0x70 && icc[o+1] === 0x61 && icc[o+2] === 0x72 && icc[o+3] === 0x61){ // 'para'
    if(o + 12 > icc.length) return null;
    var ft = u16(o+8), g = u16f(o+12);
    if(ft === 0) return Math.pow(x, g);
    if(ft === 3){
      if(o + 12 + 5*4 > icc.length) return null;
      var a = u16f(o+16), b = u16f(o+20), c = u16f(o+24), d = u16f(o+28);
      return x >= d ? Math.pow(a*x+b, g) : c*x;
    }
    return null;
  }
  return null;
}
// Diz se o perfil ICC descreve o espaco sRGB (primarias + ponto branco
// D50 + TRC proximos da sRGB). DECISAO (EXP-04): o ICC original so e
// reinserido quando for sRGB. Motivo medido em Chromium headless: o
// drawImage converte Display P3 -> sRGB (pixel P3 (128,255,64) vira
// (56,255,0) no canvas, igual a conversao P3->sRGB de referencia) — ou
// seja, os pixels do canvas JA estao em sRGB. Reanexar um perfil P3 /
// Adobe RGB rotularia pixels sRGB com o perfil errado e as cores sairiam
// saturadas demais em visualizadores com gestao de cor. Sem ICC, o JPG e
// lido como sRGB, que e o correto para os pixels exportados. Na duvida
// (perfil ilegivel), descarta: o comportamento cai para o de hoje.
function iccProfileIsSrgb(icc){
  try{
    if(!icc || icc.length < 132) return false;
    if(icc[36] !== 0x61 || icc[37] !== 0x63 || icc[38] !== 0x73 || icc[39] !== 0x70) return false; // 'acsp'
    function close(a, b, t){ return Math.abs(a-b) <= t; }
    function close3(v, ref, t){ return v && close(v[0], ref[0], t) && close(v[1], ref[1], t) && close(v[2], ref[2], t); }
    // Primarias sRGB adaptadas p/ D50 + ponto branco D50 (tolerancia 0,01).
    if(!close3(__iccXyz(icc, 'wtpt'), [0.9642, 1.0, 0.8249], 0.01)) return false;
    if(!close3(__iccXyz(icc, 'rXYZ'), [0.4360657, 0.2224884, 0.0139160], 0.01)) return false;
    if(!close3(__iccXyz(icc, 'gXYZ'), [0.3851471, 0.7168731, 0.0970760], 0.01)) return false;
    if(!close3(__iccXyz(icc, 'bXYZ'), [0.1430664, 0.0606079, 0.7140965], 0.01)) return false;
    // TRC proxima da sRGB em dois pontos (a TRC sozinha nao discrimina
    // P3/AdobeRGB — as primarias ja fizeram isso — mas barra perfis
    // "sRGB linear" e outros com as mesmas primarias e outra curva).
    function srgbEotf(x){ return x <= 0.04045 ? x/12.92 : Math.pow((x+0.055)/1.055, 2.4); }
    var pts = [0.25, 0.5];
    for(var ti = 0; ti < pts.length; ti++){
      var x = pts[ti], want = srgbEotf(x);
      var ok = ['rTRC', 'gTRC', 'bTRC'].every(function(sig){
        var v = __iccTrcAt(icc, sig, x);
        return v !== null && Math.abs(v - want) < 0.02;
      });
      if(!ok) return false;
    }
    return true;
  }catch(e){ return false; }
}
function __iccReassemble(segments){
  // Junta os chunks APP2 ICC (1..n, na ordem) no perfil completo.
  try{
    var chunks = [];
    for(var i = 0; i < segments.length; i++){
      var s = segments[i];
      if(!s || s.length < 18) continue;
      if(s[0] !== 0xFF || s[1] !== 0xE2) continue;
      var hdr = 'ICC_PROFILE\x00', ok = true;
      for(var h = 0; h < 12; h++){ if(s[4+h] !== hdr.charCodeAt(h)){ ok = false; break; } }
      if(!ok) continue;
      chunks.push({n: s[16], total: s[17], data: s.subarray(18)});
    }
    if(!chunks.length) return null;
    var total = chunks[0].total;
    if(total < 1 || total > 255 || chunks.length !== total) return null;
    chunks.sort(function(a, b){ return a.n - b.n; });
    for(var j = 0; j < total; j++){ if(chunks[j].n !== j+1 || chunks[j].total !== total) return null; }
    var len = 0; chunks.forEach(function(c){ len += c.data.length; });
    var out = new Uint8Array(len), p = 0;
    chunks.forEach(function(c){ out.set(c.data, p); p += c.data.length; });
    return out;
  }catch(e){ return null; }
}
function insertSegmentsIntoJpeg(jpegBytes, segments){
  try{
    if(!jpegBytes || jpegBytes.length < 4 || !segments || !segments.length) return jpegBytes;
    var v = new DataView(jpegBytes.buffer, jpegBytes.byteOffset, jpegBytes.byteLength);
    if(v.getUint16(0) !== 0xFFD8) return jpegBytes;
    // canvas nao gera APP1, mas se ja houver um, nao duplica
    if(jpegBytes[2] === 0xFF && jpegBytes[3] === 0xE1) return jpegBytes;
    // ICC: reinsere so o perfil sRGB (ver iccProfileIsSrgb); os demais
    // segmentos entram como estao, na ordem da lista.
    var iccKeep = false, iccChecked = false;
    var finalSegs = [];
    for(var i = 0; i < segments.length; i++){
      var s = segments[i];
      if(!s || s.length < 4) continue;
      var isIcc = s.length >= 18 && s[0] === 0xFF && s[1] === 0xE2;
      if(isIcc){
        var hdr = 'ICC_PROFILE\x00', ok = true;
        for(var h = 0; h < 12; h++){ if(s[4+h] !== hdr.charCodeAt(h)){ ok = false; break; } }
        if(ok){
          if(!iccChecked){ iccChecked = true; var prof = __iccReassemble(segments); iccKeep = !!prof && iccProfileIsSrgb(prof); }
          if(iccKeep) finalSegs.push(s);
          continue;
        }
      }
      finalSegs.push(s);
    }
    if(!finalSegs.length) return jpegBytes;
    // Se vamos inserir um ICC, remove o APP2 ICC que o encoder do canvas
    // ja embutiu (o Chrome anexa um sRGB proprio): dois perfis ICC no
    // mesmo arquivo confundem os leitores — PIL e exifr passam a nao
    // devolver nenhum ICC. Sem ICC nosso, o do encoder fica (ele rotula
    // corretamente os pixels sRGB).
    var base = jpegBytes;
    if(iccKeep) base = __stripApp2Icc(jpegBytes);
    var totalLen = 2; for(var j = 0; j < finalSegs.length; j++) totalLen += finalSegs[j].length;
    var out = new Uint8Array(totalLen + (base.length - 2));
    out.set(base.subarray(0, 2), 0);
    var p = 2;
    for(var k = 0; k < finalSegs.length; k++){ out.set(finalSegs[k], p); p += finalSegs[k].length; }
    out.set(base.subarray(2), p);
    return out;
  }catch(e){ return jpegBytes; }
}
function __stripApp2Icc(jpegBytes){
  // Remove os segmentos APP2 ICC do JPEG (o do encoder do canvas),
  // preservando todo o resto byte a byte.
  try{
    var v = new DataView(jpegBytes.buffer, jpegBytes.byteOffset, jpegBytes.byteLength);
    if(v.getUint16(0) !== 0xFFD8) return jpegBytes;
    var parts = [jpegBytes.subarray(0, 2)]; // SOI
    var off = 2, dropped = false;
    while(off + 4 <= v.byteLength){
      if(jpegBytes[off] !== 0xFF) break;
      var marker = jpegBytes[off+1];
      if(marker === 0xFFDA) break; // SOS: acabou o cabecalho
      if(marker === 0xD8 || marker === 0x01 || (marker >= 0xD0 && marker <= 0xD9)){
        parts.push(jpegBytes.subarray(off, off+2)); off += 2; continue;
      }
      var len = v.getUint16(off+2);
      if(!len || len < 2) break;
      var segLen = 2 + len;
      if(off + segLen > v.byteLength) break;
      var isIcc = marker === 0xE2 && len >= 16;
      if(isIcc){
        var hdr = 'ICC_PROFILE\x00', ok = true;
        for(var h = 0; h < 12; h++){ if(jpegBytes[off+4+h] !== hdr.charCodeAt(h)){ ok = false; break; } }
        if(ok){ dropped = true; off += segLen; continue; }
      }
      parts.push(jpegBytes.subarray(off, off+segLen));
      off += segLen;
    }
    if(!dropped) return jpegBytes;
    parts.push(jpegBytes.subarray(off)); // resto (SOS em diante)
    var totalLen = 0; parts.forEach(function(x){ totalLen += x.length; });
    var out = new Uint8Array(totalLen), p = 0;
    parts.forEach(function(x){ out.set(x, p); p += x.length; });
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
  state.origExifSegment=null; state.origPreserveSegments=null; state.origIsJpeg=(file.type==='image/jpeg'||/\\.jpe?g$/i.test(file.name||''));
  try{ if(state.origIsJpeg){ var __cap=256*1024; for(var __t=0; __t<7; __t++){ var __n=Math.min(__cap, file.size||__cap); var __buf=await file.slice(0,__n).arrayBuffer(); var __ubytes=new Uint8Array(__buf); state.origExifSegment=extractApp1Segment(__ubytes); state.origPreserveSegments=extractPreserveSegments(__ubytes); if(state.origExifSegment||(state.origPreserveSegments&&state.origPreserveSegments.length)) break; if(!file.size||__n>=file.size) break; __cap*=4; } } }catch(e){ state.origExifSegment=null; state.origPreserveSegments=null; }""", 1)

# 3d. re-insert on export: patch getExportFile's toBlob callback
# v78 (EXP-01): getExportFile now exports from `src` (full-res offscreen
# canvas, or the main canvas on fallback) inside tryExport(); the callback
# finishes via finish(blob) so the (w,h) dimensions are threaded through.
old_blob = """      if(src.toBlob){ src.toBlob(function(blob){ if(blob){finish(blob);return;} try{ var __b2=dataUrlToBlob(src.toDataURL(fmt,qual),fmt); if(__b2){ finish(__b2); return; } }catch(e){} fallbackToMain(); }, fmt, qual); return; }"""
assert old_blob in html2, "getExportFile toBlob block not found"
# v79 (EXP-03/04): reinsere TODOS os segmentos de metadados (Exif + ICC
# sRGB + XMP + IPTC), na ordem original. A condicao nao exige mais
# origIsJpeg: HEIC/AVIF/PNG/WebP tambem trazem segmentos, montados pelo
# artefato em state.origPreserveSegments. Sem lista, cai no segmento
# Exif unico (compatibilidade). A linha `src.toBlob(...)` e o callback
# finish(blob) seguem byte-identicos ao artefato.
new_blob = """      if(src.toBlob){ src.toBlob(async function(blob){ if(blob){
      // JPG: reinsere os metadados originais (o canvas remove tudo ao exportar):
      // APP1 Exif + APP2 ICC (sRGB) + APP1 XMP + APP13 IPTC, na ordem original.
      // Vale p/ JPEG e p/ HEIC/AVIF/PNG/WebP (o artefato monta os segmentos
      // em state.origPreserveSegments; o JPEG usa os capturados no load).
      try{
        if(fmt==='image/jpeg'){
          var __segs=(state.origPreserveSegments&&state.origPreserveSegments.length)?state.origPreserveSegments:(state.origExifSegment?[state.origExifSegment]:null);
          if(__segs){
            var __ab=await blob.arrayBuffer(); var __fixed=insertSegmentsIntoJpeg(new Uint8Array(__ab), __segs);
            if(__fixed!==null && __fixed.length>0){ blob=new Blob([__fixed], {type:'image/jpeg'}); }
          }
        }
      }catch(e){}
      finish(blob);return;} try{ var __b2=dataUrlToBlob(src.toDataURL(fmt,qual),fmt); if(__b2){ finish(__b2); return; } }catch(e){} fallbackToMain(); }, fmt, qual); return; }"""
html2 = html2.replace(old_blob, new_blob, 1)

# sanity: helpers present, no external refs, no syntax breakers
for kw in ["extractApp1Segment", "insertExifIntoJpeg", "patchOrientation", "origExifSegment",
           "extractPreserveSegments", "insertSegmentsIntoJpeg", "iccProfileIsSrgb", "origPreserveSegments",
           "__stripApp2Icc"]:
    assert kw in html2, f"patch missing {kw}"
# --- 4. Play Billing plugin JS (capacitor-plugin-cdv-purchase) ---
# O app espera window.CdvPurchase.store; o www/store.js do plugin define o
# global CdvPurchase e NAO e injetado pelo Capacitor — precisa ser copiado
# pro www e carregado ANTES do bloco do ProStore. Sem isso o Billing nunca
# inicializa e o paywall mostra B-NOPLUGIN (causa raiz provada 2026-12-13:
# a compra nunca funcionou desde a v106 porque o store.js nunca entrou
# no APK).
import shutil
STORE_SRC = os.path.expanduser(
    "~/workspace/android-apk/exif-frame/node_modules/"
    "capacitor-plugin-cdv-purchase/www/store.js")
assert os.path.exists(STORE_SRC), "store.js do plugin nao encontrado"
store_bytes = open(STORE_SRC, "rb").read()
assert len(store_bytes) > 400_000, f"store.js pequeno demais: {len(store_bytes)}"
assert b"CdvPurchase" in store_bytes, "store.js sem CdvPurchase"
shutil.copyfile(STORE_SRC, os.path.join(OUT, "store.js"))
assert os.path.getsize(os.path.join(OUT, "store.js")) == len(store_bytes)
print("store.js copiado p/ www:", len(store_bytes), "bytes")
pro_anchor = "v106: LenzFrame Pro"
assert html2.count(pro_anchor) == 1, "ancora do ProStore nao encontrada (ou duplicada)"
assert 'src="store.js"' not in html2, "store.js ja referenciado no HTML"
_pro_idx = html2.index(pro_anchor)
_script_start = html2.rfind("<script", 0, _pro_idx)
assert _script_start != -1, "inicio do bloco <script> do ProStore nao encontrado"
# Marcador do bridge Capacitor: sem window.CdvPurchaseCapacitor.installed,
# o adaptador GooglePlay do store.js cai pro bridge Cordova e falha com
# "window.cordova.exec is not a function" (B-INIT, provado no aparelho
# 2026-12-13). E o conteudo de www/capacitor-plugin.js do plugin; precisa
# executar ANTES do store.js.
CAP_MARKER = "<script>window.CdvPurchaseCapacitor={installed:true};</script>"
assert "CdvPurchaseCapacitor" not in html2, "marcador CdvPurchaseCapacitor ja presente no HTML"
html2 = html2[:_script_start] + CAP_MARKER + '\n<script src="store.js"></script>\n' + html2[_script_start:]
assert html2.count('<script src="store.js"></script>') == 1, "tag store.js duplicada/ausente"
assert html2.index('<script src="store.js"></script>') < html2.index(pro_anchor), \
    "store.js precisa carregar antes do ProStore"
assert html2.count(CAP_MARKER) == 1, "marcador CdvPurchaseCapacitor duplicado/ausente"
assert html2.index(CAP_MARKER) < html2.index('<script src="store.js"></script>'), \
    "marcador CdvPurchaseCapacitor precisa vir antes do store.js"

open(os.path.join(OUT, "index.html"), "w", encoding="utf-8").write(html2)
print("patched index.html bytes:", len(html2))
print("OK")
