"""Hinh hoa sen dung chung cho icon launcher va anh store.

Toa do lay nguyen tu `ic_launcher_foreground.xml` (viewport 108x108): moi hinh la
mot chuoi doan bezier bac ba khep kin. De o day de icon launcher va anh tren
Google Play luon la cung mot hinh — sua vector thi sua ca file nay.
"""
from PIL import Image, ImageDraw

# Cac hinh khep kin, moi hinh la chuoi doan bezier bac ba (viewport 108x108).
# Thu tu ve cung la thu tu chong lop: canh giua duoi cung, mat nuoc tren cung.
PATHS = [
    [(54, 32), (61, 44), (63, 55), (54, 68), (45, 55), (47, 44), (54, 32)],
    [(40, 42), (50, 46), (55, 56), (55, 68), (43, 66), (37, 56), (40, 42)],
    [(68, 42), (58, 46), (53, 56), (53, 68), (65, 66), (71, 56), (68, 42)],
    [(28, 52), (40, 52), (50, 60), (54, 69), (42, 73), (30, 66), (28, 52)],
    [(80, 52), (68, 52), (58, 60), (54, 69), (66, 73), (78, 66), (80, 52)],
    [(30, 70), (40, 78), (68, 78), (78, 70), (72, 79), (64, 83), (54, 83),
     (44, 83), (36, 79), (30, 70)],
]

VIEWPORT = 108


def bezier(p0, p1, p2, p3, steps=48):
    pts = []
    for i in range(steps + 1):
        t = i / steps
        u = 1 - t
        x = u**3 * p0[0] + 3 * u**2 * t * p1[0] + 3 * u * t**2 * p2[0] + t**3 * p3[0]
        y = u**3 * p0[1] + 3 * u**2 * t * p1[1] + 3 * u * t**2 * p2[1] + t**3 * p3[1]
        pts.append((x, y))
    return pts


def _outline(path):
    pts = []
    i = 0
    while i + 3 < len(path):
        pts.extend(bezier(path[i], path[i + 1], path[i + 2], path[i + 3]))
        i += 3
    return pts


SHAPES = [_outline(p) for p in PATHS]


def bounds():
    """Khung bao quanh phan co muc, tinh theo don vi viewport."""
    xs = [x for shape in SHAPES for x, _ in shape]
    ys = [y for shape in SHAPES for _, y in shape]
    return min(xs), min(ys), max(xs), max(ys)


def _polys(scale, dx, dy):
    return [[(x * scale + dx, y * scale + dy) for x, y in shape] for shape in SHAPES]


def draw(d, fill, scale, dx=0.0, dy=0.0, weld=0):
    """Ve hoa sen dac mot mau — dung cho icon launcher.

    `weld` no nhe moi hinh (px) de han khe ho toc o cho ba canh gap nhau duoi day
    hoa; khong co no thi cho do lot ra mot gai nhon mau nen.
    """
    for pts in _polys(scale, dx, dy):
        if weld:
            d.polygon(pts, fill=fill, outline=fill, width=weld)
        else:
            d.polygon(pts, fill=fill)


def mask(size, scale, dx=0.0, dy=0.0, gap=0):
    """Mat na cua hoa sen, dung de do mau len nen bat ky.

    `gap` khoet duong tach canh (px) thanh VUNG TRONG SUOT chu khong to mau nen,
    nen khe ho lo dung nen ben duoi — khong bi vien toi lem ra khi nen la gradient.
    O kich thuoc lon (icon 512, anh bia) khe nay lam nam canh hoa tach bach; o icon
    launcher nho thi de gap=0 cho khoi dac va ro.
    """
    m = Image.new("L", size, 0)
    d = ImageDraw.Draw(m)
    for pts in _polys(scale, dx, dy):
        if gap:
            d.polygon(pts, fill=255, outline=0, width=gap)
        else:
            d.polygon(pts, fill=255, outline=255, width=1)
    return m


def _fit(cx, cy, height):
    x0, y0, x1, y1 = bounds()
    scale = height / (y1 - y0)
    return scale, cx - (x0 + x1) / 2 * scale, cy - (y0 + y1) / 2 * scale


def draw_fitted(d, fill, cx, cy, height, weld=0):
    """Ve hoa sen sao cho phan co muc cao dung `height` px va tam nam o (cx, cy)."""
    scale, dx, dy = _fit(cx, cy, height)
    draw(d, fill, scale, dx, dy, weld=weld)


def fitted_mask(size, cx, cy, height, gap=0):
    """Mat na hoa sen cao dung `height` px, tam o (cx, cy), trong khung `size`."""
    scale, dx, dy = _fit(cx, cy, height)
    return mask(size, scale, dx, dy, gap=gap)
