# roda.sh <nome> [args jvm] : espera o cliente anterior, mundo limpo, roda nome.txt, guarda medidas e log em nome_med
S=C:/Users/toins/AppData/Local/Temp/claude/s/567898896614/scratchpad; R=F:/Minecraft/PiratesWorldGen/tmp-principal/real; n=$1; shift; cd $S
bash base.sh || exit 1
mkdir -p ${n}med; rm -f $R/medidas/*
MANTEM=1 HEAP=${HEAP:-3500m} LIM=${LIM:-500} GC=${GC:--XX:+UseG1GC} bash go.sh $n.txt "$@" > go_$n.txt 2>&1
cp $R/medidas/* ${n}med/; cp $R/logs/latest.log ${n}med/$n.log; echo fim >> go_$n.txt
grep -a "ROTEIRO" ${n}med/$n.log | grep "MEDIDA\|MEMORIA\|parada" | cut -c60-520
