import base64
import io
import json
import os
import time
import urllib.request
from pathlib import Path

from PIL import Image

ROOT = Path(r"C:\Users\Lenovo\Documents\deepseek-harness\default-workspace")
PROMPTS = ROOT / "server" / "giftwall" / "prompts-24.json"
OUT = ROOT / "assets" / "giftwall_samples"
OUT.mkdir(parents=True, exist_ok=True)

API = "https://ark.cn-beijing.volces.com/api/v3/images/generations"
MODEL = "doubao-seedream-5-0-flash-260915"

# One per rarity, spread across styles.
PICK = ["clover", "strawberrycake", "moonshell", "starnecklace", "auroraunicorn"]


def normalize(raw, path):
    image = raw.convert("RGBA")
    box = image.getchannel("A").getbbox()
    if box:
        image = image.crop(box)
    scale = min(440 / image.width, 440 / image.height, 1.0)
    if scale < 1:
        image = image.resize(
            (round(image.width * scale), round(image.height * scale)),
            Image.LANCZOS,
        )
    canvas = Image.new("RGBA", (512, 512), (0, 0, 0, 0))
    canvas.alpha_composite(image, ((512 - image.width) // 2, (512 - image.height) // 2))
    canvas.save(path, "PNG")


def main():
    data = json.loads(PROMPTS.read_text(encoding="utf-8"))
    by_id = {item["id"]: item for item in data["items"]}
    key = os.environ.get("ARK_API_KEY", "")
    if not key:
        raise SystemExit("ARK_API_KEY missing")
    ref_buf = io.BytesIO()
    Image.new("RGBA", (1024, 1024), (0, 0, 0, 0)).save(ref_buf, "PNG")
    ref_uri = "data:image/png;base64," + base64.b64encode(ref_buf.getvalue()).decode("ascii")
    for item_id in PICK:
        item = by_id[item_id]
        payload = {
            "model": MODEL,
            "prompt": item["prompt"] + "\n不要：" + data.get("negative", ""),
            "image": ref_uri,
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
                        "Authorization": "Bearer " + key,
                        "Content-Type": "application/json",
                    },
                    method="POST",
                )
                with urllib.request.urlopen(req, timeout=240) as response:
                    body = json.loads(response.read().decode())
                raw = Image.open(io.BytesIO(base64.b64decode(body["data"][0]["b64_json"])))
                path = OUT / f"{item_id}.png"
                normalize(raw, path)
                print("OK", item_id, item["rarity"], path.stat().st_size, flush=True)
                break
            except Exception as error:
                print("RETRY", item_id, attempt, str(error)[:200], flush=True)
                time.sleep(5)
        else:
            print("FAILED", item_id, flush=True)


if __name__ == "__main__":
    main()

