"""Monta e publica o pacote do FLOODBORN.

  python tools/fb_pacote.py montar  <pasta do repositorio>     le a instancia do Prism e escreve downloads.tsv, arquivos/ e manifesto.txt
  python tools/fb_pacote.py publicar <pasta do repositorio>    envia os nossos JARs como anexos e o resto como commit

Mods de outras pessoas nunca sao hospedados: o manifesto aponta para o endereco oficial de cada um, com a assinatura do arquivo.
"""
import hashlib, json, os, pathlib, re, shutil, subprocess, sys, time, tomllib, urllib.parse, urllib.request, zipfile

W = pathlib.Path(__file__).resolve().parent.parent
PRISM = pathlib.Path(os.environ.get('FLOODBORN_INSTANCIA', pathlib.Path.home() / 'AppData/Roaming/PrismLauncher/instances/pirata aiai novo')) / 'minecraft'
REPO = 'toinsql/FLOODBORN'
RAW = f'https://raw.githubusercontent.com/{REPO}/main/arquivos/'
TAG = 'arquivos'
ANEXO = f'https://github.com/{REPO}/releases/download/{TAG}/'
# Saiu do pacote por decisao do autor: o nosso mod faz o papel de cada um.
FORA = {'bountiful', 'extrabounties', 'bountymod', 'noreteams', 'starterkit', 'villagersreborn', 'slimpatch', 'lootbeams', 'kambrik'}
# Do autor, ou com licenca que permite repassar (MIT). Estes vao como anexo.
NOSSOS = {'tpirateswg', 'spmovesets', 'sableseas', 'pirate_maps', 'reel_and_ripple', 'fightingarts', 'cinematic', 'cinematic_delight'}
NAVEGADOR = 'modpack-manifest/1.0'

def sha(b): return hashlib.sha512(b).hexdigest()

def ident(jar):
    with zipfile.ZipFile(jar) as z:
        names = z.namelist()
        t = z.read('META-INF/neoforge.mods.toml').decode('utf8', 'replace') if 'META-INF/neoforge.mods.toml' in names else ''
    m = re.search(r'\[\[mods\]\](.*?)(?=\n\s*\[\[|\Z)', t, re.S)
    m = re.search(r'modId\s*=\s*["\'](\w+)', m.group(1)) if m else None
    return m.group(1) if m else jar.stem

def oficiais(files):
    """Endereco oficial de cada arquivo: o que o Prism guardou, depois a assinatura no Modrinth, depois o numero no CurseForge."""
    index = {}
    for t in (PRISM / 'mods/.index').glob('*.toml'):
        d = tomllib.loads(t.read_text(encoding='utf8')); index[d['filename']] = d
    out, ask = {}, {}
    for rel, (p, h) in files.items():
        d = index.get(p.name, {}).get('download', {}) if rel.startswith('mods/') else {}
        if d.get('mode') == 'url' and d.get('hash') == h: out[rel] = d['url']
        else: ask[h] = rel
    r = urllib.request.Request('https://api.modrinth.com/v2/version_files', data=json.dumps({'hashes': list(ask), 'algorithm': 'sha512'}).encode(), headers={'Content-Type': 'application/json', 'User-Agent': NAVEGADOR})
    got = json.load(urllib.request.urlopen(r, timeout=60)) if ask else {}
    for h, rel in ask.items():
        u = next((f['url'] for f in got.get(h, {}).get('files', []) if f['hashes']['sha512'] == h), None)
        n = os.path.basename(rel); cf = index.get(n, {}).get('update', {}).get('curseforge')
        if not u and cf: i = cf['file-id']; u = f'https://edge.forgecdn.net/files/{i // 1000}/{i % 1000}/{urllib.parse.quote(n)}'
        if u: out[rel] = u
    # Endereco com espaco nao abre em Java.
    return {r: urllib.parse.quote(u, safe="%/:?=&+~',()!$*;@") for r, u in out.items()}

def montar(repo):
    ajuste = repo / 'arquivos'; ajuste.mkdir(parents=True, exist_ok=True)
    files, proprios = {}, {}
    novo = sorted((W / 'build/libs').glob('tpirateswg-*.jar'), key=lambda p: p.stat().st_mtime)[-1]
    port = W.parent / 'spmovesets-port/build/spmovesets-2.1-neoforge-1.21.1.jar'
    fora, ids = [], set()
    for j in sorted((PRISM / 'mods').glob('*.jar')):
        i = ident(j)
        if i.lower() in FORA: fora.append(j.name); continue
        if i == 'tpirateswg': continue
        if i == 'sableseas': continue
        if i in NOSSOS: proprios['mods/' + j.name] = j; ids.add(i)
        else: files['mods/' + j.name] = (j, sha(j.read_bytes()))
    # O Sable Seas do autor muda sempre: vai o arquivo com que o pacote foi testado, nao o da instancia.
    mar = max((W / 'run/mods').glob('Toin-Pirate-Sable-Seas-*.jar'), key=lambda p: [int(n) for n in re.findall(r'\d+', p.stem)])
    proprios['mods/' + mar.name] = mar
    proprios['mods/' + novo.name] = novo; proprios['mods/' + port.name] = port
    for d, only in (('resourcepacks', {'Fluid & Foolish 1.0.1.zip'}), ('shaderpacks', None)):
        for z in sorted((PRISM / d).glob('*.zip')):
            if only is None or z.name in only: files[f'{d}/{z.name}'] = (z, sha(z.read_bytes()))
    url = oficiais(files)
    falta = [r for r in files if r not in url]
    if falta: sys.exit('Sem endereço oficial: ' + ', '.join(falta))
    linhas = [('sempre' if r.startswith('mods/') else 'inicial', h, p.stat().st_size, r, url[r]) for r, (p, h) in files.items()]
    anexos = repo / '.anexos'; shutil.rmtree(anexos, ignore_errors=True); anexos.mkdir()
    for r, p in proprios.items():
        b = p.read_bytes(); h = sha(b); n = re.sub(r'[^A-Za-z0-9.+-]', '.', f'{h[:10]}-{p.name}')
        shutil.copyfile(p, anexos / n); linhas.append(('sempre', h, len(b), r, ANEXO + urllib.parse.quote(n)))
    b = (repo / 'atualizador.jar').read_bytes(); n = f'{sha(b)[:10]}-atualizador.jar'; (anexos / n).write_bytes(b)
    linhas.append(('proprio', sha(b), len(b), 'floodborn/atualizador.jar', ANEXO + n))
    (repo / 'downloads.tsv').write_text(''.join('\t'.join(map(str, l)) + '\n' for l in linhas), encoding='utf8', newline='\n')
    subprocess.run([sys.executable, repo / 'montar.py'], check=True)
    creditos(repo, files, url)
    instancia(repo)
    print(len(files), 'oficiais;', len(proprios) + 1, 'anexos nossos;', 'fora:', fora)

def creditos(repo, files, url):
    index = {}
    for t in (PRISM / 'mods/.index').glob('*.toml'):
        d = tomllib.loads(t.read_text(encoding='utf8')); index[d['filename']] = d
    out = []
    for rel in sorted(files, key=lambda r: index.get(os.path.basename(r), {}).get('name', os.path.basename(r)).lower()):
        n = os.path.basename(rel); d = index.get(n, {}); u = d.get('update', {})
        m = re.search(r'modrinth\.com/data/(\w+)/', url[rel])
        page = f"https://modrinth.com/project/{m.group(1)}" if m else f"https://www.curseforge.com/projects/{u['curseforge']['project-id']}"
        out.append(f"| [{d.get('name', n).replace('|', '/')}]({page}) | `{n}` |")
    head = (repo / 'creditos_nossos.md').read_text(encoding='utf8')
    (repo / 'CREDITOS.md').write_text(head + '\n## Baixados da página oficial\n\n| Nome | Arquivo |\n|---|---|\n' + '\n'.join(out) + '\n', encoding='utf8', newline='\n')

def instancia(repo):
    """Zip que o Prism importa: so a receita do jogo e o atualizador."""
    base = repo / 'instancia'; shutil.copyfile(repo / 'atualizador.jar', base / '.minecraft/floodborn/atualizador.jar')
    with zipfile.ZipFile(repo / '.anexos/FLOODBORN-prism.zip', 'w', zipfile.ZIP_DEFLATED) as z:
        for p in sorted(base.rglob('*')):
            if p.is_file(): z.write(p, p.relative_to(base).as_posix())
    shutil.copyfile(repo / 'atualizador.jar', repo / '.anexos/atualizador.jar')

def publicar(repo):
    gh = lambda *a: subprocess.run(['gh', *a], cwd=repo, capture_output=True, text=True, encoding='utf8')
    have = json.loads(gh('release', 'view', TAG, '--json', 'assets').stdout or '{"assets":[]}')
    names = {a['name'] for a in have['assets']}
    if gh('release', 'view', TAG).returncode: print(gh('release', 'create', TAG, '--title', 'Arquivos do pacote', '--notes', 'Mods próprios do FLOODBORN. O jogo baixa sozinho; não é preciso pegar nada aqui.').stderr)
    for f in sorted((repo / '.anexos').iterdir()):
        fixo = f.name in ('FLOODBORN-prism.zip', 'atualizador.jar')
        if f.name in names and not fixo: continue
        r = gh('release', 'upload', TAG, str(f), *(['--clobber'] if fixo else [])); print(f.name, 'ok' if r.returncode == 0 else r.stderr)
        if r.returncode: sys.exit(1)
    # O manifesto so sobe depois dos anexos: quem baixar no meio nunca ve um endereco vazio.
    for a in (['add', '-A'], ['commit', '-m', 'Pacote de ' + time.strftime('%d/%m/%Y %H:%M')], ['push', 'origin', 'main']):
        r = subprocess.run(['git', *a], cwd=repo, capture_output=True, text=True, encoding='utf8'); print((r.stdout + r.stderr).strip().splitlines()[-1:])

if __name__ == '__main__':
    if len(sys.argv) != 3: sys.exit(__doc__)
    {'montar': montar, 'publicar': publicar}[sys.argv[1]](pathlib.Path(sys.argv[2]).resolve())
