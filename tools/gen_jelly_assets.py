import io
import json
import os
import time
import urllib.request
from pathlib import Path

from PIL import Image

ROOT = Path(r"C:\Users\Lenovo\Documents\deepseek-harness\default-workspace")
OUT = ROOT / "assets" / "dressup_hot_v4"
OUT.mkdir(parents=True, exist_ok=True)
API = "https://ark.cn-beijing.volces.com/api/v3/images/generations"
MODEL = "doubao-seedream-5-0-flash-260915"

STYLE = (
    "精致二次元游戏服装素材，柔和漫射光，干净线条，高细节，"
    "商品卡展示，纯黑背景 #000000，单品完整居中，"
    "不要人物、不要身体、不要手、不要衣架、不要文字、水印、logo、边框。"
)

ITEMS = {
    "head": (
        "琉璃水母头饰：小巧透明水母伞盖造型发冠，珍珠白与极光薄荷、淡紫，"
        "边缘一圈细珠光，垂下几根很细的触须流苏和小气泡珠，"
        "轻盈、软萌、不要大皇冠、不要写实水母。"
    ),
    "dress": (
        "琉璃水母裙子：珍珠白、极光薄荷与淡紫的透明层纱短裙，"
        "裙摆做成水母伞边的圆弧，不对称层叠，边缘细珠光，"
        "局部小气泡与极光渐变，不要蕾丝、不要厚重裙撑、不要大拖尾。"
    ),
    "shoes": (
        "琉璃水母鞋子：透明果冻低跟鞋，鞋跟里封着小气泡，"
        "脚踝一圈细触须带，鞋头一颗极光珍珠，"
        "可爱、轻巧、低跟，不要成熟尖头高跟、不要人物脚。"
    ),
    "acc": (
        "琉璃水母配饰：一只很小、很软萌的发光小水母，透明伞盖，"
        "极光薄荷与淡紫，短触须，周围几颗小气泡，带细银链和小夹子，"
        "做成腰间或裙侧挂饰，不占手；不是魔杖、不是包、不要人物、不要手。"
    ),
}

NAMES = {
    "head": "琉璃水母发冠",
    "dress": "极光水母层纱裙",
    "shoes": "果冻低跟水母鞋",
    "acc": "软萌水母腰挂",
}


def request(prompt):
    payload = {
        "model": MODEL,
        "prompt": prompt,
        "size": "1024x1024",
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
            Image.open(io.BytesIO(raw)).convert("RGB").save(path, "JPEG", quality=92)
            print("OK", path.name, path.stat().st_size, flush=True)
            return True
        except Exception as error:
            print("DL_RETRY", path.name, attempt, str(error)[:160], flush=True)
            time.sleep(4)
    return False


def generate(name, prompt):
    path = OUT / f"{name}.jpg"
    if path.exists() and path.stat().st_size > 1000:
        print("SKIP", name, flush=True)
        return
    for attempt in range(4):
        try:
            if download(request(prompt), path):
                return
        except Exception as error:
            print("RETRY", name, attempt, str(error)[:180], flush=True)
            time.sleep(5)


if __name__ == "__main__":
    if not os.environ.get("ARK_API_KEY"):
        raise SystemExit("ARK_API_KEY missing")
    for slot, prompt in ITEMS.items():
        generate(f"jelly_{slot}", STYLE + prompt)
