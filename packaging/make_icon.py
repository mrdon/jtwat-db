"""Generate the app icons (png, ico, icns) from the original J-TWAT banner.

Usage (needs Pillow):
    python3 packaging/make_icon.py install/jtwat.jpg packaging/icons/jtwat \
        [/path/to/DejaVuSans-Bold.ttf]
"""
import random
import sys

from PIL import Image, ImageDraw, ImageFilter, ImageFont

src, out = sys.argv[1], sys.argv[2]
font_path = sys.argv[3] if len(sys.argv) > 3 else "/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf"
ban = Image.open(src).convert("RGB")
N = 1024
# starfield background: bottom-right region of the banner (no text), scaled up
bg = ban.crop((200, 85, 290, 120)).resize((N, N), Image.LANCZOS).filter(ImageFilter.GaussianBlur(6))
bg = Image.blend(Image.new("RGB", (N, N), (5, 10, 20)), bg, 0.55)
img = Image.new("RGBA", (N, N), (0, 0, 0, 0))
mask = Image.new("L", (N, N), 0)
ImageDraw.Draw(mask).rounded_rectangle((40, 40, N-40, N-40), radius=180, fill=255)
img.paste(bg, (0, 0), mask)
d = ImageDraw.Draw(img)
# sprinkle stars
random.seed(7)
for _ in range(140):
    x, y = random.randint(80, N-80), random.randint(80, N-80); r = random.choice([2,2,3,4])
    d.ellipse((x-r, y-r, x+r, y+r), fill=(255, 255, 255, random.randint(120, 255)))
font = ImageFont.truetype(font_path, 400)
text = "TW"
bbox = d.textbbox((0, 0), text, font=font)
tx = (N - (bbox[2]-bbox[0]))//2 - bbox[0]; ty = (N - (bbox[3]-bbox[1]))//2 - bbox[1] - 20
glow = Image.new("RGBA", (N, N), (0,0,0,0))
ImageDraw.Draw(glow).text((tx, ty), text, font=font, fill=(120, 255, 160, 255))
img.alpha_composite(glow.filter(ImageFilter.GaussianBlur(18)))
d.text((tx, ty), text, font=font, fill=(200, 255, 210, 255), stroke_width=10, stroke_fill=(30, 110, 60, 255))
img.save(out + ".png")
img.save(out + ".ico", sizes=[(16,16),(24,24),(32,32),(48,48),(64,64),(128,128),(256,256)])
img.save(out + ".icns")
