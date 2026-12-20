"""Cadastro local das contas de coordenação das ilhas."""
import argparse
import json
import re
from pathlib import Path


ROOT = Path(__file__).resolve().parents[1] / "docs/smp/coordenacao"
DATABASE = ROOT / "contas.json"
LOCK = ROOT / ".cadastro.lock"

MAILBOX = """# {account}

## Ordens · conta principal

Registre data, ordem, IDs das ilhas, worktree, branch, arquivos permitidos,
resultado esperado, evidência exigida e verificação mínima.

## Devolutivas · conta trabalhadora

Registre data, ordem, IDs, branch, commit, alterações por ilha para
`--mudanca`, fontes, evidência, compilação, bloqueios e verificações de QA.

## Feedback · conta principal

Registre data, ordem, IDs, resultado da integração, rodada, evidência do QA
e correções pendentes.
"""


def load():
    return json.loads(DATABASE.read_text(encoding="utf-8"))


def register(account):
    if not re.fullmatch(r"[a-z][a-z0-9-]{0,39}", account):
        raise ValueError("Use um ID de até 40 caracteres com letras minúsculas, números e hífens.")
    try:
        with LOCK.open("x", encoding="utf-8") as lock:
            lock.write(account + "\n")
    except FileExistsError as exc:
        raise ValueError("Cadastro ocupado. Aguarde o outro cadastro e tente novamente.") from exc
    try:
        data = load()
        if any(row["id"] == account for row in data["contas"]):
            raise ValueError(f"Conta já cadastrada: {account}")
        mailbox = ROOT / "caixas" / f"{account}.md"
        with mailbox.open("x", encoding="utf-8") as output:
            output.write(MAILBOX.format(account=account))
        temporary = DATABASE.with_suffix(".json.tmp")
        try:
            data["contas"].append({"id": account, "papel": "trabalhadora"})
            temporary.write_text(json.dumps(data, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
            temporary.replace(DATABASE)
        except OSError:
            mailbox.unlink()
            temporary.unlink(missing_ok=True)
            raise
        print(f"{account} · {mailbox}")
    finally:
        LOCK.unlink()


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    commands = parser.add_subparsers(dest="command", required=True)
    commands.add_parser("listar")
    commands.add_parser("fila").add_argument("conta", nargs="?")
    commands.add_parser("cadastrar").add_argument("id")
    args = parser.parse_args()
    try:
        if __package__:
            from .smp_escopo import TIPOS, fila
        else:
            from smp_escopo import TIPOS, fila
        if args.command == "fila":
            for key, row in fila().items():
                if not args.conta or args.conta == row["conta"]:
                    print(row["conta"] or "Fora da fila", key, TIPOS[row["tipo"]], row["estado"], sep=" · ")
            return
        if args.command == "cadastrar":
            register(args.id)
        else:
            accounts = load()["contas"]
            workers = sum(row["papel"] == "trabalhadora" for row in accounts)
            print(f"{len(accounts)} conta(s) · {len(accounts) - workers} principal · {workers} trabalhadora(s)")
            for row in accounts:
                print(f'{row["id"]} · {row["papel"]} · caixas/{row["id"]}.md')
    except (OSError, ValueError) as exc:
        parser.exit(1, f"{exc}\n")


if __name__ == "__main__":
    main()
