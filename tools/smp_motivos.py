"""Escreve docs/smp/islands/MOTIVOS.md e o bloco "Motivo de existir" de cada ficha a partir de tools/conteudo."""
import json, re
from pathlib import Path
R = Path(__file__).resolve().parents[1]
rows = []
for f in ("unicas_a.txt", "unicas_b.txt"):
    for line in (R / "tools/conteudo" / f).read_text("utf8").splitlines():
        p = [c.strip() for c in line.split("|")]
        if len(p) >= 7 and not line.startswith("#"): rows.append(p)
atlas = {}
def walk(o):
    if isinstance(o, dict):
        if "id" in o and "sea" in o and "shape" in o: atlas[o["id"]] = o
        for v in o.values(): walk(v)
    elif isinstance(o, list):
        for v in o: walk(v)
walk(json.loads((R / "src/main/resources/data/tpirateswg/worldgen/world_preset/smp.json").read_text("utf8")))
KIND = {"caca": "Caçar", "elite": "Vencer o campeão", "cria": "Criar", "minera": "Minerar", "coleta": "Coletar", "pesca": "Pescar",
        "mergulho": "Mergulhar (segundos)", "topo": "Subir até a altura", "fundo": "Descer até a altura", "rota": "Percorrer cantos da ilha", "noite": "Passar a noite"}
def goal(t):
    a = t.split()
    return " ".join([KIND.get(a[0], a[0])] + ([", ".join(a[1].split(","))] if len(a) > 2 else []) + a[-1:] * (len(a) > 1))
out = ["# Motivo de existir de cada ilha única", "", "Gerado por `tools/smp_motivos.py`. Fonte: `tools/conteudo/unicas_a.txt` e `unicas_b.txt`.",
       "A missão começa escondida: aparece ao conversar com alguém da ilha, ao entrar em uma construção ou quando algo acontece. Ela paga o próprio prêmio e não fala do tesouro. O tesouro se acha com um mapa perdido, desta ilha ou de outra. A relíquia só aparece nele.", "",
       "| Ilha | Mar | Motivo | Desafio | Relíquia |", "|---|---|---|---|---|"]
fichas = 0
for r in sorted(rows, key=lambda r: (atlas.get(r[0], {}).get("sea", "~"), r[0])):
    d = atlas.get(r[0], {})
    out.append(f"| {d.get('name', r[0])} (`{r[0]}`) | {d.get('sea', '')} | {r[1]} | {goal(r[2])} | `{r[6]}` |")
    for kind in ("surface", "ceu", "inferno"):
        f = R / "docs/smp/islands" / kind / (r[0] + ".md")
        if not f.exists(): continue
        text = f.read_text("utf8")
        ores = ", ".join(d.get("ores", [])) or "nenhum"
        block = (f"<!-- motivo -->\n## Motivo de existir · 22/12/2026\n\n{r[1]}\n\n- Desafio: {goal(r[2])}. Aparece ao conversar, entrar em uma construção ou por um acontecimento.\n"
                 f"- Relíquia do tesouro: `{r[6]}`.\n- Minérios: {ores}.\n- Moradores na superfície: {', '.join(d.get('surface_mobs', [])) or 'nenhum'}.\n<!-- /motivo -->\n")
        text = re.sub(r"\n*<!-- motivo -->.*?<!-- /motivo -->\n", "\n", text, flags=re.S).rstrip() + "\n\n" + block
        f.write_text(text, "utf8", newline="\n"); fichas += 1
(R / "docs/smp/islands/MOTIVOS.md").write_text("\n".join(out) + "\n", "utf8", newline="\n")
print(len(rows), "ilhas,", fichas, "fichas")
