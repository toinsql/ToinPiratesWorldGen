"""tabela.py log prefixo : linhas da tabela antes/depois a partir de MEDIDA"""
import re,sys
B={'menu':(6.6,.5,2125,'–'),'mar':(18.2,.2,5508,'22,6'),'reino':(51.4,16.9,85,'35,5'),'dominada':(33.4,11.8,106,'108,8'),'japao':(38.5,11.0,103,'51,9'),'arvore':(75.4,17.1,67,'25,0'),'baratie':(30.7,12.3,89,'41,9'),'porto':(65.6,23.2,51,'25,5'),'inferno':(111.3,38.7,39,'27,1'),'tempestade':(36.1,12.3,102,'39,6')}
f=lambda x:str(x).replace('.',',')
for l in open(sys.argv[1],encoding='utf8',errors='replace'):
    m=re.search(r'MEDIDA (\S+) \|.*?fps ([\d.]+) \| 1% piores ([\d.]+) \| pior quadro (\d+).*?processador ([\d.]+).*?tiques do cliente ([\d.]+).*?video ([\d.]+).*?servidor ([\d.]+) ms, 95% ([\d.]+).*?processo (\d+)',l)
    if m:
        n,fps,p1,pior,cpu,tc,vid,sv,s95,mem=m.groups(); b=B.get(n,('–',)*4)
        print(f'| {n} | {f(b[0])} | **{f(fps)}** | {f(b[1])} | {f(p1)} | {b[2]} | {pior} | {b[3]} | {f(sv)} | cpu {cpu} tc {tc} vid {vid} mem {mem}')
