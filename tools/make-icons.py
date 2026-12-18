# Renders Mono's app icons in the standard colours (Papier with blue accent).
# Run from the repo root: python3 tools/make-icons.py
# The same shape is drawn live in deploy/index.html (themeFavicon) and as an Android adaptive icon (res/drawable-anydpi-v26/icon.xml):
# change all three together.
from PIL import Image, ImageDraw

# Light: Papier with blue accent. Dark: Papier dunkel with its lighter blue (favicon-32-dark.png only).
LIGHT = ('#fafaf9', '#2f5fd0', '#fafaf9')
DARK = ('#0a0a0a', '#86a8f0', '#0a0a0a')
SS = 8   # supersampling for smooth edges

def icon(size, full, colours=LIGHT):
    """full: square background without corners (maskable / iOS), else rounded tile with transparent edge."""
    BG, ACCENT, CHECK = colours
    S = 512 * SS
    im = Image.new('RGBA', (S, S), (0, 0, 0, 0))
    d = ImageDraw.Draw(im)
    k = lambda v: v * SS
    if full:
        d.rectangle([0, 0, S, S], fill=BG)
        r, scale = 152.5, 152.5 / 180.5
    else:
        d.rounded_rectangle([k(20), k(20), k(492), k(492)], radius=k(92), fill=BG)
        r, scale = 180.5, 1.0
    d.ellipse([k(256 - r), k(256 - r), k(256 + r), k(256 + r)], fill=ACCENT)
    pts = [(186, 256), (232, 302), (331, 203)]
    pts = [(k(256 + (x - 256) * scale), k(256 + (y - 256) * scale)) for x, y in pts]
    w = k(32 * scale)
    d.line(pts, fill=CHECK, width=int(w), joint='curve')
    for x, y in (pts[0], pts[-1]):   # round caps
        d.ellipse([x - w / 2, y - w / 2, x + w / 2, y + w / 2], fill=CHECK)
    return im.resize((size, size), Image.LANCZOS)

OUT = {
    'deploy/icons/favicon-32.png': (32, False),
    'deploy/icons/favicon-32-dark.png': (32, False, DARK),
    'deploy/icons/icon-180.png': (180, True),
    'deploy/icons/icon-192.png': (192, False),
    'deploy/icons/icon-512.png': (512, False),
    'deploy/icons/icon-maskable-512.png': (512, True),
    'chrome/Mono/icons/icon-16.png': (16, False),
    'chrome/Mono/icons/icon-32.png': (32, False),
    'chrome/Mono/icons/icon-48.png': (48, False),
    'chrome/Mono/icons/icon-128.png': (128, False),
    'chrome/Mono-Tab/icons/icon-16.png': (16, False),
    'chrome/Mono-Tab/icons/icon-32.png': (32, False),
    'chrome/Mono-Tab/icons/icon-48.png': (48, False),
    'chrome/Mono-Tab/icons/icon-128.png': (128, False),
    'androidApp/src/main/res/drawable-xxxhdpi/icon.png': (192, False),
    'android/res/drawable-xxxhdpi/icon.png': (192, False),
}
for path, (size, full, *c) in OUT.items():
    icon(size, full, *c).save(path, optimize=True)
    print(path)
