# Writes Mono's logo files (brand/logo, brand/icon, brand/waves) from one definition. Rules and colours: brand/README.md
# Run from the repo root: python3 tools/make-brand.py   (needs: pip install fonttools brotli pillow)
# Wordmark: "mono" in Space Grotesk 600, letter-spacing -.06em, the same as on the welcome screen (#welcome h2 in
# deploy/index.html), as outlines, so it looks the same without the font.
# App icon: shape and colours come from tools/make-icons.py. Waves: the paths of the welcome screen.
import importlib.util
import os
import re
import tempfile

from fontTools.pens.boundsPen import BoundsPen
from fontTools.pens.svgPathPen import SVGPathPen
from fontTools.pens.transformPen import TransformPen
from fontTools.ttLib import TTFont
from fontTools.varLib.instancer import instantiateVariableFont
from PIL import Image, ImageDraw, ImageFont

spec = importlib.util.spec_from_file_location('icons', os.path.join(os.path.dirname(__file__), 'make-icons.py'))
icons = importlib.util.module_from_spec(spec)
spec.loader.exec_module(icons)

COLORS = {'black': '#0a0a0a', 'white': '#fafaf9', 'blue': '#2563eb'}
WEIGHT, SPACING = 600, -.06
WAVES = (.16, .42, 1)   # share of blue in the back, middle and front wave, the rest is the background


def load_font():
    return instantiateVariableFont(TTFont('deploy/fonts/space-grotesk.woff2'), {'wght': WEIGHT})


def wordmark(font):
    """SVG path data and size. Units: font units (1000 per em), cropped exactly to the letters."""
    glyphs, cmap, em = font.getGlyphSet(), font.getBestCmap(), font['head'].unitsPerEm

    def run(make_pen, dx=0, dy=0):
        x = dx
        for ch in 'mono':
            g = glyphs[cmap[ord(ch)]]
            g.draw(TransformPen(make_pen, (1, 0, 0, -1, x, dy)))
            x += g.width + SPACING * em

    box = BoundsPen(glyphs)
    run(box)
    x0, y0, x1, y1 = box.bounds
    pen = SVGPathPen(glyphs, ntos=lambda v: f'{v:.1f}'.rstrip('0').rstrip('.'))
    run(pen, -x0, -y0)
    return pen.getCommands(), round(x1 - x0, 1), round(y1 - y0, 1)


def wordmark_png(font, color, width=2400, over=3):
    """The same wordmark as an image with a transparent background."""
    with tempfile.TemporaryDirectory() as tmp:
        font.flavor = None
        font.save(f'{tmp}/f.ttf')
        size = width * over // 2
        ttf = ImageFont.truetype(f'{tmp}/f.ttf', size, layout_engine=ImageFont.Layout.BASIC)
        mask, x = Image.new('L', (size * 3, size * 2), 0), size / 10
        for ch in 'mono':
            ImageDraw.Draw(mask).text((x, size * 1.5), ch, font=ttf, fill=255, anchor='ls')
            x += ttf.getlength(ch) + SPACING * size
    mask = mask.crop(mask.getbbox())
    mask = mask.resize((width, round(mask.height * width / mask.width)), Image.LANCZOS)
    im = Image.new('RGBA', mask.size, color)
    im.putalpha(mask)
    return im


def waves(bg):
    with open('deploy/index.html', encoding='utf-8') as fh:
        box = re.search(r'<div class="wWaves".*?</div>', fh.read(), re.S).group(0)
    paths = re.findall(r'<path d="([^"]+)"', box)
    assert len(paths) == 3
    return ('<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 1440 480" preserveAspectRatio="none" aria-hidden="true">\n'
            + ''.join(f'<path fill="{icons.mix(bg, COLORS["blue"], t)}" d="{p}"/>\n' for p, t in zip(paths, WAVES)) + '</svg>\n')


def write(path, text):
    with open(path, 'w') as fh:
        fh.write(text)
    print(path)


def icon_svg(mono=False):
    """The app icon as a rounded tile (180 units), or only the mark in one colour (currentColor)."""
    x, y, w, h, r = icons.TOP
    a, b, c, cw = icons.TICK
    tick = f'd="M{a[0]} {a[1]}L{b[0]} {b[1]}L{c[0]} {c[1]}" fill="none" stroke-width="{cw}" stroke-linecap="round" stroke-linejoin="round"'
    rect = lambda q, extra: f'<rect x="{q[0]}" y="{q[1]}" width="{q[2]}" height="{q[3]}" rx="{q[4]}" {extra}/>'
    if mono:
        # cut out the check and the gap to the next card, so one flat colour is enough
        under = lambda q: rect((q[0] - 5, q[1] - 5, q[2] + 10, q[3] + 10, q[4] + 5), 'fill="#000"')
        b0, b1 = icons.BACK
        full = '<rect width="180" height="180" fill="#fff"/>'
        return ('<svg xmlns="http://www.w3.org/2000/svg" viewBox="36 38 108 106" role="img" aria-label="Mono">\n'
                f'<mask id="a" maskUnits="userSpaceOnUse" x="0" y="0" width="180" height="180">{full}{under(b1)}</mask>\n'
                f'<mask id="b" maskUnits="userSpaceOnUse" x="0" y="0" width="180" height="180">{full}{under(icons.TOP)}</mask>\n'
                f'<mask id="c" maskUnits="userSpaceOnUse" x="0" y="0" width="180" height="180">{full}<path {tick} stroke="#000"/></mask>\n'
                + '<g fill="currentColor">' + rect(b0, 'mask="url(#a)"') + rect(b1, 'mask="url(#b)"') + rect(icons.TOP, 'mask="url(#c)"') + '</g>\n</svg>\n')
    dy, blur, op = icons.SHADOW
    radius = round(180 * 92 / 472, 1)
    dx, dyc = 90 - icons.CENTER[0], 90 - icons.CENTER[1]
    return ('<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 180 180" role="img" aria-label="Mono">\n'
            f'<filter id="s" x="-30%" y="-30%" width="160%" height="170%"><feDropShadow dx="0" dy="{dy}" stdDeviation="{blur / 2}" flood-opacity="{op}"/></filter>\n'
            f'<rect width="180" height="180" rx="{radius}" fill="{icons.TILE}"/>\n<g transform="translate({dx} {dyc})">\n'
            + ''.join(rect(q, f'fill="{icons.mix(icons.TILE, icons.CARD, q[5])}"') + '\n' for q in icons.BACK)
            + rect(icons.TOP, f'fill="{icons.CARD}" filter="url(#s)"') + f'\n<path {tick} stroke="{icons.CHECK}"/>\n</g>\n</svg>\n')


if __name__ == '__main__':
    for folder in ('logo', 'icon', 'waves'):
        os.makedirs(f'brand/{folder}', exist_ok=True)
    grotesk = load_font()
    d, w, h = wordmark(grotesk)
    for name, color in COLORS.items():
        write(f'brand/logo/mono-{name}.svg',
              f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 {w} {h}" role="img" aria-label="mono"><path fill="{color}" d="{d}"/></svg>\n')
        wordmark_png(grotesk, color).save(f'brand/logo/mono-{name}.png', optimize=True)
        print(f'brand/logo/mono-{name}.png')
    for name, bg in (('light', COLORS['white']), ('dark', COLORS['black'])):
        write(f'brand/waves/waves-{name}.svg', waves(bg))
    write('brand/icon/icon.svg', icon_svg())
    write('brand/icon/icon-one-color.svg', icon_svg(mono=True))
    icons.icon('tile').resize((1024, 1024), Image.LANCZOS).save('brand/icon/icon-1024.png', optimize=True)
    print('brand/icon/icon-1024.png')
