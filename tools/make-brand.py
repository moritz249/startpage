# Writes Mono's logo files (brand/logo, brand/icon, brand/waves, and the logo in the iPhone and Android app) from one definition. Rules and colours: brand/README.md
# Run from the repo root: python3 tools/make-brand.py   (needs: pip install fonttools brotli pillow)
# Logo: "mon" in Space Grotesk 600 as outlines, so it looks the same without the font, and a disc with a check as the last o.
# App icon: shape and colours come from tools/make-icons.py. Waves: the paths of the welcome screen.
import importlib.util
import json
import os
import re
import tempfile

from fontTools.pens.boundsPen import BoundsPen
from fontTools.pens.svgPathPen import SVGPathPen
from fontTools.pens.transformPen import TransformPen
from fontTools.ttLib import TTFont
from fontTools.varLib.instancer import instantiateVariableFont
from PIL import Image, ImageChops, ImageDraw, ImageFont

spec = importlib.util.spec_from_file_location('icons', os.path.join(os.path.dirname(__file__), 'make-icons.py'))
icons = importlib.util.module_from_spec(spec)
spec.loader.exec_module(icons)

BLACK, WHITE, BLUE = '#0a0a0a', '#fafaf9', '#2563eb'
SEA = {'light': '#eaf0fe', 'dark': '#10182c'}   # background of the welcome screen and the info page
LOGOS = {   # letters, disc, check
    'on-light': (BLACK, BLUE, '#ffffff'),
    'on-dark': (WHITE, BLUE, '#ffffff'),
    'on-blue': ('#ffffff', '#ffffff', BLUE),
    'black': (BLACK, BLACK, None),   # one colour: the check is cut out
    'white': (WHITE, WHITE, None),
}
WEIGHT, SPACING = 600, -.045             # letter-spacing in em
DISC, GAP, DROP = .594, .042, .015       # in em: diameter, space before it, how far it goes below the baseline
CHECK, STROKE = ((6.8, 12.6), (10.4, 16.2), (17.4, 8.6)), 2.9   # on a disc of 24 x 24
WAVES = (.16, .42, 1)   # share of blue in the back, middle and front wave, the rest is the background


def load_font():
    return instantiateVariableFont(TTFont('deploy/fonts/space-grotesk.woff2'), {'wght': WEIGHT})


def logo_shape(font):
    """Letters as SVG path data plus disc and check, in font units (1000 per em), cropped exactly to the logo."""
    glyphs, cmap, em = font.getGlyphSet(), font.getBestCmap(), font['head'].unitsPerEm

    def run(pen, dx=0, dy=0):
        x = dx
        for ch in 'mon':
            g = glyphs[cmap[ord(ch)]]
            g.draw(TransformPen(pen, (1, 0, 0, -1, x, dy)))
            x += g.width + SPACING * em
        return x

    box = BoundsPen(glyphs)
    end = run(box)
    x0, y0, _, y1 = box.bounds
    r = DISC * em / 2
    cx, cy = end + GAP * em + r, DROP * em - r
    top, bottom = min(y0, cy - r), max(y1, cy + r)
    pen = SVGPathPen(glyphs, ntos=num)
    run(pen, -x0, -top)
    f = 2 * r / 24
    cx, cy = cx - x0, cy - top
    check = [(cx + (x - 12) * f, cy + (y - 12) * f) for x, y in CHECK]
    return {'letters': pen.getCommands(), 'w': cx + r, 'h': bottom - top, 'x0': x0, 'base': -top,
            'cx': cx, 'cy': cy, 'r': r, 'check': check, 'stroke': STROKE * f}


def num(v):
    return f'{v:.1f}'.rstrip('0').rstrip('.')


def logo_svg(s, letters, disc, check):
    tick = 'd="M' + 'L'.join(f'{num(x)} {num(y)}' for x, y in s['check']) + f'" fill="none" stroke-width="{num(s["stroke"])}" stroke-linecap="round" stroke-linejoin="round"'
    circle = f'<circle cx="{num(s["cx"])}" cy="{num(s["cy"])}" r="{num(s["r"])}"'
    head = f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 {num(s["w"])} {num(s["h"])}" role="img" aria-label="mono">\n'
    if check:
        end = f'{circle} fill="{disc}"/>\n<path {tick} stroke="{check}"/>\n'
    else:
        end = (f'<mask id="m" maskUnits="userSpaceOnUse" x="0" y="0" width="{num(s["w"])}" height="{num(s["h"])}">{circle} fill="#fff"/><path {tick} stroke="#000"/></mask>\n'
               f'{circle} fill="{disc}" mask="url(#m)"/>\n')
    return head + f'<path fill="{letters}" d="{s["letters"]}"/>\n' + end + '</svg>\n'


def app_logos(s):
    """The logo for the native apps in two layers of the same size: the letters, which take the text colour, and the disc with the check."""
    w, h = num(s['w']), num(s['h'])
    cx, cy, r = s['cx'], s['cy'], s['r']
    tick = 'M' + 'L'.join(f'{num(x)} {num(y)}' for x, y in s['check'])
    disc = f'M{num(cx - r)} {num(cy)}a{num(r)} {num(r)} 0 1 1 {num(2 * r)} 0a{num(r)} {num(r)} 0 1 1 {num(-2 * r)} 0z'
    head = f'<svg xmlns="http://www.w3.org/2000/svg" width="{w}" height="{h}" viewBox="0 0 {w} {h}">\n'
    svg = {'LogoLetters': f'<path fill="#000" d="{s["letters"]}"/>\n',
           'LogoCheck': f'<path fill="{BLUE}" d="{disc}"/>\n<path d="{tick}" fill="none" stroke="#fff" stroke-width="{num(s["stroke"])}" stroke-linecap="round" stroke-linejoin="round"/>\n'}
    for name, body in svg.items():
        folder = f'iosApp/Mono/Assets.xcassets/{name}.imageset'
        os.makedirs(folder, exist_ok=True)
        write(f'{folder}/{name}.svg', head + body + '</svg>\n')
        props = {'preserves-vector-representation': True, 'template-rendering-intent': 'template' if name == 'LogoLetters' else 'original'}
        write(f'{folder}/Contents.json', json.dumps({'images': [{'filename': f'{name}.svg', 'idiom': 'universal'}], 'info': {'author': 'xcode', 'version': 1}, 'properties': props}, indent=2) + '\n')
    size = f'android:width="300dp" android:height="{num(300 * s["h"] / s["w"])}dp" android:viewportWidth="{w}" android:viewportHeight="{h}"'
    xml = {'logo_letters': f'    <path android:fillColor="#000000" android:pathData="{s["letters"]}" />\n',
           'logo_check': f'    <path android:fillColor="{BLUE}" android:pathData="{disc}" />\n    <path android:strokeColor="#FFFFFF" android:strokeWidth="{num(s["stroke"])}" '
                         f'android:strokeLineCap="round" android:strokeLineJoin="round" android:pathData="{tick}" />\n'}
    for name, body in xml.items():
        write(f'androidApp/src/main/res/drawable/{name}.xml', '<?xml version="1.0" encoding="utf-8"?>\n<!-- Logo. Generated by tools/make-brand.py, do not edit by hand. -->\n'
              f'<vector xmlns:android="http://schemas.android.com/apk/res/android"\n    {size}>\n{body}</vector>\n')


def logo_png(font, s, letters, disc, check, width=2400, over=3):
    """The same logo as an image with a transparent background."""
    k = width * over / s['w']   # pixels per font unit
    size = (width * over, round(s['h'] * k))
    em = font['head'].unitsPerEm
    with tempfile.TemporaryDirectory() as tmp:
        font.flavor = None
        font.save(f'{tmp}/f.ttf')
        ttf = ImageFont.truetype(f'{tmp}/f.ttf', em * k, layout_engine=ImageFont.Layout.BASIC)
        text, x = Image.new('L', size, 0), -s['x0'] * k
        for ch in 'mon':
            ImageDraw.Draw(text).text((x, s['base'] * k), ch, font=ttf, fill=255, anchor='ls')
            x += ttf.getlength(ch) + SPACING * em * k
    dot, tick = Image.new('L', size, 0), Image.new('L', size, 0)
    circle = lambda im, x, y, r: ImageDraw.Draw(im).ellipse([(x - r) * k, (y - r) * k, (x + r) * k, (y + r) * k], fill=255)
    circle(dot, s['cx'], s['cy'], s['r'])
    ImageDraw.Draw(tick).line([(x * k, y * k) for x, y in s['check']], fill=255, width=round(s['stroke'] * k))
    for x, y in s['check']:
        circle(tick, x, y, s['stroke'] / 2)
    if not check:
        dot = ImageChops.subtract(dot, tick)
    small = (width, round(s['h'] * width / s['w']))
    text, dot, tick = (m.resize(small, Image.LANCZOS) for m in (text, dot, tick))
    im = Image.new('RGBA', small, letters)
    im.paste(disc, (round(s['cx'] * width / s['w'] - s['r'] * width / s['w']) - 2, 0, *small))
    if check:
        im.paste(check, (0, 0), tick)
    im.putalpha(ImageChops.lighter(text, dot))
    return im


def waves(bg):
    with open('deploy/index.html', encoding='utf-8') as fh:
        box = re.search(r'<div class="wWaves".*?</div>', fh.read(), re.S).group(0)
    paths = re.findall(r'<path d="([^"]+)"', box)
    assert len(paths) == 3
    return ('<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 1440 480" preserveAspectRatio="none" aria-hidden="true">\n'
            + ''.join(f'<path fill="{icons.mix(bg, BLUE, t)}" d="{p}"/>\n' for p, t in zip(paths, WAVES)) + '</svg>\n')


def write(path, text):
    with open(path, 'w') as fh:
        fh.write(text)
    print(path)


def icon_svg(mono=False, colors=icons.PASTEL):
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
            f'<rect width="180" height="180" rx="{radius}" fill="{colors[0]}"/>\n<g transform="translate({dx} {dyc})">\n'
            + ''.join(rect(q, f'fill="{c}"') + '\n' for q, c in zip(icons.BACK, colors[1:3]))
            + rect(icons.TOP, f'fill="{colors[3]}" filter="url(#s)"') + f'\n<path {tick} stroke="{colors[4]}"/>\n</g>\n</svg>\n')


if __name__ == '__main__':
    for folder in ('logo', 'icon', 'waves'):
        os.makedirs(f'brand/{folder}', exist_ok=True)
    grotesk = load_font()
    shape = logo_shape(grotesk)
    for name, colors in LOGOS.items():
        write(f'brand/logo/mono-{name}.svg', logo_svg(shape, *colors))
        logo_png(grotesk, shape, *colors).save(f'brand/logo/mono-{name}.png', optimize=True)
        print(f'brand/logo/mono-{name}.png')
    app_logos(shape)
    for name, bg in SEA.items():
        write(f'brand/waves/waves-{name}.svg', waves(bg))
    write('brand/icon/icon.svg', icon_svg())
    write('brand/icon/icon-night.svg', icon_svg(colors=icons.NIGHT))
    icons.icon('tile', colors=icons.NIGHT).resize((1024, 1024), Image.LANCZOS).save('brand/icon/icon-night-1024.png', optimize=True)
    write('brand/icon/icon-one-color.svg', icon_svg(mono=True))
    icons.icon('tile').resize((1024, 1024), Image.LANCZOS).save('brand/icon/icon-1024.png', optimize=True)
    print('brand/icon/icon-1024.png')
