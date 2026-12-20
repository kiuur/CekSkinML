#!/usr/bin/env python3
# MLBB skin poster. Usage: poster.py spec.json out.png
import json
import os
import math
import os
import sys

from PIL import Image, ImageDraw, ImageEnhance, ImageFilter, ImageFont

W = 2160
M = 40
GM = 22
HEADER_H = 700
BAR_Y = 726
GRID_Y = 796
FOOT_H = 84

INK = (241, 241, 241)
MUTED = (154, 154, 154)
DIM = (112, 112, 112)
FAINT = (74, 74, 74)
LINE = (38, 38, 38)

BG_TOP = (19, 19, 19)
BG_BOT = (10, 10, 10)
PANEL = (23, 23, 23, 238)
PANEL_SOFT = (30, 30, 30)
BORDER = (44, 44, 44)
BORDER_SOFT = (38, 38, 38)
CARD = (30, 30, 30)
ACCENT = (226, 226, 226)

FONT_DIR = "/usr/share/fonts/truetype/freefont"
BOLD = os.path.join(FONT_DIR, "FreeSansBold.ttf")
REG = os.path.join(FONT_DIR, "FreeSans.ttf")
CJK = "/usr/share/fonts/truetype/wqy/wqy-zenhei.ttc"

_font_cache = {}


def font(size, bold=False, cjk=False):
    key = (size, bold, cjk)
    if key in _font_cache:
        return _font_cache[key]
    path = CJK if cjk else (BOLD if bold else REG)
    try:
        f = ImageFont.truetype(path, size)
    except Exception:
        f = ImageFont.load_default()
    _font_cache[key] = f
    return f


def has_cjk(text):
    return any(ord(c) > 0x2E7F for c in str(text or ""))

UNI = "/usr/share/fonts/opentype/unifont/unifont.otf"
SYM = os.path.join(os.path.dirname(os.path.abspath(__file__)), "fonts", "NotoSansSymbols2-Regular.ttf")
UNI2 = "/usr/share/fonts/opentype/unifont/unifont_upper.otf"

try:
    from fontTools.ttLib import TTFont as _TTFont
except Exception:  # pragma: no cover
    _TTFont = None

_cmaps = {}
_faces = {}


def _cmap(path):
    if path in _cmaps:
        return _cmaps[path]
    cm = None
    if _TTFont is not None and os.path.exists(path):
        try:
            t = _TTFont(path, fontNumber=0, lazy=True)
            cm = set(t.getBestCmap().keys())
            t.close()
        except Exception:
            cm = None
    _cmaps[path] = cm
    return cm


def face(path, size):
    key = (path, size)
    f = _faces.get(key)
    if f is None:
        try:
            f = ImageFont.truetype(path, size)
        except Exception:
            f = font(size)
        _faces[key] = f
    return f


def _path_for(ch, bold):
    """Pick the first installed font that actually has a glyph for ch."""
    base = BOLD if bold else REG
    o = ord(ch)
    if o < 0x80 or ch.isspace():
        return base
    cm = _cmap(base)
    if cm is None or o in cm:
        return base
    for path in (SYM, CJK, UNI, UNI2):
        c = _cmap(path)
        if c and o in c:
            return path
    return UNI


_probe_cache = {}


def _probe(path):
    """Cap height and ascent at size 100, used to normalise fallback fonts."""
    if path in _probe_cache:
        return _probe_cache[path]
    try:
        f = ImageFont.truetype(path, 100)
        bb = f.getbbox("H")
        asc = f.getmetrics()[0]
        val = (max(1.0, float(bb[3] - bb[1])), max(1.0, float(asc)))
    except Exception:
        val = (72.0, 80.0)
    _probe_cache[path] = val
    return val


def runs(text, size, bold=False):
    """Split text into runs of (text, font, dy) so mixed scripts share a baseline."""
    base = BOLD if bold else REG
    bcap, basc = _probe(base)
    groups = []
    for ch in str(text or ""):
        path = _path_for(ch, bold)
        if groups and groups[-1][1] == path:
            groups[-1][0] += ch
        else:
            groups.append([ch, path])
    out = []
    for t, path in groups:
        if path == base:
            out.append((t, face(path, size), 0.0))
        else:
            cap, asc = _probe(path)
            sz = max(6, int(round(size * bcap / cap)))
            out.append((t, face(path, sz), (basc * size - asc * sz) / 100.0))
    return out


def tlen(d, text, size, bold=False):
    return sum(d.textlength(t, font=f) for t, f, _ in runs(text, size, bold))


def put(d, xy, text, size, fill, bold=False):
    x, y = xy
    for t, f, dy in runs(text, size, bold):
        d.text((x, y + dy), t, font=f, fill=fill)
        x += d.textlength(t, font=f)
    return x


def fit_size(d, text, size, maxw, bold=False, min_size=15):
    if maxw <= 0:
        return min_size
    for sz in range(size, min_size - 1, -1):
        if tlen(d, text, sz, bold) <= maxw:
            return sz
    return min_size


def clip(d, text, size, maxw, bold=False):
    text = str(text or "")
    if tlen(d, text, size, bold) <= maxw:
        return text
    while text and tlen(d, text + "…", size, bold) > maxw:
        text = text[:-1]
    return (text + "…") if text else ""


def fit_text(d, text, size, maxw, bold=False, min_size=15):
    text = str(text or "")
    sz = fit_size(d, text, size, maxw, bold, min_size)
    return clip(d, text, sz, maxw, bold), sz


def text_shadow(base, xy, text, size, bold=True, alpha=135, blur=3.5, dy=3):
    mask = Image.new("L", base.size, 0)
    md = ImageDraw.Draw(mask)
    x, y = xy
    for t, f, off in runs(text, size, bold):
        md.text((x, y + dy + off), t, font=f, fill=255)
        x += md.textlength(t, font=f)
    if blur:
        mask = mask.filter(ImageFilter.GaussianBlur(blur))
    layer = Image.new("RGBA", base.size, (0, 0, 0, 255))
    layer.putalpha(mask.point(lambda v: int(v * alpha / 255)))
    base.alpha_composite(layer)


def check_icon(d, x, y, size, color, width=3):
    pts = [
        (x + size * 0.10, y + size * 0.54),
        (x + size * 0.38, y + size * 0.82),
        (x + size * 0.95, y + size * 0.16),
    ]
    d.line(pts, fill=color, width=max(2, int(round(width))), joint="curve")
    r = max(1.0, width / 2.0 - 1.0)
    for px, py in (pts[0], pts[-1]):
        d.ellipse((px - r, py - r, px + r, py + r), fill=color)


def verif_badge_text(d, label="TERVERIFIKASI", size=15):
    f = font(size, True)
    tw = spaced_width(d, label, f, 1.8)
    return tw, 39 + tw + 15


def verif_badge(base, d, left, cy, label="TERVERIFIKASI", size=15):
    """Pill badge with check icon, vertically centred on cy. Returns width."""
    vf = font(size, True)
    tw, bw = verif_badge_text(d, label, size)
    h = 34
    top = cy - h / 2.0
    box = (left, top, left + bw, top + h)
    d.rounded_rectangle(box, radius=h / 2.0, fill=(27, 27, 27), outline=(86, 86, 86), width=1)
    check_icon(d, left + 15, cy - 7.5, 15, ACCENT, 2.6)
    bb = vf.getbbox(label)
    ty = cy - (bb[1] + bb[3]) / 2.0
    spaced(d, (left + 39, ty), label, vf, ACCENT, 1.8)
    return bw


def lerp(a, b, t):
    return tuple(int(a[i] + (b[i] - a[i]) * t) for i in range(3))


def vgrad(w, h, top, bottom):
    g = Image.new("RGB", (1, h))
    px = g.load()
    for y in range(h):
        px[0, y] = lerp(top, bottom, y / max(1, h - 1))
    return g.resize((w, h), Image.Resampling.BILINEAR)


def cover(im, w, h):
    im = im.convert("RGB")
    ratio = max(w / im.width, h / im.height)
    nw = max(w, int(im.width * ratio + 0.5))
    nh = max(h, int(im.height * ratio + 0.5))
    im = im.resize((nw, nh), Image.Resampling.LANCZOS)
    x = focus_x(im, w) if nw > w + 6 else (nw - w) // 2
    y = (nh - h) // 2
    return im.crop((x, y, x + w, y + h))


def focus_x(im, w):
    """Pick the horizontal crop window that keeps the character (highest detail, head-biased)."""
    nw, nh = im.size
    span = nw - w
    if span <= 0:
        return 0
    top = im.crop((0, 0, nw, max(1, int(nh * 0.72)))).convert("L")
    k = max(24, min(96, nw // 8))
    top = top.resize((k, max(8, int(k * nh / nw))), Image.Resampling.BILINEAR)
    px = top.load()
    tw, th = top.size
    col = [0.0] * tw
    for yy in range(1, th):
        wy = 1.0 + (1.0 - yy / th) * 1.4
        for xx in range(1, tw):
            d = abs(px[xx, yy] - px[xx - 1, yy]) + abs(px[xx, yy] - px[xx, yy - 1])
            col[xx] += d * wy
    win = max(1, int(round(w * tw / nw)))
    cx = tw / 2.0
    sigma = max(1.0, tw * 0.42)
    prior = [math.exp(-(((i + win / 2.0) - cx) / sigma) ** 2) for i in range(tw - win)]
    acc = sum(col[:win])
    best, best_s = 0, acc * prior[0]
    for i in range(1, tw - win):
        acc += col[i + win - 1] - col[i - 1]
        score = acc * prior[i]
        if score > best_s:
            best, best_s = i, score
    center = best + win / 2.0
    x = int(round(center * nw / tw - w / 2.0))
    return max(0, min(span, x))


def load(path):
    if not path or not os.path.exists(path):
        return None
    try:
        im = Image.open(path)
        im.load()
        return im
    except Exception:
        return None


def fit(d, text, fnt, maxw):
    text = str(text or "")
    if d.textlength(text, font=fnt) <= maxw:
        return text
    while text and d.textlength(text + "…", font=fnt) > maxw:
        text = text[:-1]
    return (text + "…") if text else ""


def fit_font(d, text, size, maxw, bold=True, min_size=15):
    for s in range(size, min_size - 1, -1):
        f = font(s, bold)
        if d.textlength(str(text or ""), font=f) <= maxw:
            return f, str(text or "")
    f = font(min_size, bold)
    return f, fit(d, text, f, maxw)


def spaced(d, xy, text, fnt, fill, gap):
    x, y = xy
    for ch in text:
        d.text((x, y), ch, font=fnt, fill=fill)
        x += d.textlength(ch, font=fnt) + gap
    return x


def spaced_width(d, text, fnt, gap):
    return sum(d.textlength(c, font=fnt) for c in text) + gap * max(0, len(text) - 1)


def star(d, cx, cy, r, fill, points=5, inner=0.42):
    pts = []
    for i in range(points * 2):
        ang = -math.pi / 2 + i * math.pi / points
        rad = r if i % 2 == 0 else r * inner
        pts.append((cx + math.cos(ang) * rad, cy + math.sin(ang) * rad))
    d.polygon(pts, fill=fill)


def panel(d, box, radius=18, fill=PANEL, outline=BORDER, width=1):
    d.rounded_rectangle(box, radius=radius, fill=fill, outline=outline, width=width)


def hfade(w, h, start=255, end=0, stop=0.7):
    g = Image.new("L", (w, 1))
    px = g.load()
    for x in range(w):
        t = min(1.0, x / max(1.0, w * stop))
        px[x, 0] = int(start + (end - start) * t)
    return g.resize((w, h), Image.Resampling.BILINEAR)


def vfade(w, h, start=0, end=255, from_t=0.0):
    g = Image.new("L", (1, h))
    px = g.load()
    for y in range(h):
        t = y / max(1, h - 1)
        t = max(0.0, (t - from_t) / max(0.001, 1 - from_t))
        px[0, y] = int(start + (end - start) * (t ** 1.5))
    return g.resize((w, h), Image.Resampling.BILINEAR)


def pct(v):
    try:
        return float(str(v).replace("%", "").strip()) / 100.0
    except Exception:
        return 0.0


def mountain(base, box, value, seed=0.0, tint=(150, 150, 150), alpha=26, peaks=5):
    x0, y0, x1, y1 = box
    w, h = x1 - x0, y1 - y0
    if w <= 4 or h <= 4:
        return
    v = max(0.0, min(1.0, float(value or 0)))
    pts = [(0, h)]
    for i in range(peaks):
        t1 = (i + 1) / peaks
        cx = w * (i + 0.5) / peaks
        amp = 0.28 + 0.66 * v
        hgt = amp * (0.55 + 0.45 * abs(math.sin(i * 1.9 + seed)))
        pts.append((cx, h - h * hgt))
        pts.append((w * t1, h - h * (0.08 + 0.10 * abs(math.cos(i * 1.3 + seed)))))
    pts.append((w, h))

    layer = Image.new("RGBA", (w, h), (0, 0, 0, 0))
    ld = ImageDraw.Draw(layer)
    ld.polygon(pts, fill=(255, 255, 255, alpha))
    ld.line(pts[1:-1], fill=tint + (255,), width=2, joint="curve")
    base.alpha_composite(layer, (x0, y0))


def wrap(d, text, fnt, maxw):
    words = str(text or "").split()
    lines, cur = [], ""
    for word in words:
        trial = (cur + " " + word).strip()
        if d.textlength(trial, font=fnt) <= maxw or not cur:
            cur = trial
        else:
            lines.append(cur)
            cur = word
    if cur:
        lines.append(cur)
    return lines


def shadowed_runs(d, xy, text, size, fill, bold=False, depth=2, alpha=120):
    x, y = xy
    for i in range(depth, 0, -1):
        put(d, (x, y + i), text, size, (0, 0, 0), bold)
    put(d, (x, y), text, size, fill, bold)


def shadowed(d, xy, text, fnt, fill, depth=2, alpha=120):
    x, y = xy
    for i in range(depth, 0, -1):
        d.text((x, y + i), text, font=fnt, fill=(0, 0, 0, int(alpha * (0.55 + 0.15 * i))))
    d.text((x, y), text, font=fnt, fill=fill)


def header(base, spec):
    art = load(spec.get("featured"))
    if art is None:
        base.paste(vgrad(W, HEADER_H, (34, 34, 34), (16, 16, 16)), (0, 0))
    else:
        backdrop = cover(art, W, HEADER_H)
        backdrop = backdrop.filter(ImageFilter.GaussianBlur(26))
        backdrop = ImageEnhance.Color(backdrop).enhance(0.38)
        backdrop = ImageEnhance.Brightness(backdrop).enhance(0.44)
        base.paste(backdrop, (0, 0))

        fh = int(round(HEADER_H * float(spec.get("hero_scale") or 1.3)))
        fw = min(W, max(1, int(round(art.width * fh / art.height))))
        small = art.convert("RGB").resize((fw, fh), Image.Resampling.LANCZOS)
        small = small.filter(ImageFilter.UnsharpMask(radius=1.6, percent=70, threshold=2))
        small = ImageEnhance.Color(small).enhance(0.86)
        small = ImageEnhance.Brightness(small).enhance(0.86)
        edge = max(28, int(fw * 0.12))
        am = Image.new("L", (1, fh))
        ap = am.load()
        for yy in range(fh):
            ap[0, yy] = 255
        am = am.resize((fw, fh), Image.Resampling.NEAREST)
        ap = am.load()
        for xx in range(edge):
            v = int(255 * (xx / edge) ** 1.15)
            for yy in range(fh):
                ap[xx, yy] = v
                ap[fw - 1 - xx, yy] = v
        layer = Image.new("RGBA", (W, HEADER_H), (0, 0, 0, 0))
        layer.paste(small, ((W - fw) // 2, (HEADER_H - fh) // 2), am)
        base.alpha_composite(layer, (0, 0))

    shade = Image.new("RGBA", (W, HEADER_H), (10, 10, 10, 255))
    shade.putalpha(hfade(W, HEADER_H, 255, 70, 0.60))
    base.alpha_composite(shade, (0, 0))

    blend = Image.new("RGBA", (W, HEADER_H), (13, 13, 13, 255))
    blend.putalpha(vfade(W, HEADER_H, 30, 250, 0.18))
    base.alpha_composite(blend, (0, 0))

    scrim = Image.new("RGBA", (W, HEADER_H), (10, 10, 10, 255))
    scrim.putalpha(hfade(W, HEADER_H, 214, 34, 0.60))
    base.alpha_composite(scrim, (0, 0))

    d = ImageDraw.Draw(base)
    x, y = M, 40
    name = str(spec.get("name") or "-").strip() or "-"

    ntext, nsize = fit_text(d, name, 58, 880, True, 30)
    text_shadow(base, (x, y), ntext, nsize, True)
    put(d, (x, y), ntext, nsize, INK, True)

    meta_y, sub_y = 112, 152

    meta = str(spec.get("meta") or "")
    mtext, msize = fit_text(d, meta, 24, 1180, False, 15)
    put(d, (x, meta_y), mtext, msize, (208, 208, 208))

    sub = str(spec.get("sub") or "")
    stext, ssize = fit_text(d, sub, 20, 1180, False, 14)
    put(d, (x, sub_y), stext, ssize, DIM)


def left_panel(base, d, spec):
    top, bottom = 238, HEADER_H - 16
    side = 300
    ax, ay = M, top

    im = load(spec.get("avatar"))
    if im is None:
        im = vgrad(side, side, (52, 52, 52), (26, 26, 26))
    hold = cover(im, side, side)
    mask = Image.new("L", (side, side), 0)
    ImageDraw.Draw(mask).rounded_rectangle((0, 0, side - 1, side - 1), radius=22, fill=255)
    base.paste(hold, (ax, ay), mask)
    d = ImageDraw.Draw(base)
    d.rounded_rectangle((ax, ay, ax + side, ay + side), radius=22, outline=(84, 84, 84), width=2)

    cy0 = ay + side + 18
    cy1 = bottom
    panel(d, (M, cy0, M + side, cy1), radius=20)
    pad = 16
    inner = side - pad * 2

    f = font(12, True)
    spaced(d, (M + pad, cy0 + 14), "COLLECTOR TIER", f, DIM, 4)

    coll = spec.get("collector")
    if isinstance(coll, str):
        coll = {"name": coll}
    coll = coll or {}
    ctext, csize = fit_text(d, coll.get("name") or "-", 26, inner, True, 17)
    put(d, (M + pad, cy0 + 34), ctext, csize, INK, True)

    d.line((M + pad, cy0 + 70, M + side - pad, cy0 + 70), fill=LINE, width=1)

    pts = f"{int(coll.get('points') or 0):,}".replace(",", ".")
    pf = font(21, True)
    d.text((M + pad, cy0 + 82), pts + " pts", font=pf, fill=ACCENT)

    lf = font(13)
    lvl = f"Lv {coll.get('level') or 0}"
    d.text((M + side - pad - d.textlength(lvl, font=lf), cy0 + 87), lvl, font=lf, fill=MUTED)


def middle_panel(base, d, spec):
    x0 = M + 318
    x1 = W - M - 920
    pw = x1 - x0
    y0, y1 = 238, HEADER_H - 16
    panel(d, (x0, y0, x1, y1), radius=20)
    pad = 16
    bw = (pw - pad * 2 - 12) // 2
    for i, item in enumerate((spec.get("stats") or [])[:4]):
        r, c = divmod(i, 2)
        bx = x0 + pad + c * (bw + 12)
        by = y0 + pad + r * 108
        d.rounded_rectangle((bx, by, bx + bw, by + 94), radius=12, fill=PANEL_SOFT, outline=BORDER_SOFT)
        d.text((bx + 18, by + 12), str(item.get("label") or ""), font=font(14, True), fill=DIM)
        vtext, vsize = fit_text(d, str(item.get("value") or "-"), 32, bw - 34, True, 16)
        put(d, (bx + 18, by + 34), vtext, vsize, INK, True)
        if item.get("note"):
            nf = font(14)
            nw = d.textlength(str(item["note"]), font=nf)
            d.text((bx + bw - nw - 16, by + 64), str(item["note"]), font=nf, fill=MUTED)

    ry = y0 + 234
    f = font(14, True)
    spaced(d, (x0 + pad, ry), "STATISTIK ROLE HERO", f, DIM, 4)

    roles = spec.get("roles") or []
    n = max(1, len(roles))
    rw = (pw - pad * 2 - (n - 1) * 8) // n
    for i, role in enumerate(roles[:5]):
        bx = x0 + pad + i * (rw + 8)
        by = ry + 24
        d.rounded_rectangle((bx, by, bx + rw, by + 102), radius=10, fill=(26, 26, 26), outline=BORDER_SOFT)
        d.line((bx + 12, by + 1, bx + rw - 12, by + 1), fill=(94, 94, 94), width=2)
        d.text((bx + 10, by + 12), clip(d, role.get("lane"), 13, rw - 20, True), font=font(13, True), fill=(198, 198, 198))
        d.text((bx + 10, by + 32), str(role.get("matches") or 0), font=font(21, True), fill=INK)
        mountain(base, (bx + 9, by + 66, bx + rw - 9, by + 94),
                 min(1.0, pct(role.get("share"))), seed=i * 0.8, peaks=3)

    recs = spec.get("records") or []
    if recs:
        ryy = y0 + 378
        spaced(d, (x0 + pad, ryy), "REKOR TEMPUR", f, DIM, 4)
        tx = x0 + pad
        for rec in recs[:4]:
            label = str(rec)
            fnt = font(15, True)
            bw2 = d.textlength(label, font=fnt) + 32
            d.rounded_rectangle((tx, ryy + 22, tx + bw2, ryy + 56), radius=9, fill=(26, 26, 26), outline=BORDER_SOFT)
            d.ellipse((tx + 11, ryy + 34, tx + 19, ryy + 42), fill=(150, 150, 150))
            d.text((tx + 27, ryy + 27), label, font=fnt, fill=(214, 214, 214))
            tx += bw2 + 8


def right_panel(base, d, spec):
    x0 = W - M - 900
    x1 = W - M
    y0, y1 = 238, HEADER_H - 16
    panel(d, (x0, y0, x1, y1), radius=20)
    f = font(14, True)
    label = "HERO FAVORIT · TOP 8"
    tw = spaced_width(d, label, f, 5)
    spaced(d, ((x0 + x1) / 2 - tw / 2, y0 + 20), label, f, DIM, 5)

    heroes = spec.get("heroes") or []
    pad = 16
    gap = 9
    cw = (900 - pad * 2 - gap) // 2
    ch = 78
    for i, h in enumerate(heroes[:8]):
        r, c = divmod(i, 2)
        bx = x0 + pad + c * (cw + gap)
        by = y0 + 46 + r * (ch + gap)
        d.rounded_rectangle((bx, by, bx + cw, by + ch), radius=10, fill=(26, 26, 26), outline=BORDER_SOFT)
        d.text((bx + 12, by + 16), f"#{i + 1}", font=font(13, True), fill=DIM)
        ntext, nsize = fit_text(d, str(h.get("name") or "-"), 19, cw - 160, True, 13)
        put(d, (bx + 46, by + 13), ntext, nsize, INK, True)
        d.text((bx + 46, by + 40), f"{h.get('matches') or 0} match", font=font(13), fill=MUTED)
        mountain(base, (bx + cw - 112, by + 18, bx + cw - 14, by + 60),
                 min(1.0, pct(h.get("win_rate"))), seed=i * 1.1, peaks=4)


_art_cache = {}


def card_art(path, w, h):
    key = (path, w, h)
    if key in _art_cache:
        return _art_cache[key]
    im = load(path)
    if im is None:
        im = vgrad(w, h, (46, 46, 46), (22, 22, 22))
    else:
        im = cover(im, w, h)
    if len(_art_cache) > 20:
        _art_cache.clear()
    _art_cache[key] = im
    return im


_grad_cache = {}


def bottom_fade(w, h, from_t=0.60, alpha=248):
    key = (w, h, from_t, alpha)
    if key in _grad_cache:
        return _grad_cache[key]
    g = Image.new("L", (1, h))
    px = g.load()
    start = int(h * from_t)
    for y in range(h):
        if y < start:
            px[0, y] = 0
        else:
            t = (y - start) / max(1, h - start)
            px[0, y] = int(alpha * (t ** 1.6))
    img = g.resize((w, h), Image.Resampling.BILINEAR)
    _grad_cache[key] = img
    return img


def skin_card(base, x, y, w, h, item):
    radius = 12

    card = Image.new("RGBA", (w, h), CARD + (255,))
    art = card_art(item.get("img") or item.get("fallback"), w, h)
    card.paste(art, (0, 0))

    cd = ImageDraw.Draw(card)
    cd.rounded_rectangle((0, 0, w - 1, h - 1), radius=radius, outline=BORDER, width=1)

    shape = Image.new("L", (w, h), 0)
    ImageDraw.Draw(shape).rounded_rectangle((0, 0, w - 1, h - 1), radius=radius, fill=255)
    base.paste(card, (x, y), shape)


def wrap_lines(d, text, size, maxw, bold=False, max_lines=2):
    words = str(text or "").strip().split()
    if not words:
        return [""], False
    lines, cur, i = [], "", 0
    while i < len(words):
        w = words[i]
        t = (cur + " " + w) if cur else w
        if tlen(d, t, size, bold) <= maxw or not cur:
            cur = t
            i += 1
            continue
        lines.append(cur)
        cur = ""
        if len(lines) == max_lines - 1:
            rest = " ".join(words[i:])
            tail = clip(d, rest, size, maxw, bold)
            lines.append(tail)
            return lines, tail != rest
    if cur:
        lines.append(cur)
    return lines, False


def name_fits(d, text, size, maxw):
    lines, cut = wrap_lines(d, text, size, maxw, True, 2)
    return not cut and len(lines) <= 2


def card_label(d, x, y, w, item, name_size, hero_size, line_h):
    lines, _ = wrap_lines(d, str(item.get("name") or "-"), name_size, w, True, 2)
    block = len(lines) * line_h
    ty = y + max(0, 2 * line_h - block)
    for ln in lines:
        put(d, (x, ty), clip(d, ln, name_size, w, True), name_size, INK, True)
        ty += line_h
    hero = clip(d, str(item.get("hero") or ""), hero_size, w)
    put(d, (x, y + 2 * line_h + 5), hero, hero_size, (158, 158, 158), False)


def pick_columns(n):
    if n <= 4:
        return n
    best = None
    for cols in range(6, 11):
        rows = math.ceil(n / cols)
        empty = cols * rows - n
        score = empty * 3 + rows * 0.35 + abs(cols - 7.5) * 0.8
        if best is None or score < best[0]:
            best = (score, cols)
    return best[1]


def mesh(w, h, step=54, alpha=9):
    layer = Image.new("RGBA", (w, h), (0, 0, 0, 0))
    d = ImageDraw.Draw(layer)
    for x in range(0, w, step):
        d.line((x, 0, x, h), fill=(255, 255, 255, alpha), width=1)
    for y in range(0, h, step):
        d.line((0, y, w, y), fill=(255, 255, 255, alpha), width=1)
    return layer


def main():
    spec = json.load(open(sys.argv[1]))
    out = sys.argv[2]
    if os.environ.get("POSTER_DEBUG"):
        import shutil as _sh
        _sh.copyfile(sys.argv[1], "/tmp/opencode/pt/spec-debug.json")

    slots = spec.get("skins") or []
    skins = [s for s in slots if s]
    if not skins:
        raise SystemExit("no skins")

    n = len(skins)
    ss = max(1, min(3, int(spec.get("supersample") or 1)))
    labels = bool(spec.get("labels"))
    gap = 10
    vgap = gap
    probe = ImageDraw.Draw(Image.new("RGB", (8, 8)))
    all_names = [str(s.get("name") or "-") for s in skins]

    aspect = spec.get("aspect")
    card_ar = spec.get("card_aspect")
    H = None
    if aspect:
        aw, ah = int(aspect[0]), int(aspect[1])
        H = int(round(W * ah / float(aw)))

    def geom(c):
        cw = (W - GM * 2 - gap * (c - 1)) // c
        ch = int(round(cw * card_ar[1] / float(card_ar[0]))) if card_ar else int(cw * 1.5)
        rows = max(1, math.ceil(n / c))
        if not labels:
            return cw, ch, rows, 0, 0, 0, rows * ch + (rows - 1) * vgap, 0
        box_w = cw - 6
        name_size = 12
        for sz in range(min(24, max(12, int(box_w / 5))), 11, -1):
            if all(name_fits(probe, t, sz, box_w) for t in all_names):
                name_size = sz
                break
        line_h = int(round(name_size * 1.26))
        hero_size = max(10, int(round(name_size * 0.6)))
        label_h = 2 * line_h + 5 + hero_size + 10
        total = rows * (ch + label_h) + (rows - 1) * vgap
        return cw, ch, rows, name_size, hero_size, label_h, total, line_h

    forced = int(spec.get("cols") or 0)
    cols = forced or pick_columns(n)
    cw, ch, rows, name_size, hero_size, label_h, total, line_h = geom(cols)
    if H is None:
        H = GRID_Y + total + 92
        grid_y = GRID_Y
    else:
        avail = H - GRID_Y - 92
        if not forced:
            for c in range(max(4, 8 if n > 40 else 1), 27):
                g = geom(c)
                if g[6] <= avail:
                    cols = c
                    cw, ch, rows, name_size, hero_size, label_h, total, line_h = g
                    break
                # a few % of crop lets the next size up still fit: bigger cards
                c2, ch2, r2, ns2, hs2, lh2, _, lhn2 = g
                if g[6] <= avail * 1.08:
                    tight = (avail - (r2 - 1) * vgap - r2 * lh2) // r2
                    if tight >= int(ch2 * 0.93):
                        cols, cw, ch, rows = c, c2, tight, r2
                        name_size, hero_size, label_h, line_h = ns2, hs2, lh2, lhn2
                        total = rows * (ch + label_h) + (rows - 1) * vgap
                        break
            else:
                rows = max(1, math.ceil(n / cols))
                ch = max(70, (avail - (rows - 1) * vgap - rows * label_h) // rows)
                total = rows * (ch + label_h) + (rows - 1) * vgap
        slack = avail - total
        if slack > 0 and rows > 1:
            vgap += min(34 if labels else 20, slack // rows)
            total = rows * (ch + label_h) + (rows - 1) * vgap
        grid_y = GRID_Y
    slots = skins + [None] * (rows * cols - n)
    grid_h = total

    img = vgrad(W, H, BG_TOP, BG_BOT).convert("RGBA")
    img.alpha_composite(mesh(W, H))

    halo = Image.new("RGBA", (W, H), (72, 72, 72, 255))
    hmask = Image.new("L", (W, H), 0)
    ImageDraw.Draw(hmask).ellipse((W * 0.42, -H * 0.34, W * 1.6, H * 0.44), fill=54)
    halo.putalpha(hmask.filter(ImageFilter.GaussianBlur(180)))
    img.alpha_composite(halo)

    header(img, spec)
    d = ImageDraw.Draw(img)
    d.line((M, HEADER_H - 2, W - M, HEADER_H - 2), fill=(44, 44, 44), width=1)

    left_panel(img, d, spec)
    middle_panel(img, d, spec)
    right_panel(img, d, spec)

    d = ImageDraw.Draw(img)
    t1 = font(33, True)
    spaced(d, (M, BAR_Y), "KOLEKSI SKIN UNGGULAN", t1, INK, 4)
    head_w = spaced_width(d, "KOLEKSI SKIN UNGGULAN", t1, 4)
    d.text((M + head_w + 20, BAR_Y + 9), f"{len(skins)} skin", font=font(21), fill=MUTED)
    d.line((M, BAR_Y + 54, W - M, BAR_Y + 54), fill=LINE, width=1)

    label_jobs = []
    tail = slots[(rows - 1) * cols:]
    tail_real = sum(1 for s in tail if s)
    for i, s in enumerate(slots):
        if not s:
            continue
        r, c = divmod(i, cols)
        offset = 0
        if r == rows - 1 and tail_real < cols:
            offset = int((cols - tail_real) * (cw + gap) / 2)
        bx = GM + offset + c * (cw + gap)
        by = grid_y + r * (ch + label_h + vgap)
        skin_card(img, bx, by, cw, ch, s)
        if not labels:
            continue
        label_jobs.append((bx + 2, by + ch + 7, cw - 4, s))
        if ss == 1:
            card_label(d, bx + 2, by + ch + 7, cw - 4, s, name_size, hero_size, line_h)

    d = ImageDraw.Draw(img)
    fy = H - 70
    d.line((M, fy - 18, W - M, fy - 18), fill=LINE, width=1)

    joined = spec.get("joined") or "-"
    age = spec.get("age") or ""
    left_txt = f"Menampilkan {len(skins)} dari {spec.get('total') or len(skins)} skin · Daftar {joined}"
    if age:
        left_txt += f" ({age})"
    d.text((M, fy), fit(d, left_txt, font(20), 1450), font=font(20), fill=DIM)

    right = "kyuurzy · Powered by @kkay_ai"
    rf = font(19, True)
    d.text((W - M - d.textlength(right, font=rf), fy + 1), right, font=rf, fill=(196, 196, 196))

    final = img.convert("RGB")
    if ss > 1:
        final = final.resize((final.width * ss, final.height * ss), Image.Resampling.LANCZOS)
        ld = ImageDraw.Draw(final)
        for lx, ly, lw, item in label_jobs:
            card_label(ld, lx * ss, ly * ss, lw * ss, item, name_size * ss, hero_size * ss, line_h * ss)

    out_w = int(spec.get("out_width") or 0)
    if out_w and out_w != final.width:
        final = final.resize((out_w, max(1, round(final.height * out_w / final.width))), Image.Resampling.LANCZOS)
    final.save(out, "PNG", optimize=True)


if __name__ == "__main__":
    main()
