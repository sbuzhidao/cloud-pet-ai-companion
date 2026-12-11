import base64
import io
import json
import os
import time
import urllib.request
from pathlib import Path

from PIL import Image

ROOT = Path(r"C:\Users\Lenovo\Documents\deepseek-harness\default-workspace")
OUT = ROOT / "assets" / "gacha_fx"
OUT.mkdir(parents=True, exist_ok=True)
API = "https://ark.cn-beijing.volces.com/api/v3/images/generations"
MODEL = "doubao-seedream-5-0-flash-260915"

BASE = (
    "商业抽卡中奖高光瞬间特效，彩色碎彩纸、金色缎带、透明丝质飘带从画面四周向中心爆发并飘落，"
    "五彩斑斓，多层粒子，中心高光爆闪，彩带疏密自然，边缘有细微运动拖尾但主体清晰，"
    "精致、通透、庆祝氛围、干净构图、无文字、无数字、无 logo、无水印、无卡牌、无徽章；"
    "不要畸形彩带、不要扭曲物体、不要整体模糊、不要脏乱。"
)

PROMPTS = {
    "confetti_transparent": (
        "透明背景，正方形 1024×1024。" + BASE
        + "整体是奶油粉、雾蓝、淡紫、珍珠金的柔和配色，少量金箔碎光；"
        "中心亮但不糊，背景完全透明。"
    ),
    "confetti_lux": (
        "透明背景，正方形 1024×1024。" + BASE
        + "更华丽的一版：更多香槟金和珍珠白缎带，少量粉紫水晶碎光，"
        "彩带更大、更有层，但不要遮满中心；背景完全透明。"
    ),
    "confetti_dark": (
        "干净深色背景，竖版 1024×1536。" + BASE
        + "背景是低饱和深梅子色/墨紫色，中心一束柔和高光；"
        "彩带和碎纸在深色上更通透，整体高级、克制，不要黑金硬核游戏感。"
    ),
}


def blank_uri():
    buf = io.BytesIO()
    Image.new("RGBA", (1024, 1024), (0, 0, 0, 0)).save(buf, "PNG")
    return "data:image/png;base64," + base64.b64encode(buf.getvalue()).decode("ascii")


def request(prompt, transparent, size):
    payload = {
        "model": MODEL,
        "prompt": prompt,
        "size": size,
        "response_format": "url",
        "watermark": False,
        "output_format": "png",
    }
    if transparent:
        payload["image"] = blank_uri()
        payload["background"] = "transparent"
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
            Image.open(io.BytesIO(raw)).convert("RGBA").save(path)
            print("OK", path.name, path.stat().st_size, flush=True)
            return True
        except Exception as error:
            print("DL_RETRY", path.name, attempt, str(error)[:160], flush=True)
            time.sleep(4)
    return False


if __name__ == "__main__":
    if not os.environ.get("ARK_API_KEY"):
        raise SystemExit("ARK_API_KEY missing")
    for name, prompt in PROMPTS.items():
        transparent = name != "confetti_dark"
        size = "1024x1536" if name == "confetti_dark" else "1024x1024"
        for attempt in range(4):
            try:
                url = request(prompt, transparent, size)
                if download(url, OUT / f"{name}.png"):
                    break
            except Exception as error:
                print("RETRY", name, attempt, str(error)[:180], flush=True)
                time.sleep(5)
