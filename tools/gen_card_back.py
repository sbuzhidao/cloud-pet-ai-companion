import base64
import io
import json
import os
import time
import urllib.request
from pathlib import Path

from PIL import Image

ROOT = Path(r"C:\Users\Lenovo\Documents\deepseek-harness\default-workspace")
OUT = ROOT / "assets" / "gacha"
OUT.mkdir(parents=True, exist_ok=True)
API = "https://ark.cn-beijing.volces.com/api/v3/images/generations"
MODEL = "doubao-seedream-5-0-flash-260915"

STYLE = (
    "1:1 正方形实体收藏卡卡背，奶油白、珍珠、浅金，厚绒纸和缎面质感，"
    "梦幻少女向、精致手绘、柔和漫反射、干净画布；"
    "不要文字、数字、logo、水印、卡牌正面图案；不要黑金硬核感、不要廉价塑料感。"
)

PROMPTS = {
    "card_back_seal": (
        STYLE
        + "中心是一枚奶油色火漆印章，印章里压着一只圆润的团子云朵小宠物，"
        "团子闭着眼睛抱着一颗小星星，深棕细描边，表情安静。"
        "卡背四周有一圈很细的珍珠边，四角各一个小纹样：软萌、复古、清冷、炫彩。"
        "背景是奶油珍珠底，细闪和星尘很少。参考图只用于团子的角色外观。"
    ),
    "card_back_medallion": (
        STYLE
        + "中心是一个椭圆珍珠浮雕徽章，徽章里是团子云朵的正面小脸，"
        "团子睁着眼睛、星星发夹，像从卡背里探头看你。"
        "卡背四角用细金线连接四个世界的小挂饰，边缘有珍珠和很淡的虹彩。"
        "整体比火漆印章版更华丽一点，但仍然安静。参考图只用于团子的角色外观。"
    ),
}


def data_uri(path):
    return "data:image/png;base64," + base64.b64encode(path.read_bytes()).decode("ascii")


def request(prompt, ref):
    payload = {
        "model": MODEL,
        "prompt": prompt,
        "image": ref,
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
    ref = data_uri(ROOT / "android" / "app" / "src" / "main" / "assets" / "adult.png")
    for name, prompt in PROMPTS.items():
        for attempt in range(4):
            try:
                url = request(prompt, ref)
                if download(url, OUT / f"{name}.png"):
                    break
            except Exception as error:
                print("RETRY", name, attempt, str(error)[:180], flush=True)
                time.sleep(5)
