"""abertura.py <saida> <registro...>: classes do jogo e dos mods na ordem em que a abertura as pede, de Bootstrap em diante.

O registro vem de abrir o pacote inteiro ate o atlas dos blocos com -Dtpirateswg.semAquecer=true e
-Xlog:class+load:file=classes.txt:tags,uptime:filecount=9,filesize=20m. Passe os arquivos do mais velho para o mais novo.
A saida e src/main/resources/tpirateswg_abertura.txt. Refazer quando entrar ou sair mod grande; nome que nao existe mais so e pulado.
"""
import re, sys
comecou, vistas = False, {}
for arquivo in sys.argv[2:]:
    for l in open(arquivo, errors='replace'):
        m = re.match(r'\[([\d.]+)s\]\[class,load\] (\S+) source: (\S+)', l)
        if not m: continue
        nome, origem = m[2], m[3]
        if nome == 'net.minecraft.server.Bootstrap': comecou = True; continue
        if not comecou or '/0x' in nome or origem.startswith(('jrt:', '__', 'shared')) or '$$Lambda' in nome or 'Generated' in nome or '$Proxy' in nome or nome.startswith('punchy'): continue
        vistas.setdefault(nome)
open(sys.argv[1], 'w', newline='\n').write('\n'.join(vistas) + '\n')
print(len(vistas), 'classes')
