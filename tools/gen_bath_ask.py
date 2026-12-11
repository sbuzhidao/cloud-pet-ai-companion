import base64
import io
import json
import os
import time
import urllib.request
from pathlib import Path

from PIL import Image

ROOT = Path(r"C:\Users\Lenovo\Documents\deepseek-harness\default-workspace")
ASSETS = ROOT / "android" / "app" / "src" / "main" / "assets"
OUT = ROOT / "assets" / "bath_ask_generated"
OUT.mkdir(parents=True, exist_ok=True)

API = "https://ark.cn-beijing.volces.com/api/v3/images/generations"
MODEL = "doubao-seedream-5-0-flash-260915"

STYLE = (
    "同一角色，严格保持参考图的奶油白云朵身体、深棕粗描边、柔和粉彩、"
    "2D手绘Q版、大眼睛、腮红、星星发夹。透明背景，完整角色，居中，"
    "四周留白，不裁切，不出现文字、水印、背景、地面、投影。"
)

FORMS = {
    "baby": ("bunny.png", "幼年形态：圆滚滚的小云朵，奶油色锯齿壳帽，右侧星星发夹，短手短脚。"),
    "youth": ("girl.png", "青年形态：云朵身体更高，头顶小卷毛，右侧星星发夹。"),
    "adult": ("adult.png", "完全体形态：更大的云朵身体，头顶两个小星星，右侧星星发夹，粉色围巾。"),
}

ACTIONS = {
    "bath": (
        "动作：团子坐在一只小小的奶油色圆浴缸里洗澡，浴缸里有浅浅的温水和白色泡沫，"
        "头上搭着一块白色小毛巾，两只小爪子搭在浴缸边缘，闭着眼睛、脸颊红红的、很享受。"
        "画面只有团子和小浴缸/泡沫，不要花洒、不要浴室背景。",
        "action_bath",
    ),
    "ask": (
        "动作：团子歪着脑袋，脑袋向一侧轻轻倾斜，一只小爪子抬起来放在脸边，"
        "眼睛圆圆的、好奇地看着镜头，头顶上方有一个小小的奶油色问号，问号带深棕描边。"
        "表情是“你在干嘛呀”的好奇，不要其他文字。",
        "action_ask",
    ),
}

NEGATIVE = (
    "不要多只宠物，不要多余手脚，不要文字、水印、背景、地面、阴影，"
    "不要写实、3D，不要改变脸、眼睛、星星发夹、壳帽、围巾。"
)


def uri(path):
    return "data:image/png;base64," + base64.b64encode(path.read_bytes()).decode("ascii")


def normalize(raw, path):
    image = raw.convert("RGBA")
    box = image.getchannel("A").getbbox()
    if box:
        image = image.crop(box)
    scale = min(440 / image.width, 440 / image.height, 1.0)
    if scale < 1:
        image = image.resize((round(image.width * scale), round(image.height * scale)), Image.LANCZOS)
    canvas = Image.new("RGBA", (512, 512), (0, 0, 0, 0))
    canvas.alpha_composite(image, ((512 - image.width) // 2, (512 - image.height) // 2))
    canvas.save(path, "PNG")


def generate(form_key, action_key):
    ref_name, form_desc = FORMS[form_key]
    action_desc, base = ACTIONS[action_key]
    payload = {
        "model": MODEL,
        "prompt": STYLE + form_desc + action_desc + NEGATIVE,
        "image": uri(ASSETS / ref_name),
        "background": "transparent",
        "size": "1024x1024",
        "response_format": "b64_json",
        "watermark": False,
        "output_format": "png",
    }
    for attempt in range(4):
        try:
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
                body = json.loads(response.read().decode())
            raw = Image.open(io.BytesIO(base64.b64decode(body["data"][0]["b64_json"])))
            suffix = "" if form_key == "youth" else "_" + form_key
            path = OUT / (base + suffix + ".png")
            normalize(raw, path)
            print("OK", form_key, action_key, path.stat().st_size, flush=True)
            return
        except Exception as error:
            print("RETRY", form_key, action_key, attempt, str(error)[:200], flush=True)
            time.sleep(5)
    raise SystemExit(f"failed {form_key}/{action_key}")


if __name__ == "__main__":
    for form in ("baby", "youth", "adult"):
        for action in ACTIONS:
            generate(form, action)
