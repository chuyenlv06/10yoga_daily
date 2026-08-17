"""Sinh tai san do hoa cho Google Play tu chinh hinh hoa sen cua icon app.

Xuat ra thu muc `store/`:
  - icon-512.png                 512x512, khong trong suot, khong bo goc san
                                 (Play tu bo goc va do bong)
  - feature-graphic-1024x500.png anh bia tren trang store

Chay:  python tools/make_store_graphics.py
"""
import math
import pathlib
import sys

from PIL import Image, ImageDraw, ImageFont

sys.path.insert(0, str(pathlib.Path(__file__).resolve().parent))
import lotus  # noqa: E402

REPO = pathlib.Path(__file__).resolve().parent.parent
OUT = REPO / "store"

# Bang mau lay tu ui/theme/Color.kt.
SAGE_LIGHT = (60, 130, 113)      # diem sang cua nen
SAGE_DARK = (35, 79, 68)         # ria toi cua nen
WHITE = (255, 255, 255)
CLAY = (255, 181, 157)           # #FFB59D — ClayDark, dung lam diem nhan
MINT = (180, 238, 221)           # #B4EEDD — SageContainerLight, dung cho dong phu

TITLE = "Easy Daily Yoga"
TAGLINE = "Ten beginner poses. One guided practice."

TITLE_FONTS = ["segoeuib.ttf", "arialbd.ttf", "calibrib.ttf",
               "DejaVuSans-Bold.ttf", "LiberationSans-Bold.ttf"]
BODY_FONTS = ["segoeui.ttf", "arial.ttf", "calibri.ttf",
              "DejaVuSans.ttf", "LiberationSans-Regular.ttf"]
FONT_DIRS = [
    pathlib.Path("C:/Windows/Fonts"),
    pathlib.Path("/usr/share/fonts"),
    pathlib.Path("/usr/local/share/fonts"),
    pathlib.Path("/Library/Fonts"),
    pathlib.Path("/System/Library/Fonts"),
    pathlib.Path.home() / ".fonts",
]


def find_font(names):
    """Tim font dau tien co tren may. Bao loi ro rang neu khong co cai nao."""
    for name in names:
        for folder in FONT_DIRS:
            if not folder.is_dir():
                continue
            direct = folder / name
            if direct.is_file():
                return direct
            for found in folder.rglob(name):
                return found
    raise SystemExit(
        "Khong tim thay font nao trong: " + ", ".join(names) +
        "\nCai mot font trong so do, hoac them duong dan vao FONT_DIRS."
    )


def fit_font(path, text, max_width, max_size):
    """Chon co chu lon nhat ma `text` van nam gon trong `max_width`."""
    for size in range(max_size, 7, -1):
        font = ImageFont.truetype(str(path), size)
        if font.getbbox(text)[2] - font.getbbox(text)[0] <= max_width:
            return font
    return ImageFont.truetype(str(path), 8)


def radial_bg(width, height, focus=(0.35, 0.30), spread=1.15):
    """Nen chuyen mau toa tron: sang o `focus`, toi dan ra ria."""
    cells = 128
    rows = max(8, round(cells * height / width))
    mask = Image.new("L", (cells, rows))
    px = mask.load()
    fx, fy = focus
    ratio = height / width
    for y in range(rows):
        for x in range(cells):
            dx = (x + 0.5) / cells - fx
            dy = ((y + 0.5) / rows - fy) * ratio
            t = min(1.0, math.hypot(dx, dy) / spread)
            t = t * t * (3 - 2 * t)                    # lam muot hai dau
            px[x, y] = round(255 * (1 - t))
    mask = mask.resize((width, height), Image.BICUBIC)
    img = Image.new("RGB", (width, height), SAGE_DARK)
    img.paste(Image.new("RGB", (width, height), SAGE_LIGHT), (0, 0), mask)
    return img


def paste_lotus(img, cx, cy, height, gap):
    """Do hoa sen trang len anh qua mat na, de khe tach canh lo dung nen ben duoi."""
    m = lotus.fitted_mask(img.size, cx, cy, height, gap=gap)
    img.paste(Image.new("RGB", img.size, WHITE), (0, 0), m)


def make_icon(size=512, supersample=4):
    big = size * supersample
    img = radial_bg(big, big, focus=(0.32, 0.26), spread=1.25)
    # Hoa sen chiem ~60% chieu cao — dung ty le keyline quen thuoc cua icon.
    paste_lotus(img, big / 2, big / 2, big * 0.60, gap=3 * supersample)
    return img.resize((size, size), Image.LANCZOS)


def make_feature_graphic(width=1024, height=500, supersample=2):
    bw, bh = width * supersample, height * supersample
    img = radial_bg(bw, bh, focus=(0.24, 0.30), spread=1.05)

    lotus_cx, lotus_cy = 226 * supersample, height / 2 * supersample

    # Vong song lan toa quanh hoa sen — nhac lai net mat nuoc trong icon.
    ripples = Image.new("RGBA", (bw, bh), (0, 0, 0, 0))
    rd = ImageDraw.Draw(ripples)
    for radius, alpha in ((152, 26), (196, 18), (244, 12)):
        r = radius * supersample
        rd.ellipse([lotus_cx - r, lotus_cy - r, lotus_cx + r, lotus_cy + r],
                   outline=WHITE + (alpha,), width=2 * supersample)
    img = Image.alpha_composite(img.convert("RGBA"), ripples).convert("RGB")

    paste_lotus(img, lotus_cx, lotus_cy, 206 * supersample, gap=3 * supersample)
    img = img.resize((width, height), Image.LANCZOS)

    # Chu ve o kich thuoc that de net, khong qua buoc thu nho.
    d = ImageDraw.Draw(img)
    text_x = 380
    avail = width - text_x - 80                 # chua le phai 80px
    title_font = fit_font(find_font(TITLE_FONTS), TITLE, avail, 68)
    tag_font = fit_font(find_font(BODY_FONTS), TAGLINE, avail, 29)

    tb = title_font.getbbox(TITLE)
    gb = tag_font.getbbox(TAGLINE)
    title_h, tag_h = tb[3] - tb[1], gb[3] - gb[1]
    rule_h, gap_text, gap_rule = 4, 20, 26
    block_h = title_h + gap_text + tag_h + gap_rule + rule_h
    y = (height - block_h) / 2

    d.text((text_x - tb[0], y - tb[1]), TITLE, font=title_font, fill=WHITE)
    y += title_h + gap_text
    d.text((text_x - gb[0], y - gb[1]), TAGLINE, font=tag_font, fill=MINT)
    y += tag_h + gap_rule
    # Gach dat nung khep khoi chu — mau nhan cua app, can trai theo dong tieu de.
    d.rounded_rectangle([text_x, y, text_x + 96, y + rule_h],
                        radius=rule_h / 2, fill=CLAY)

    return img


def main():
    OUT.mkdir(exist_ok=True)

    # Play doi icon la PNG 32-bit: luu RGBA nhung alpha dac hoan toan (khong trong suot).
    icon = make_icon().convert("RGBA")
    icon.save(OUT / "icon-512.png")
    print(f"icon-512.png                  {icon.size[0]}x{icon.size[1]} {icon.mode}")

    # Anh bia phai KHONG co kenh alpha — giu RGB.
    feature = make_feature_graphic()
    feature.save(OUT / "feature-graphic-1024x500.png")
    print(f"feature-graphic-1024x500.png  {feature.size[0]}x{feature.size[1]} {feature.mode}")

    print(f"xong -> {OUT}")


if __name__ == "__main__":
    main()
