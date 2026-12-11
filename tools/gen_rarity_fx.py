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
    "透明背景，正方形 1024×1024 光效素材；中心留出一块干净的透明区域用于放卡牌，"
    "光效只在中心外围扩散，不遮挡中心；梦幻少女向、精致手绘、奶油白与珍珠光泽、"
    "低饱和粉蓝紫、柔和漫反射、干净画布；不要卡牌、不要徽章、不要文字、数字、"
    "水印、logo、背景、地面；不要黑金硬核游戏感、不要廉价塑料感。"
)

ITEMS = {
    "fx_N": (
        "N 普通光效：非常淡的奶油白柔光，轻雾状圆形光晕，极少量细尘，"
        "像一张纸卡刚被灯照亮；整体安静、干净、低存在感，不要星芒，不要强粒子。"
    ),
    "fx_R": (
        "R 精致光效：奶油白叠加一点雾蓝微光，柔和的圆形光晕，少量细小星点和珍珠尘，"
        "比 N 多一层温柔微光，但仍然克制、不抢卡面。"
    ),
    "fx_SR": (
        "SR 稀有光效：银白珍珠雾，淡紫色光带轻轻环绕，细珍珠颗粒和少量星尘，"
        "边缘有一圈很薄的珠光；精致、柔和、有层次，但不要大面积爆发。"
    ),
    "fx_SSR": (
        "SSR 史诗光效：香槟金宝石光环，细金色星芒，少量星尘和珍珠碎光，"
        "光环结构完整、精致，中心保持透明；华丽但克制，不要整屏金光。"
    ),
}


def blank_uri():
    buf = io.BytesIO()
    Image.new("RGBA", (1024, 1024), (0, 0, 0, 0)).save(buf, "PNG")
    return "data:image/png;base64," + base64.b64encode(buf.getvalue()).decode("ascii")


def request(prompt):
    payload = {
        "model": MODEL,
        "prompt": prompt,
        "image": blank_uri(),
        "background": "transparent",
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
    for name, desc in ITEMS.items():
        for attempt in range(4):
            try:
                url = request(BASE + desc)
                if download(url, OUT / f"{name}.png"):
                    break
            except Exception as error:
                print("RETRY", name, attempt, str(error)[:180], flush=True)
                time.sleep(5)
