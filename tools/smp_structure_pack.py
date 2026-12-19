"""Incremental offline structure previews. The author's folder is always read-only."""
from pathlib import Path
import argparse
import gzip
import hashlib
import io
import json
import sys
import zlib
import zipfile

SOURCE=Path("F:/Structure Pack")
OUT=Path("F:/Minecraft/PiratesWorldGen/smp-qa/estruturas")
INDEX=OUT/"structure-pack.json"
EXT={".bp",".schem",".schematic",".nbt",".litematic",".mcworld",".zip",".rar",".7z",".mcstructure"}
VERSION=1


def inventory():
    if not SOURCE.is_dir():
        raise FileNotFoundError(SOURCE)
    records={}
    for file in SOURCE.rglob("*"):
        if not file.is_file() or not file.resolve().is_relative_to(SOURCE.resolve()):
            continue
        if file.suffix.lower() not in EXT and file.name!="level.dat":
            continue
        rel=file.relative_to(SOURCE).as_posix()
        stat=file.stat()
        records[rel]=[stat.st_size,stat.st_mtime_ns]
        if file.name=="level.dat":
            for region in sorted((file.parent/"region").glob("*.mca")):
                info=region.stat()
                records[rel].append([region.name,info.st_size,info.st_mtime_ns])
    return records


def changes():
    files=inventory()
    past=json.loads(INDEX.read_text("utf8")) if INDEX.exists() else {}
    old=past.get("files",{}) if past.get("version")==VERSION else {}
    modified=[k for k in files if files[k]!=old.get(k)]
    return files,past,modified,old.keys()-files.keys()


def reminder():
    try:
        files,past,modified,removed=changes()
        print(SOURCE,len(files),"itens · novos ou modificados",len(modified),"· removidos",len(removed))
        for name in modified[:8]: print("  +",name)
        if modified or removed: print("Atualizar agora com python tools/smp_structure_pack.py")
        print("Conferir Structure Pack · último lote e o acervo inteiro em",OUT/"index.html")
    except (OSError,ValueError) as e:
        print("Verificar biblioteca do autor",SOURCE,e)


def unpack(words,n,count,padded=False):
    bits=max(4 if padded else 2,(count-1).bit_length())
    if count==1:return np.zeros(n,np.int32)
    words=np.asarray(words,np.uint64)
    if n>16000000:raise ValueError("Região muito grande")
    i=np.arange(n,dtype=np.uint64)
    if padded:
        step=64//bits
        return (words[i//step]>>((i%step)*bits))&((1<<bits)-1)
    words=np.append(words,np.uint64(0))
    s=i*bits
    return ((words[s//64]>>(s%64))|(words[s//64+1]<<(64-s%64)))&((1<<bits)-1)


def layer(ids,names,w,l,origin=(0,0,0),sign=(1,1,1)):
    keep=np.array([s not in ('air','cave_air','void_air','structure_void','light') for s in names])
    palette=np.array([color(s) for s in names],np.uint8)
    p=np.flatnonzero(keep[ids])
    if p.size>2500000:raise ValueError("Mais de 2,5 milhões de blocos visíveis")
    xyz=np.column_stack((p%w,p//(w*l),p//w%l)).astype(np.int32)
    return xyz*np.array(sign,np.int32)+np.array(origin,np.int32),palette[ids[p]]


def vector(v):
    return tuple(int(v[k]) for k in "xyz")


def layers(root):
    if 'BlockRegion' in root:
        for s in root["BlockRegion"]:
            states=s["BlockStates"]
            pal=[str(v["Name"]).split(":")[-1] for v in states["palette"]]
            yield layer(unpack(states.get("data",[]),4096,len(pal),True),pal,16,16,
                        tuple(int(s[k])*16 for k in "XYZ"))
    elif 'Regions' in root:
        for s in root['Regions'].values():
            size=vector(s['Size'])
            w,h,l=map(abs,size)
            pal=[str(v["Name"]).split(":")[-1] for v in s["BlockStatePalette"]]
            origin=tuple(min(pos,pos+d+1) if d<0 else pos for pos,d in zip(vector(s['Position']),size))
            yield layer(unpack(s['BlockStates'],w*h*l,len(pal)),pal,w,l,origin)
    else:
        s=root.get("Schematic",root)
        w,h,l=[int(s[k]) for k in ("Width","Height","Length")]
        if "Palette" in s or isinstance(s["Blocks"],dict):
            group=s if "Palette" in s else s["Blocks"]
            names=[""]*len(group["Palette"])
            for name,idx in group["Palette"].items():
                names[int(idx)]=name.split("[")[0].split(":")[-1]
            data=np.asarray(group["Data"] if 'Palette' not in s else s["BlockData"]).view(np.uint8)
            if data.max()<128:
                ids=data
            else:
                if len(data)>38000000:raise ValueError("VarInts grandes demais")
                end=np.flatnonzero(data<128)
                start=np.empty_like(end)
                start[0]=0
                start[1:]=end[:-1]+1
                ids=(data[start]&127).astype(np.int32)
                for n in range(1,int((end-start).max())+1):
                    if n>=5:raise ValueError("VarInt inválido")
                    at=np.flatnonzero(end-start>=n)
                    ids[at]|=(data[start[at]+n]&127).astype(np.int32)<<(7*n)
        else:
            names=["legacy_"+str(i) for i in range(256)]
            for i,k in {0:"air",1:"stone",2:"grass_block",3:"dirt",4:"cobblestone",5:"planks",8:"water",9:"water",12:"sand",17:"oak_log",18:"leaves",20:"glass",24:"sandstone",45:"brick",53:"oak_stairs",89:"lightstone",98:"stone_bricks",155:"quartz",161:"leaves",162:"oak_log"}.items():
                names[i]=k
            ids=np.asarray(s["Blocks"]).view(np.uint8)
        if len(ids)!=w*h*l:raise ValueError("Dimensões incompatíveis")
        yield layer(ids,names,w,l)


def read_shape(raw,ext):
    if ext==".bp":
        pos=8+int.from_bytes(raw[4:8],"big")
        pos+=4+int.from_bytes(raw[pos:pos+4],"big")
        raw=raw[pos+4:]
    if raw.startswith(b"\x1f\x8b"):
        with gzip.GzipFile(fileobj=io.BytesIO(raw)) as stream:
            raw=stream.read(160000001)
    if len(raw)>160000000:raise ValueError("NBT acima de 160 MB")
    if ext==".nbt" and b"\x09\x00\x06blocks" in raw:
        return voxels(raw)[:2]
    parts=list(layers(nb.File.parse(io.BytesIO(raw))))
    return tuple(np.concatenate(col) for col in zip(*parts))


def large_sponge(raw,row):
    # Sponge v2 with one-byte palette indices. Reduce eight cells per axis while
    # reading individual planes. The largest current file expands to over 2 GB.
    with gzip.GzipFile(fileobj=io.BytesIO(raw)) as stream:
        header=stream.peek(1024)
        def number(key):
            pos=header.index(key)+len(key)
            return int.from_bytes(header[pos:pos+2],"big")
        w,h,l=(number(k) for k in (b"Width",b"Height",b"Length"))
        pos=header.index(b"\x0a\x00\x07Palette")+10
        pal=nb.Compound.parse(io.BytesIO(header[pos:]))
        start=header.index(b"\x07\x00\x09BlockData")+12
        if (len(pal)>128 or pal.get("minecraft:air")!=0 or w%8 or l%8 or w*l>5000000
                or w*l*h!=int.from_bytes(header[start:start+4],"big") or h>768):
            raise ValueError("Revisar volume ou paleta")
        stream.read(start+4)
        names=[""]*len(pal)
        for k,i in pal.items():names[int(i)]=k.split("[")[0].split(":")[-1]
        vox=np.zeros(((h+7)//8,l//8,w//8),np.uint8)
        visible=0
        for y in range(h):
            plane=np.frombuffer(stream.read(w*l),np.uint8).reshape(l,w)
            visible+=int(np.count_nonzero(plane))
            if plane.any():
                tile=plane.reshape(l//8,8,w//8,8).max(axis=(1,3))
                np.maximum(vox[y//8],tile,out=vox[y//8])
        row.update(size=[w,h,l],blocks=visible,warning="Prévia reduzida 1:8 · dimensões do arquivo")
        return layer(vox.ravel(),names,w//8,l//8)


def sample_world(file,row):
    # Never load a game or touch its lock. Read terrain sections around the spawn only.
    meta=nb.load(file)["Data"]
    cx,cy,cz=(int(meta.get("Spawn"+k,0)) for k in "XYZ")
    parts=[]
    for path in (file.parent/"region").glob("r.*.*.mca"):
        rx,rz=map(int,path.name.split(".")[1:3])
        if abs(rx*512+256-cx)>400 or abs(rz*512+256-cz)>400:continue
        with path.open("rb") as stream:
            header=stream.read(4096)
            for i in range(1024):
                x,z=rx*512+i%32*16,rz*512+i//32*16
                if abs(x-cx)>112 or abs(z-cz)>112:continue
                off=int.from_bytes(header[i*4:i*4+3],"big")*4096
                if not off:continue
                stream.seek(off)
                n=int.from_bytes(stream.read(4),"big")
                if stream.read(1)!=b"\x02" or n>2000000:continue
                raw=zlib.decompressobj().decompress(stream.read(n-1),12000000)
                chunk=nb.File.parse(io.BytesIO(raw))
                for section in chunk.get("sections",[]):
                    y=int(section["Y"])*16
                    states=section.get("block_states")
                    if not states or y<cy-16:continue
                    names=[str(v["Name"]).split(":")[-1] for v in states["palette"]]
                    if len(names)<2:continue
                    ids=unpack(states["data"],4096,len(names),True)
                    xyz,rgb=layer(ids,names,16,16,(x,y,z))
                    above=xyz[:,1]>=cy
                    if above.any():parts.append((xyz[above],rgb[above]))
    if not parts:raise ValueError("Sem blocos no recorte de spawn")
    row["warning"]="Mundo Java · amostra do spawn e acima · conferir restante"
    return tuple(np.concatenate(col) for col in zip(*parts))


def varint(buf,p):
    value=0
    for shift in range(0,64,7):
        b=buf[p]
        p+=1
        value|=(b&127)<<shift
        if b<128:return value,p
    raise ValueError("varint")


def level_block(data,handle):
    off,i=varint(handle,0)
    size,_=varint(handle,i)
    blob=data[off:off+size]
    kind=data[off+size]
    if not kind:return blob
    if kind not in (2,4):raise ValueError("Compressão Bedrock")
    return zlib.decompressobj(-15 if kind==4 else 15).decompress(blob,16000000)


def entries(block):
    i,key=0,b''
    end=len(block)-4*(1+int.from_bytes(block[-4:],"little"))
    while i<end:
        prefix,i=varint(block,i)
        extra,i=varint(block,i)
        amount,i=varint(block,i)
        key=key[:prefix]+block[i:i+extra]
        i+=extra
        yield key,block[i:i+amount]
        i+=amount


def subchunks(data):
    footer=data[-48:]
    _,i=varint(footer,0)
    _,i=varint(footer,i)
    for _,handle in entries(level_block(data,footer[i:])):
        for key,v in entries(level_block(data,handle)):
            if len(key)==18 and key[8]==47 and key[-8]==1:
                yield int.from_bytes(key[:4],"little",signed=True),int.from_bytes(key[4:8],"little",signed=True),int.from_bytes(key[9:10],"little",signed=True),v

def bedrock(raw,row):
    # Read a static Bedrock snapshot, never execute its packs or open the database.
    parts=[]
    with zipfile.ZipFile(io.BytesIO(raw)) as world:
        tables=[f for f in world.infolist() if f.filename.startswith("db/") and f.filename.endswith(".ldb")]
        if len(tables)!=1 or tables[0].file_size>8000000 or any(
                f.file_size for f in world.infolist() if f.filename.endswith(".log")):
            raise ValueError("Revisar instantâneo Bedrock com múltiplas tabelas ou diário")
        for x,z,y,v in subchunks(world.read(tables[0])):
            if v[0]!=9 or not v[1] or v[3]&1:raise ValueError("Formato Bedrock")
            bits=v[3]>>1
            if bits==0:continue
            step=32//bits
            size=(4096+step-1)//step
            words=np.frombuffer(v,dtype="<u4",count=size,offset=4)
            stream=io.BytesIO(v[4+4*size:])
            count=int.from_bytes(stream.read(4),"little")
            if count>4096:raise ValueError("Paleta Bedrock")
            pal=[str(nb.File.parse(stream,byteorder='little')["name"]).split(":")[-1] for _ in range(count)]
            idx=np.arange(4096,dtype=np.uint32)
            ids=(words[idx//step]>>((idx%step)*bits))&((1<<bits)-1)
            ids=ids.reshape(16,16,16).transpose(2,1,0).ravel()
            xyz,rgb=layer(ids,pal,16,16,(x*16,y*16,z*16))
            # Discard the standard four-layer superflat base for the overview.
            above=xyz[:,1]>-61
            if above.any():parts.append((xyz[above],rgb[above]))
    if not parts:raise ValueError("Sem blocos visíveis Bedrock")
    row['warning']="Bedrock · amostra da primeira camada de blocos acima do piso plano"
    return tuple(np.concatenate(col) for col in zip(*parts))


def inspect(path,stamp,cache):
    file=SOURCE/path
    row=dict(mod="Structure Pack",pack=True,path=path)
    try:
        if file.name!='level.dat' and file.suffix.lower() not in ('.schem','.schematic','.litematic','.bp','.nbt','.mcworld'):
            row["error"]="Mundo ou pacote · revisar como dados em separado"
            return row
        if stamp[0]>64000000:raise ValueError("Arquivo maior que 64 MB")
        raw=file.read_bytes()
        sha=hashlib.sha256(raw).hexdigest()
        if file.name=="level.dat":
            sha=hashlib.sha256(raw+str(stamp).encode()).hexdigest()
        row["sha"]=sha
        if sha in cache:
            return dict(cache[sha],path=path)
        if file.name=="level.dat":
            xyz,rgb=sample_world(file,row)
        elif file.suffix.lower()==".mcworld":
            xyz,rgb=bedrock(raw,row)
        elif file.suffix.lower()==".schem" and raw[:2]==b"\x1f\x8b" and int.from_bytes(raw[-4:],"little")>160000000:
            xyz,rgb=large_sponge(raw,row)
        else:
            xyz,rgb=read_shape(raw,file.suffix.lower())
        if not len(xyz):raise ValueError("Sem geometria visível")
        size=(np.ptp(xyz,axis=0)+1).tolist()
        if "size" not in row:row.update(blocks=len(xyz),size=size)
        image=sha+'.png'
        render(xyz,rgb).save(OUT/image)
        row['img']=image
        cache[sha]=row
    except Exception as e:
        row["error"]=f"{type(e).__name__} · {str(e)[:100]}"
    return row


def build(force):
    files,past,modified,removed=changes()
    OUT.mkdir(parents=True,exist_ok=True)
    old={r['path']:r for r in past.get('rows',[]) if r.get('img') and (OUT/r['img']).is_file()}
    if force or past.get("version")!=VERSION:old={}
    cache={r['sha']:r for r in old.values()}
    rows=[]
    latest=set(modified or past.get("latest",[])).intersection(files)
    for path,stamp in sorted(files.items()):
        row=old.get(path)
        if not row or path in modified:
            row=inspect(path,stamp,cache)
        rows.append(dict(row,recent=path in latest,mtime=stamp[1]//1000000))
        if row.get('error'):print(path,row['error'],flush=True)
    tmp=INDEX.with_suffix('.json.tmp')
    tmp.write_text(json.dumps(dict(version=VERSION,files=files,rows=rows,latest=sorted(latest)),ensure_ascii=False),'utf8')
    tmp.replace(INDEX)
    catalog=OUT/'catalogo.json'
    write_index(json.loads(catalog.read_text('utf8'))['rows'] if catalog.exists() else [])
    print(len(rows),"itens,",sum('img' in r for r in rows),"com prévia,",len(modified),"alterados,",len(removed),"removidos")


if __name__=='__main__':
    sys.stdout.reconfigure(encoding='utf8')
    from smp_structure_views import np,nb,render,voxels,color,write_index
    parser=argparse.ArgumentParser()
    parser.add_argument('--force',action='store_true')
    build(parser.parse_args().force)
