# vigia_mem.sh <teto MB> : le o heap do cliente que abri a cada 5 s; cheio 4 vezes seguidas = histograma e retrato
S=C:/Users/toins/AppData/Local/Temp/claude/s/567898896614/scratchpad; J=C:/Users/toins/OneDrive/Desktop/Misc/graalvm-jdk-21.0.11+9.1/bin; D=F:/Minecraft/PiratesWorldGen/tmp-principal/dump
cheio=0; feito=0; nada=0; : > $S/mem.txt; sleep 90
while [ $nada -lt 12 ]; do
  P=$(tail -1 $S/meus.pid | grep -o "[0-9]*" | head -1); U=$($J/jcmd $P GC.heap_info 2>/dev/null | grep -o "used [0-9]*K" | head -1 | grep -o "[0-9]*")
  if [ -z "$U" ]; then nada=$((nada+1)); sleep 5; continue; fi
  nada=0; U=$((U/1024)); echo "$(date +%H:%M:%S) $U" >> $S/mem.txt
  if [ $U -gt $1 ]; then cheio=$((cheio+1)); else cheio=0; fi
  if [ $cheio -ge 4 ] && [ $feito = 0 ] && [ -n "$DUMP" ]; then feito=1; $J/jcmd $P GC.class_histogram > $S/cheio.txt 2>&1; $J/jcmd $P GC.heap_dump $D/cheio.hprof >> $S/mem.txt 2>&1; fi
  sleep 5
done
