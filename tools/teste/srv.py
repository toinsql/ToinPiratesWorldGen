"""srv.py [limite s] : abre o servidor dedicado de teste; cada linha nova em ordens.txt vira comando do console; 'stop' encerra. Fecha sozinho no limite."""
import subprocess,sys,time,os
D='F:/Minecraft/PiratesWorldGen/tmp-principal/servidor'; J='C:/Users/toins/OneDrive/Desktop/Misc/graalvm-jdk-21.0.11+9.1/bin/java.exe'
lim=int(sys.argv[1]) if len(sys.argv)>1 else 600; o=D+'/ordens.txt'; open(o,'w').close()
p=subprocess.Popen([J,'-Djava.io.tmpdir=F:/Minecraft/PiratesWorldGen/tmp-principal/tmp','@user_jvm_args.txt',*sys.argv[2:],'@libraries/net/neoforged/neoforge/21.1.268/win_args.txt','nogui'],cwd=D,stdin=subprocess.PIPE,stdout=open(D+'/saida.log','w'),stderr=subprocess.STDOUT)
open(D+'/pid.txt','w').write(str(p.pid)); t=time.time(); lido=0
while p.poll() is None:
    ls=open(o,encoding='utf8').read().split('\n')[:-1]
    for l in ls[lido:]:
        try: p.stdin.write((l+'\n').encode()); p.stdin.flush()
        except OSError: pass
    lido=len(ls)
    if time.time()-t>lim:
        try: p.stdin.write(b'stop\n'); p.stdin.flush(); p.wait(90)
        except Exception: p.kill()
        break
    time.sleep(1)
print('servidor saiu',p.returncode,round(time.time()-t),'s')
