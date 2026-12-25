#!/usr/bin/env bash
# Modelos das ilhas (run/config/tpirateswg/smp-structures): nao ficam no git, e sem eles o JAR nasce com o mundo vazio.
# Tira do ultimo JAR publicado no pacote, com o sha512 conferido.
set -euo pipefail
cd "$(dirname "$0")/../.."
curl -fsSL https://raw.githubusercontent.com/toinsql/FLOODBORN/main/manifesto.txt -o /tmp/manifesto.txt
linha=$(grep -P '\tmods/tpirateswg-' /tmp/manifesto.txt)
jar=/tmp/tpirateswg-publicado.jar
[ -f "$jar" ] || curl -fsSL --retry 3 "$(cut -f5 <<<"$linha")" -o "$jar"
echo "$(cut -f2 <<<"$linha")  $jar" | sha512sum -c --quiet -
mkdir -p run/config/tpirateswg/smp-structures
unzip -qjo "$jar" 'smp-structures/*.nbt' -d run/config/tpirateswg/smp-structures
echo "$(ls run/config/tpirateswg/smp-structures | wc -l) modelos"
