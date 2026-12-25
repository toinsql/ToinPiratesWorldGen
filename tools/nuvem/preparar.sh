#!/usr/bin/env bash
# Prepara uma maquina limpa (nuvem, Linux) para compilar o mod. Os mods de terceiros nao ficam neste repositorio, por
# licenca: vem do manifesto publico do pacote FLOODBORN, com o sha512 conferido.
#   bash tools/nuvem/preparar.sh          so o que a compilacao pede
#   bash tools/nuvem/preparar.sh tudo P   o pacote inteiro na pasta P, para abrir cliente ou servidor
set -euo pipefail
cd "$(dirname "$0")/../.."
BASE=https://raw.githubusercontent.com/toinsql/FLOODBORN/main
curl -fsSL "$BASE/manifesto.txt" -o /tmp/manifesto.txt
baixa() { # sha512 url destino
  if [ -f "$3" ] && echo "$1  $3" | sha512sum -c --quiet - 2>/dev/null; then return; fi
  mkdir -p "$(dirname "$3")"; curl -fsSL --retry 3 "$2" -o "$3.parte"
  echo "$1  $3.parte" | sha512sum -c --quiet -; mv "$3.parte" "$3"; echo "ok $3"
}
if [ "${1:-}" = tudo ]; then
  destino=${2:?pasta de destino}
  while IFS=$'\t' read -r modo soma tamanho caminho url; do
    [ "$modo" = floodborn ] && continue
    [ -n "${url:-}" ] || continue
    baixa "$soma" "$url" "$destino/$caminho"
  done < /tmp/manifesto.txt
  exit
fi
while IFS=$'\t' read -r modo soma tamanho caminho url; do
  case "$caminho" in
    mods/create-1.21.1-*|mods/createbigcannons-*|mods/irons_spellbooks-*|mods/fighting-arts-*|mods/curios-neoforge-*|mods/corpse-neoforge-*|mods/sable-neoforge-*) baixa "$soma" "$url" "run/$caminho";;
    mods/spmovesets-*) baixa "$soma" "$url" "run/compile-libs/$(basename "$caminho")";;
  esac
done < /tmp/manifesto.txt
mkdir -p run/compile-libs; cp tools/nuvem/aeroportals-1.21.1-1.2.0.jar run/compile-libs/
echo "Pronto. Agora: ./gradlew compileJava"
