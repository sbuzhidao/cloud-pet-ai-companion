import io
import json
import os
import time
import urllib.request
from pathlib import Path

from PIL import Image

ROOT = Path(r"C:\Users\Lenovo\Documents\deepseek-harness\default-workspace")
OUT = ROOT / "assets" / "dressup_hot_v3"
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
        "森屿苔光头饰：超小号圆润软萌鹿角发冠，鹿角短短的、圆圆的、像小芽，"
        "浅苔绿与奶油木色，缠一点蕨叶和苔藓，点缀几颗嫩绿色萤火玻璃珠，"
        "可爱、轻盈、不要夸张大鹿角，不要写实兽角。"
    ),
    "dress": (
        "森屿苔光裙子：苔绿与灰绿亚麻拼接短裙，森林感，"
        "裙摆不对称层叠、叶片形边，裙身有蕨叶与蘑菇暗纹刺绣，"
        "腰间旧铜细带，局部加入鲜亮嫩绿色叶片和细藤蔓，"
        "整体安静但有一点点鲜绿亮感。"
    ),
    "shoes": (
        "森屿苔光鞋子：原木棕皮革短靴，厚底，鞋面有清晰自然木纹，"
        "鞋侧雕出一朵圆润好看的木雕小花，苔绿色鞋带、蕨叶小装饰，"
        "不要人物脚，不要袜子。"
    ),
    "acc": (
        "森屿苔光配饰：原木框架小提灯，原木提手与旧铜包角，"
        "玻璃罩内有苔藓、蕨叶和一点嫩绿萤火微光，"
        "可以手提，不是阳伞、不是法杖、不是包。"
    ),
}

NAMES = {
    "head": "软萌小鹿角发冠",
    "dress": "苔光森林短裙",
    "shoes": "木纹雕花短靴",
    "acc": "原木萤火提灯",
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
        generate(f"forest_{slot}", STYLE + prompt)
