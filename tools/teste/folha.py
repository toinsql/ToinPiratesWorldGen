import sys,os
from PIL import Image
D='F:/Minecraft/PiratesWorldGen/tmp-principal/real/screenshots/'; S='C:/Users/toins/AppData/Local/Temp/claude/s/567898896614/scratchpad/'
F=[f for f in sys.argv[2:] if os.path.exists(D+'r_'+f+'.png')]; n=2 if len(F)<5 else 3; w,h=(960,540) if n==2 else (640,360)
W=Image.new('RGB',(w*n,h*((len(F)+n-1)//n)))
for i,f in enumerate(F): W.paste(Image.open(D+'r_'+f+'.png').convert('RGB').resize((w,h)),((i%n)*w,(i//n)*h))
W.save(S+sys.argv[1]); print(F, 'faltam', set(sys.argv[2:])-set(F))
