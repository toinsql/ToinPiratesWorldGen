#!/usr/bin/env bash
# Um set de filmagem: abre o pacote inteiro com os JARs de verdade e troca ordens e takes com o GitHub enquanto o jogo roda.
# Pede: SALA, TOKEN, a pasta jars/ com os nossos mods e, se for o caso, extra/ com mais JARs. ORDENS e SAIDAS dizem as branches.
set -uo pipefail
RAIZ=$PWD; FERR=${FERR:-$RAIZ}; SAIDA=$RAIZ/saida; P=$RAIZ/jogo; LAR=$RAIZ/lar; mkdir -p $SAIDA $P
REPO=https://x-access-token:$TOKEN@github.com/$GITHUB_REPOSITORY.git; ORDENS=${ORDENS:-takes-ordens}; SAIDAS=${SAIDAS:-takes-saida}
export LARG=${LARG:-1920} ALT=${ALT:-1080} NOME=${NOME:-Toin}
cd $SAIDA; git init -q -b saida; git config user.name ci; git config user.email ci@users.noreply.github.com; cd $RAIZ
manda() { cd $SAIDA; git add -A; if ! git diff --cached --quiet 2>/dev/null; then git checkout -q --orphan n$RANDOM$RANDOM; git commit -q -m "set $SALA [skip ci]"; git push -q -f "$REPO" HEAD:refs/heads/$SAIDAS-$SALA; fi; cd $RAIZ; }
diz() { echo "$(date +%T) $*" | tee -a $SAIDA/estado.txt; }
diz baixando; manda
(python3 $FERR/tools/filme/abrir.py instala $LAR > instala.log 2>&1; echo "saiu $?" >> instala.log) &
(sudo apt-get update -qq && sudo apt-get install -y -qq xvfb libgl1-mesa-dri libglx-mesa0 mesa-utils libopenal1 ffmpeg imagemagick >/dev/null 2>&1) &
git clone -q --depth 1 https://github.com/toinsql/FLOODBORN.git fb
for i in 1 2 3 4 5 6; do (cd $FERR && bash tools/nuvem/preparar.sh tudo $RAIZ/pacote) > baixa.log 2>&1 && break; tail -3 baixa.log | tee -a $SAIDA/estado.txt; sleep 20; done
[ $(ls pacote/mods | wc -l) -gt 200 ] || { diz "pacote incompleto"; manda; exit 1; }
wait; tail -2 instala.log
cp -rl pacote/. $P/; cp -r fb/arquivos/. $P/
rm -f $P/mods/dynamic-fps-*.jar $P/mods/Toin-Pirate-Sable-Seas-*.jar $P/mods/fighting-arts-*.jar $P/mods/tpirateswg-*.jar; cp jars/*.jar $P/mods/; cp extra/*.jar $P/mods/ 2>/dev/null
# Os shaders da comparacao: so neste computador, direto da pagina oficial deles no Modrinth.
mkdir -p $P/shaderpacks shaders
for s in bsl-shaders kappa-shader complementary-unbound complementary-reimagined; do
  [ -s shaders/$s.zip ] || curl -fsSL -A floodborn-takes "https://api.modrinth.com/v2/project/$s/version" | python3 -c "
import json,sys
v=[x for x in json.load(sys.stdin) if '1.21.1' in x['game_versions']] or [None]
f=v[0]['files'][0] if v[0] else None
print(f['url'] if f else '')" | { read -r u && [ -n "$u" ] && curl -fsSL "$u" -o shaders/$s.zip; }
  [ -s shaders/$s.zip ] && cp shaders/$s.zip $P/shaderpacks/$s.zip || rm -f shaders/$s.zip
done
diz "mods $(ls $P/mods | wc -l) shaders $(ls $P/shaderpacks | tr '\n' ' ')"
sed -i '/earlyWindowControl/d' $P/config/fml.toml; sed -i '1i earlyWindowControl = false' $P/config/fml.toml
sed -i '/^renderDistance/d;/^simulationDistance/d' $P/options.txt; printf 'renderDistance:12\nsimulationDistance:8\nmaxFps:60\nenableVsync:false\npauseOnLostFocus:false\nsoundCategory_master:0.0\nguiScale:3\nfullscreen:false\n' >> $P/options.txt
export LIBGL_ALWAYS_SOFTWARE=1 GALLIUM_DRIVER=llvmpipe ALSOFT_DRIVERS=null MESA_GL_VERSION_OVERRIDE=4.6 MESA_GLSL_VERSION_OVERRIDE=460 PIRATES_QA=filme SABLESEAS_PERFIL=BONITO
touch ordens.txt; diz abrindo; manda
timeout ${LIMITE:-19800} xvfb-run -a -s "-screen 0 ${LARG}x${ALT}x24" python3 $FERR/tools/filme/abrir.py joga $LAR $P ${HEAP:-8g} -Dtpirateswg.roteiro=$RAIZ/ordens.txt > jogo.log 2>&1 &
JOGO=$!
git init -q -b x controle; declare -A FEITO; n=0
troca() {
  if git -C controle fetch -q --depth 1 "$REPO" $ORDENS 2>/dev/null; then
    git -C controle show FETCH_HEAD:$SALA.txt > novas.txt 2>/dev/null && [ $(wc -l < novas.txt) -gt $(wc -l < ordens.txt) ] && {
      tail -n +$(($(wc -l < ordens.txt)+1)) novas.txt > trecho.txt
      # Linha com ! e para a maquina, o resto e para o jogo.
      while IFS= read -r l; do case "$l" in '!'*) (cd $P; timeout 200 bash -c "${l#!}") >> $SAIDA/cmd.txt 2>&1 < /dev/null; echo >> ordens.txt ;; *) printf '%s\n' "$l" >> ordens.txt ;; esac; done < trecho.txt; }
  fi
  for f in $P/screenshots/*.png; do [ -f "$f" ] || continue; b=$(basename $f .png); sleep .5; convert "$f" -resize '1280x>' -quality 85 $SAIDA/$b.jpg && rm "$f"; done
  for f in medidas_ilhas.txt chao.txt medidas/conves.txt; do [ -f $P/$f ] && cp $P/$f $SAIDA/$(basename $f); done
  for d in $P/filme/*/; do [ -f "$d/pronto" ] || continue; b=$(basename $d)
    ffmpeg -loglevel error -y -framerate 24 -i $d/q%04d.png -vf "scale=out_color_matrix=bt709:out_range=tv,format=yuv420p" -c:v libx264 -crf 13 -preset medium -colorspace bt709 -color_primaries bt709 -color_trc bt709 -movflags +faststart $SAIDA/f_$b.mp4 < /dev/null
    q=$(ls $d/q*.png | wc -l); convert $d/q0000.png $d/q$(printf %04d $((q/4))).png $d/q$(printf %04d $((q/2))).png $d/q$(printf %04d $((q*3/4))).png $d/q$(printf %04d $((q-1))).png -resize 640x miff:- | montage - -tile 3x -geometry +3+3 -quality 85 $SAIDA/f_$b.jpg; rm -rf $d; done
  grep -aE 'ROTEIRO|FALHA|floodborn\]|ShaderCompile|OutOfMemory|sableseas\]' jogo.log | tail -400 | cut -c1-2500 > $SAIDA/diario.txt
  { free -m | sed -n 2,3p; uptime; df -h . | tail -1; tail -4 jogo.log | cut -c1-300; } > $SAIDA/maquina.txt
}
while kill -0 $JOGO 2>/dev/null; do sleep 4; n=$((n+1)); troca; [ $((n % 2)) = 0 ] && manda; done
troca; diz "jogo fechou"; grep -aE 'ERROR|FATAL|Caused by|ModLoading' jogo.log | head -120 | cut -c1-700 > $SAIDA/fim.txt; tail -40 jogo.log | cut -c1-500 >> $SAIDA/fim.txt; cp $P/crash-reports/*.txt $SAIDA/ 2>/dev/null; manda
