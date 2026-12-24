cd F:/Minecraft/PiratesWorldGen/principal-ceu-inferno
unset GRADLE_USER_HOME
./gradlew.bat ${@:-compileJava} --offline -q < /dev/null > $TEMP/comp.log 2>&1
r=$?
grep -A2 "error:\|FAILED\|What went" $TEMP/comp.log | grep -v warning | head -${N:-40}
echo "compilou=$r"
