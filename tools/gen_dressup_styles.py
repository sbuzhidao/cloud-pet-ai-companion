import base64
import io
import json
import os
import time
import urllib.request
from pathlib import Path

from PIL import Image

ROOT = Path(r"C:\Users\Lenovo\Documents\deepseek-harness\default-workspace")
OUT = ROOT / "assets" / "dressup_styles"
OUT.mkdir(parents=True, exist_ok=True)
API = "https://ark.cn-beijing.volces.com/api/v3/images/generations"
MODEL = "doubao-seedream-5-0-flash-260915"
HANDOVER = Path(r"C:\Users\Lenovo\WorkBuddy\2026-12-09-14-51-48\dressup-handover")
PARTS = Path(r"C:\Users\Lenovo\WorkBuddy\2026-12-09-14-51-48\dressup-test")

STYLE = (
    "日系软萌二次元，精致赛璐璐上色，柔和漫射光，干净线条，"
    "高细节，成品游戏素材，不要草图、线稿、拼贴、文字、水印、logo。"
)

THEMES = {
    "cream": {
        "name": "奶油软萌",
        "base": HANDOVER / "底模" / "底模_奶油软萌_粉发.png",
        "style": "蜜桃粉、奶白、哑光厚绒、珍珠、蕾丝、蝴蝶结、奶油光",
        "head": "奶油白珍珠樱花蝴蝶结发夹",
        "dress": "樱花粉与奶油白层叠蕾丝 Lolita 连衣裙，珍珠扣、蝴蝶结、荷叶边",
        "shoes": "奶油白珍珠玛丽珍鞋，樱花粉蝴蝶结，粗跟",
        "acc": "奶油白珍珠小手袋，樱花装饰",
        "ref_head": PARTS / "单独的日系动漫发饰素材_奶油白蝴蝶结发夹带珍珠和樱花装饰_日_2026-12-09T07-41-19.png",
        "ref_dress": PARTS / "单独的日系软萌Lolita连衣裙素材_樱花粉与奶油白配色_蕾_2026-12-09T07-39-05.png",
        "ref_shoes": PARTS / "单独的日系动漫少女鞋子素材_奶油白珍珠玛丽珍鞋_樱花粉蝴蝶结_2026-12-09T07-39-35.png",
        "ref_acc": PARTS / "单独的日系动漫珍珠蝴蝶结耳坠素材_樱花粉与奶白色_精致小巧__2026-12-09T07-39-56.png",
    },
    "retro": {
        "name": "复古浪漫",
        "base": HANDOVER / "底模" / "底模_复古浪漫_棕发.png",
        "style": "泛黄旧信纸、藕粉、玫瑰棕、黄铜、干花、蕾丝、旧时光",
        "head": "藕粉蕾丝小礼帽，干花与黄铜别针",
        "dress": "玫瑰棕与藕粉复古蕾丝长裙，黄铜扣、干花胸针、层叠裙摆",
        "shoes": "深棕黄铜扣系带小皮鞋，复古粗跟",
        "acc": "藕粉蕾丝洋伞，黄铜伞骨、干花装饰",
        "ref_head": PARTS / "单独的日系动漫发饰素材_奶油白蝴蝶结发夹带珍珠和樱花装饰_日_2026-12-09T07-41-19.png",
        "ref_dress": PARTS / "单独的日系软萌Lolita连衣裙素材_樱花粉与奶油白配色_蕾_2026-12-09T07-39-05.png",
        "ref_shoes": PARTS / "单独的日系动漫少女鞋子素材_奶油白珍珠玛丽珍鞋_樱花粉蝴蝶结_2026-12-09T07-39-35.png",
        "ref_acc": PARTS / "单独的日系动漫珍珠蝴蝶结耳坠素材_樱花粉与奶白色_精致小巧__2026-12-09T07-39-56.png",
    },
    "moon": {
        "name": "清冷月白",
        "base": HANDOVER / "底模" / "底模_清冷月白_银发.png",
        "style": "宣纸白、银线、珍珠、青瓷、月光、安静",
        "head": "银白月牙发簪，细银链、珍珠、淡蓝小花",
        "dress": "月白与淡青层叠长裙，银线刺绣、珍珠、薄纱",
        "shoes": "银白珍珠平底鞋，细银扣，月光光泽",
        "acc": "银白珍珠手镜，青瓷柄、月牙装饰",
        "ref_head": PARTS / "单独的日系动漫发饰素材_奶油白蝴蝶结发夹带珍珠和樱花装饰_日_2026-12-09T07-41-19.png",
        "ref_dress": PARTS / "单独的日系软萌Lolita连衣裙素材_樱花粉与奶油白配色_蕾_2026-12-09T07-39-05.png",
        "ref_shoes": PARTS / "单独的日系动漫少女鞋子素材_奶油白珍珠玛丽珍鞋_樱花粉蝴蝶结_2026-12-09T07-39-35.png",
        "ref_acc": PARTS / "单独的日系动漫珍珠蝴蝶结耳坠素材_樱花粉与奶白色_精致小巧__2026-12-09T07-39-56.png",
    },
    "castle": {
        "name": "城堡风",
        "base": HANDOVER / "底模" / "底模_炫彩甜酷_紫发.png",
        "style": "粉紫蓝虹彩、水晶、珍珠、冷金、城堡梦境、鲸鱼、独角兽",
        "head": "虹彩水晶小皇冠，珍珠、星月、冷金",
        "dress": "粉紫蓝虹彩城堡礼服，水晶、珍珠、冷金刺绣、层叠裙摆",
        "shoes": "虹彩水晶高跟小鞋，珍珠、冷金扣",
        "acc": "水晶独角兽权杖，虹彩光、珍珠、冷金",
        "ref_head": PARTS / "单独的日系动漫发饰素材_奶油白蝴蝶结发夹带珍珠和樱花装饰_日_2026-12-09T07-41-19.png",
        "ref_dress": PARTS / "单独的日系软萌Lolita连衣裙素材_樱花粉与奶油白配色_蕾_2026-12-09T07-39-05.png",
        "ref_shoes": PARTS / "单独的日系动漫少女鞋子素材_奶油白珍珠玛丽珍鞋_樱花粉蝴蝶结_2026-12-09T07-39-35.png",
        "ref_acc": PARTS / "单独的日系动漫珍珠蝴蝶结耳坠素材_樱花粉与奶白色_精致小巧__2026-12-09T07-39-56.png",
    },
}


def data_uri(path, max_width=1024):
    image = Image.open(path).convert("RGB")
    if image.width > max_width:
        image.thumbnail((max_width, max_width), Image.LANCZOS)
    buffer = io.BytesIO()
    image.save(buffer, "JPEG", quality=90)
    return "data:image/jpeg;base64," + base64.b64encode(buffer.getvalue()).decode("ascii")


def request(prompt, size, image_uri=None):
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
            Image.open(io.BytesIO(raw)).convert("RGB").save(path, quality=92)
            print("OK", path.name, path.stat().st_size, flush=True)
            return True
        except Exception as error:
            print("DL_RETRY", path.name, attempt, str(error)[:160], flush=True)
            time.sleep(4)
    return False


def generate(name, prompt, size, ref):
    path = OUT / f"{name}.jpg"
    if path.exists():
        print("SKIP", name, flush=True)
        return
    uri = data_uri(ref) if ref else None
    for attempt in range(4):
        try:
            url = request(prompt, size, uri)
            if download(url, path):
                return
        except Exception as error:
            print("RETRY", name, attempt, str(error)[:180], flush=True)
            time.sleep(5)


if __name__ == "__main__":
    if not os.environ.get("ARK_API_KEY"):
        raise SystemExit("ARK_API_KEY missing")
    for key, theme in THEMES.items():
        folder = OUT / key
        folder.mkdir(parents=True, exist_ok=True)
        for slot, desc, ref_key in [
            ("head", theme["head"], "ref_head"),
            ("dress", theme["dress"], "ref_dress"),
            ("shoes", theme["shoes"], "ref_shoes"),
            ("acc", theme["acc"], "ref_acc"),
        ]:
            prompt = (
                STYLE
                + f"主题：{theme['name']}。风格：{theme['style']}。"
                + f"单品：{desc}。"
                + "纯黑背景 #000000，单品完整居中，商品卡展示，"
                + "不要人物、不要身体、不要手、不要衣架、不要文字、水印。"
            )
            generate(f"{key}/{slot}", prompt, "1024x1024", theme[ref_key])
        overall = (
            STYLE
            + f"主题：{theme['name']}。风格：{theme['style']}。"
            + f"让参考图里的少女穿上一整套：头饰是{theme['head']}；"
            + f"裙子是{theme['dress']}；鞋子是{theme['shoes']}；配饰是{theme['acc']}。"
            + "保持参考图的脸、发型轮廓、姿势和身高比例。正面站姿，全身完整居中。"
            + "衣服真实穿在身上，有褶皱、阴影、垂坠感，不要拼贴感。"
            + "主题背景，柔和梦幻，1024×1536 竖版。"
        )
        generate(f"{key}/overall", overall, "1024x1536", theme["base"])
