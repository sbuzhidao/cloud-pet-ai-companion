import base64
import io
import json
import os
import time
import urllib.request
import urllib.error
from pathlib import Path

from PIL import Image, ImageOps

ROOT = Path(r"C:\Users\Lenovo\Documents\deepseek-harness\default-workspace")
OUT = ROOT / "assets" / "real_tryon"
API = "https://ark.cn-beijing.volces.com/api/v3/images/generations"
MODEL = "doubao-seedream-5-0-flash-260915"


def uri(image, max_width=1100):
    image = image.convert("RGB")
    image.thumbnail((max_width, max_width), Image.LANCZOS)
    buffer = io.BytesIO()
    image.save(buffer, "JPEG", quality=92)
    return "data:image/jpeg;base64," + base64.b64encode(buffer.getvalue()).decode("ascii")


def request(prompt, image, size="1024x1024"):
    payload = {
        "model": MODEL,
        "prompt": prompt,
        "image": uri(image),
        "size": size,
        "response_format": "url",
        "watermark": False,
        "output_format": "png",
    }
    req = urllib.request.Request(
        API,
        data=json.dumps(payload).encode(),
        headers={
            "Authorization": "Bearer " + os.environ["ARK_API_KEY"],
            "Content-Type": "application/json",
        },
        method="POST",
    )
    with urllib.request.urlopen(req, timeout=240) as response:
        return json.loads(response.read().decode())["data"][0]["url"]


def download(url, path):
    for attempt in range(4):
        try:
            with urllib.request.urlopen(url, timeout=180) as response:
                raw = response.read()
            Image.open(io.BytesIO(raw)).convert("RGB").save(path, quality=94)
            print("OK", path.name, path.stat().st_size, flush=True)
            return True
        except Exception as error:
            print("DL_RETRY", path.name, attempt, str(error)[:160], flush=True)
            time.sleep(4)
    return False


def generate(name, prompt, image, size="1024x1024"):
    for attempt in range(4):
        try:
            url = request(prompt, image, size)
            if download(url, OUT / name):
                return True
        except urllib.error.HTTPError as error:
            print("HTTP", name, error.code, error.read().decode()[:400], flush=True)
            time.sleep(4)
        except Exception as error:
            print("RETRY", name, repr(error)[:180], flush=True)
            time.sleep(4)
    return False


if __name__ == "__main__":
    if not os.environ.get("ARK_API_KEY"):
        raise SystemExit("ARK_API_KEY missing")
    dress = Image.open(OUT / "dress_crop.jpg").convert("RGB")
    garment_prompt = (
        "从参考图提取这件粉白 Lolita 连衣裙，做成真实服装商品卡。"
        "只保留裙子，去掉人体模特、木架、背景、文字、logo、水印。"
        "纯黑背景，正面完整展示，保留粉色和白色格纹、蕾丝、蝴蝶结、层叠裙摆、原始裙长。"
        "写实照片质感，细节清楚，边缘干净，不要二次元，不要草图，不要线稿，不要拼贴。"
        "1024×1024，无文字、水印。"
    )
    if generate("dress_black.jpg", garment_prompt, dress, "1024x1024"):
        garment = Image.open(OUT / "dress_black.jpg").convert("RGB")
        base = Image.open(OUT / "base_model.png").convert("RGB")

        # side-by-side reference: person left, dress right
        canvas = Image.new("RGB", (1100, 760), (245, 240, 238))
        p = ImageOps.contain(base, (500, 740), Image.LANCZOS)
        canvas.paste(p, (20 + (500 - p.width) // 2, 10))
        g = ImageOps.contain(garment, (500, 700), Image.LANCZOS)
        canvas.paste(g, (560 + (500 - g.width) // 2, 30))
        canvas.save(OUT / "tryon_ref.jpg", quality=94)

        tryon_prompt = (
            "真实照片级全身试穿图。左图是唯一人物参考，保持她的身高、体型、肤色、姿势；"
            "右图是唯一裙子参考。把右图这条粉白 Lolita 连衣裙完整穿在左图人物身上。"
            "严格保留裙子的原始长度、版型、领口、袖子、腰线、层叠裙摆、蕾丝、蝴蝶结和格纹。"
            "不许改短、改长、改腰线、改领口，不许换成别的裙子。"
            "正面站姿，全身完整，头部可以不显示或被裁掉，不要展示清晰脸部。"
            "真实室内白墙、自然柔光、真实照片质感，不要二次元、不要插画、不要拼贴。"
            "不要文字、水印、品牌 logo。"
        )
        generate("tryon_front.jpg", tryon_prompt, canvas, "1024x1536")
