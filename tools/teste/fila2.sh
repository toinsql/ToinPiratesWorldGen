S=C:/Users/toins/AppData/Local/Temp/claude/s/567898896614/scratchpad; cd $S
AJ="-XX:+UnlockExperimentalVMOptions -XX:ReservedCodeCacheSize=512m -XX:G1HeapRegionSize=4M -XX:G1NewSizePercent=20 -XX:G1ReservePercent=15 -XX:MaxGCPauseMillis=40 -XX:G1MixedGCCountTarget=4 -XX:InitiatingHeapOccupancyPercent=20 -XX:+ParallelRefProcEnabled -XX:+PerfDisableSharedMem"
for n in "$@"; do
  [ -f para_fila ] && exit 0
  if [ $n = f5 ]; then CC="-XX:ReservedCodeCacheSize=240m" bash roda.sh $n; else CC="$AJ $EXTRA" LIM=${LIMI:-900} bash roda.sh $n; fi
done
