import zipfile,glob,tomllib,sys,os
# mods que se declaram so de cliente: dependencia do minecraft/neoforge com side=CLIENT ou displayTest/ clientSideOnly
for j in sorted(glob.glob(sys.argv[1]+'/*.jar')):
    try:
        z=zipfile.ZipFile(j); t=tomllib.loads(z.read('META-INF/neoforge.mods.toml').decode('utf8','replace'))
    except Exception as e:
        print('??',os.path.basename(j),type(e).__name__); continue
    ids=[m.get('modId') for m in t.get('mods',[])]
    deps=t.get('dependencies',{}); s={d.get('side','BOTH').upper() for i in ids for d in (deps.get(i) or []) if isinstance(d,dict) and d.get('modId') in('minecraft','neoforge')}
    if t.get('clientSideOnly') or s=={'CLIENT'}: print('CLIENTE',os.path.basename(j),ids)
