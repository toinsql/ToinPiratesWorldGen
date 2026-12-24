# go.sh <roteiro> [args jvm]: copia limpa do mundo, fila de 15 s, JAR novo, abre o jogo dirigido por arquivo
S=C:/Users/toins/AppData/Local/Temp/claude/s/567898896614/scratchpad; R=F:/Minecraft/PiratesWorldGen/tmp-principal/real; r=$1; shift
if [ -z "$MANTEM" ]; then rm -rf $R/saves/lag; cp -r "/c/Users/toins/AppData/Roaming/PrismLauncher/instances/pirata aiai novo/minecraft/saves/FLOODBORN 2" $R/saves/lag; rm -f $R/saves/lag/session.lock; for k in $APAGA; do rm -f $R/saves/lag/region/$k.mca $R/saves/lag/entities/$k.mca $R/saves/lag/poi/$k.mca; done; fi
bash $S/fila.sh || exit 1
until cp F:/Minecraft/PiratesWorldGen/principal-ceu-inferno/build/libs/tpirateswg-2.0.0.jar $R/mods/ && unzip -tqq $R/mods/tpirateswg-2.0.0.jar >/dev/null 2>&1; do sleep 3; done
cd $S; HEAP=${HEAP:-8g} GC=${GC:--XX:+UseG1GC} python prod.py $R ${LIM:-720} -Dtpirateswg.roteiro=$S/$r "$@" > prod_run.log 2>&1
