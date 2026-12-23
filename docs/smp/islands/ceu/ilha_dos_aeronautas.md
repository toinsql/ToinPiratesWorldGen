# Ilha dos Aeronautas

## CI-2112-01 · Acabamento do Mar Claro

- **Ilha.** Oficina de aeronaves com ocupação pontual e suprimentos para o próximo voo.
- **Peças.** Hangar de vão livre com pista, bancada, reboque, mirante e dois veículos com funções e perfis distintos.
- **Vistas.** Aproximação na direção da pista, entrada sob o hangar, vista da oficina pelos ares e vista à noite.
- **Prova de conclusão.** Seguir as marcas da pista, escolher suprimentos no hangar e reconhecer a saída pelo mirante. Voltar para explorar o segundo veículo.
- **Referências.** [Cloud Courier](https://www.planetminecraft.com/project/cloud-courier-fantasy-airship/) para leitura de gôndola, envelope e amarras; [Tri-Wing](https://www.minecraft-schematics.com/schematic/9673/) como contraste de nariz e porão.

A referência de acabamento do autor será `docs/smp/references/conceitos/ilha_dos_aeronautas.jpg`. O primeiro recorte é baseado no plano e no caderno enquanto ela não estiver disponível.

## Procedência das peças no protótipo

- `claro_aero_hangar` · Hangar de vão aberto com pista e iluminação guia em modelo próprio.
- `claro_aero_observatorio` · t_and_t · `outpost/towers/exclusives/tudor/base_plate.nbt`.
- `claro_aero_oficina` · t_and_t · `outpost/camps/wooded_badlands/side/kitchen.nbt`.
- `claro_aero_navio` · Heavenly Rider WDA em oito partes, diferente da embarcação do Porto.
- `claro_aero_balao` · Balão leve de observação com cesta e baú em modelo próprio.
- `claro_aero_suprimentos` · structory.zip · `harvest/camp/barrels.nbt`.

Os oito módulos WDA são um barco voador completo. O HighWind IV antigo exigiria portar a maquinaria e inventários. O acervo não tinha hangar com pista do porte necessário, e a oficina isolada não substituía o vão do hangar.

## CI-2112-01B · Revisão pelos conceitos do autor

[Conceito do autor](../../references/conceitos/ilha_dos_aeronautas.jpg)

Pórtico curvo de cobre com mostrador, torre de sinalização e guindaste junto da pista. O Heavenly Rider WDA manteve o casco de oito partes e ganhou envelope alongado claro e marrom. O segundo balão tem cesta curta e tecido branco e vermelho. A dependência de Eureka motivou o descarte do modelo do Shulkr. [Dirigível examinado](https://www.shulkr.com/fr/schematics/1uhBAQdgZ68E/airship)

Conferir os dois veículos no mesmo campo de visão, percurso de pista e suprimentos, encaixe da torre no terreno e acesso a partir da oficina.

## CI-2112-QA1 · Retorno da principal

O dirigível sobe para Y185 junto à lateral da pista, o balão leve está do outro lado em Y192 e a oficina, o mirante e os suprimentos foram trazidos para o terreno menor. No salvo, verificar ambos os balões no mesmo panorama, o vão do hangar, as linhas de pouso e a chegada ao mirante.

## CI-2112-01D · Retorno do QA final

A faixa marrom no panorama de v4expsxx é a lã do envelope do Heavenly Rider claro_aero_navio. O casco abaixo e o balão vermelho ao fundo confirmam a identificação. Na seed 2235, o centro de implantação muda de (99043, 185, 5287) para (99043, 174, 5206), 81 blocos ao norte e 11 abaixo. O observatório muda para dx 43, dz 28 para liberar o novo espaço. Hangar, pista, suprimentos, balão leve e os próprios modelos ficam como estavam. Conferir juntos no panorama o pórtico, a pista e os dois veículos.

<!-- motivo -->
## Motivo de existir · 22/12/2026

Oficina suspensa. A platina leve daqui segura casco no ar.

- Desafio: Minerar createpropulsion:platinum_ore, createpropulsion:deepslate_platinum_ore 8. Aparece ao conversar, entrar em uma construção ou por um acontecimento.
- Relíquia do tesouro: `relics:kinetic_belt`.
- Minérios: minecraft:iron_ore, createpropulsion:platinum_ore.
- Moradores na superfície: naturalist:bird, minecraft:goat.
<!-- /motivo -->
