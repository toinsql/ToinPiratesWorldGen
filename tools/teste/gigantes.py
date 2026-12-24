import zipfile,glob,io,os,gzip
R=[]
def scan(z,name):
    for n in z.namelist():
        if n.endswith('.nbt') and '/structure' in n:
            b=z.read(n)
            try: r=gzip.decompress(b) if b[:2]==b'\x1f\x8b' else b
            except Exception: continue
            R.append((r.count(b'\x03\x00\x05state'),len(r),name,n))
        elif n.endswith('.jar'):
            try: scan(zipfile.ZipFile(io.BytesIO(z.read(n))),name)
            except Exception: pass
for j in sorted(glob.glob('F:/Minecraft/PiratesWorldGen/tmp-principal/real/mods/*.jar')):
    try: scan(zipfile.ZipFile(j),os.path.basename(j)[:24])
    except Exception as e: print(j,e)
R.sort(reverse=True)
for r in R[:22]: print(r)
print(sum(r[0]>100000 for r in R),len(R))
