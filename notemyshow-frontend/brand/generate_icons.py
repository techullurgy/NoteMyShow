"""Generates NoteMyShow launcher icons for Android, iOS, desktop and web from the brand sources here.

Run from anywhere: python3 brand/generate_icons.py   (needs: pip install cairosvg pillow shapely)
"""
import io, math, os, shutil, sys
import cairosvg
from PIL import Image, ImageDraw
from shapely import affinity
from shapely.geometry import LineString, Polygon

SRC = os.path.dirname(os.path.abspath(__file__))  # this brand/ folder
FE = os.path.dirname(SRC)                            # notemyshow-frontend
RES = f"{FE}/androidApp/res"

EMBER, DEEP = "#FD5200", "#B83B00"
VB = 1270.59                 # SVG viewBox size, centred on 0
HALF = 635.29
TICKET = ("M -280 -200 H 64 A 32 32 0 0 0 128 -200 H 280 A 40 40 0 0 1 320 -160 V 160 A 40 40 0 0 1 280 200 "
          "H 128 A 32 32 0 0 0 64 200 H -280 A 40 40 0 0 1 -320 160 V -160 A 40 40 0 0 1 -280 -200 Z")
TRIANGLE = [(-160, -76), (-160, 76), (-36, 0)]
STAR = [(208, -52), (220.93, -17.8), (257.45, -16.07), (228.92, 6.8), (238.56, 42.07), (208, 22),
        (177.44, 42.07), (187.08, 6.8), (158.55, -16.07), (195.07, -17.8)]


def dashes():
    """SVG stroke-dasharray="20 22" on x=96 from y=-150..150, as explicit segments."""
    out, y = [], -150.0
    while y < 150:
        out.append((y, min(y + 20, 150)))
        y += 42
    return out


def poly_d(points):
    return "M " + " L ".join(f"{x:.2f} {y:.2f}" for x, y in points) + " Z"


# ---------- Android vector drawables ----------
def vector(body):
    return (f'<?xml version="1.0" encoding="utf-8"?>\n'
            f'<!-- Generated from brand/android_launchers/*.svg. -->\n'
            f'<vector xmlns:android="http://schemas.android.com/apk/res/android"\n'
            f'    android:width="108dp"\n    android:height="108dp"\n'
            f'    android:viewportWidth="{VB}"\n    android:viewportHeight="{VB}">\n{body}</vector>\n')


def group(inner, rotation=-12, ty=0):
    t = f' android:translateY="{ty}"' if ty else ""
    return (f'    <group android:translateX="{HALF}" android:translateY="{HALF}">\n'
            f'        <group android:rotation="{rotation}"{t}>\n{inner}        </group>\n    </group>\n')


def p(d, fill=None, stroke=None, width=None, join=None, cap=None, fill_type=None):
    a = [f'android:pathData="{d}"']
    if fill: a.append(f'android:fillColor="{fill}"')
    if fill_type: a.append(f'android:fillType="{fill_type}"')
    if stroke:
        a += [f'android:strokeColor="{stroke}"', f'android:strokeWidth="{width}"']
        if join: a.append(f'android:strokeLineJoin="{join}"')
        if cap: a.append(f'android:strokeLineCap="{cap}"')
    return "            <path " + "\n                ".join(a) + " />\n"


def foreground():
    shadow = p(TICKET, fill=DEEP)
    marks = p(TICKET, fill="#FFFFFF")
    for y0, y1 in dashes():
        marks += p(f"M 96 {y0:g} L 96 {y1:g}", stroke=EMBER, width=10, cap="round")
    marks += p(poly_d(TRIANGLE), fill=EMBER, stroke=EMBER, width=28, join="round")
    marks += p(poly_d(STAR), fill=EMBER, stroke=EMBER, width=8, join="round")
    # Shadow group: SVG translate(0 28) rotate(-12) == rotate then translate.
    return vector(group(shadow, ty=28) + group(marks))


def mono_path():
    holes = [Polygon(TRIANGLE).buffer(14, join_style="round", quad_segs=6),
             Polygon(STAR).buffer(4, join_style="round", quad_segs=4)]
    holes += [LineString([(96, a), (96, b)]).buffer(5, cap_style="round", quad_segs=4) for a, b in dashes()]
    return TICKET + " " + " ".join(poly_d(list(h.exterior.coords)[:-1]) for h in holes)


def monochrome():
    """Ticket silhouette with the marks cut out (even-odd), since the SVG mask has no vector equivalent."""
    return vector(group(p(mono_path(), fill="#FFFFFF", fill_type="evenOdd")))


def background():
    return (f'<?xml version="1.0" encoding="utf-8"?>\n<!-- Brand background (#FD5200). -->\n'
            f'<vector xmlns:android="http://schemas.android.com/apk/res/android"\n'
            f'    android:width="108dp"\n    android:height="108dp"\n'
            f'    android:viewportWidth="108"\n    android:viewportHeight="108">\n'
            f'    <path android:fillColor="{EMBER}" android:pathData="M0,0h108v108h-108z" />\n</vector>\n')


ADAPTIVE = ('<?xml version="1.0" encoding="utf-8"?>\n'
            '<adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android">\n'
            '    <background android:drawable="@drawable/ic_launcher_background" />\n'
            '    <foreground android:drawable="@drawable/ic_launcher_foreground" />\n'
            '    <monochrome android:drawable="@drawable/ic_launcher_monochrome" />\n'
            '</adaptive-icon>\n')


def write(path, text):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w") as f:
        f.write(text)


# ---------- Raster ----------
def svg_png(path, size):
    return Image.open(io.BytesIO(cairosvg.svg2png(url=path, output_width=size, output_height=size))).convert("RGBA")


def full_icon(size):
    bg = svg_png(f"{SRC}/android_launchers/ic_launcher_background.svg", size)
    bg.alpha_composite(svg_png(f"{SRC}/android_launchers/ic_launcher_foreground.svg", size))
    return bg


def legacy(size, round_):
    """Legacy (API < 26) launcher: the adaptive layers, cropped to the central 88/108 so the ticket keeps some margin and masked."""
    big = size * 108 // 88
    img = full_icon(big)
    off = (big - size) // 2
    img = img.crop((off, off, off + size, off + size))
    ss = 4
    mask = Image.new("L", (size * ss, size * ss), 0)
    d = ImageDraw.Draw(mask)
    inset = size * ss * 2 // 48
    box = (inset, inset, size * ss - inset, size * ss - inset)
    if round_:
        d.ellipse(box, fill=255)
    else:
        d.rounded_rectangle(box, radius=size * ss * 6 // 48, fill=255)
    out = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    out.paste(img, (0, 0), mask.resize((size, size), Image.LANCZOS))
    return out


def ios_launch():
    """iOS launch screen: the ticket (the shared NmsLogo.Mark crop, 760 units) at 160 pt on Ember."""
    assets = f"{FE}/iosApp/iosApp/Assets.xcassets"
    with open(f"{SRC}/android_launchers/ic_launcher_foreground.svg") as f:
        svg = f.read()
    svg = svg.replace(f'viewBox="{-HALF} {-HALF} {VB} {VB}"', 'viewBox="-380 -380 760 760"')
    os.makedirs(f"{assets}/LaunchLogo.imageset", exist_ok=True)
    images = []
    for scale in (1, 2, 3):
        name = f"launch-logo@{scale}x.png"
        png = cairosvg.svg2png(bytestring=svg.encode(), output_width=160 * scale, output_height=160 * scale)
        Image.open(io.BytesIO(png)).save(f"{assets}/LaunchLogo.imageset/{name}", optimize=True)
        images.append(f'    {{ "idiom" : "universal", "filename" : "{name}", "scale" : "{scale}x" }}')
    write(f"{assets}/LaunchLogo.imageset/Contents.json",
          '{\n  "images" : [\n' + ",\n".join(images) + '\n  ],\n  "info" : { "author" : "xcode", "version" : 1 }\n}\n')
    r, g, b = (int(EMBER[i:i + 2], 16) for i in (1, 3, 5))
    write(f"{assets}/LaunchBackground.colorset/Contents.json",
          '{\n  "colors" : [\n    {\n      "idiom" : "universal",\n      "color" : {\n        "color-space" : "srgb",\n'
          f'        "components" : {{ "red" : "0x{r:02X}", "green" : "0x{g:02X}", "blue" : "0x{b:02X}", "alpha" : "1.000" }}\n'
          '      }\n    }\n  ],\n  "info" : { "author" : "xcode", "version" : 1 }\n}\n')


def main():
    write(f"{RES}/drawable/ic_launcher_background.xml", background())
    write(f"{RES}/drawable/ic_launcher_foreground.xml", foreground())
    write(f"{RES}/drawable/ic_launcher_monochrome.xml", monochrome())
    shutil.rmtree(f"{RES}/drawable-v24", ignore_errors=True)
    write(f"{RES}/mipmap-anydpi-v26/ic_launcher.xml", ADAPTIVE)
    write(f"{RES}/mipmap-anydpi-v26/ic_launcher_round.xml", ADAPTIVE)
    for dens, size in {"mdpi": 48, "hdpi": 72, "xhdpi": 96, "xxhdpi": 144, "xxxhdpi": 192}.items():
        legacy(size, False).save(f"{RES}/mipmap-{dens}/ic_launcher.png", optimize=True)
        legacy(size, True).save(f"{RES}/mipmap-{dens}/ic_launcher_round.png", optimize=True)

    # iOS: light (opaque), dark and tinted (glyph on transparent, the system supplies the backdrop).
    ios = f"{FE}/iosApp/iosApp/Assets.xcassets/AppIcon.appiconset"
    Image.open(f"{SRC}/app_store/NoteMyShow_app_store_1024.png").convert("RGB").save(f"{ios}/app-icon-1024.png", optimize=True)
    svg_png(f"{SRC}/android_launchers/ic_launcher_foreground.svg", 1024).save(f"{ios}/app-icon-1024-dark.png", optimize=True)
    # Tinted: a grayscale glyph on black (cairo ignores the source SVG's luminance mask, so draw it here).
    tinted = (f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="{-HALF} {-HALF} {VB} {VB}">'
              f'<rect x="{-HALF}" y="{-HALF}" width="{VB}" height="{VB}" fill="#000"/>'
              f'<path transform="rotate(-12)" fill="#fff" fill-rule="evenodd" d="{mono_path()}"/></svg>')
    Image.open(io.BytesIO(cairosvg.svg2png(bytestring=tinted.encode(), output_width=1024, output_height=1024))) \
        .convert("RGB").save(f"{ios}/app-icon-1024-tinted.png", optimize=True)

    ios_launch()

    # Desktop packaging icons (the window icon is drawn from the shared vector at runtime).
    desk = f"{FE}/desktopApp/icons"
    os.makedirs(desk, exist_ok=True)
    icon = full_icon(1024)
    icon.save(f"{desk}/icon.png", optimize=True)
    icon.save(f"{desk}/icon.ico", sizes=[(16, 16), (24, 24), (32, 32), (48, 48), (64, 64), (128, 128), (256, 256)])
    icon.save(f"{desk}/icon.icns")

    # Web favicon (SVG) and touch icon.
    web = f"{FE}/webApp/resources@web"
    with open(f"{SRC}/android_launchers/ic_launcher_foreground.svg") as f:
        fg = f.read().split("?>", 1)[1]
    inner = fg[fg.index(">") + 1: fg.rindex("</svg>")]
    write(f"{web}/favicon.svg",
          f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="-635.29 -635.29 1270.59 1270.59">'
          f'<rect x="-635.29" y="-635.29" width="1270.59" height="1270.59" rx="280" fill="{EMBER}"/>{inner}</svg>\n')
    full_icon(180).convert("RGB").save(f"{web}/apple-touch-icon.png", optimize=True)


if __name__ == "__main__":
    main()
