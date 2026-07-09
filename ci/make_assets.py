#!/usr/bin/env python3
"""TerraVita asset pipeline (Pillow only, no ImageMagick).

Downloads the app icon and splash images and generates:
  - launcher icons (ic_launcher.png + ic_launcher_round.png) at 5 densities
  - drawable-nodpi/splash.png
  - drawable-nodpi/widget_preview.png

Run from CI *before* the Gradle build. Falls back to locally-committed
placeholder assets if a download fails, so the build never breaks.
"""
import os
import sys
import io
import urllib.request

from PIL import Image, ImageDraw

ICON_URL = "https://pole-shift.observer/app3dash/canvas.png"
SPLASH_URL = "https://pole-shift.observer/app3dash/2.png"

RES = sys.argv[1] if len(sys.argv) > 1 else os.path.join(
    os.path.dirname(__file__), "..", "app", "src", "main", "res"
)
RES = os.path.abspath(RES)

DENSITIES = {
    "mdpi": 48,
    "hdpi": 72,
    "xhdpi": 96,
    "xxhdpi": 144,
    "xxxhdpi": 192,
}
BG = (5, 11, 15, 255)  # matches @color/bg


def fetch(url):
    req = urllib.request.Request(url, headers={"User-Agent": "TerraVita-CI/1.0"})
    with urllib.request.urlopen(req, timeout=30) as r:
        return Image.open(io.BytesIO(r.read())).convert("RGBA")


def flatten(img, bg=BG):
    base = Image.new("RGBA", img.size, bg)
    base.alpha_composite(img)
    return base


def square_crop(img):
    w, h = img.size
    s = min(w, h)
    return img.crop(((w - s) // 2, (h - s) // 2, (w - s) // 2 + s, (h - s) // 2 + s))


def round_mask(size):
    m = Image.new("L", (size, size), 0)
    d = ImageDraw.Draw(m)
    d.ellipse((0, 0, size - 1, size - 1), fill=255)
    return m


def write(img, path):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    img.save(path, "PNG")
    print("  wrote", os.path.relpath(path, RES))


def gen_icons(icon):
    icon = square_crop(flatten(icon))
    for dens, px in DENSITIES.items():
        sq = icon.resize((px, px), Image.LANCZOS)
        write(sq, os.path.join(RES, f"mipmap-{dens}", "ic_launcher.png"))
        rnd = sq.copy()
        rnd.putalpha(round_mask(px))
        write(rnd, os.path.join(RES, f"mipmap-{dens}", "ic_launcher_round.png"))


def gen_splash(splash):
    canvas = Image.new("RGBA", (1080, 1920), BG)
    s = splash.copy()
    s.thumbnail((820, 820), Image.LANCZOS)
    canvas.alpha_composite(s, ((1080 - s.width) // 2, (1920 - s.height) // 2))
    write(canvas, os.path.join(RES, "drawable-nodpi", "splash.png"))


def gen_widget_preview(icon):
    card = Image.new("RGBA", (320, 250), (10, 18, 24, 255))
    d = ImageDraw.Draw(card)
    d.rounded_rectangle((4, 4, 316, 246), radius=18, outline=(18, 48, 58, 255), width=2)
    ic = square_crop(flatten(icon)).resize((120, 120), Image.LANCZOS)
    card.alpha_composite(ic, ((320 - 120) // 2, 60))
    write(card, os.path.join(RES, "drawable-nodpi", "widget_preview.png"))


def main():
    print("TerraVita assets ->", RES)
    try:
        icon = fetch(ICON_URL)
        print("  fetched icon:", ICON_URL)
    except Exception as e:
        print("  icon download failed (%s); keeping placeholders" % e)
        icon = None
    try:
        splash = fetch(SPLASH_URL)
        print("  fetched splash:", SPLASH_URL)
    except Exception as e:
        print("  splash download failed (%s); keeping placeholder" % e)
        splash = None

    if icon is not None:
        gen_icons(icon)
        gen_widget_preview(icon)
    if splash is not None:
        gen_splash(splash)
    print("done.")


if __name__ == "__main__":
    main()
