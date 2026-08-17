"""Ghep anh chup man hinh may that thanh screenshot dung chuan Google Play.

Anh goc chup bang `adb exec-out screencap -p` nam o `store/screenshots-raw/`.
Script cat bo thanh trang thai va thanh dieu huong he thong (tranh lo icon thong
bao, song SIM, gio giac cua may), roi dat anh len nen sage kem mot dong chu ngan.

Xuat ra `store/screenshots/` o kich thuoc 1242x2208 — dung ty le 9:16 ma Play
yeu cau cho screenshot dien thoai (anh goc 1220x2712 la 9:20, khong hop le).

Chay:  python tools/make_store_screenshots.py
"""
import pathlib
import sys

from PIL import Image, ImageDraw, ImageFilter

sys.path.insert(0, str(pathlib.Path(__file__).resolve().parent))
from make_store_graphics import (BODY_FONTS, TITLE_FONTS, WHITE,  # noqa: E402
                                 find_font, fit_font, radial_bg)

REPO = pathlib.Path(__file__).resolve().parent.parent
RAW = REPO / "store" / "screenshots-raw"
OUT = REPO / "store" / "screenshots"

CANVAS_W, CANVAS_H = 1242, 2208        # 9:16

# Cat thanh he thong khoi anh goc 1220x2712 cua may test.
# 90  : het icon tren thanh trang thai (do duoc: sach tu hang 78 tro xuong)
# 2570: bat dau thanh dieu huong 3 nut cua he thong
CROP_TOP, CROP_BOTTOM = 90, 2570

# Thu tu nay la thu tu hien tren trang store — anh dau tien quan trong nhat.
SHOTS = [
    ("01-home-raw.png", "Start your practice in one tap"),
    ("02-poses-raw.png", "Ten beginner-friendly poses"),
    ("03-detail-raw.png", "Plain-language steps, no jargon"),
    ("06-session-raw.png", "A guided timer leads the way"),
    ("07-rest-raw.png", "Rest, then see what comes next"),
]


def trim_uniform(im, pad=52):
    """Cat bot dai nen tron o tren/duoi anh, chua lai le `pad`.

    Man buoi tap va man nghi khong co du noi dung nen chua banner quang cao;
    chup luc offline thi cho do la mot dai trang lon, ghep vao trong nhu anh loi.
    """
    w, h = im.size
    top_bg, bottom_bg = im.getpixel((4, 4)), im.getpixel((4, h - 5))

    def uniform(y, ref):
        band = list(im.crop((0, y, w, y + 1)).get_flattened_data())
        return all(max(abs(p[i] - ref[i]) for i in range(3)) <= 6 for p in band)

    top = 0
    while top < h - 1 and uniform(top, top_bg):
        top += 1
    bottom = h - 1
    while bottom > top and uniform(bottom, bottom_bg):
        bottom -= 1
    return im.crop((0, max(0, top - pad), w, min(h, bottom + 1 + pad)))


def rounded_mask(size, radius):
    m = Image.new("L", size, 0)
    ImageDraw.Draw(m).rounded_rectangle([0, 0, size[0] - 1, size[1] - 1],
                                        radius=radius, fill=255)
    return m


def compose(raw_path, caption):
    shot = Image.open(raw_path).convert("RGB")
    shot = trim_uniform(shot.crop((0, CROP_TOP, shot.width, CROP_BOTTOM)))

    img = radial_bg(CANVAS_W, CANVAS_H, focus=(0.5, 0.16), spread=1.25)
    d = ImageDraw.Draw(img)

    # Dong chu ngan o tren. Tu dong thu nho neu font tren may nay rong hon du kien.
    font = fit_font(find_font(TITLE_FONTS), caption, CANVAS_W - 160, 54)
    cap_y = 92
    d.text((CANVAS_W / 2, cap_y), caption, font=font, fill=WHITE, anchor="ma")
    cap_h = sum(font.getmetrics())          # cao co dinh theo font, khong theo chu

    # Anh may dat giua phan con lai — cac anh bi cat bot se khong bi lech len tren.
    band_top = cap_y + cap_h + 58
    band_h = CANVAS_H - band_top - 88
    scale = min(band_h / shot.height, (CANVAS_W - 300) / shot.width)
    size = (round(shot.width * scale), round(shot.height * scale))
    shot = shot.resize(size, Image.LANCZOS)
    x = (CANVAS_W - size[0]) // 2
    top = band_top + (band_h - size[1]) // 2

    radius = 36
    mask = rounded_mask(size, radius)

    # Bong do mem cho anh noi khoi nen.
    shadow = Image.new("L", (CANVAS_W, CANVAS_H), 0)
    ImageDraw.Draw(shadow).rounded_rectangle(
        [x + 6, top + 14, x + size[0] - 6, top + size[1] + 14], radius=radius, fill=110)
    shadow = shadow.filter(ImageFilter.GaussianBlur(18))
    img.paste(Image.new("RGB", (CANVAS_W, CANVAS_H), (10, 30, 25)), (0, 0), shadow)

    img.paste(shot, (x, top), mask)
    return img


def main():
    if not RAW.is_dir():
        raise SystemExit(f"Khong thay thu muc anh goc: {RAW}")
    OUT.mkdir(parents=True, exist_ok=True)

    for index, (name, caption) in enumerate(SHOTS, start=1):
        source = RAW / name
        if not source.is_file():
            raise SystemExit(f"Thieu anh goc: {source}")
        out = OUT / f"{index:02d}.png"
        compose(source, caption).save(out)
        print(f"{out.name}  {CANVAS_W}x{CANVAS_H}  <- {name}")

    print(f"xong -> {OUT}")


if __name__ == "__main__":
    main()
