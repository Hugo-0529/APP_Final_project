#!/usr/bin/env python3
"""產生 WeatherMap 的舊版啟動圖示 PNG（mipmap-*/ic_launcher*.png）。

Android 8.0（API 26）以上的自適應圖示是 XML，見
    app/src/main/res/drawable/ic_launcher_foreground.xml
    app/src/main/res/drawable/ic_launcher_background.xml
    app/src/main/res/mipmap-anydpi-v26/
但 minSdk 24，Android 7.x 的機器只認 mipmap 底下的 PNG，所以這支腳本把
「同一個設計」畫成五種密度的 PNG（方形與圓形各一份）。

設計（108×108 单位空間，與 XML 版同一組座標）：
  - 背景：天空漸層 #0D47A1 → #1565C0 → #42A5F5（上→下）
  - 前景：白色定位圖釘，頭部圓心 (54,43) 半徑 21、針尖 (54,82)
  - 圖釘頭上：琥珀色太陽（#FFB300），本體半徑 9.5，八道光芒半徑 12.5→17

用法：
    python3 tools/generate_launcher_icons.py
需要 Pillow（pip install Pillow）。輸出直接覆蓋 app/src/main/res/mipmap-*/。
"""

import math
import os

from PIL import Image, ImageDraw

SS = 4  # 超採樣倍數，縮小後邊緣才平滑

RES = os.path.join(os.path.dirname(__file__), '..', 'app', 'src', 'main', 'res')
DENSITIES = {'mdpi': 48, 'hdpi': 72, 'xhdpi': 96, 'xxhdpi': 144, 'xxxhdpi': 192}

SKY_TOP = (0x0D, 0x47, 0xA1)
SKY_MID = (0x15, 0x65, 0xC0)
SKY_BOTTOM = (0x42, 0xA5, 0xF5)
AMBER = (255, 179, 0, 255)
WHITE = (255, 255, 255, 255)

PIN_CX, PIN_CY, PIN_R = 54, 43, 21     # 圖釘頭
PIN_TIP_Y = 82                          #針尖
SUN_R = 9.5
RAY_INNER, RAY_OUTER, RAY_WIDTH = 12.5, 17.0, 3.2


def lerp(a, b, t):
    return tuple(int(round(a[i] + (b[i] - a[i]) * t)) for i in range(3))


def make_background(size):
    """垂直漸層背景。"""
    strip = Image.new('RGB', (1, size))
    px = strip.load()
    for y in range(size):
        t = y / (size - 1)
        px[0, y] = (lerp(SKY_TOP, SKY_MID, t * 2) if t < 0.5
                    else lerp(SKY_MID, SKY_BOTTOM, (t - 0.5) * 2))
    return strip.resize((size, size), Image.BILINEAR).convert('RGBA')


def make_foreground(size, zoom=1.0):
    """圖釘＋太陽。zoom 让舊版 PNG 填滿一點（自適應圖示用 1.0，受安全區限制）。"""
    layer = Image.new('RGBA', (size, size), (0, 0, 0, 0))
    d = ImageDraw.Draw(layer)
    k = size / 108.0 * zoom
    cx = cy = size / 2

    def p(x, y):
        return (cx + (x - 54) * k, cy + (y - 54) * k)

    # 圖釘：頭部圓＋兩條切線連到針尖
    sin_p = PIN_R / (PIN_TIP_Y - PIN_CY)
    cos_p = math.sqrt(1 - sin_p ** 2)
    d.ellipse([p(PIN_CX - PIN_R, PIN_CY - PIN_R),
               p(PIN_CX + PIN_R, PIN_CY + PIN_R)], fill=WHITE)
    d.polygon([p(PIN_CX + PIN_R * cos_p, PIN_CY + PIN_R * sin_p),
               p(PIN_CX, PIN_TIP_Y),
               p(PIN_CX - PIN_R * cos_p, PIN_CY + PIN_R * sin_p)], fill=WHITE)

    # 太陽本體
    d.ellipse([p(PIN_CX - SUN_R, PIN_CY - SUN_R),
               p(PIN_CX + SUN_R, PIN_CY + SUN_R)], fill=AMBER)

    # 八道光芒（圓頭）
    w = max(1, int(round(RAY_WIDTH * k)))
    for i in range(8):
        a = math.radians(i * 45)
        x1 = PIN_CX + RAY_INNER * math.cos(a)
        y1 = PIN_CY + RAY_INNER * math.sin(a)
        x2 = PIN_CX + RAY_OUTER * math.cos(a)
        y2 = PIN_CY + RAY_OUTER * math.sin(a)
        d.line([p(x1, y1), p(x2, y2)], fill=AMBER, width=w)
        for x, y in ((x1, y1), (x2, y2)):
            px, py = p(x, y)
            d.ellipse([px - w / 2, py - w / 2, px + w / 2, py + w / 2], fill=AMBER)

    return layer


def make_icon(size, round_=False, zoom=1.2):
    big = size * SS
    img = Image.alpha_composite(make_background(big), make_foreground(big, zoom))
    if round_:
        mask = Image.new('L', (big, big), 0)
        ImageDraw.Draw(mask).ellipse([0, 0, big - 1, big - 1], fill=255)
        img.putalpha(mask)
    return img.resize((size, size), Image.LANCZOS)


def main():
    for name, size in DENSITIES.items():
        folder = os.path.join(RES, 'mipmap-' + name)
        os.makedirs(folder, exist_ok=True)
        make_icon(size, round_=False).save(os.path.join(folder, 'ic_launcher.png'))
        make_icon(size, round_=True).save(os.path.join(folder, 'ic_launcher_round.png'))
        print('wrote', folder, f'({size}px)')


if __name__ == '__main__':
    main()
