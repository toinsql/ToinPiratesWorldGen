import sys
from PIL import Image,ImageDraw
P='F:/Minecraft/PiratesWorldGen/tmp-principal/real/screenshots/r_'
o=sys.argv[1]; n=sys.argv[2:]; c=2 if len(n)<=6 else 3; w=1500//c; h=w*480//854
s=Image.new('RGB',(w*c,h*((len(n)+c-1)//c)))
for i,x in enumerate(n):
    try: im=Image.open(P+x+'.png').convert('RGB').resize((w,h),1)
    except Exception as e: print(x,e); continue
    ImageDraw.Draw(im).text((6,h-14),x,fill=(255,255,0)); s.paste(im,(i%c*w,i//c*h))
s.save('C:/Users/toins/AppData/Local/Temp/claude/s/422203442070/scratchpad/'+o+'.jpg',quality=88)
