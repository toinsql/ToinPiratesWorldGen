"""Read an island's sources together. With no argument, audit the complete SMP index."""
import argparse
import hashlib
import json
from pathlib import Path
import re
import sys
import unicodedata

ROOT = Path(__file__).resolve().parents[1]
DOC = ROOT / "docs/smp"
REF = DOC / "references"
PRESET = ROOT / "src/main/resources/data/tpirateswg/worldgen/world_preset/smp.json"


def read(path):
    return path.read_text(encoding="utf-8-sig")


def key(text):
    return re.sub("[^a-z0-9]+", "_", unicodedata.normalize("NFKD", text).encode("ascii", "ignore").decode().lower()).strip("_")


def check(ok, detail):
    if not ok:
        raise ValueError(detail)


def review_status(districts):
    """Mirror the shared lot families in SmpSalmoura.lots for QA and gallery labels."""
    status = {"ilha_da_musica": "PLACEHOLDER · praça compartilhada SQUARE"}
    for site in districts:
        if site["layout"] == "port":
            family = "HARBOR"
        elif site["theme"] in ("sakura", "dojo"):
            family = "BLOSSOM"
        elif site["layout"] == "town" and not site.get("quarter"):
            family = "SQUARE"
        else:
            continue
        status[site["id"]] = "PLACEHOLDER · planta compartilhada " + family
    status.setdefault("ilha_real_dominada", "Em revisão · corte ocupada")
    for sea in ("larimar", "heliotropio"):
        status["ilha_real_" + sea] = "PLACEHOLDER · teste de terreno sem cidade própria"
    if __package__:
        from .smp_escopo import fila
    else:
        from smp_escopo import fila
    status.update({key: row["estado"] for key, row in fila().items() if not row["conta"]})
    return status


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("island", nargs="?", help="name or preset id")
    args = parser.parse_args()
    catalog = json.loads(read(PRESET))["dimensions"]["minecraft:overworld"]["generator"]["biome_source"]["smp"]["catalog"]
    by_id = {v["id"]: v for v in catalog}
    check(len(by_id) == len(catalog) == 207, "Check preset count and duplicate identifiers")
    notes = read(REF / "original-request/PEDIDO.md").splitlines()[2:]
    check(len(notes) == 110, "Review note numbering")
    plan = read(DOC / "MASTER_PLAN.md").splitlines()
    start = next(i for i, text in enumerate(plan) if text.startswith("### 9.1."))
    end = next(i for i, text in enumerate(plan) if text.startswith("## 10."))
    names = [line.split("|")[1].strip() if line.startswith("| ") else line.split("**")[1]
             for line in plan[start:end] if line.startswith(("| ", "- **")) and not line.startswith("| Ilha |")]
    check(len(names) == len(set(names)) == 170, "Review master plan names and new proposals")
    check(set(names) <= {row["name"] for row in catalog}, "Missing island from master plan")
    index = read(DOC / "islands/REFERENCIAS.md")
    sources = {}
    for line in read(REF / "originais.sha256").splitlines():
        digest, rel = line.split("  ")
        file = REF / rel
        check(hashlib.sha256(file.read_bytes()).hexdigest() == digest, f"Source changed: {file}")
        if file.suffix == ".jpg":
            sources[file.name] = file
    check(len(sources) == 18 and set(sources) == set(re.findall(r"notebook/([0-9_]+\.jpg)", index)), "Notebook coverage")
    seen = set()
    rows = {}
    shared = {}
    for line in index.splitlines():
        if line.startswith("- ") and " · notas " in line:
            numbers = re.search(r"notas ([0-9, ]+)", line)[1]
            shared[key(line.split(" · ")[0]).removeprefix("mar_")] = set(map(int, numbers.split(",")))
        if line.startswith("## "):
            region = key(line).removeprefix("mar_").removeprefix("polo_").removeprefix("de_")
        if not line.startswith("| ") or "| Nome |" in line:
            continue
        name, identifier, ref, local, photos, detail = line.strip("| ").split(" | ")
        identifier = identifier.strip(chr(96))
        data = by_id[identifier]
        check(identifier not in rows and data["name"] == name and data["sea"] == region, line)
        number = int(re.search(r"#L(\d+)", ref)[1])
        target = plan[number-1]
        check((data["repeatable"] and "Ocorrência" in target)
              or target.startswith(f"| {name} |") or target.startswith(f"- **{name}**")
              or (region in ("luxuria", "flegetonte", "cemiterio", "limbo", "nucleo")
                  and key(target.split("|")[1]) == region), f"Check plan line {number} for {name}")
        numbers = set() if local == "—" else set(map(int, local.split(",")))
        numbers.update(shared["todas_as_ilhas"], shared.get(region, set()))
        seen.update(numbers)
        rows[identifier] = (number, target, numbers, photos, detail)
    check(seen == set(range(1, 111)), f"Unlinked notes: {set(range(1, 111)) ^ seen}")
    check(rows.keys() == by_id.keys(), f"Missing or extra islands: {rows.keys() ^ by_id.keys()}")
    print(f"{len(rows)} perfis, {len(seen)} notas, {len(sources)} fotos conferidas.")
    if not args.island:
        return
    query = key(args.island)
    matches = [d for d in catalog if query in (d["id"], key(d["name"]))]
    if not matches:
        matches = [d for d in catalog if query in d["id"] or query in key(d["name"])]
    if len(matches) != 1:
        parser.error("Use o identificador exato. " + ", ".join(d["id"] for d in matches))
    if __package__:
        from .smp_escopo import TIPOS, fila
    else:
        from smp_escopo import TIPOS, fila
    data = matches[0]
    scope = fila().get(data["id"])
    if scope:
        print(data["name"], TIPOS[scope["tipo"]], scope["estado"], scope["conta"] or "Fora da fila")
        sheet = DOC / "islands/surface" / (data["id"] + ".md")
        for line in read(sheet).splitlines():
            if line.startswith(("- **Ilha**", "- **Peças**", "- **Vistas**", "- **Prova de conclusão**")):
                print(line)
        if not scope["conta"]:
            print(sheet)
            return
    from smp_structure_pack import reminder
    reminder()
    status = review_status(json.loads(read(ROOT / "src/main/resources/data/tpirateswg/salmoura.json")))
    if data["id"] in status:
        print(data["name"], status[data["id"]])
    number, target, numbers, photos, detail = rows[data["id"]]
    print(json.dumps(data, indent=2, ensure_ascii=False))
    print(DOC / "MASTER_PLAN.md", number, target)
    print("Conferir no caderno", detail)
    for page in re.findall(r"notebook/([0-9_]+\.jpg)", photos):
        print(sources[page])
    print("Fontes transversais", DOC / "REFERENCES.md", DOC / "DECISIONS.md")
    print("Escolher modelos pela função, relevo e bioma", DOC / "islands/ESTRUTURAS.md")
    print("Abrir referências cinematográficas da ilha e comparar a galeria. Nunca repetir praça ou planta.")
    print("Por peça, comparar fidelidade e qualidade. Mods instalados -> oito acervos de mods -> F:/Structure Pack")
    print("Depois só schematics gratuitos. Phantom Node -> Minecraft Schematics -> Shulkr -> Bloxelizer (https://bloxelizer.com/schematics)")
    print("Se nada servir, registrar descartes e pedir imagem ao autor com ilha, função, escala e lacuna.")
    print("Aguardar a referência do autor para replicar exatamente aquela peça. Avançar nas demais. Só repetir peças de vila de mod.")
    print("Comparar alternativas de tema, estruturas e percursos na ficha. Ler", ROOT / ".agents/skills/pirates-islands/references/tema.md")
    if scope and scope["tipo"] == "encaixe":
        print("Conferir peças, apoios, acessos e segredos da ficha. Exigir só as atividades previstas.")
    else:
        print("Destino obrigatório. Se houver civilização, conferir o estilo de cada casa e serviço contra o destino.")
    print("Verificar cada estrutura em 3D. Únicas exigem pelo menos uma ocorrência real de cada estrutura.")
    encounters = json.loads(read(ROOT/"src/main/resources/data/tpirateswg/island_encounters.json"))
    for rule in encounters.get(data["id"], []):
        print("Estrutura obrigatória", rule["structure"], "mod", rule["mod"])
    print("Reabrir as seis referências de paisagem", DOC / "qa/reports/QA_MONTANHAS.md")
    for line in index.splitlines():
        if line.startswith("- Todas as ilhas") or (data["sea"] in ("luxuria", "flegetonte", "cemiterio", "limbo", "nucleo")
                                                  and line.startswith("- Inferno")):
            print(line)
    if data["id"] in ("reino_central", "quatro_ilhas_dos_naufragos"):
        section = "### 8.1." if data["id"] == "reino_central" else "### 8.2."
        begin = next(i for i, text in enumerate(plan) if text.startswith(section))
        finish = next(i for i in range(begin+1, len(plan)) if plan[i].startswith(("### 8.2.", "## 9.")))
        print("\n".join(plan[begin:finish]))
    for n in sorted(numbers):
        print(n, notes[n-1])
    for path in (DOC / "islands").glob("*/" + data["id"] + ".md"):
        print(path, read(path))
    ecology = json.loads(read(REF / "mod-research/biome-ecology.json"))
    for biome in dict.fromkeys([data["preferred"], data["cave"]]):
        if biome in ecology:
            print("Referência natural, verificar permissões locais", biome)
            for k in ("vegetation", "block_hints", "spawns"):
                print(k, ecology[biome][k])


if __name__ == "__main__":
    # Redirected Windows consoles may default to cp1252, which loses notebook text.
    if hasattr(sys.stdout, "reconfigure"):
        sys.stdout.reconfigure(encoding="utf-8")
    main()
