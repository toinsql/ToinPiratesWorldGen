# grava.sh "texto do roteiro" segundos saida : espera a linha e grava o cliente que abri
S=C:/Users/toins/AppData/Local/Temp/claude/s/567898896614/scratchpad; L=F:/Minecraft/PiratesWorldGen/tmp-principal/real/logs/latest.log
J=C:/Users/toins/OneDrive/Desktop/Misc/graalvm-jdk-21.0.11+9.1/bin
for i in $(seq 1 280); do n=$(grep -ac "$1" $L); [ "$n" -ge "${4:-1}" ] && break; sleep 2; done
P=$(tail -1 $S/meus.pid | grep -o "[0-9]*" | head -1); $J/jcmd $P JFR.start settings=profile duration=${2}s filename=$S/$3 | tail -2
