"""Run MQDK against a new disposable SMP test directory, never the user's run."""
import argparse
import gzip
import hashlib
import json
import os
import re
from pathlib import Path
import shutil
import subprocess
import sys
import tempfile
import zipfile


ROOT = Path(__file__).resolve().parents[1]
ISLAND_QA = Path("F:/Minecraft/PiratesWorldGen/smp-qa/salmoura")


def select_islands(requested, changes, seed, roots):
    """Keep first visits and documented changes. A new seed alone is not a change."""
    if __package__:
        from .smp_escopo import fila
    else:
        from smp_escopo import fila
    pending = dict.fromkeys(requested)
    for key, scope in fila().items():
        if key in pending and scope["estado"] != "em construção":
            print(key, scope["estado"], "· fora do QA")
            del pending[key]
    for root in roots:
        for run in sorted(root.glob("mqdk-client-*"), key=lambda p:p.stat().st_mtime_ns, reverse=True):
            if not pending:
                break
            game = run / "leve"
            record = run / "island-changes.json"
            prior = json.loads(record.read_text("utf8")) if record.is_file() else {}
            for key in list(pending):
                if changes.get(key):
                    # The same revision may still need its other planned seeds.
                    if prior.get("seed") != seed or prior.get("changes", {}).get(key) != changes[key]:
                        continue
                if (any((game/"island-maps").glob(key+"@*.png"))
                        or any((game/"screenshots").glob("*-"+key+"-*.png"))):
                    print(f"{key} · sem mudança nova registrada · reutilizar {run}", flush=True)
                    del pending[key]
    return list(pending)


NAVAL = (
    "Alpha-create_submarine-3.4.0.jar",
    "create-1.21.1-6.0.10.jar",
    "create-aeronautics-bundled-1.21.1-1.3.3.jar",
    "player-animation-lib-forge-2.0.4+1.21.1.jar",
    "sable-neoforge-1.21.1-2.0.6.jar",
    "Toin-Pirate-Sable-Seas-0.4.0.jar",
)


CLIENT = NAVAL + ("sodium-neoforge-0.8.13+mc1.21.1.jar",)


BIOMES = (
    "BiomesOPlenty-neoforge-1.21.1-21.1.0.14.jar",
    "regions-unexplored-0.6.3-neoforge-21.1.jar",
    "Oh-The-Biomes-Weve-Gone-NeoForge-2.6.4.jar",
    "Oh-The-Trees-Youll-Grow-neoforge-1.21.1-5.3.6.jar",
    "GlitchCore-neoforge-1.21.1-2.1.0.2.jar",
    "TerraBlender-neoforge-1.21.1-4.1.0.8.jar",
    "lithostitched-1.8.1-neoforge-21.1.jar",
    "Corgilib-NeoForge-1.21.1-5.0.0.10.jar",
    "geckolib-neoforge-1.21.1-4.9.6.jar",
)


def island_mods(requested):
    """Resolve only explicitly selected local mod IDs, never arbitrary file paths."""
    inventory = json.loads((ROOT / "docs/smp/references/mod-research/inventory.json").read_text("utf-8"))
    names = []
    for mod_id in requested:
        matches = [name for name, data in inventory.items()
                   if any(module.get("modId") == mod_id for module in data["modules"])]
        if len(matches) != 1:
            raise SystemExit(f"Expected one inventoried JAR for {mod_id}: {matches}")
        if mod_id == "hybrid_aquatic":  # Kotlin language provider, without a mod ID of its own
            names.append("kotlinforforge-5.13.0-all.jar")
        name = matches[0]
        if Path(name).name != name or not name.endswith(".jar") or not (ROOT / "run/mods" / name).is_file():
            raise SystemExit(f"Missing local mod: {name}")
        names.append(name)
    return tuple(names)


def prepare_naval(game, files):
    inventory = json.loads((ROOT / "docs/smp/references/mod-research/inventory.json").read_text("utf-8"))
    mods = game / "mods"
    mods.mkdir(parents=True)
    for name in files:
        target = mods / name
        shutil.copyfile(ROOT / "run/mods" / name, target)
        with target.open("rb") as stream:
            digest = hashlib.file_digest(stream, "sha256").hexdigest()
        if digest != inventory[name]["sha256"].lower():
            raise SystemExit(f"Different from recorded naval profile: {name}")


def verify_pack(game, inventory, evidence):
    """Read the FML list saved by NeoForge 21.1.265, independent of stdout filtering."""
    with gzip.open(game / "saves/qa-smp-naval/level.dat") as stream:
        _, marker, data = stream.read().partition(b"\x09\x00\x0eLoadingModList\x0a")
    count = int.from_bytes(data[:4], "big")
    active = {m.decode("ascii") for m in re.findall(rb"\x08\x00\x05ModId..([a-z0-9_.-]+)\x08", data, re.S)}
    if not marker or not count or count != len(active):
        raise SystemExit("Unrecognized or incomplete FML module list")
    expected, libraries = set(), []
    for name, entry in inventory.items():
        with zipfile.ZipFile(ROOT / "run/mods" / name) as jar:
            manifest = jar.read("META-INF/MANIFEST.MF") if "META-INF/MANIFEST.MF" in jar.namelist() else b""
            if b"FMLModType: LIBRARY" in manifest.splitlines():
                libraries.append(name)
                if name.startswith("kotlinforforge-"):
                    expected.add("kotlinforforge")
                if name.startswith(("ConfiguredDefaults-", "KotlinLangForge-")):
                    continue
        for module in entry["modules"]:
            mid = module["modId"]
            expected.add("customskinloader" if mid == "customskinloader-bootstrap" else mid)
    missing = sorted(expected - active)
    (evidence / "modules.json").write_text(json.dumps({
        "source": "level.dat fml.LoadingModList", "active": sorted(active), "libraries": libraries,
        "expected": sorted(expected), "missing": missing}, indent=2), encoding="utf-8")
    if missing:
        raise SystemExit(f"Missing active modules in full pack: {missing}")
    return active


def habitat_report(log, evidence):
    """Count observations, not unique mobs. Older clients have no spawn trace."""
    observations = {"allowed_origin": [], "disallowed_origin": [], "unknown_origin": [], "other_reason": []}
    for line in log.splitlines():
        _, marker, sample = line.partition("SMP outside pool ")
        if not marker:
            continue
        status = re.search(r"\ballowedAtOrigin=(true|false)\b", sample)
        group = "unknown_origin" if not status else (
            "allowed_origin" if status[1] == "true" else "disallowed_origin")
        if status and not re.search(r"reason=(NATURAL|CHUNK_GENERATION)\b", sample):
            group = "other_reason"
        observations[group].append(sample)
    (evidence / "habitats.json").write_text(json.dumps(observations, indent=2), encoding="utf8")
    return {key: len(rows) for key, rows in observations.items()}


def verify_saved_islands(directory, islands):
    # A photographed chunk can still be incomplete on disk. Check only finished
    # disposable clients and preserve the verifier output even after a failure.
    failed=[]
    if {"ilha_real_larimar","ilha_real_heliotropio"}.intersection(islands):
        from smp_verify_courts import check_villages
        check_villages(directory, islands)
    for key, script in (("ilha_real_dominada","smp_verify_royal_slope.py"),
                        ("ilha_do_coliseu","smp_verify_coliseum.py"),
                        ("ilha_dos_pequeninos","smp_verify_shire.py")):
        if key not in islands:
            continue
        output=directory/"evidence"/(key+"-blocks.txt")
        with output.open("wb") as stream:
            result=subprocess.run([sys.executable,"-X","utf8",ROOT/"tools"/script,
                                   directory.name.removeprefix("mqdk-client-"),
                                   *(["--trades"] if len(islands)==1 and key!="ilha_real_dominada" else [])],
                                  stdout=stream,stderr=subprocess.STDOUT)
        print(output)
        if result.returncode:
            failed.append(str(output))
    if failed:
        raise SystemExit("Saved block verification failed. See " + ", ".join(failed))


def verify_row(log, game):
    """Reject short oar tests, substituted hulls and incomplete approaches."""
    views = ["praia", "conves", "lancamento", "chegada"]
    expected = [f"smp-{i}-{name}.png" for i, name in enumerate(views)]
    frames = re.findall(r"SMP client synchronized (smp-\S+) hull (\S+) at \(([^,]+),", log)
    if ([name for name, _, _ in frames] != expected
            or len({hull for _, hull, _ in frames}) != 1
            or not float(frames[2][2]) - float(frames[3][2]) >= 250
            or "SMP client completed continuous rowing" not in log or "SMP jump " in log
            or "SMP reached market pier" not in log
            or not all((game / "screenshots" / name).is_file() for name in expected)):
        raise SystemExit("Missing continuous rowing evidence")


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("profile", choices=["naval", "light", "client"])
    parser.add_argument("--remote", action="store_true", help="also jump 60000 blocks to an isolated sky pool and return")
    parser.add_argument("--coast", action="store_true", help="inspect all four beaches after the trip")
    parser.add_argument("--housing", action="store_true", help="inspect only both CTOV houses and the bank bridge after the trip")
    parser.add_argument("--walk", action="store_true", help="walk from the quay through the bank to the fortress in survival")
    parser.add_argument("--guide", action="store_true", help="read the personal chart on the southern landing")
    parser.add_argument("--market", action="store_true", help="barter at the east pier in survival")
    parser.add_argument("--land", action="store_true", help="row, disembark and walk to the mason and bank")
    parser.add_argument("--row", action="store_true", help="row from launch to the east market without test crossings")
    parser.add_argument("--volcano-gate", action="store_true", help="paddle a boat through the Volcano gate into the Inferno and back")
    parser.add_argument("--approaches", action="store_true", help="inspect the four sea approaches and quay lighting without the raft sequence")
    parser.add_argument("--still-water", action="store_true", help="one east approach control without Sable Seas, in an isolated client")
    parser.add_argument("--loft", action="store_true", help="climb the mason stairs and check the rear door")
    parser.add_argument("--workshops", action="store_true", help="walk from the mason workshop to the butcher shop")
    parser.add_argument("--interiors", action="store_true", help="walk through two CTOV houses and the streets between them")
    parser.add_argument("--beaches", action="store_true", help="survey all four starter islands only")
    parser.add_argument("--island", action="append", default=[], help="survey a Salmoura island by preset ID")
    parser.add_argument("--mudanca", action="append", default=[], metavar="ID=DESCRIÇÃO",
                        help="mudança efetiva por ilha já testada, registrada junto às evidências")
    parser.add_argument("--districts", action="store_true", help="inspect four overlapping aerial sectors, the port, gate and night streets")
    parser.add_argument("--restart", action="store_true", help="restart the new client world before boarding")
    parser.add_argument("--mod", action="append", default=[], metavar="ID",
                        help="extra inventoried client mod ID, repeat for providers and dependencies")
    parser.add_argument("--full-pack", action="store_true", help="use every inventoried JAR in an isolated client")
    parser.add_argument("--fighting-production", action="store_true", help="skip absent Fighting Arts 0.1.0 dev commands in memory")
    parser.add_argument("--biomes", action="store_true", help="include BOP, BWG, RU and their dependencies")
    parser.add_argument("--seed", type=int, default=2235)
    parser.add_argument("--build", action="store_true", help="also build and check the mod JAR")
    parser.add_argument("--whole-map", action="store_true", help="generate all chunks of the requested islands in the QA client")
    parser.add_argument("--activity-only", action="store_true", help="isolated activity evidence, no island approval")
    parser.add_argument("--entrances",action="store_true",help="only check changed landmark doorways")
    parser.add_argument("--voyage",action="store_true",help="survival scenarios in the isolated client")
    parser.add_argument("--paths-only",action="store_true",help="inspect changed procedural routes and their saved entrances")
    parser.add_argument("--remake",action="store_true",help="only the remade islands' own cameras (SmpRemakeQa), no survey approval")
    parser.add_argument("--shaderpack", default="", help="zip de shaderpack local para o Iris (exige --mod iris)")
    parser.add_argument("--survive",default="",help="survival checks of the remade islands' effects (SmpSurvivalQa groups, comma separated); no photos")
    args = parser.parse_args()
    if args.paths_only:
        if args.entrances or args.voyage or set(args.island)-{"ilha_dos_correios","ilha_dos_moinhos"}:
            parser.error("--paths-only requires route islands without other scenarios")
        args.activity_only=True
    if args.voyage:
        if args.entrances or set(args.island)-{"ilha_das_mares","ilha_dos_correios","ilha_dos_moinhos"}:
            parser.error("--voyage needs changed tide, post or mill islands")
        args.activity_only=True
    if args.entrances and (not args.activity_only or set(args.island)-{"ilha_dos_correios","ilha_dos_moinhos"}):
        parser.error("--entrances requires --activity-only and route islands")
    if args.activity_only:
        from smp_verify_activity import SUPPORTED
        if args.profile!="client" or not args.island or args.whole_map or set(args.island)-SUPPORTED:
            parser.error("--activity-only requires supported Salmoura activity IDs in a disposable client")
    changes = {}
    for item in args.mudanca:
        key, _, reason = item.partition("=")
        if key not in args.island or not reason.strip() or key in changes:
            parser.error("Use --mudanca ID=DESCRIÇÃO uma vez por ilha alterada do lote")
        changes[key] = reason.strip()
    if args.whole_map and (not args.island or args.profile!="client"):
        parser.error("--whole-map requires client --island")
    if args.island:
        if args.beaches or not all(re.fullmatch("[a-z0-9_]+", key) for key in args.island):
            parser.error("Choose valid island IDs without --beaches")
        preset = ROOT / "src/main/resources/data/tpirateswg/worldgen/world_preset/smp.json"
        source = json.loads(preset.read_text("utf-8"))["dimensions"]["minecraft:overworld"]["generator"]["biome_source"]
        known = {site["id"] for site in source["smp"]["catalog"]
                 if site["sea"] in ("salmoura", "larimar", "heliotropio", "americio", "selenio",
                                    "claro", "branco", "afrodite", "luxuria", "flegetonte", "cemiterio", "limbo", "nucleo")}
        unknown = sorted(set(args.island) - known)
        if unknown:
            parser.error(f"Unknown island QA sites: {unknown}")
        # A survival check measures effects never exercised before; it is not a repeated photo survey.
        if not args.survive:
            args.island = select_islands(args.island, changes, args.seed, (ISLAND_QA, ROOT/"build"))
        if not args.island:
            print("Nenhuma ilha nova ou alterada. Cliente não iniciado.")
            return
        districts = json.loads((ROOT/"src/main/resources/data/tpirateswg/salmoura.json").read_text("utf8"))
        from smp_island import review_status
        status = review_status(districts)
        for site in source["smp"]["catalog"]:
            if site["id"] in args.island:
                print(site["name"], "· seed", args.seed, "·", status.get(site["id"], "Em teste"), flush=True)
        towns = {"ilha_tropical","ilha_da_musica","ilha_das_mulheres"} | {
            d["id"] for d in districts if d["layout"] in ("port","town","hillside","routes","stilts")}
        destinations = {d["id"] for d in districts if d["layout"]!="repeat"}
        args.island = list(dict.fromkeys(args.island))
        encounters = json.loads((ROOT/"src/main/resources/data/tpirateswg/island_encounters.json").read_text("utf8"))
        required_encounters = [(key, rule["structure"]) for key in args.island for rule in encounters.get(key, [])]
        if not args.full_pack:
            if "ilha_do_farol" in args.island and "t_and_t" not in args.mod:
                # SmpLighthouseWreck reads the cargo from Towns and Towers.
                args.mod.append("t_and_t")
            for key in args.island:
                for rule in encounters.get(key, []):
                    if rule["mod"] not in args.mod:
                        args.mod.append(rule["mod"])
        args.beaches = args.biomes = True
    if args.fighting_production and not args.full_pack:
        parser.error("--fighting-production needs --full-pack")
    if args.full_pack and (args.profile != "client" or args.still_water or args.mod):
        parser.error("--full-pack needs a client without exclusions or extra mods")
    if args.mod and args.profile != "client":
        parser.error("--mod needs the client profile")
    if "t_and_t" in args.mod and "cristellib" not in args.mod:
        args.mod.append("cristellib")
    extra = island_mods(args.mod) if args.mod else ()
    if sum((args.interiors, args.workshops, args.loft)) > 1:
        parser.error("Choose houses, workshops or loft")
    args.interiors |= args.workshops or args.loft
    if sum((args.housing, args.coast, args.walk, args.guide, args.approaches, args.interiors, args.still_water, args.beaches, args.districts, args.market)) > 1:
        parser.error("Choose one client survey")
    args.approaches |= args.still_water
    if (args.approaches or args.interiors or args.beaches or args.districts or args.market) and (args.restart or args.remote):
        parser.error("Direct surveys skip boarding, so cannot restart on sand or test a crossing")
    args.coast |= args.housing or args.walk or args.guide or args.approaches or args.interiors or args.beaches or args.districts or args.market
    args.row |= args.land
    if args.row and (args.profile != "client" or args.remote or args.coast or args.restart):
        parser.error("--row runs on a new client alone")
    if (args.restart or args.coast or args.remote) and args.profile != "client":
        parser.error("--coast/--restart/--remote need the client profile")
    script = Path(".agents/skills/mc-quality-assurance/scripts/qa.py")
    qa = next((base / script for base in (ROOT, Path.home()) if (base / script).is_file()), None)
    if not qa:
        raise SystemExit("Install toinsql/mqdk-agent-skills for this project or user first")
    build = ROOT / "build"
    build.mkdir(exist_ok=True)
    qa_root = ISLAND_QA
    qa_root.mkdir(parents=True, exist_ok=True)
    directory = Path(tempfile.mkdtemp(prefix=f"mqdk-{args.profile}-", dir=qa_root))
    print(directory, flush=True)
    client = args.profile == "client"
    naval = args.profile != "light"
    game = directory / ("leve" if client else "gametest")
    game.mkdir()
    if args.island:
        (directory/"island-changes.json").write_text(json.dumps({
            "seed": args.seed, "changes": {key:changes.get(key) for key in args.island}
        }, ensure_ascii=False, indent=2), encoding="utf8")
        shutil.copyfile(ROOT/"src/main/resources/data/tpirateswg/salmoura.json",directory/"salmoura.json")
        if "ilha_das_mares" in args.island:
            shutil.copyfile(ROOT/"src/main/resources/data/tpirateswg/tide_coast.json",directory/"tide_coast.json")
    library = Path("config/tpirateswg/smp-structures/reino.nbt")
    if (args.coast or args.row) and not (ROOT/"run"/library).is_file():
        raise SystemExit("Missing private kingdom library. Run tools/smp_kingdom.py first.")
    if (ROOT/"run"/library).is_file():
        (game/library).parent.mkdir(parents=True, exist_ok=True)
        shutil.copyfile(ROOT/"run"/library, game/library)
    coast_library = library.with_name("salmoura.nbt")
    if args.island and not (ROOT/"run"/coast_library).is_file():
        raise SystemExit("Missing private Salmoura library. Run tools/smp_salmoura.py first.")
    if (ROOT/"run"/coast_library).is_file():
        (game/coast_library).parent.mkdir(parents=True, exist_ok=True)
        shutil.copyfile(ROOT/"run"/coast_library, game/coast_library)
        circus = coast_library.with_name("ilha_do_circo.nbt")
        if "ilha_do_circo" in args.island or (ROOT/"run"/circus).is_file():
            shutil.copyfile(ROOT/"run"/circus, game/circus)
        greek = coast_library.with_name("ilha_da_grecia.nbt")
        if "ilha_da_grecia" in args.island or (ROOT/"run"/greek).is_file():
            shutil.copyfile(ROOT/"run"/greek, game/greek)
        for owner, filename in (("baratie", "baratie.nbt"),
                                ("ilha_da_musica", "ilha_da_musica.nbt"),
                                ("ilha_dos_peixes", "ilha_dos_peixes_cabanas.nbt")):
            private = coast_library.with_name(filename)
            if owner in args.island or (ROOT/"run"/private).is_file():
                shutil.copyfile(ROOT/"run"/private, game/private)
        fish = coast_library.with_name("ilha_dos_peixes.nbt")
        if "ilha_dos_peixes" in args.island or (ROOT/"run"/fish).is_file():
            shutil.copyfile(ROOT/"run"/fish, game/fish)
        naval_library = coast_library.with_name("ilha_dos_homens.nbt")
        if "ilha_dos_homens" in args.island or (ROOT/"run"/naval_library).is_file():
            shutil.copyfile(ROOT/"run"/naval_library, game/naval_library)
        dojo = coast_library.with_name("ilha_dos_espadachins.nbt")
        if "ilha_dos_espadachins" in args.island or (ROOT/"run"/dojo).is_file():
            shutil.copyfile(ROOT/"run"/dojo, game/dojo)
        for extra_nbt in (ROOT/"run"/library.parent).glob("*.nbt"):
            target_nbt = game / library.parent / extra_nbt.name
            if not target_nbt.is_file():
                shutil.copyfile(extra_nbt, target_nbt)
        if "ilha_do_ovo" in args.island or "ilha_real_dominada" in args.island:
            coops = library.parent / "ilhas/ct-overhaul-village.zip"
            (game/coops).parent.mkdir(parents=True, exist_ok=True)
            shutil.copyfile(ROOT/"run"/coops, game/coops)
    files = CLIENT if client else NAVAL if naval else ()
    if args.still_water:
        files = tuple(name for name in files if name != "Toin-Pirate-Sable-Seas-0.4.0.jar")
    if args.biomes:
        files += BIOMES
    files = tuple(dict.fromkeys((*files, *extra)))
    if args.full_pack:
        files = tuple(sorted(p.name for p in (ROOT / "run/mods").glob("*.jar")))
        inventory = json.loads((ROOT / "docs/smp/references/mod-research/inventory.json").read_text("utf-8"))
        if set(files) != set(inventory):
            raise SystemExit("Update inventory before full-pack QA")
        (directory / "pack.json").write_text(json.dumps({f: inventory[f]["sha256"] for f in files}, indent=2))
        print(f"Full pack: {len(files)} JARs", flush=True)
        if args.fighting_production:
            if "fighting-arts-0.1.0.jar" not in files:
                raise SystemExit("Unexpected Fighting Arts version")
            classes = directory / "agent"
            classes.mkdir()
            manifest = directory / "agent.mf"
            manifest.write_text("Premain-Class: PackClientQa\n")
            subprocess.run(["javac", "--add-exports=java.base/jdk.internal.org.objectweb.asm=ALL-UNNAMED",
                            "-d", classes, ROOT / "tools/PackClientQa.java"], check=True)
            subprocess.run(["jar", "cfm", directory / "qa-agent.jar", manifest, "-C", classes, "."], check=True)
    if files:
        prepare_naval(game, files)
    # CTOV pools and templates are already imported in salmoura.nbt. Avoid global village and loot injection.
    env = os.environ.copy()
    env["PIRATES_QA_REMAKE"] = "1" if args.remake else "0"
    env["PIRATES_QA_SURVIVE"] = args.survive
    env["PIRATES_QA_VOYAGE"] = "1" if args.voyage else "0"
    env["PIRATES_QA_ENTRANCES"] = "1" if args.entrances else "0"
    env["PIRATES_QA_PATHS"] = "1" if args.paths_only else "0"
    env["PIRATES_QA_ACTIVITY_ONLY"] = "1" if args.activity_only else "0"
    for key in ("PIRATES_MQDK_STOP_DRY", "PIRATES_MQDK_REJOIN"):
        env.pop(key, None)
    if client:
        # Veil scans PATH for RenderDoc before the game starts. Some Windows
        # launchers leave a literal <graalvm> placeholder in that list.
        if os.name == "nt":
            env["PATH"] = os.pathsep.join(p for p in env["PATH"].split(os.pathsep)
                                         if "<graalvm>" not in p.lower())
        # Pirate Maps asks for Corpse 1.1.23, which has not been published. The override lets the 1.1.22 in the pack load.
        (game / "config").mkdir(exist_ok=True)
        early = "earlyWindowControl = false\n" if os.environ.get("PIRATES_QA_SKIP_EARLY_WINDOW") == "1" else ""
        (game / "config/fml.toml").write_text(early + ('[dependencyOverrides]\npirate_maps = ["-corpse"]\n' if any(f.startswith("corpse-") for f in files) else ""), encoding="utf8")
        env["PIRATES_MQDK_FULL"] = str(args.full_pack).lower()
        env["PIRATES_MQDK_REMOTE"] = str(args.remote).lower()
        env["PIRATES_MQDK_COAST"] = str(args.coast).lower()
        env["PIRATES_MQDK_HOUSING"] = str(args.housing).lower()
        env["PIRATES_MQDK_WALK"] = str(args.walk).lower()
        env["PIRATES_MQDK_GUIDE"] = str(args.guide).lower()
        env["PIRATES_MQDK_MARKET"] = str(args.market).lower()
        env["PIRATES_MQDK_LAND"] = str(args.land).lower()
        env["PIRATES_MQDK_ROW"] = str(args.row).lower()
        env["PIRATES_MQDK_VOLCANO_GATE"] = str(args.volcano_gate).lower()
        env["PIRATES_MQDK_APPROACHES"] = str(args.approaches).lower()
        env["PIRATES_MQDK_STILL_WATER"] = str(args.still_water).lower()
        env["PIRATES_MQDK_LOFT"] = str(args.loft).lower()
        env["PIRATES_MQDK_WORKSHOPS"] = str(args.workshops).lower()
        env["PIRATES_MQDK_INTERIORS"] = str(args.interiors).lower()
        env["PIRATES_MQDK_BEACHES"] = str(args.beaches).lower()
        env["PIRATES_MQDK_WHOLE_MAP"] = str(args.whole_map).lower()
        env["PIRATES_MQDK_ISLANDS"] = ",".join(args.island)
        env["PIRATES_MQDK_DISTRICTS"] = str(args.districts).lower()
        (game / "tmp").mkdir()
        config = game / "config"
        config.mkdir(exist_ok=True)
        (config / "create_submarine-client.toml").write_text(
            "[client]\ndisableStartupScreens = true\nphotosensitiveMode = true\npressureEffects = false\n", encoding="utf-8")
        (config / "create_submarine_client_state.json").write_text(
            json.dumps({"safetyScreenSeen": True, "pressureChoiceSeen": True}), encoding="utf-8")
        (config / "create_submarine-server.toml").write_text("[mechanics]\nalarmSteadyLight = true\n", encoding="utf-8")
        # Telas de primeira abertura cobririam as fotos.
        (config / "villagersreborn.toml").write_text('[appearance]\n\tnewWorldSkinType = "MODERN"\n', encoding="utf-8")
        (config / "punchy_moves").mkdir(exist_ok=True)
        (config / "punchy_moves/tutorial_seen_v1").write_text("", encoding="utf-8")
        (config / "sableseas-client.toml").write_text('preset = "LOW"\n', encoding="utf-8")
        if args.shaderpack:
            (game / "shaderpacks").mkdir(exist_ok=True)
            shutil.copyfile(args.shaderpack, game / "shaderpacks/qa.zip")
            (config / "iris.properties").write_text("enableShaders=true\nshaderPack=qa.zip\ndisableUpdateMessage=true\n", encoding="utf-8")
        env.update(PIRATES_MQDK_CLIENT_ROOT=str(directory), PIRATES_MQDK_SEED=str(args.seed))
        (game / "options.txt").write_text("lang:pt_br\nonboardAccessibility:false\npauseOnLostFocus:false\n"
                                          "tutorialStep:none\nguiScale:2\nrenderDistance:7\nsimulationDistance:5\n"
                                          "maxFps:45\nsoundCategory_master:0.0\n", encoding="utf-8")
    else:
        env.update(PIRATES_MQDK_ROOT=str(directory), PIRATES_MQDK_PROFILE=args.profile)
        (game / "server.properties").write_text("view-distance=4\nsimulation-distance=4\n", encoding="utf-8")
    tasks = ["compileJava", "runClientLite" if client else "runGameTestServer"]
    if args.build:
        tasks.append("build")
    evidence = directory / "evidence"
    def execute(output):
        timeout = str(7200*len(args.island)) if args.whole_map else str(max(1200,180*len(args.island))) if args.island or args.full_pack or args.coast or args.row else "600"
        cmd = [sys.executable, qa, "run", ROOT, *tasks, "--out", output, "--timeout", timeout]
        if not args.island:
            return subprocess.run(cmd, cwd=ROOT, env=env)
        from smp_gallery import build as publish
        previous = {}
        with subprocess.Popen(cmd, cwd=ROOT, env=env) as runner:
            while runner.poll() is None:
                try:
                    runner.wait(timeout=12)
                except subprocess.TimeoutExpired:
                    try:
                        current = {f.name:f.stat().st_mtime_ns for f in (game/"island-maps").glob("*.png")}
                        if current != previous:
                            publish()
                            previous = current
                    except OSError as exc:
                        print("Gallery refresh pending", exc, flush=True)
            return subprocess.CompletedProcess(cmd, runner.returncode)

    try:
        if args.restart:
            first = directory / "before-restart"
            env["PIRATES_MQDK_STOP_DRY"] = "true"
            execute(first).check_returncode()
            del env["PIRATES_MQDK_STOP_DRY"]
            found = re.search(r"SMP client stopping on sand ([a-f0-9-]{36})",
                              (first / "gradle.log").read_text("utf-8", errors="replace"))
            save = game / "saves/qa-smp-naval"
            if not found or save.resolve() != save.absolute() or not (save / "level.dat").is_file():
                raise SystemExit("Missing dry-berth evidence or unsafe save path")
            (game / "screenshots/smp-0-praia.png").rename(first / "praia.png")
            (save / ".smp-dry-qa").write_text(found[1], encoding="ascii")
            env["PIRATES_MQDK_REJOIN"] = found[1]
        result = execute(evidence)
    finally:
        if args.restart:
            marker = game / "saves/qa-smp-naval/.smp-dry-qa"
            if marker.resolve() == marker.absolute():
                marker.unlink(missing_ok=True)
        # Only discard this profile's copies. Keep the world and all evidence.
        for name in files:
            copy = game / "mods" / name
            if copy.is_file() and copy.resolve().is_relative_to(directory.resolve()):
                copy.unlink()
    if args.island:
        from smp_gallery import build as refresh_gallery
        refresh_gallery()
    if result.returncode:
        raise SystemExit(result.returncode)
    log = (evidence / "gradle.log").read_text("utf-8", errors="replace")
    if client:
        loaded = sorted(set(re.findall(r"mod/([a-z0-9_]+)", "\n".join(
            line for line in log.splitlines() if "Reloading ResourceManager:" in line))))
        active = verify_pack(game, inventory, evidence) if args.full_pack else set()
        (evidence / "mods.json").write_text(json.dumps(
            {"jars": files, "requested": args.mod, "resourcePacks": loaded,
             "activeFullPack": sorted(active), "fightingProduction": args.fighting_production}, indent=2), encoding="utf-8")
        if missing := sorted(set(args.mod) - set(loaded)):
            raise SystemExit(f"Requested client mods absent from resource reload: {missing}")
    if not (game / "logs/latest.log").is_file():
        raise SystemExit("Missing isolated server log")
    if args.survive:
        results = [line.split("RESULTADO ",1)[1] for line in log.splitlines() if "SMP survive RESULTADO" in line]
        (evidence/"survival.txt").write_text("\n".join(results)+"\n", encoding="utf-8")
        print("\n".join(results))
        if "SMP coast completed" not in log or any("| FALHOU" in line for line in results):
            raise SystemExit("Survival checks failed")
        return
    if args.remake:
        if "SMP coast completed" not in log:
            raise SystemExit("Remake cameras did not finish")
        print("Remake cameras finished; photos need visual review")
        return
    if args.activity_only:
        if "SMP coast completed" not in log or "não terminou de renderizar" in log:
            raise SystemExit("Incomplete activity render")
        failures=[]
        for key in args.island:
            if args.paths_only:
                if not re.search(rf"SMP streets {re.escape(key)} ms=\d+ probes=([1-9]\d*) cells=\1\b",log):
                    failures.append(key+" heights")
                for view in ("tracado","acesso"):
                    if not any((game/"screenshots").glob(f"*-{key}-{view}.png")):
                        failures.append(key+" "+view)
                for check,extra in (("routes",[]),("lanes",[]),("walk_grid",["--lots"])):
                    path=evidence/(key+"-"+check+".txt")
                    with path.open("wb") as output:
                        status=subprocess.run([sys.executable,"-X","utf8",ROOT/f"tools/smp_verify_{check}.py",
                            directory.name.removeprefix("mqdk-client-"),key,*extra],stdout=output,stderr=subprocess.STDOUT)
                    if status.returncode:
                        failures.append(str(path))
                continue
            if args.voyage:
                if f"SMP survival success {key} " not in log or not any((game/"screenshots").glob(f"*-{key}-visita-atividade.png")):
                    failures.append(key)
                continue
            if args.entrances:
                if not any((game/"screenshots").glob(f"*-{key}-entrada-atividade.png")) or not re.search(
                        rf"SMP doorway {re.escape(key)} checked=[1-9]\d* blocked=0\b",log):
                    failures.append(key)
                continue
            path=evidence/(key+"-activity.txt")
            with path.open("wb") as output:
                status=subprocess.run([sys.executable,"-X","utf8", ROOT/"tools/smp_verify_activity.py",
                                       directory.name.removeprefix("mqdk-client-"),key],
                                      stdout=output,stderr=subprocess.STDOUT)
            if status.returncode:
                failures.append(str(path))
        if failures:
            raise SystemExit(f"Scenario failed: {failures}")
        if args.paths_only:
            print("Procedural paths checked. Full visual review outstanding.")
            return
        print("Survival scenarios passed." if args.voyage else "Activity locations only. Full island review outstanding.")
        return
    if args.market:
        if "SMP market completed in survival" not in log or not all(
                (game / "screenshots" / f"mercado-{v}.png").is_file() for v in ("banca", "ofertas", "saldo")):
            raise SystemExit("Missing market transaction or screenshots")
    elif args.loft:
        if ("SMP walk completed in survival" not in log or "SMP confirmed structure masons_house_1 at " not in log
                or not all((game / "screenshots" / f"percurso-{view}.png").is_file()
                           for view in ("masons_house_1-dentro", "patamar", "andar", "fundos", "retorno"))):
            raise SystemExit("Missing loft or rear exit")
    elif args.interiors:
        styles = ("masons_house_1", "butcher_shop_1") if args.workshops else ("ctov_beach", "ctov_plains")
        required = [f"percurso-{style}-{view}.png" for style in styles
                    for view in ("porta","dentro","saida")]
        required.extend(f"percurso-rua-{i}.png" for i in range(1, 4))
        if ("SMP walk completed in survival" not in log or log.count("SMP confirmed structure ")!=2
                or any(f"SMP confirmed structure {style} at " not in log for style in styles)
                or "SMP residential street steps=" not in log
                or not all((game / "screenshots" / view).is_file() for view in required)):
            raise SystemExit("Missing house visit, structure discovery or survival route")
    elif args.island:
        habitats=habitat_report(log, evidence)
        print("Outside pool observations:", habitats)
        if __package__:
            from .smp_escopo import fila, vistas
        else:
            from smp_escopo import fila, vistas
        scopes = fila()
        sup_path = ROOT / "docs/smp/coordenacao/fila-superficie.json"
        if sup_path.is_file():
            scopes = {**scopes, **json.loads(sup_path.read_text("utf8"))}
        missing = [f"{key}-{view}" for key in args.island
                   for view in vistas(scopes.get(key, {}).get("tipo", "destino"), key in towns)
                   if not any((game / "screenshots").glob(f"*-{key}-{view}.png"))]
        missing.extend(f"{key}-destino" for key in args.island if key in destinations
                       and not any((game/"screenshots").glob(f"*-{key}-destino.png")))
        if "ilha_das_mulheres" in args.island and not any((game/"screenshots").glob("*-ilha_das_mulheres-alvos.png")):
            missing.append("ilha_das_mulheres-alvos")
        if "ilha_violao" in args.island and not any((game/"screenshots").glob("*-ilha_violao-cordas.png")):
            missing.append("ilha_violao-cordas")
        if "ilha_real_dominada" in args.island:
            if "SMP royal menu providers 19" not in log:
                missing.append("ilha_real_dominada-menus")
            for room in ("despensa", "tesouro", "fundeio"):
                if not any((game/"screenshots").glob(f"*-ilha_real_dominada-{room}.png")):
                    missing.append(f"ilha_real_dominada-{room}")
        for site in districts:
            if site["id"] in args.island and site.get("uniqueClearings"):
                for name in site["outposts"]:
                    shot=site["id"]+"-posto-"+name
                    if not any((game/"screenshots").glob(f"*-{shot}.png")):
                        missing.append(shot)
                path=evidence/(site["id"]+"-clearings.txt")
                with path.open("wb") as output:
                    check=subprocess.run([sys.executable,"-X","utf8",ROOT/"tools/smp_verify_clearings.py",
                                          directory.name.removeprefix("mqdk-client-"),site["id"],
                                          *(["--fleet"] if site.get("fleet") else [])],
                                         stdout=output,stderr=subprocess.STDOUT)
                if check.returncode:
                    missing.append(f"Saved clearing verification failed. See {path}")
            if site["id"] in args.island and site["layout"] in ("routes","stilts"):
                for name in site["outposts"]:
                    shot=site["id"]+"-posto-"+name
                    if not any((game/"screenshots").glob(f"*-{shot}.png")):
                        missing.append(shot)
                path=evidence/(site["id"]+"-routes.txt")
                with path.open("wb") as output:
                    check=subprocess.run([sys.executable,"-X","utf8",ROOT/"tools/smp_verify_routes.py",
                                          directory.name.removeprefix("mqdk-client-"),site["id"]],
                                         stdout=output,stderr=subprocess.STDOUT)
                if check.returncode:
                    missing.append(str(path))
            if site["id"] in args.island and site["layout"]=="amphitheatre":
                for suffix in ("entrada","pista","tunel","arquibancada","galeria-sul","galeria-norte"):
                    shot=site["id"]+"-"+suffix
                    if not any((game/"screenshots").glob(f"*-{shot}.png")):
                        missing.append(shot)
            if site["id"] in args.island and site["layout"]=="hillside":
                for suffix in ("cozinha","colina","trilha","crista","borda-east","borda-west","borda-north","borda-south"):
                    shot=site["id"]+"-"+suffix
                    if not any((game/"screenshots").glob(f"*-{shot}.png")):
                        missing.append(shot)
        for key, structure in required_encounters:
            view = key + "-achado-" + structure.split(":")[1].replace("/", "_")
            starts = log.count("SMP encounter " + structure + " ")
            if starts != 1 or not any((game/"screenshots").glob(f"*-{view}.png")):
                missing.append(f"{key}/{structure} (starts={starts}, expected 1 and a photo)")
        coverage = "full" if args.whole_map else "*"
        missing.extend(f"{key}-map" for key in args.island
                       if not any((game/"island-maps").glob(f"{key}@{args.seed}@*@*@{coverage}.png")))
        if any(site["id"] in args.island and site.get("habitat") for site in districts):
            path=evidence/"habitat-loot.txt"
            with path.open("wb") as output:
                check=subprocess.run([sys.executable,"-X","utf8",ROOT/"tools/smp_verify_habitats.py",
                                      directory.name.removeprefix("mqdk-client-")],
                                     stdout=output,stderr=subprocess.STDOUT)
            if check.returncode:
                missing.append(f"Incomplete habitat loot evidence. See {path}")
        if "bioma_clover_plains" in args.island:
            path = evidence / "giant-clovers.txt"
            with path.open("wb") as output:
                check = subprocess.run([sys.executable, "-X", "utf8", ROOT/"tools/smp_verify_clover.py",
                                        directory.name.removeprefix("mqdk-client-")],
                                       stdout=output, stderr=subprocess.STDOUT)
            if check.returncode:
                missing.append(f"Incomplete giant clover evidence. See {path}")
        if "SMP island activity failed" in log:
            raise SystemExit(f"Island activity failed after capture. Check {evidence / 'gradle.log'}")
        if "SMP coast completed" not in log:
            missing.append("SMP coast completed")
        if "não terminou de renderizar" in log:
            missing.append("unfinished scene render")
        if "ilha_das_mares" in args.island and not any((game/"screenshots").glob("*-ilha_das_mares-posto-tide_vault.png")):
            missing.append("ilha_das_mares-posto-tide_vault")
        if args.island==["ilha_das_mares"] and "SMP tide exit passed " not in log:
            missing.append("Missing high tide exit evidence")
        if missing:
            raise SystemExit(f"Incomplete island survey: {missing}")
        verify_saved_islands(directory,args.island)
        if len(args.island)==1 and args.island[0] in ("ilha_do_coliseu","ilha_dos_pequeninos","ilha_real_dominada"):
            if args.island[0]=="ilha_real_dominada":
                from smp_verify_shire import check_saved_purchases
                check_saved_purchases(directory.name.removeprefix("mqdk-client-"),"ilha_real_dominada")
            if "SMP survival trades passed "+args.island[0] not in log:
                raise SystemExit("Missing survival trade verification")
            if args.island[0]=="ilha_dos_pequeninos" and "SMP kitchen crafting passed" not in log:
                raise SystemExit("Missing kitchen crafting verification")
            if args.island[0]=="ilha_do_coliseu":
                lap = re.search(r"SMP arena survival lap ticks=([1-9]\d*)", log)
                restored = re.search(r"SMP arena rejoined with idle finish ticks=([1-9]\d*)", log)
                if not lap or not restored or lap[1]!=restored[1] or not (game/"screenshots/coliseu-volta.png").is_file():
                    raise SystemExit("Missing lap, screenshot or matching personal best after reconnect")
                if "SMP stand survival reached birch Y=70" not in log or not (game/"screenshots/coliseu-assento.png").is_file():
                    raise SystemExit("Missing survival access to the west stand")
        if habitats["disallowed_origin"]:
            raise SystemExit(f"Disallowed natural spawn. See {evidence / 'habitats.json'}")
    elif args.beaches:
        missing = [f"costa-{side}-{view}" for side in ("leste","sul","oeste","norte")
                   for view in ("aerea","mar","interior","noite")
                   if not any((game / "screenshots").glob(f"*-costa-{side}-{view}.png"))]
        if missing or "SMP coast completed" not in log or "não terminou de renderizar" in log:
            raise SystemExit(f"Incomplete beach survey: {missing}")
    elif args.districts:
        required = ("noroeste", "nordeste", "sudoeste", "sudeste", "enseada", "portao", "bairro-noite")
        missing = [v for v in required if not any((game / "screenshots").glob(f"*-reino-{v}.png"))]
        if missing or "SMP coast completed" not in log or "não terminou de renderizar" in log:
            raise SystemExit(f"Incomplete district survey. Missing photos {missing}")
    elif args.still_water:
        if ("SMP coast completed" not in log or "SMP approach reino-leste-chegada" not in log
                or not any((game / "screenshots").glob("*-reino-leste-chegada.png"))):
            raise SystemExit("Missing still-water control")
    elif args.approaches:
        required = [f"reino-{side}-{view}" for side in ("leste","sul","oeste","norte")
                    for view in ("areia","partida","chegada","noite")] + ["reino-guindaste-noite"]
        missing = [view for view in required if not any((game / "screenshots").glob(f"*-{view}.png"))]
        if missing or "SMP coast completed" not in log or "SMP quay lit 25/25" not in log:
            raise SystemExit(f"Missing approach or lighting evidence. Missing photos {missing}")
    elif client:
        if "SMP border passed push pull flow fire and outside controls" not in log:
            raise SystemExit("Missing kingdom border controls")
        if "SMP border passed lava, placement, axe, ignition, buckets, explosion and ordinary table controls" not in log:
            raise SystemExit("Missing pier interactions or ordinary table control")
        if "SMP Create breaker protected inside and broke outside" not in log:
            raise SystemExit("Missing Create breaker checks")
        if "SMP kingdom protected breaking and PvP" not in log:
            raise SystemExit("Missing kingdom protection events")
        if args.row:
            verify_row(log, game)
            if args.land:
                if ("SMP walk completed in survival" not in log or "SMP landing confirmed" not in log
                        or not all((game / "screenshots" / f"percurso-{view}.png").is_file()
                                   for view in ("desembarque", "passarela", "oficina", "banco"))):
                    raise SystemExit("Incomplete landing or walk to bank")
        elif "SMP client completed local return" not in log or len(list((game / "screenshots").glob("smp-*.png"))) != (8 if args.remote else 6):
            raise SystemExit("Missing client crossing or screenshots")
        if "SMP oar moved raft" not in log:
            raise SystemExit("No propulsion evidence")
        if args.remote and ("SMP isolated sky pool ready" not in log or "SMP client synchronized smp-6-retorno.png" not in log):
            raise SystemExit("Missing remote trip")
        if args.guide:
            if "SMP guide completed" not in log or "SMP chart layout checked" not in log or not all(
                    (game / "screenshots" / f"guia-{i}.png").is_file() for i in range(3)):
                raise SystemExit("Missing personal chart pages")
        elif args.walk:
            for view in ("cais", "ponte", "banco", "salao", "portao", "fortaleza"):
                if not (game / "screenshots" / f"percurso-{view}.png").is_file():
                    raise SystemExit(f"Missing survival walk photo {view}")
            if "SMP walk completed in survival" not in log:
                raise SystemExit("Missing survival walk evidence")
        elif args.coast:
            required = {f"costa-{side}-{view}" for side in ("leste", "sul", "oeste", "norte")
                        for view in ("aerea", "mar", "interior", "noite")}
            required.update("reino-" + view for view in (
                "porto", "cais", "castelo", "subsolo", "ponte", "subida", "colina", "praca",
                "entrada", "leste", "norte", "sul", "panorama", "noite", "mercado", "plataforma", "cartografo"))
            if args.housing:
                required = {"reino-ponte", "reino-ctov_beach", "reino-ctov_plains"}
            missing = sorted(view for view in required if not any((game / "screenshots").glob(f"*-{view}.png")))
            if "SMP coast completed" not in log or missing or "não terminou de renderizar" in log:
                raise SystemExit(f"Incomplete coastal survey. Missing {missing}")
    elif naval:
        for marker in ("SMP nine simulated logins reconnected", "SMP nine owners launched",
                       "SMP nine rafts stable", "SMP raft stayed on sand", "SMP traffic refused occupied arrival",
                       "SMP crew regression returned", "completed 100 round trips at each offset", "SMP crew recovered both passengers",
                       "SMP crew completed 100 loaded round trips at each offset",
                       "SMP crew cancelled disconnected departure", "SMP Create mill kept speed",
                       "SMP crew destinations unloaded", "SMP swivel kept two bodies and refused attached steel rope",
                       "SMP both destinations unloaded"):
            if marker not in log:
                raise SystemExit(f"Missing naval evidence: {marker}")
    if args.build:
        version = next(line.split("=", 1)[1].strip() for line in (ROOT / "gradle.properties").read_text().splitlines()
                       if line.startswith("mod_version="))
        jar = build / "libs" / f"tpirateswg-{version}.jar"
        checks = []
        for preset in ("natural_islands", "legacy_islands", "smp"):
            checks.extend(["--require", f"data/tpirateswg/worldgen/world_preset/{preset}.json"])
        checks.extend(["--deny", r"ClientQa.*\.class$|GameTest.*\.class$|_test\.nbt$|\.jpe?g$|\.jar$"])
        subprocess.run([sys.executable, qa, "jar", jar, *checks], cwd=ROOT, env=env, check=True)
        shutil.copyfile(jar, evidence / jar.name)


if __name__ == "__main__":
    main()
