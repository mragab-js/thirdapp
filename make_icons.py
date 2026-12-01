import os, shutil
from PIL import Image, ImageChops
res = 'android/app/src/main/res'
if not os.path.exists('icon.png'):
    print('icon.png not found; keeping default icons'); raise SystemExit(0)
ic = Image.open('icon.png').convert('RGBA')
for d, s in dict(mdpi=48, hdpi=72, xhdpi=96, xxhdpi=144, xxxhdpi=192).items():
    p = f'{res}/mipmap-{d}'; os.makedirs(p, exist_ok=True)
    r = ic.resize((s, s), Image.LANCZOS)
    r.save(f'{p}/ic_launcher.png'); r.save(f'{p}/ic_launcher_round.png')
shutil.rmtree(f'{res}/mipmap-anydpi-v26', ignore_errors=True)
src = Image.open('notif.png').convert('RGBA') if os.path.exists('notif.png') else ic
a = src.split()[3]
if a.getextrema()[0] == 255:
    bg = src.getpixel((2, 2))[:3]
    a = ImageChops.difference(src.convert('RGB'), Image.new('RGB', src.size, bg)).convert('L').point(lambda v: 255 if v > 40 else 0)
for d, s in dict(mdpi=24, hdpi=36, xhdpi=48, xxhdpi=72, xxxhdpi=96).items():
    p = f'{res}/drawable-{d}'; os.makedirs(p, exist_ok=True)
    w = Image.new('RGBA', (s, s), (255, 255, 255, 255)); w.putalpha(a.resize((s, s), Image.LANCZOS)); w.save(f'{p}/ic_stat.png')
