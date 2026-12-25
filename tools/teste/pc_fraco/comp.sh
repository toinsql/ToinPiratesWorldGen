cd F:/Minecraft/PiratesWorldGen/otimizacao-60; unset GRADLE_USER_HOME
./gradlew.bat ${@:-compileJava} --offline -q < /dev/null > $TEMP/comp60.log 2>&1; r=$?
grep -A2 "error:\|FAILED\|What went" $TEMP/comp60.log | grep -v warning | head -40; echo "compilou=$r"
