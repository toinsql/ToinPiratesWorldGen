"""Compare real captures from three QA runs without modifying the island gallery."""
import argparse
import hashlib
from pathlib import Path
import re

ROOT = Path("F:/Minecraft/PiratesWorldGen/smp-qa")
GALLERY = ROOT / "galeria"
VIEWS = {
    "fundeio":"Chegada pelo mar", "mar":"Do convés", "panorama":"Encosta", "vila":"Povoação",
    "destino":"Castelo", "rua":"Rua do castelo", "bancas":"Mercado", "noite":"Iluminação",
    "despensa":"Despensa", "tesouro":"Tesouro", "posto-apiary":"Apiário",
    "posto-archery":"Campo de arco", "posto-rt_shepherd_1":"Pastor",
    "frota-royal_cutter":"Veleiro", "frota-royal_escort":"Escolta",
}
HOUSES = {"cartographer_1":"Cartógrafo", "big_house_1":"Casa grande", "toolsmith_1":"Ferramentas",
          "fletcher_1":"Flecheiro", "medium_house_2":"Casa de duas portas", "library_1":"Biblioteca",
          "small_house_4":"Casa da torre", "tannery_1":"Curtume", "medium_house_1":"Sobrado",
          "armorer_1":"Armeiro", "mason_1":"Pedreiro", "small_house_2":"Casa da curva"}


def photos(run, seed, island="ilha_real"):
    if not re.fullmatch("[a-z0-9_]{8}",run):
        raise ValueError(run)
    game = ROOT / "salmoura" / ("mqdk-client-"+run) / "leve"
    if not list((game/"island-maps").glob(f"{island}@{seed}@*.png")):
        raise ValueError(f"Check run {run} and seed {seed}")
    result = {}
    for p in (game/"screenshots").glob(f"*-{island}-*.png"):
        with p.open("rb") as f:
            name = hashlib.file_digest(f,"sha256").hexdigest()+".png"
        image = GALLERY / "fotos" / name
        if not image.is_file():
            raise ValueError(f"Photo absent from gallery {p}")
        result[p.stem.split(f"-{island}-")[1]] = "fotos/"+name
    return result


def card(src, title):
    return (f'<figure><a href="{src}"><img loading="lazy" src="{src}" alt="{title}"></a>'
            f'<figcaption>{title}</figcaption></figure>')


def build(ids, occupied=False):
    island = "ilha_real_dominada" if occupied else "ilha_real"
    if isinstance(ids, dict):
        ids = ids.items()
    runs = [(seed, run, photos(run, seed, island)) for seed, run in ids]
    if len({run for _,run,_ in runs}) != 3:
        raise ValueError("Expected three distinct runs")
    html = ["""<!doctype html><html lang="pt-BR"><meta charset="utf-8">
<meta name="viewport" content="width=device-width,initial-scale=1"><title>Ilha Real · Salmoura</title>
<style>
body{background:#101e21;color:#fff4d9;margin:3vw;font:16px/1.45 system-ui}
a{color:#93ddc6}h1,h2{font-family:Georgia,serif}h1{font-size:clamp(36px,6vw,80px);margin:.3em 0}
nav{display:flex;gap:1.2rem;flex-wrap:wrap}section{display:grid;grid-template-columns:repeat(3,1fr);gap:1vw}
figure{margin:0 0 1.2rem}img{width:100%;display:block;aspect-ratio:16/9;object-fit:contain;background:#081416}
figcaption{padding:.5em 0;color:#d9e2d8;font-size:.9rem}h2{border-top:1px solid #456268;padding-top:.8em}
@media(max-width:760px){section{grid-template-columns:1fr}}
</style><body><nav><a href="index.html">Galeria</a><a href="#casas">Fachadas</a>
<a href="#revisao">Antes e depois</a></nav><h1>Ilha Real</h1>
<p>Salmoura · Protótipo histórico de 12 edifícios, retirado das cartas novas. Abra uma captura para ver o tamanho original.</p>"""]
    if occupied:
        html[0] = html[0].replace("Ilha Real", "Ilha Real Dominada").replace(
            "Protótipo histórico de 12 edifícios, retirado das cartas novas.",
            "Corte ocupada em revisão, sem aprovação. Rodadas da mesma seed medem alterações em um único terreno."
        ).replace("Antes e depois", "Conjunto")
    for view,title in VIEWS.items():
        html.append(f"<h2>{title}</h2><section>")
        for seed,run,images in runs:
            html.append(card(images[view],f"Seed {seed} · {run}"))
        html.append("</section>")
    html.append('<h2 id="casas">Fachadas e castelo</h2>')
    for key,title in HOUSES.items():
        html.append(f"<h3>{title}</h3><section>")
        for seed,run,images in runs:
            html.append("<div>"+card(images["destino"],f"Castelo · {seed}")+
                        card(images["fachada-rt_"+key],f"{title} · {seed} · {run}")+"</div>")
        html.append("</section>")
    if occupied:
        html.append('<h2 id="revisao">Conjunto por rodada</h2>')
        for seed,run,images in runs:
            html.append(f"<h3>Seed {seed} · {run}</h3><section>")
            html.extend(card(images[k], VIEWS[k]) for k in ("destino","rua","vila"))
            html.append("</section>")
        output = GALLERY / ("dominada-" + "-".join(run for _,run,_ in runs) + ".html")
        output.write_text("\n".join(html)+"</body></html>",encoding="utf8")
        print(output)
        return
    html.append('<h2 id="revisao">Antes e depois · seed -117</h2>')
    old = photos("iu_t7306",-117)
    wall = photos("zktikgng",-117)
    revision_id, revision = next((run, images) for seed, run, images in runs if seed == -117)
    for key in ("fachada-rt_mason_1","vila","panorama","destino"):
        html.append("<section>"+card(old[key],"Oficina atingida por lava · iu_t7306")
                    +card(wall[key],"Encosta vertical · zktikgng")
                    +card(revision[key],"Revisão · "+revision_id)+"</section>")
    output = GALLERY / "ilha-real.html"
    output.write_text("\n".join(html)+"</body></html>",encoding="utf8")
    print(output)


if __name__=="__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("runs",nargs=3,help="Run IDs in seed order 0, -117, 2235")
    parser.add_argument("--dominada", type=int, nargs=3, metavar="SEED", help="One seed per run, in the same order")
    args = parser.parse_args()
    build(zip(args.dominada or (0,-117,2235),args.runs), args.dominada is not None)
