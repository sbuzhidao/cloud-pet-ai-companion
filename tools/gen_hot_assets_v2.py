import json
import os
import time
import urllib.request
from pathlib import Path

from PIL import Image
import io

ROOT = Path(r"C:\Users\Lenovo\Documents\deepseek-harness\default-workspace")
OUT = ROOT / "assets" / "dressup_hot_v2"
OUT.mkdir(parents=True, exist_ok=True)
API = "https://ark.cn-beijing.volces.com/api/v3/images/generations"
MODEL = "doubao-seedream-5-0-flash-260915"

STYLE = (
    "精致二次元游戏服装素材，柔和漫射光，干净线条，高细节，"
    "商品卡展示，纯黑背景 #000000，单品完整居中，"
    "不要人物、不要身体、不要手、不要衣架、不要文字、水印、logo、边框。"
)

SETS = {
    "frostsea": {
        "theme": "霜蓝星海",
        "style": "冰蓝、银白、海玻璃、珍珠、贝壳、冷调月光、清透薄纱",
        "head": "银蓝贝壳发冠，贝壳与珍珠组合，海玻璃点缀，精致小巧，戴在头发上的冠饰",
        "dress": "雾蓝海玻璃层纱短裙，银色细边、珍珠扣、海星暗纹，轻盈层次",
        "shoes": "银蓝贝壳玛丽珍鞋，珍珠搭扣，冷调微光",
        "acc": "珍珠海螺挂饰，白色海螺与银链、海玻璃坠子，作为腰间或裙侧挂饰，不手持、不是包",
    },
    "blackberry": {
        "theme": "焦糖黑莓",
        "style": "酒红、焦糖棕、黑莓紫、丝绒、蕾丝、旧金扣、复古暗黑秋日",
        "head": "黑莓紫丝绒贝雷帽，焦糖蕾丝边、旧金胸针",
        "dress": "酒红黑莓提花长裙，丝绒腰封、焦糖蕾丝领口、旧金扣，复古层叠",
        "shoes": "焦糖棕系带短靴，黑莓紫鞋带、旧金鞋扣，粗跟",
        "acc": "黑莓蝙蝠纹法杖，深紫黑与酒红配色，顶端有黑莓紫宝石与蝙蝠翼纹样，细长魔法杖，不手持人物、不是阳伞",
    },
}

PARTS = [("head", "头饰"), ("dress", "裙子"), ("shoes", "鞋子"), ("acc", "配饰")]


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
            image = Image.open(io.BytesIO(raw)).convert("RGB")
            image.save(path, "JPEG", quality=92)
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
            url = request(prompt)
            if download(url, path):
                return
        except Exception as error:
            print("RETRY", name, attempt, str(error)[:180], flush=True)
            time.sleep(5)


if __name__ == "__main__":
    if not os.environ.get("ARK_API_KEY"):
        raise SystemExit("ARK_API_KEY missing")
    for set_id, data in SETS.items():
        for slot, slot_name in PARTS:
            prompt = (
                STYLE
                + f"系列：{data['theme']}。风格：{data['style']}。"
                + f"单品：{data[slot]}。类别：{slot_name}。"
            )
            generate(f"{set_id}_{slot}", prompt)
