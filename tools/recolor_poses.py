"""Doi mau trang phuc trong 10 anh tu the cho khop bang mau cua app.

Ao tim sang  -> dat nung (clay)
Quan tim sam -> xanh sage sam
Da va toc giu nguyen. Sac do (shading) duoc giu bang cach nhan ti le, khong to de.
"""
import pathlib
import sys

import numpy as np
from PIL import Image

REPO = pathlib.Path(__file__).resolve().parent.parent
SRC = REPO / "app" / "src" / "main" / "res" / "drawable-nodpi"

# Mau nguon (lay tu chinh anh) va mau dich, dang RGB 0-255.
TOP_SRC, TOP_DST = (191, 86, 240), (200, 97, 60)      # ao  -> dat nung
PANTS_SRC, PANTS_DST = (71, 58, 97), (47, 74, 66)      # quan -> sage sam

HUE_LOW, HUE_HIGH = 235.0, 352.0   # dai mau tim can doi
SAT_MIN = 0.18                     # bo qua pixel gan trang/xam (vien khu rang cua)
BRIGHT_SPLIT = 0.62                # tren nguong nay la ao, duoi la quan


def rgb_to_hsv(arr: np.ndarray) -> np.ndarray:
    """arr: float [...,3] trong [0,1] -> hsv voi h theo do (0-360)."""
    r, g, b = arr[..., 0], arr[..., 1], arr[..., 2]
    mx, mn = arr.max(-1), arr.min(-1)
    diff = mx - mn
    h = np.zeros_like(mx)
    mask = diff > 1e-6
    idx = (mx == r) & mask
    h[idx] = (60 * ((g - b)[idx] / diff[idx])) % 360
    idx = (mx == g) & mask
    h[idx] = 60 * ((b - r)[idx] / diff[idx]) + 120
    idx = (mx == b) & mask
    h[idx] = 60 * ((r - g)[idx] / diff[idx]) + 240
    s = np.where(mx > 1e-6, diff / np.maximum(mx, 1e-6), 0)
    return np.stack([h, s, mx], axis=-1)


def hsv_to_rgb(hsv: np.ndarray) -> np.ndarray:
    h, s, v = hsv[..., 0] % 360, hsv[..., 1], hsv[..., 2]
    i = np.floor(h / 60).astype(int) % 6
    f = h / 60 - np.floor(h / 60)
    p, q, t = v * (1 - s), v * (1 - f * s), v * (1 - (1 - f) * s)
    out = np.zeros(hsv.shape, dtype=float)
    for k, (rr, gg, bb) in enumerate([(v, t, p), (q, v, p), (p, v, t),
                                      (p, q, v), (t, p, v), (v, p, q)]):
        m = i == k
        out[m] = np.stack([rr[m], gg[m], bb[m]], axis=-1)
    return out


def hsv_of(rgb255) -> np.ndarray:
    return rgb_to_hsv(np.array(rgb255, dtype=float).reshape(1, 3) / 255.0)[0]


def recolor(path: pathlib.Path) -> int:
    im = Image.open(path).convert("RGBA")
    data = np.array(im, dtype=float)
    rgb, alpha = data[..., :3] / 255.0, data[..., 3]

    hsv = rgb_to_hsv(rgb)
    h, s, v = hsv[..., 0], hsv[..., 1], hsv[..., 2]

    in_purple = (h >= HUE_LOW) & (h <= HUE_HIGH) & (s >= SAT_MIN) & (alpha > 8)
    top_mask = in_purple & (v >= BRIGHT_SPLIT)
    pants_mask = in_purple & (v < BRIGHT_SPLIT)

    for mask, src, dst in ((top_mask, TOP_SRC, TOP_DST),
                           (pants_mask, PANTS_SRC, PANTS_DST)):
        if not mask.any():
            continue
        hs, ss, vs = hsv_of(src)
        hd, sd, vd = hsv_of(dst)
        hsv[mask, 0] = hd
        hsv[mask, 1] = np.clip(sd * (s[mask] / max(ss, 1e-6)), 0, 1)
        hsv[mask, 2] = np.clip(vd * (v[mask] / max(vs, 1e-6)), 0, 1)

    out = np.concatenate(
        [np.round(hsv_to_rgb(hsv) * 255), alpha[..., None]], axis=-1
    ).astype(np.uint8)
    Image.fromarray(out, "RGBA").save(path)
    return int(top_mask.sum() + pants_mask.sum())


if __name__ == "__main__":
    files = sorted(SRC.glob("e*.png"), key=lambda p: int(p.stem[1:]))
    if not files:
        sys.exit(f"Khong tim thay anh tu the nao trong {SRC}")
    # Luu y: script ghi de len chinh anh nguon, hay commit truoc khi chay.
    for f in files:
        print(f"{f.name}: doi mau {recolor(f)} pixel")
