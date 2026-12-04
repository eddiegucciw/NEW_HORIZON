#!/usr/bin/env python3
"""Builds the UI art in app/src/main/res/drawable-nodpi from the design references in design/.

The design images have their menus, panels and HUD painted into the picture. The game draws all of
those in code, so this script paints them out of the backgrounds and cuts out the pieces the code
reuses (logo, avatar, car thumbnails).

Needs: pip install opencv-python-headless pillow numpy
Run from the repository root: python3 tools/make_ui_art.py
"""
import os
import cv2
import numpy as np

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
DESIGN = os.path.join(ROOT, "design")
OUT = os.path.join(ROOT, "app", "src", "main", "res", "drawable-nodpi")

# Areas (x0, y0, x1, y1) in the 1376x768 design images that hold painted-in UI.
MENU_UI = [
    (40, 0, 300, 212),      # logo
    (52, 226, 380, 648),    # menu buttons
    (52, 682, 256, 748),    # settings button
    (860, 10, 1356, 106),   # player HUD
    (1112, 112, 1362, 198), # events / mail / shop
    (1165, 706, 1345, 748), # "tap to select"
]
GARAGE_UI = [
    (6, 6, 225, 145),       # back arrow, "GARAGE", emblem
    (28, 118, 284, 628),    # section list
    (298, 114, 588, 628),   # visual customization list
    (580, 128, 640, 178),   # end of its title
    (732, 132, 1008, 266),  # "currently editing" card
    (860, 10, 1356, 106),   # player HUD
    (1190, 436, 1350, 628), # car thumbnails
    (546, 652, 834, 742),   # back
    (876, 652, 1182, 742),  # apply changes
]


# Garage car body (x0, y0, x1, y1); GaragePainter.java uses the same numbers.
CAR_BOX = (592, 360, 1172, 600)
# Silhouette of that car, so water, glass and floor glow around it are not repainted.
CAR_OUTLINE = [(598, 548), (612, 512), (636, 468), (690, 440), (752, 428), (790, 400), (840, 380),
               (900, 372), (985, 372), (1040, 384), (1080, 392), (1150, 412), (1166, 440),
               (1166, 505), (1150, 528), (1110, 532), (1070, 556), (1000, 576), (930, 590),
               (860, 586), (760, 578), (690, 572), (630, 562)]


def read(name):
    img = cv2.imread(os.path.join(DESIGN, name), cv2.IMREAD_COLOR)
    if img is None:
        raise SystemExit("missing design/" + name)
    return img


def paint_out(img, boxes, blur=41):
    """Inpaints the boxes, then softens them so no smear lines remain."""
    mask = np.zeros(img.shape[:2], np.uint8)
    for x0, y0, x1, y1 in boxes:
        mask[y0:y1, x0:x1] = 255
    small = cv2.resize(img, None, fx=0.5, fy=0.5, interpolation=cv2.INTER_AREA)
    small_mask = cv2.resize(mask, None, fx=0.5, fy=0.5, interpolation=cv2.INTER_NEAREST)
    filled = cv2.inpaint(small, small_mask, 9, cv2.INPAINT_TELEA)
    filled = cv2.resize(filled, (img.shape[1], img.shape[0]), interpolation=cv2.INTER_CUBIC)
    filled = cv2.GaussianBlur(filled, (blur, blur), 0)
    feather = cv2.GaussianBlur(cv2.dilate(mask, np.ones((15, 15), np.uint8)), (31, 31), 0)
    a = (feather.astype(np.float32) / 255.0)[..., None]
    out = img.astype(np.float32) * (1 - a) + filled.astype(np.float32) * a
    return np.clip(out, 0, 255).astype(np.uint8)


def write(name, img, quality=90):
    path = os.path.join(OUT, name)
    if name.endswith(".png"):
        cv2.imwrite(path, img, [cv2.IMWRITE_PNG_COMPRESSION, 9])
    else:
        cv2.imwrite(path, img, [cv2.IMWRITE_JPEG_QUALITY, quality])
    print("wrote", os.path.relpath(path, ROOT), img.shape[1], "x", img.shape[0])


def feathered_cutout(img, box, edge=0.18):
    """Crops box and fades its edges to transparent (elliptical), for logos over dark art."""
    x0, y0, x1, y1 = box
    crop = img[y0:y1, x0:x1]
    h, w = crop.shape[:2]
    yy, xx = np.mgrid[0:h, 0:w].astype(np.float32)
    dx = np.abs((xx + 0.5) / w * 2 - 1)
    dy = np.abs((yy + 0.5) / h * 2 - 1)
    d = np.sqrt(dx ** 2 + dy ** 2) / np.sqrt(2) * 1.25
    alpha = np.clip((1 - d) / edge, 0, 1)
    # Keep bright logo pixels solid even near the edge.
    lum = cv2.cvtColor(crop, cv2.COLOR_BGR2GRAY).astype(np.float32) / 255.0
    alpha = np.maximum(alpha, np.clip((lum - 0.25) * 3, 0, 1) * np.clip((1 - d) / 0.05, 0, 1))
    rgba = np.dstack([crop, (alpha * 255).astype(np.uint8)])
    return rgba


def main():
    os.makedirs(OUT, exist_ok=True)
    menu = read("main_menu.jpg")
    garage = read("garage_visual_customization.jpg")

    write("bg_menu.jpg", paint_out(menu, MENU_UI))
    clean_garage = paint_out(garage, GARAGE_UI)
    write("bg_garage.jpg", clean_garage)

    # Settings sits on a dark, blurred garage with a carbon weave drawn in code.
    blurred = cv2.GaussianBlur(clean_garage, (0, 0), 14)
    dark = (blurred.astype(np.float32) * 0.45).astype(np.uint8)
    write("bg_settings.jpg", dark, 85)

    write("logo_emblem.png", feathered_cutout(menu, (44, 2, 296, 210)))
    write("avatar_player.jpg", menu[18:70, 870:922], 92)

    # Car thumbnails: the garage's main car, then the strip (orange, silver, white).
    main_car = garage[CAR_BOX[1] + 15:CAR_BOX[3] - 7, CAR_BOX[0]:CAR_BOX[2]]
    write("car_thumb_0.jpg", cv2.resize(main_car, (280, 104), interpolation=cv2.INTER_AREA), 92)
    for i, (y0, y1) in enumerate([(452, 504), (508, 558), (562, 612)]):
        write("car_thumb_%d.jpg" % (i + 1), garage[y0:y1, 1200:1340], 92)

    # Paint mask: the cyan body panels of the garage car, so the game can repaint it.
    region = garage[CAR_BOX[1]:CAR_BOX[3], CAR_BOX[0]:CAR_BOX[2]]
    hsv = cv2.cvtColor(region, cv2.COLOR_BGR2HSV)
    hue = hsv[..., 0].astype(np.int32)
    sat = hsv[..., 1].astype(np.int32)
    val = hsv[..., 2].astype(np.int32)
    paint = ((hue >= 82) & (hue <= 112) & (sat >= 70) & (val >= 45)).astype(np.uint8) * 255
    paint = cv2.morphologyEx(paint, cv2.MORPH_CLOSE, np.ones((3, 3), np.uint8))
    outline = np.zeros_like(paint)
    poly = np.array(CAR_OUTLINE, np.int32) - np.array(CAR_BOX[:2], np.int32)
    cv2.fillPoly(outline, [poly], 255)
    paint = cv2.bitwise_and(paint, outline)
    paint = cv2.GaussianBlur(paint, (3, 3), 0)
    write("car_paint_mask.png", paint)
    print("car paint box", CAR_BOX)


if __name__ == "__main__":
    main()
