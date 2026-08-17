"""Sinh icon launcher PNG (cho API 24-25) tu cung hinh voi ic_launcher_foreground.xml."""
import pathlib
import sys

from PIL import Image, ImageDraw

sys.path.insert(0, str(pathlib.Path(__file__).resolve().parent))
import lotus  # noqa: E402

REPO = pathlib.Path(__file__).resolve().parent.parent
RES = REPO / "app" / "src" / "main" / "res"
BG = (47, 107, 92, 255)          # #2F6B5C
FG = (255, 255, 255, 255)
SS = 8                            # he so khu rang cua

# Do rong khe tach canh, tinh theo don vi viewport (108). Phai trung voi
# android:strokeWidth trong ic_launcher_foreground.xml, va cung ty le voi khe
# cua icon 512 tren store (tools/make_store_graphics.py). Sua thi sua ca ba cho.
GAP_VIEWPORT = 0.5

# Adaptive icon ve tren khung 108dp nhung launcher chi hien vung giua 72dp — 18dp
# moi ben bi cat. PNG du phong (API 24-25) khong qua mat na nao, nen phai tu dung
# dung vung 18..90 do, neu khong hoa sen se nho hon han so voi may Android 8+.
SAFE_ORIGIN, SAFE_SIZE = 18.0, 72.0


def draw_icon(size, round_mask):
    big = size * SS
    img = Image.new("RGBA", (big, big), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    if round_mask:
        d.ellipse([0, 0, big - 1, big - 1], fill=BG)
    else:
        d.rounded_rectangle([0, 0, big - 1, big - 1], radius=big * 0.18, fill=BG)

    scale = big / SAFE_SIZE
    offset = -SAFE_ORIGIN * scale
    mask = lotus.mask((big, big), scale, dx=offset, dy=offset,
                      gap=max(1, round(GAP_VIEWPORT * scale)))
    img.paste(Image.new("RGBA", (big, big), FG), (0, 0), mask)
    return img.resize((size, size), Image.LANCZOS)


DENSITIES = {"mdpi": 48, "hdpi": 72, "xhdpi": 96, "xxhdpi": 144, "xxxhdpi": 192}


def main():
    for density, size in DENSITIES.items():
        folder = RES / f"mipmap-{density}"
        folder.mkdir(exist_ok=True)
        draw_icon(size, round_mask=False).save(folder / "ic_launcher.png")
        draw_icon(size, round_mask=True).save(folder / "ic_launcher_round.png")
        print(f"{density}: {size}px, khe {max(1, round(GAP_VIEWPORT * size * SS / SAFE_SIZE))}px o ban phong to")

    print("xong")


if __name__ == "__main__":
    main()
