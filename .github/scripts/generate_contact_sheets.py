#!/usr/bin/env python3
"""Generate contact sheets for button E2E screenshots and 13-language screenshots."""

import glob
import math
import os
from PIL import Image, ImageDraw


def build_contact_sheet(image_paths: list[str], out_path: str, cols: int = 4) -> None:
    if not image_paths:
        print(f"Skipping {out_path}: no images found.")
        return

    thumb_w, thumb_h = 270, 585
    header_h = 30
    pad = 12
    rows = math.ceil(len(image_paths) / cols)
    sheet_w = cols * thumb_w + (cols + 1) * pad
    sheet_h = rows * (thumb_h + header_h) + (rows + 1) * pad

    sheet = Image.new("RGB", (sheet_w, sheet_h), (24, 26, 30))
    draw = ImageDraw.Draw(sheet)

    for idx, path in enumerate(image_paths):
        r = idx // cols
        c = idx % cols
        x = pad + c * (thumb_w + pad)
        y = pad + r * (thumb_h + header_h + pad)
        label = os.path.basename(path).removesuffix(".png")
        draw.text((x + 4, y + 6), label[:34], fill=(240, 240, 240))
        with Image.open(path) as im:
            rgb = im.convert("RGB")
            rgb.thumbnail((thumb_w, thumb_h), Image.Resampling.LANCZOS)
            sheet.paste(rgb, (x, y + header_h))

    sheet.save(out_path, optimize=True)
    print(f"Generated {out_path} ({len(image_paths)} tiles)")


def main() -> None:
    button_imgs = sorted(glob.glob("maestro-artifacts/buttons/*.png"))
    i18n_imgs = sorted(glob.glob("maestro-artifacts/i18n/*.png"))
    build_contact_sheet(button_imgs, "maestro-artifacts/buttons_contact_sheet.png", cols=6)
    build_contact_sheet(i18n_imgs, "maestro-artifacts/i18n_contact_sheet.png", cols=4)


if __name__ == "__main__":
    main()
