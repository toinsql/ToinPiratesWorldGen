# Fila do autor (23/12): so passa depois de 15 s seguidos sem nenhum outro cliente de Minecraft.
S=C:/Users/toins/AppData/Local/Temp/claude/s/422203442070/scratchpad
desde=0; avisou=0; fim=$((SECONDS+${FILA_MAX:-10800}))
while :; do
  if powershell -NoProfile -File $S/mc_running.ps1 >/dev/null; then
    [ $desde = 0 ] && desde=$SECONDS
    [ $((SECONDS-desde)) -ge ${FILA:-16} ] && { echo "$(date +%T) fila livre"; exit 0; }
  else
    desde=0; [ $avisou = 0 ] && { echo "$(date +%T) outro cliente aberto, aguardando"; avisou=1; }
  fi
  [ $SECONDS -gt $fim ] && { echo "fila esgotou"; exit 1; }
  sleep 3
done
