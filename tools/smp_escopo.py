"""Escopo de construção e QA por ID de Salmoura."""
import json
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
FILA = ROOT / "docs/smp/coordenacao/fila-salmoura.json"
TIPOS = {"bloco": "Bloco único", "encaixe": "Encaixe de estruturas e segredos",
         "destino": "Vila ou destino com atividade central"}


def unique(pairs):
    result = {}
    for key, value in pairs:
        if key in result:
            raise ValueError(f"Entrada duplicada na fila: {key}")
        result[key] = value
    return result


def fila():
    rows = json.loads(FILA.read_text("utf8"), object_pairs_hook=unique)
    preset = ROOT / "src/main/resources/data/tpirateswg/worldgen/world_preset/smp.json"
    source = json.loads(preset.read_text("utf8"))["dimensions"]["minecraft:overworld"]["generator"]["biome_source"]
    # As ilhas menores de bioma (islet) nascem do terreno e nao passam pela fila de construcao.
    ids = {s["id"] for s in source["smp"]["catalog"] if s["sea"] == "salmoura" and not s.get("islet")}
    if ids != rows.keys():
        raise ValueError(f"Fila divergente do preset: {ids ^ rows.keys()}")
    for key, row in rows.items():
        active = row["estado"] in {"em construção", "conferir evidências"}
        if row["tipo"] not in TIPOS or active != (row["conta"] is not None):
            raise ValueError(f"Tipo ou atribuição inválida em {key}")
    return rows


def vistas(tipo, town):
    if tipo == "bloco":
        return ("mar",)
    if tipo == "encaixe":
        return ("mar", "rua" if town else "chao")
    return ("panorama", "mar", "rua", "vila", "noite") if town else ("panorama", "mar", "chao", "noite")
