import base64
import io
import json
import os
import time
import urllib.request
from pathlib import Path

from PIL import Image

ROOT = Path(r"C:\Users\Lenovo\Documents\deepseek-harness\default-workspace")
OUT = ROOT / "assets" / "gacha_keyframes"
OUT.mkdir(parents=True, exist_ok=True)
API = "https://ark.cn-beijing.volces.com/api/v3/images/generations"
MODEL = "doubao-seedream-5-0-flash-260915"

STYLE = (
    "梦幻少女向、温柔华丽、精致手绘、奶油白与珍珠光泽、低饱和粉蓝紫、"
    "柔和漫反射、浅景深、干净画布、高级实体收藏卡礼盒感；"
    "不要黑金硬核游戏感、不要战斗光、不要复杂机械界面、不要廉价塑料感、"
    "不要文字、数字、水印、logo、按钮。"
)


def uri_bytes(data):
    return "data:image/png;base64," + base64.b64encode(data).decode("ascii")


def file_uri(path):
    return uri_bytes(path.read_bytes())


def blank_uri():
    buf = io.BytesIO()
    Image.new("RGBA", (1024, 1024), (0, 0, 0, 0)).save(buf, "PNG")
    return uri_bytes(buf.getvalue())


def request(prompt, size, image_uri=None, transparent=False):
    payload = {
        "model": MODEL,
        "prompt": prompt,
        "size": size,
        "response_format": "url",
        "watermark": False,
        "output_format": "png",
    }
    if image_uri:
        payload["image"] = image_uri
    if transparent:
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


def run(name, prompt, size, image_uri, transparent=False):
    for attempt in range(4):
        try:
            url = request(prompt, size, image_uri, transparent)
            if download(url, OUT / name):
                return
        except Exception as error:
            print("RETRY", name, attempt, str(error)[:180], flush=True)
            time.sleep(5)


if __name__ == "__main__":
    key = os.environ.get("ARK_API_KEY", "")
    if not key:
        raise SystemExit("ARK_API_KEY missing")
    tuanzi = file_uri(ROOT / "android" / "app" / "src" / "main" / "assets" / "adult.png")

    run(
        "gacha_home.png",
        STYLE
        + "竖版 2:3 抽卡主界面原画。画面中心偏下：一只奶油白云朵小宠物团子，圆润 Q 版，"
        "深棕细描边，星星发夹，坐在一只半开的巨型水晶缎面礼盒边，探头看镜头，表情期待。"
        "礼盒是奶油白缎面、珍珠边、水晶切面，盒盖半开，内部透出柔和的虹彩光。"
        "礼盒四周挂四个小小的世界挂饰：软萌、复古、清冷、炫彩。少量星尘、珍珠、花瓣飘浮。"
        "上方留标题空间，下方留按钮空间。参考图只用于团子的角色外观，不要复制参考图的背景和姿态。",
        "1024x1536",
        tuanzi,
    )

    run(
        "gacha_transition.png",
        STYLE
        + "竖版 2:3 过渡画面。奶油珍珠色背景，四周的星尘和细碎光点向画面中央汇聚，"
        "中央形成一朵淡淡的云朵轮廓，云朵里隐约能看出团子的两只小耳朵和圆脸，但不要画成完整清晰的宠物。"
        "下方一只半开的礼盒盖刚刚掀起，光从缝隙里漏出来。大量留白，柔和，安静，不要文字。",
        "1024x1536",
        None,
    )

    run(
        "ur_burst.png",
        STYLE
        + "透明背景，正方形光效素材。画面中心留出一块干净的透明/空白区域用于放卡牌，"
        "中心外围是流动的虹彩银河爆发：粉紫青金渐变、珍珠光带、星尘、细碎水晶、柔和光环，"
        "光从中心向外扩散但不要遮挡中心。不要卡牌、不要徽章、不要文字、不要背景。",
        "1024x1024",
        blank_uri(),
        True,
    )
