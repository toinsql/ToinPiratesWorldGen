"""Remove superseded QA screenshots of reviewed views. Dry run by default."""
from pathlib import Path
from collections import defaultdict
import argparse
import hashlib
import json
import re
from PIL import Image
from smp_gallery import ROOT, OUT, build, write_atomic

def digest(p):
    with p.open("rb") as stream:
        return hashlib.file_digest(stream, "sha256").hexdigest()

def plan(run, ids):
    old = defaultdict(list)
    bases = [ROOT/"build", OUT/"salmoura"]
    for base in bases:
        for parent in base.glob("mqdk-client-*"):
            if parent.resolve().parent != base.resolve():
                continue
            info = parent/"island-changes.json"
            if not info.is_file():
                continue
            data = json.loads(info.read_text("utf-8-sig"))
            shots = parent/"leve/screenshots"
            if shots.resolve() != parent.resolve()/"leve/screenshots":
                continue
            for file in shots.glob("qa-*.png"):
                m = re.fullmatch(r"qa-\d+-\d+-([a-z_]+)-([\w-]+)\.png", file.name)
                if not m or m[1] not in ids or file.resolve() != file.absolute():
                    continue
                old[str(data["seed"]),m[1],m[2]].append(file)
    for key, files in old.items():
        files.sort(key=lambda f:f.name)
        new = files[-1]
        if len(files)<2 or new.parents[2].name != "mqdk-client-"+run:
            continue
        with Image.open(new) as im:
            im.load()
            if im.width < 640 or im.height < 360:
                continue
        for f in files[:-1]:
            if f.parents[2] != new.parents[2] and f.stat().st_mtime < new.stat().st_mtime:
                yield f,new

def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("run")
    parser.add_argument("reviewed",nargs="+")
    parser.add_argument("--apply",action="store_true")
    args = parser.parse_args()
    pairs = list(plan(args.run,args.reviewed))
    print(len(pairs), "superseded PNGs",sum(f.stat().st_size for f,_ in pairs),"bytes")
    if not pairs or not args.apply:
        return
    folder = OUT/"galeria"
    images = folder/"fotos"
    if images.resolve()!=OUT.resolve()/"galeria/fotos":
        raise ValueError(images)
    records = [(f,n,digest(f)) for f,n in pairs]
    with (OUT/"substituicoes-qa.jsonl").open("a",encoding="utf8") as out:
        for f,n,h in records:
            print(json.dumps([str(f),str(n),h]),file=out)
    for f,n,h in records:
        if n.is_file() and digest(f)==h:
            f.unlink()
    build()
    index = (folder/"index.html").read_text("utf8")
    for page in folder.glob("*.html"):
        if page.name=="index.html" or page.is_symlink():
            continue
        html = before = page.read_text("utf8")
        for f,n,h in records:
            if f.name in html or h in html:
                html = re.sub(r"<figure\b(?:(?!</figure>).)*?(?:"+re.escape(f.name)+"|"+h+r")(?:(?!</figure>).)*?</figure>", "",html,flags=re.S)
        if html!=before:
            write_atomic(page,html)
    used = index + "".join(p.read_text("utf8") for p in folder.glob("*.html") if p.name!="index.html")
    for _,_,h in records:
        photo = images/(h+".png")
        if h not in used and photo.is_file() and not photo.is_symlink() and digest(photo)==h:
            photo.unlink()

if __name__=="__main__":
    main()
