#!/usr/bin/env bash
# Uma sala de filmagem: prepara o pacote, abre o jogo e troca ordens e fotos com o GitHub enquanto ele roda.
set -uo pipefail
RAIZ=$PWD; SAIDA=$RAIZ/saida; mkdir -p $SAIDA
REPO=https://x-access-token:$TOKEN@github.com/$GITHUB_REPOSITORY.git
cd $SAIDA; git init -q -b saida; git config user.name ci; git config user.email ci@users.noreply.github.com
manda() { cd $SAIDA; git add -A; if ! git diff --cached --quiet 2>/dev/null; then git commit -q -m "sala $SALA [skip ci]"; git push -q -f "$REPO" saida:refs/heads/telas-saida-$SALA; fi; cd $RAIZ; }
diz() { echo "$(date +%T) $*" | tee -a $SAIDA/estado.txt; }
cd $RAIZ; chmod +x gradlew
diz baixando; manda
for i in 1 2 3; do bash tools/nuvem/preparar.sh tudo palco/modpack > baixa.log 2>&1 && break; tail -2 baixa.log; sleep 15; done
for i in 1 2 3; do bash tools/nuvem/preparar.sh > prepara.log 2>&1 && break; tail -2 prepara.log; sleep 15; done
diz "mods $(ls palco/modpack/mods | wc -l)"
if [ ! -f sable-seas/mod.jar ]; then
  git clone -q --depth 1 -b navios-tripulados https://github.com/toinsql/Toin-Pirate-Sable-Seas.git ../ss && (cd ../ss && chmod +x gradlew && ./gradlew --console=plain jar > $RAIZ/ss.log 2>&1); mkdir -p sable-seas
  cp $(ls -S ../ss/build/libs/*.jar | grep -v sources | head -1) sable-seas/mod.jar || tail -40 ss.log | tee $SAIDA/ss.txt
fi
rm -rf palco-agora; mkdir palco-agora; cp -r palco/modpack palco-agora/modpack; P=palco-agora/modpack
[ -f sable-seas/mod.jar ] && rm -f $P/mods/Toin-Pirate-Sable-Seas-*.jar && cp sable-seas/mod.jar $P/mods/Toin-Pirate-Sable-Seas-0.14.0.jar
# O Fighting Arts so abre fora do ambiente de desenvolvimento e nao aparece em nenhuma cena.
rm -f $P/mods/fighting-arts-*.jar
rm -f $P/mods/tpirateswg-*.jar; mkdir -p $P/tmp
diz compilando; manda
./gradlew --console=plain --no-configuration-cache classes > compila.log 2>&1 || { grep -A4 -E 'error:|erro:|What went wrong' compila.log | head -80 | tee $SAIDA/erro.txt; manda; exit 1; }
sudo apt-get update -qq && sudo apt-get install -y -qq xvfb libgl1-mesa-dri libglx-mesa0 mesa-utils libopenal1 ffmpeg imagemagick >/dev/null
export LIBGL_ALWAYS_SOFTWARE=1 GALLIUM_DRIVER=llvmpipe ALSOFT_DRIVERS=null SABLESEAS_PERFIL=BONITO PIRATES_QA=filme ROTEIRO=$RAIZ/ordens.txt
export MESA_GL_VERSION_OVERRIDE=4.6 MESA_GLSL_VERSION_OVERRIDE=460
sed -i '/earlyWindowControl/d' $P/config/fml.toml; sed -i '1i earlyWindowControl = false' $P/config/fml.toml
touch ordens.txt
diz abrindo; manda
xvfb-run -a -s "-screen 0 1280x720x24" ./gradlew --console=plain --no-configuration-cache -Pneo_version=21.1.268 -PpiratesTestRoot=$RAIZ/palco-agora runClientModpack > jogo.log 2>&1 &
JOGO=$!
git init -q -b x ../controle; declare -A FEITO; n=0
while kill -0 $JOGO 2>/dev/null; do
  sleep 6; n=$((n+1))
  if git -C ../controle fetch -q --depth 1 "$REPO" telas-controle 2>/dev/null; then
    git -C ../controle show FETCH_HEAD:roteiro/$SALA.txt > novas.txt 2>/dev/null && [ $(wc -l < novas.txt) -gt $(wc -l < ordens.txt) ] && {
      # Linha com ! e para a maquina, o resto e para o jogo.
      tail -n +$(($(wc -l < ordens.txt)+1)) novas.txt > trecho.txt
      while IFS= read -r l; do case "$l" in '!'*) (cd $P; timeout 100 bash -c "${l#!}") >> $SAIDA/cmd.txt 2>&1 < /dev/null; echo >> ordens.txt ;; *) printf '%s\n' "$l" >> ordens.txt ;; esac; done < trecho.txt; }
  fi
  for f in $P/screenshots/*.png; do [ -f "$f" ] || continue; b=$(basename $f .png); [ -n "${FEITO[$b]:-}" ] && continue; sleep 1; convert "$f" -quality 88 $SAIDA/$b.jpg && FEITO[$b]=1; done
  for d in $P/filme/*/; do [ -f "$d/pronto" ] || continue; b=f_$(basename $d); [ -n "${FEITO[$b]:-}" ] && continue
    ffmpeg -loglevel error -y -framerate 24 -i $d/q%04d.png -c:v libx264 -crf 15 -maxrate 14M -bufsize 28M -preset medium -pix_fmt yuv444p $SAIDA/$b.mkv < /dev/null; cp $d/pontos.txt $SAIDA/$b.txt; FEITO[$b]=1; rm -f $d/q*.png; done
  grep -aE 'ROTEIRO|FALHA|floodborn\]|ShaderCompile|OutOfMemory' jogo.log | tail -300 | cut -c1-3000 > $SAIDA/diario.txt
  [ $((n % 5)) = 0 ] && { free -m | sed -n 2p; uptime; tail -3 jogo.log | cut -c1-300; } > $SAIDA/maquina.txt
  manda
done
diz "jogo fechou"; grep -aE 'ERROR|FATAL|Caused by|ModLoading' jogo.log | head -120 | cut -c1-700 > $SAIDA/fim.txt; cp $P/crash-reports/*.txt $SAIDA/ 2>/dev/null; manda
