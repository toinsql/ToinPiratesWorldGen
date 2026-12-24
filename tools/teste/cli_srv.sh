# cliente contra o servidor dedicado de teste: cli_srv.sh <roteiro sem .txt> [HEAP]
S=C:/Users/toins/AppData/Local/Temp/claude/s/567898896614/scratchpad; R=F:/Minecraft/PiratesWorldGen/tmp-principal/real; cd $S; n=$1
mkdir -p ${n}med; rm -f $R/medidas/*
MANTEM=1 HEAP=${2:-2800m} LIM=${LIM:-1100} GC=-XX:+UseG1GC bash go.sh $n.txt > go_$n.txt 2>&1
cp $R/medidas/* ${n}med/; cp $R/logs/latest.log ${n}med/$n.log; echo fim >> go_$n.txt
grep -a ROTEIRO ${n}med/$n.log | grep "MEDIDA\|MEMORIA" | cut -c60-520
