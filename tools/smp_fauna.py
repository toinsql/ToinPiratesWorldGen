"""Save real Studio meshes in the private QA directory while a disposable client runs."""
from pathlib import Path
import base64
import json
import re
import shutil
from urllib.parse import urlencode
from urllib.request import urlopen
from urllib.error import HTTPError, URLError

ROOT = Path(__file__).resolve().parents[1]
OUT = Path("F:/Minecraft/PiratesWorldGen/smp-qa/salmoura/fauna")


def fetch(route, **query):
    with urlopen("http://localhost:25599/api/" + route + "?" + urlencode(query), timeout=12) as response:
        return response.read()


def export():
    models = OUT / "models"
    models.mkdir(parents=True, exist_ok=True)
    for file in ("fauna.html", "models.js"):
        shutil.copyfile(ROOT / "studio" / file, OUT / file)
    html = (OUT / "fauna.html").read_text("utf8")
    priority = re.findall("'([a-z0-9_]+:[a-z0-9_]+)'", html.split("const batch=[")[1].split("]")[0])
    ids = json.loads(fetch("registry/all"))["mobs"]
    index = OUT / "game_entities.js"
    previous = re.findall(r'"([a-z0-9_.-]+:[a-z0-9_./-]+)"', index.read_text("utf8")) if index.exists() else []
    index.write_text("const GAME_ENTITIES = " + json.dumps(sorted(set(previous + ids)), indent=2) + ";", "utf8")
    available = set(json.loads((OUT / "available.js").read_text("utf8").split("=", 1)[1].rstrip(";"))) if (OUT / "available.js").exists() else set()
    errors = {}
    for key in dict.fromkeys(priority + sorted(ids)):
        if key not in ids or not re.fullmatch(r"[a-z0-9_.-]+:[a-z0-9_.-]+", key):
            continue
        target = models / (key.replace(":", "_") + ".js")
        try:
            data = json.loads(fetch("model/entity", id=key))
            textures = {}
            for name in sorted({face["texture"] for face in data["faces"]}):
                raw = fetch("model/texture", id=name)
                if not raw.startswith(b"\x89PNG"):
                    raise ValueError(name)
                textures[name] = "data:image/png;base64," + base64.b64encode(raw).decode()
            target.write_text("Object.assign(window.faunaTextures," + json.dumps(textures)
                              + ");window.cachedFauna[" + json.dumps(key) + "]="
                              + json.dumps(data, separators=(",", ":")) + ";", "utf8")
            available.add(key)
            (OUT / "available.js").write_text("window.available=" + json.dumps(sorted(available)) + ";", "utf8")
            print(key, len(data["faces"]), flush=True)
        except HTTPError as error:
            errors[key] = error.read().decode(errors="replace")
        except (ValueError, KeyError) as error:
            errors[key] = str(error)
        except (TimeoutError, URLError, ConnectionError) as error:
            errors[key] = str(error)
            break
    (OUT / "errors.json").write_text(json.dumps(errors, indent=2), "utf8")


if __name__ == "__main__":
    export()
