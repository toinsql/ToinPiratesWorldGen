#!/usr/bin/env bash
set -euo pipefail
(
  until grep -q 'SMP cena INICIO_VIDEO' build/passos.log; do sleep .1; done
  ffmpeg -nostdin -loglevel error -f x11grab -draw_mouse 0 -video_size 1280x720 -framerate 30 -i "$DISPLAY" -t 45 -an -c:v libx264 -threads 2 -preset ultrafast -crf 16 -pix_fmt yuv420p -movflags +faststart build/pegadas.mp4 &
  recorder=$!
  until grep -q 'SMP cena FIM_VIDEO' build/passos.log; do sleep .1; done
  kill -INT "$recorder" || true
  wait "$recorder" || test "$?" = 255
) &
capture=$!
bash gradlew runClientLite --console=plain
wait "$capture"
