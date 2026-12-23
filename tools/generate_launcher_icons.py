#!/usr/bin/env python3
"""產生 WeatherMap 的舊版啟動圖示 PNG（mipmap-*/ic_launcher*.png）。

Android 8.0（API 26）以上的自適應圖示是 XML：
    app/src/main/res/drawable/ic_launcher_foreground.xml   （前景：圖釘＋太陽）
    app/src/main/res/drawable/ic_launcher_background.xml   （背景：天空漸層）
    app/src/main/res/mipmap-anydpi-v26/                    （組合）
但 minSdk 24，Android 7.x 的機器只認 mipmap 底下的 PNG，所以這支腳本把同一個設計
畫成五種密度的 PNG（方形與圓形各一份）。

⚠ 前景的圖釘路徑與 XML 版共用同一組貝茲曲線座標（見下方 PIN_SEGMENTS），
  兩者都是 108×108 單位空間、已經套用過縮放與平移。改設計時兩邊要一起改，
  否則自適應圖示和舊版 PNG 會長得不一樣。

設計（108×108 單位空間）：
  - 背景：天空漸層 #0D47A1 → #1565C0 → #42A5F5（上→下）
  - 前景：白色定位圖釘，頭部圓心 (54,45) 半徑 22.4、針尖 (54,86.6)
  - 圖釘頭上：琥珀色太陽圓盤 #FFB300，半徑 15，白色留邊 7.4 單位≈3.3px @48px

⚠ 不畫光芒：桌面圖示只有 48–72px，1 單位≈0.44–0.67px。頭部半徑 22 單位要同時塞下
  「圓盤＋間隙＋光芒＋白色留邊」四個都≥2px 的特徵，加總超過半徑，細光芒會和圓盤
  糊成一團（實機驗證過）。見 ic_launcher_foreground.xml 的註解。

⚠ 不用 <group> 做縮放平移：實機（MIUI）桌面上 group 變換沒有被套用，圖釘會跑去
  左上角。所以座標是烘過的，XML 與這支腳本都直接用最終座標。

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

SUN_CX, SUN_CY, SUN_R = 54, 45, 15.0

# 圖釘輪廓：四段三次貝茲曲線（絕對座標，108 單位空間，與 XML 的 pathData 相同）
# 起點 (54,22.6) → 左側 (31.6,45) → 針尖 (54,86.6) → 右側 (76.4,45) → 回起點
PIN_SEGMENTS = [
    ((54, 22.6), (41.62, 22.6), (31.6, 32.62), (31.6, 45)),
    ((31.6, 45), (31.6, 61.8), (54, 86.6), (54, 86.6)),
    ((54, 86.6), (54, 86.6), (76.4, 61.8), (76.4, 45)),
    ((76.4, 45), (76.4, 32.62), (66.38, 22.6), (54, 22.6)),
]
PIN_SAMPLES_PER_SEGMENT = 24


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


def cubic_points(p0, p1, p2, p3, n):
    """取樣一段三次貝茲曲線。"""
    pts = []
    for i in range(n + 1):
        t = i / n
        mt = 1 - t
        x = mt**3 * p0[0] + 3 * mt * mt * t * p1[0] + 3 * mt * t * t * p2[0] + t**3 * p3[0]
        y = mt**3 * p0[1] + 3 * mt * mt * t * p1[1] + 3 * mt * t * t * p2[1] + t**3 * p3[1]
        pts.append((x, y))
    return pts


def pin_outline():
    """圖釘輪廓的多邊形點列（108 單位空間）。"""
    pts = []
    for seg in PIN_SEGMENTS:
        pts.extend(cubic_points(*seg, PIN_SAMPLES_PER_SEGMENT))
    return pts


def make_foreground(size, zoom=1.0):
    """圖釘＋太陽。zoom 让舊版 PNG 填滿一點（自適應圖示用 1.0，受安全區限制）。"""
    layer = Image.new('RGBA', (size, size), (0, 0, 0, 0))
    d = ImageDraw.Draw(layer)
    k = size / 108.0 * zoom
    c = size / 2

    def p(x, y):
        return (c + (x - 54) * k, c + (y - 54) * k)

    d.polygon([p(x, y) for x, y in pin_outline()], fill=WHITE)
    d.ellipse([p(SUN_CX - SUN_R, SUN_CY - SUN_R),
               p(SUN_CX + SUN_R, SUN_CY + SUN_R)], fill=AMBER)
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
