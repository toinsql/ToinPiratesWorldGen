# roda.sh <nome> <base> [largura altura] [args jvm] : cliente preso a 4 nucleos logicos, 3500 MB
S=C:/Users/toins/AppData/Local/Temp/claude/s/567898896614/scratchpad/q; N=F:/Minecraft/PiratesWorldGen/tmp-60; R=$N/real; n=$1; b=$2; w=${3:-1280}; h=${4:-720}; shift 4; cd $S
sed "s/@JAN@/$w $h/; s/@N@/$n/g" $b > $n.txt
bash fila.sh > go_$n.txt || exit 1
rm -rf $R/saves/lag; [ -e $R/saves/lag ] && exit 1; cp -r $N/base $R/saves/lag; rm -f $R/medidas/*; mkdir -p med_$n
cp ${JAR:-F:/Minecraft/PiratesWorldGen/otimizacao-60/build/libs/tpirateswg-2.0.0.jar} $R/mods/tpirateswg-2.0.0.jar && unzip -tqq $R/mods/tpirateswg-2.0.0.jar || exit 1
export CC="-XX:ActiveProcessorCount=${PROC:-4} -XX:+UnlockExperimentalVMOptions -XX:ReservedCodeCacheSize=512m -XX:G1HeapRegionSize=4M -XX:G1NewSizePercent=20 -XX:G1ReservePercent=15 -XX:MaxGCPauseMillis=40 -XX:G1MixedGCCountTarget=4 -XX:InitiatingHeapOccupancyPercent=20 -XX:+ParallelRefProcEnabled -XX:+PerfDisableSharedMem"
HEAP=3500m GC=${COLETOR:--XX:+UseG1GC} python prod.py $R ${LIM:-600} -Dtpirateswg.roteiro=$S/$n.txt "$@" > prod_run.log 2>&1
cp $R/medidas/* med_$n/ 2>/dev/null; cp $R/logs/latest.log med_$n/log.txt; echo fim >> go_$n.txt
