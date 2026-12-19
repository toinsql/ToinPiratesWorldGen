"""Offline 3-D contact sheets of installed Minecraft structure templates. No mod code is run."""
from pathlib import Path
from collections import Counter, defaultdict
import gzip, hashlib, io, json, re, struct, sys, zipfile, zlib
import numpy as np
from PIL import Image, ImageColor

ROOT = Path(__file__).resolve().parents[1]
sys.path.insert(0,str(ROOT/"build/qa-nbt"))
import nbtlib as nb

OUT = Path("F:/Minecraft/PiratesWorldGen/smp-qa/estruturas")
COLORS = {
    "leaves|moss|grass_block|vine|fern|sapling|bamboo|wheat":"659449",
    "lantern|torch|gold|light|hay":"ffcd56", "water|blue|prismarine":"428bb0",
    "lava|red_|poppy|crimson|brick[s]$":"aa4939", "sand|birch|end_stone":"ded09c",
    "white|snow|quartz|calcite|bone":"eee9df", "dark_oak|spruce|mud":"68452e",
    "wood|oak|fence|barrel|chest|ladder|plank|log|door|dirt":"ad8051",
    "jigsaw|structure_block":"ef49be","black|deepslate|obsidian|basalt":"443e4c",
    "stone|gravel|andesite|cobble":"929292","pink|cherry":"d493a2","copper|orange":"c37647"
}

def color(name):
    for pattern,code in COLORS.items():
        if re.search(pattern,name):
            return ImageColor.getrgb("#"+code)
    return (157,144,127)

def voxels(data):
    # Fast path for millions of standard block records. Nested entity positions
    # or nonstandard tags go through the full parser instead.
    count = data.find(b"\x09\x00\x06blocks\x0a")
    palette = data.find(b"\x09\x00\x07palette\x0a")
    pos = re.findall(rb"\x09\x00\x03pos\x03\x00\x00\x00\x03(.{12})",data,re.S)
    states = re.findall(rb"\x03\x00\x05state(.{4})",data,re.S)
    if count>=0 and palette>=0 and len(pos)==len(states)==struct.unpack_from(">i",data,count+10)[0]:
        buf=io.BytesIO(data)
        buf.seek(palette+10)
        pal=nb.List.parse(buf)
        xyz=np.frombuffer(b"".join(pos),">i4").reshape(-1,3).astype(np.int32)
        ids=np.frombuffer(b"".join(states),">i4")
    else:
        obj=nb.File.parse(io.BytesIO(data))
        pal=obj["palette"] if "palette" in obj else obj["palettes"][0]
        xyz=np.array([v["pos"] for v in obj["blocks"]],dtype=np.int32).reshape(-1,3)
        ids=np.array([v["state"] for v in obj["blocks"]],dtype=np.int32)
    names=[str(v["Name"] if "Name" in v else v["id"]).split(":")[-1] for v in pal]
    keep=np.array([v not in ("air","cave_air","void_air","structure_void","light") for v in names],bool)[ids]
    rgb=np.array([color(v) for v in names],np.uint8)
    return xyz[keep],rgb[ids[keep]],names

def render(xyz,rgb):
    card=Image.new("RGB",(448,202),"#182230")
    for view,sign in enumerate((1,-1)):
        x,y,z=xyz.T
        x,z=x*sign,z*sign
        u=2*(x-z)
        v=x+z-2*y
        w,h=int(u.max()-u.min()+4),int(v.max()-v.min()+4)
        if w*h>16000000: raise ValueError("oversize")
        # Depth buffer per pixel. Top and side faces have different lighting.
        u,v=u-u.min(),v-v.min()
        depth=(x+y+z).astype(np.int64)
        order=((depth-depth.min()+1)*len(x)+np.arange(len(x)))*3
        buf=np.zeros((h,w),np.int64)
        for dy,cols in enumerate(((1,2),(0,1,2,3),(0,1,2,3),(1,2))):
            for dx in cols:
                face=0 if dy==0 or (dy==1 and dx in (1,2)) else 1 if dx<2 else 2
                np.maximum.at(buf,(v+dy,u+dx),order+face)
        a=np.full((h,w,3),[24,34,48],np.uint8)
        mask=buf>0
        hit=buf[mask]
        a[mask]=rgb[(hit//3)%len(x)]*np.array([1,.78,.56])[hit%3,None]
        scale=min(216/w,196/h)
        pic=Image.fromarray(a).resize((max(1,round(w*scale)),max(1,round(h*scale))),
                Image.Resampling.NEAREST if scale>=1 else Image.Resampling.LANCZOS)
        card.paste(pic,(view*224+(224-pic.width)//2,(202-pic.height)//2))
    return card

def link_structures(rows, definitions, pools):
    """Resolve possible jigsaw branches. This describes choices, never a guaranteed assembly."""
    templates=defaultdict(list)
    for row in rows:
        match=re.fullmatch(r"data/([^/]+)/structure/(.+)\.nbt",row["path"])
        if match:
            templates[":".join(match.groups())].append(row)
    for entry in definitions:
        pending=[entry["pool"]] if entry.get("pool") else []
        visited=set()
        unresolved=set()
        pieces=set()
        while pending:
            name=pending.pop()
            if name in visited or name in ("minecraft:empty","empty"): continue
            visited.add(name)
            if name not in pools:
                unresolved.add(name)
                continue
            for pool in pools[name]:
                pending.append(pool.get("fallback","minecraft:empty"))
                for key in re.findall(r'"location":\s*"([^"]+)"',json.dumps(pool.get("elements",[]))):
                    if key not in templates: unresolved.add(key)
                    if key in pieces: continue
                    pieces.add(key)
                    for row in templates[key]:
                        row.setdefault("parents",[]).append(entry["id"])
                        pending.extend(row.get("pools",[]))
        entry.update(pieces=sorted(pieces),unresolved=sorted(unresolved))

def private_models():
    """Keep imported, filtered views separate from the census of installed JARs."""
    path=ROOT/"run/config/tpirateswg/smp-structures/salmoura.nbt"
    if not path.is_file():
        return
    for name,m in nb.load(path).items():
        w,h,l=map(int,m["size"])
        names=[str(item["Name"]).split(":")[-1] for item in m["palette"]]
        ids=np.asarray(m["states"],dtype=int)
        keep=np.array([v not in ("air","cave_air","void_air","structure_void","light") for v in names])[ids]
        p=np.asarray(m["pos"],dtype=int)[keep]
        if not len(p): continue
        xyz=np.stack([p%w,p//w//l,p//w%l],axis=1)
        rgb=np.array([color(v) for v in names],np.uint8)[ids[keep]]
        model=io.BytesIO()
        m.write(model)
        sha=hashlib.sha256(model.getvalue()).hexdigest()
        if not (OUT/(sha+".png")).exists():
            render(xyz,rgb).save(OUT/(sha+".png"))
        source={"shire":"Shadow95 · Hobbit Village","hill_village":"Lios Hobbit Hill Village","coliseum":"IndigoFox947 · Bloxelizer"}.get(name,"")
        yield dict(mod="Salmoura · biblioteca privada "+source,path=path.name+"/"+name,
                   size=(np.ptp(xyz,axis=0)+1).tolist(),blocks=len(p),sha=sha,img=sha+".png",private=True)


def write_index(rows):
    rows=rows+list(private_models())
    pack=OUT/"structure-pack.json"
    if pack.is_file():
        rows+=json.loads(pack.read_text("utf8"))["rows"]
    html=Path(__file__).with_suffix(".html").read_text("utf8")
    (OUT/"index.html").write_text(html.replace("/*DATA*/",json.dumps(rows).replace("<","\\u003c")),"utf8")


def main():
    if sys.argv[1:]==["--index-only"]:
        write_index(json.loads((OUT/"catalogo.json").read_text("utf8"))["rows"])
        return
    OUT.mkdir(parents=True,exist_ok=True)
    rows=[]
    structures=[]
    files=sorted((ROOT/"run/mods").glob("*.jar"))
    pools=defaultdict(list)
    seen={}
    previous=OUT/"catalogo.json"
    if previous.exists():
        for row in json.loads(previous.read_text("utf8"))["rows"]:
            if "img" in row and (OUT/row["img"]).is_file():
                seen[row["sha"]]={k:row[k] for k in ("sha","img","blocks","jigsaw","size")}
    for file in files:
        with zipfile.ZipFile(file) as jar:
            for key in sorted(jar.namelist()):
                match=re.fullmatch(r"data/([^/]+)/worldgen/(structure|template_pool)/(.+)\.json",key)
                if match:
                    ns,kind,path=match.groups()
                    rid=ns+":"+path
                    try:
                        raw=jar.read(key).decode("utf-8-sig")
                        obj=json.loads(re.sub(r"(?m)^\s*//[^\n]*","",raw))
                    except (ValueError, UnicodeError):
                        obj={"type":"revisar JSON"}
                    if kind=="template_pool":
                        pools[rid].append(obj)
                    else:
                        structures.append(dict(id=rid,mod=file.name,path=key,type=obj.get("type"),pool=obj.get("start_pool")))
                if not re.search(r"/structures?/.+\.nbt$",key): continue
                row=dict(mod=file.name,path=key)
                rows.append(row)
                try:
                    raw=jar.read(key)
                    try:
                        data=gzip.decompress(raw) if raw[:2]==b"\x1f\x8b" else raw
                    except EOFError:
                        # Only preview BWG templates with missing gzip trailers.
                        data=zlib.decompressobj(31).decompress(raw)
                        row["warning"]="Gzip incompleto · só para inspeção"
                    sha=hashlib.sha256(data).hexdigest()
                    links=set()
                    for field in re.finditer(rb"\x08\x00\x04pool(..)",data,re.S):
                        size=int.from_bytes(field[1],"big")
                        name=data[field.end():field.end()+size].decode("ascii",errors="ignore")
                        if re.fullmatch("[a-z0-9_.-]+:[a-z0-9_./-]+",name) and name!="minecraft:empty":
                            links.add(name)
                    if links: row["pools"]=sorted(links)
                    if sha not in seen:
                        xyz,rgb,names=voxels(data)
                        size=(np.ptp(xyz,axis=0)+1).tolist() if len(xyz) else []
                        meta=dict(sha=sha,size=size,blocks=len(xyz),jigsaw="jigsaw" in names)
                        if len(xyz):
                            render(xyz,rgb).save(OUT/(sha+".png"),compress_level=1)
                            meta["img"]=sha+".png"
                        else: meta["error"]="Sem blocos visíveis"
                        seen[sha]=meta
                    row.update(seen[sha])
                except Exception as e:
                    row["error"]=str(e)[:120]

    link_structures(rows,structures,pools)
    (OUT/"catalogo.json").write_text(json.dumps(dict(jars=[p.name for p in files],structures=structures,rows=rows),ensure_ascii=False),"utf8")
    print(len(files),len(structures),len(rows),len(seen),Counter(r.get("error","ok") for r in rows),flush=True)
    write_index(rows)

if __name__=="__main__": main()
