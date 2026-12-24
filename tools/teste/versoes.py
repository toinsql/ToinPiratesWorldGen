import zipfile,glob,io,os,gzip,collections,sys,struct
C=collections.defaultdict(collections.Counter)
def ver(b):
    try:
        if b[:2]==b'\x1f\x8b': b=gzip.decompress(b)
        i=b.rfind(b'\x03\x00\x0bDataVersion')
        return struct.unpack('>i',b[i+14:i+18])[0] if i>=0 else 'sem'
    except Exception: return 'erro'
def scan(z,name):
    for n in z.namelist():
        if n.endswith('.nbt') and '/structure' in n: C[ver(z.read(n))][name]+=1
        elif n.endswith('.jar'):
            try: scan(zipfile.ZipFile(io.BytesIO(z.read(n))),name)
            except Exception: pass
for j in sorted(glob.glob('F:/Minecraft/PiratesWorldGen/tmp-principal/real/mods/*.jar')):
    try: scan(zipfile.ZipFile(j),os.path.basename(j)[:26])
    except Exception as e: print(j,e)
for v in sorted(C,key=str): print(v,sum(C[v].values()),dict(C[v].most_common(4)))
