# mundo ja gerado da base -> saves/lag ; so com o cliente anterior fechado e a pasta limpa de verdade
R=F:/Minecraft/PiratesWorldGen/tmp-principal/real; S=C:/Users/toins/AppData/Local/Temp/claude/s/567898896614/scratchpad
[ -z "$JA" ] && { bash $S/fila.sh || exit 1; }
rm -rf $R/saves/lag; [ -e $R/saves/lag ] && { echo "mundo de teste preso"; exit 1; }
cp -r $R/lag_base $R/saves/lag; rm -f $R/saves/lag/session.lock
