# go.sh <roteiro> [args jvm]: fila, copia limpa do mundo com nome proprio, JAR novo, jogo dirigido por arquivo
S=TROQUE_AQUI; R=F:/Minecraft/PiratesWorldGen/tmp-principal/real; r=$1; shift
V=F:/Minecraft/PiratesWorldGen/tmp-principal/VEZ
while :; do bash $S/fila.sh || exit 1; mkdir $V 2>/dev/null && break; sleep 5; done
trap 'rmdir $V' EXIT
[ -n "$COMP" ] && { bash tools/teste/comp.sh compileJava processResources jar || exit 1; }
rm -rf $R/saves/principal; cp -r "/c/Users/toins/AppData/Roaming/PrismLauncher/instances/pirata aiai novo/minecraft/saves/${MUNDO:-FLOODBORN 2}" $R/saves/principal; rm -f $R/saves/principal/session.lock
cp F:/Minecraft/PiratesWorldGen/principal-ceu-inferno/build/libs/tpirateswg-2.0.0.jar $R/mods/ && unzip -tqq $R/mods/tpirateswg-2.0.0.jar >/dev/null || exit 1
cd $S; HEAP=${HEAP:-5g} GC=${GC:--XX:+UseG1GC} python prod.py $R ${LIM:-600} -Dtpirateswg.roteiro=$S/$r "$@" > prod_run.log 2>&1
rm -rf $R/saves/principal
