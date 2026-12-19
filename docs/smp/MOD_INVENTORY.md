# Inventário estático de 225 JARs

**Ordem obrigatória por peça · autor, 18/12/2026 · prevalece sobre orientações anteriores.** 1) Mods instalados no modpack → 2) biblioteca dos oito acervos de estruturas de mods → 3) biblioteca de schematics baixados pelo autor em `F:/Structure Pack` → 4) somente schematics gratuitos, nesta ordem, Phantom Node → Minecraft Schematics → Shulkr → Bloxelizer → 5) pedir ao autor uma imagem de referência específica da peça. A cada etapa comparar em 3D com a referência, função, escala, acabamento, interior e terreno. Se nada for suficientemente parecido e bom, avançar à próxima fonte, sem aceitar uma peça inferior só porque existe. Registrar buscas e descartes na ficha. Esgotados os quatro sites, informar ao autor a ilha, a peça, a função, as dimensões e o que faltou. Aguardar a imagem e então replicar exatamente a peça mostrada, apenas para esse pedido. Avançar nas demais enquanto aguarda. GPT Image não substitui a imagem enviada pelo autor. Sem compra, improviso ou dispensa de QA.


Rodar `python tools/smp_structure_views.py` após alterações nos JARs. Consultar F:/Minecraft/PiratesWorldGen/smp-qa/estruturas/index.html e catalogo.json. Comparar os dois ângulos, conferir variantes, ocupação e procedência. O hash elimina cópias binárias. Verificar também versões, rotações e aliases. Ver em 3D os conjuntos montados no cliente descartável, com Just Enough Structures quando necessário. Revisar interiores, saque, geração de entidades e rotas. Um conector jigsaw sozinho não representa a construção. Seguir a ordem obrigatória por peça acima, sem pular os acervos ou a biblioteca do autor.

[IDs, módulos internos e SHA-256](references/mod-research/inventory.json) · [Integração por sistema](MASTER_PLAN.md#13-fase-10--integração-dos-mods-instalados)

As contagens refletem JSONs de primeiro nível. Traduções são pistas, sem comprovar registro ou compatibilidade. Regenerar com `python tools/smp_inventory.py`.

JAR | IDs | Biomas | Estruturas | Modificadores | Receitas | Descrição do autor
---|---|---|---|---|---|---
[1.21.x] Fishing Crates v1.4.5b.jar | rrc_fishing_crates | 0 | 0 | 0 | 0 | This mod adds random loot crates to fishing!
[NeoForge]Lets_Forge_Pirates_[1_21_1]_4.jar | lfpirates | 0 | 0 | 0 | 104 | Arrr Arrrr
accessories-neoforge-1.1.0-beta.54+1.21.1.jar | accessories | 0 | 0 | 0 | 0 | A extendable and data-driven Accessory Mod for Minecraft.
aces_spell_utils-1.2.7.5-1.21.1.jar | aces_spell_utils | 0 | 0 | 0 | 0 | A util API mod for making Iron's Spells and Spellbooks addons. Has useful methods for making custom entities, bosses, items, and other features.
aeroclaims-0.9.5.jar | aeroclaims | 0 | 0 | 0 | 1 | Claim system for Create Aeronautics, compatible with OPAC or FTB.
aerocopycats-1.1.1.jar | aerocopycats | 0 | 0 | 0 | 0 | Example mod description.
aeronautics_preflight_checklist-1.0.1.jar | aeronautics_preflight_checklist | 0 | 0 | 0 | 0 | Expands the Diagram item from Create: Aeronautics with an expandable preflight checklist, checking mass, lift, balance, thrust, blocked parts, missing essentials, and cargo instabi
aeronauticscompat-1.1.3.jar | aeronauticscompat | 0 | 0 | 0 | 0 | Compatibility fixes for Create: Aeronautics / Sable sub-levels. Per-mod patches apply only when the target mod is installed.
alexscaves-2.0.10.jar | alexscaves | 6 | 14 | 6 | 467 | Explore new rare cave biomes hidden under the surface of the Overworld...
alexsmobs-1.22.17.jar | alexsmobs | 0 | 0 | 2 | 84 | New, original, engaging, and aesthetic mobs for Minecraft.
almanac-neoforge-1.21.1-1.26.11.1.jar | almanac | 0 | 0 | 0 | 0 | Loader independent library mod for frikinjay's mods.
Alpha-create_submarine-3.4.0.jar | create_submarine, create_abyss, create_high_seas | 1 | 0 | 0 | 48 | A submarine addon for the Create mod. The Abyss dimension and its fauna, for Create Deep Seas. Surface naval content for Create Deep Seas. Coming soon.
amendments-1.21-2.3.6-neoforge.jar | amendments | 0 | 0 | 0 | 2 | Many tweaks to Vanilla Blocks
Analog-Audio-0.1.6.jar | analogaudio | 0 | 0 | 0 | 9 | Bring the warm comfort of analog audio mediums to your world!
appleskin-neoforge-mc1.21-3.0.9.jar | appleskin | 0 | 0 | 0 | 0 | Adds various food-related HUD improvements
Aquaculture-1.21.1-2.7.22.jar | aquaculture | 0 | 0 | 39 | 63 | Welcome to Aquaculture! An expansion of Minecraft's fishing system.
Aquaculture2LavaFishingAddon-1.21.1-1.0.0.jar | aq2lava | 0 | 0 | 0 | 6 | Adds Lava fishing for Aquaculture 2!
aquaculturedelight-1.2.0-neoforge-1.21.1.jar | aquaculturedelight | 0 | 0 | 0 | 45 | Adds Farmer's Delight and Aquaculture compatibility.
aquamirae-neoforge-1.21.1-7.2.13.jar | aquamirae | 0 | 6 | 1 | 38 | Ship graveyard with terrible deep-sea creatures!
architectury-13.0.12-neoforge.jar | architectury | 0 | 0 | 1 | 0 | A intermediary api aimed to ease developing multiplatform mods.
arsenal-21.1-Neo-5.jar | arsenal | 0 | 0 | 0 | 186 | Example mod description.
artifacts-neoforge-13.2.5.jar | artifacts | 0 | 0 | 1 | 3 | Adds various new powerful uncraftable items to make exploration a bit more interesting
azurelib-neo-1.21.1-3.2.11.jar | azurelib | 0 | 0 | 0 | 0 | Java Minecraft mod using Bedrock models to create custom models and animations for items, blocks, entities
BadOptimizations-3.0.1-1.20.6-1.21.8.jar | badoptimizations | 0 | 0 | 0 | 0 | Optimization mod that focuses on things other than rendering
baguettelib-1.21.1-NeoForge-2.0.7.jar | baguettelib | 0 | 0 | 0 | 0 | A library mod about adding more events into the modding API (and more stuff)
better-combat-x-cataclysm-spellbooks-compatibility-1.1.jar | mr_better_combatxcataclysmspellbookscompatibility | 0 | 0 | 0 | 0 | For the people who want compatibility with Cataclysm Spellbooks and Better Combat
better_lib-neoforge-1.21.1-1.0.113.jar | better_lib | 0 | 0 | 0 | 0 | Core Library for Better Mods and Config
bettercombat-neoforge-2.4.0+1.21.1.jar | bettercombat | 0 | 0 | 0 | 0 | Easy, spectacular and fun melee combat system from Minecraft Dungeons.
bettercombat-punchy-fix-1.0.1.jar | bc_punchy_fix | 0 | 0 | 0 | 0 | Client-side compatibility fix for Better Combat, Punchy and shader first-person rendering.
BiomesOPlenty-neoforge-1.21.1-21.1.0.14.jar | biomesoplenty | 69 | 0 | 0 | 308 | Adds over 50 new biomes, blocks, and more!
blueprint-1.21.1-8.2.5.jar | blueprint | 1 | 0 | 0 | 13 | The library mod used by all Abnormals mods. Adds support for various types of blocks, helps with registering, and adds tons of misc. utils. Also comes with Endimator, an animation 
bountiful-neoforge-8.0.0-beta.2.jar | bountiful | 0 | 0 | 0 | 2 | Bountiful adds bounty boards to the world.
bountymod-1.jar | bountymod | 0 | 0 | 0 | 0 | Yea cool!
carryon-neoforge-1.21.1-2.2.6.13.jar | carryon | 0 | 0 | 0 | 0 | Carry On is a simple mod that improves game interaction by allowing players to pick up, carry, and place single block Tile Entities using only their empty hands.
cataclysm_compat-1.1.0.jar | cataclysm_compat | 0 | 0 | 0 | 0 | Configure attributes and Better Combat weapon behavior for L_Ender's Cataclysm weapons.
cataclysm_spellbooks-1.1.15-1.21.jar | cataclysm_spellbooks | 0 | 0 | 0 | 87 | An integration mod between L_Ender's Cataclysm and Iron's Spells 'n Spellbooks Adds in a new armor set, spellbooks, and unique spells to the game StarOcean for the lovely models, t
cbc_compact_mount-1.2.2.jar | cbc_compact_mount | 0 | 0 | 0 | 1 | Ports the Compact Mount from Create Big Cannons: Modern Warfare as a single item Forked from YMW, which was made by: Тризубний
cbc_equally_opposite-0.1.3.jar | cbc_equally_opposite | 0 | 0 | 0 | 0 | Introduces recoil and impact forces on Sable creations
cbc_going_ballistic-0.3.4.jar | cbc_going_ballistic | 0 | 0 | 0 | 0 | Lets projectiles travel much further by replacing the ballistics calculation for projectiles in Create: Big Cannons
chat_heads-0.15.7-neoforge-1.21.jar | chat_heads | 0 | 0 | 0 | 0 | See who are you chatting with! This mod adds player heads next to their chat messages.
chefsdelight-1.0.6.jar | chefsdelight | 0 | 0 | 0 | 0 | Add-on for Farmer's Delight Mod. Adds 2 new professions to villagers. Cook and Chef.
chisel-neoforge-2.0.1+mc1.21.1.jar | chisel | 0 | 0 | 0 | 1 | Adds New Blocks!
citadel-1.21.1-2.7.6.jar | citadel | 0 | 0 | 0 | 0 | A shared code library for many of Alexthe666's mods. Code used from LLibrary with permission.
climbable_ropes-2.2.3.jar | climbable_ropes | 0 | 0 | 0 | 0 | Addon for Create: Aeronautics (Simulated module). Adds empty-hand climb modes for hanging rope strands and plunger ropes, plus a wrench-zipline mode for plunger ropes. The original
cloth-config-15.0.166-neoforge.jar | cloth_config | 0 | 0 | 0 | 0 | An API for config screens.
collective-1.21.1-8.99.jar | collective | 0 | 0 | 0 | 0 | Collective is a shared library with common code for all of Serilum's mods.
comforts-neoforge-9.0.5+1.21.1.jar | comforts | 0 | 0 | 0 | 66 | Adds sleeping bags and hammocks for, respectively, portability and turning day to night, without setting new spawns. Comes in 16 different colors!
common-networking-neoforge-1.0.21-1.21.1.jar | commonnetworking | 0 | 0 | 0 | 0 | This mod unifies networking in to a single location to work with Forge and Fabric, so developers only need to work in the common module.
ConfigManager-neoforge-1.21.x-1.0.1.jar | config_manager | 0 | 0 | 0 | 0 | A minecraft mod that allows modpack developers to ship configuration file in the most user-friendly way possible
ConfiguredDefaults-v21.1.3-1.21.1-NeoForge.jar | configureddefaults | 0 | 0 | 0 | 0 | Allows for providing defaults for files absent in .minecraft like configs. A quintessential modpack utility.
Controlling-neoforge-1.21.1-19.0.7.jar | controlling | 0 | 0 | 0 | 0 | Adds the ability to search for keybinds using their name in the KeyBinding menu, this allows players to easily find a key binding in the menu.
copycats-3.0.11+mc.1.21.1-neoforge.jar | copycats | 0 | 0 | 0 | 68 | All the copycats you've ever wanted, combined into a single mod!
Corgilib-NeoForge-1.21.1-5.0.0.10.jar | corgilib | 0 | 0 | 0 | 0 | Library with handy utilities.
corpse-neoforge-1.21.1-1.1.22.jar | corpse | 0 | 0 | 0 | 0 | This mod brings a corpse into the game. It will spawn upon your death containing all items that you had in your inventory.
corpsecurioscompat-1.21.1-NeoForge-4.2.1.jar | corpsecurioscompat | 0 | 0 | 0 | 0 | Adds compatibility between Corpse and Curios
cosmeticarmorreworkedforked-neoforge-1.21.1-0.0.4.jar | cosmeticarmorreworkedforked | 0 | 0 | 0 | 0 | This mod allows you to wear two sets of armor, one for display, one for function. You can also hide armor for your skin. For PVP, you can stop the mod from functioning on your clie
CosmeticArmours - 1.6.0.3 - 1.21.1 - NeoForge.jar | cosmeticarmoursmod | 0 | 0 | 0 | 867 | §eA Mod Adding New CosmeticArmours into Your Minecraft Worlds!
create aeronautics boatpropellers.jar | boatpropellerbearing | 0 | 0 | 0 | 1 | Adds a Create Aeronautics boat propeller bearing with slight sail tilt and stronger underwater thrust.
create-1.21.1-6.0.10.jar | create | 0 | 0 | 3 | 1884 | Technology that empowers the player.
create-aeronautics-bundled-1.21.1-1.3.3.jar | aeronautics_bundled | 0 | 0 | 0 | 0 | Expands the Create mod with physics-based contraptions, to build anything from cars to planes. This is a bundled JAR that contains Simulated, Aeronautics, and Offroad.
create_aeronautics_throwable_rope_connector-0.5.1.jar | create_aeronautics_throwable_rope_connector | 0 | 0 | 0 | 3 | A lightweight addon that lets you throw, launch, or mount-fire rope connectors for easier Create Aeronautics docking.
Create_Bugfix_Schematic_Patch-1.1.4.jar | schematicsfix | 0 | 0 | 0 | 0 | Fixes Create Mod schematic issues by: 1. Clean up abnormal NBT components 2. Save abnormal structure diagrams
create_connected-1.3.4-mc1.21.1.jar | create_connected | 0 | 0 | 0 | 276 | Quality-of-life blocks that you wish existed in Create.
create_enhanced_schematicannon-1.0.4.jar | create_enhanced_schematicannon | 0 | 0 | 0 | 0 | Enhance your schematicannon.
create_ltab-4.1.1.jar | create_ltab | 0 | 28 | 0 | 1 | Create: Let The Adventure Begin adds Structures 62 unique structures, New Loot, a chance to fish create mod items and much more !!!
createbigcannons-5.11.7+mc.1.21.1.jar | createbigcannons | 0 | 0 | 0 | 151 | Artillery engineering comes to Create Attributions: Logo by Milkyfur Textures by rbasamoyai, Milkyfur, and LopyLuna
createdieselgenerators-1.21.1-1.3.16.jar | createdieselgenerators | 0 | 0 | 0 | 137 | Diesel Generators, Oil processing.
createfurnitureseats-5.0.jar | createfurnitureseats | 0 | 0 | 0 | 0 | Adds compatibility between Create, Sable and supported furniture mods.
createpropulsion-2.1.jar | createpropulsion | 0 | 0 | 4 | 65 | A mod that adds propulsion and fuel systems to Create with Sable-focused moving structure support.
cristellib-neoforge-1.21.1-3.1.7.jar | cristellib | 0 | 0 | 0 | 0 | A Library mod for easy structure config and runtime datapacks.
crittersandcompanions-neoforge-1.21.1-2.7.1.jar | crittersandcompanions | 0 | 0 | 0 | 16 | Critters and Companions is a vanilla-style creature mod which fills the overworld with new animals.
croptopia-neoforge-1.21.1-4.2.4.jar | croptopia | 0 | 0 | 86 | 488 | Adding New Foods to the game!
croptopiadelight-2.0.0-1.21-1.21.1-neoforge.jar | croptopiadelight | 0 | 0 | 0 | 193 | Integrates Croptopia with Farmer's Delight.
cryonicconfig-neoforge-1.0.0+mc1.21.11.jar | cryonicconfig | 0 | 0 | 0 | 0 | Chill Minimal Config API
curios-neoforge-9.6.1+1.21.1.jar | curios | 0 | 0 | 0 | 0 | A flexible and expandable accessory/equipment API for users and developers.
CustomSkinLoader_Universal-15.1.jar | customskinloader-bootstrap | 0 | 0 | 0 | 0 | Custom Skin Loader for Minecraft
default-server-properties-neoforge-21.0.1.jar | dsp | 0 | 0 | 0 | 0 | Simple mod that allows modpack developers to define a default server properties file. This is typically used for settings like the default_level_type.
dinobriks-rum-2.0.jar | mr_dinobriks_rum | 0 | 0 | 0 | 1 | A brewery datapack that adds 50+ new drinks! Craft and age drinks!
dungeons-and-taverns-v4.4.4.jar | mr_dungeons_andtaverns | 0 | 97 | 0 | 0 | A Structure Datapack adding dungeons, taverns and other structures to find while you explore the world.
DungeonsArise-1.21.1-2.1.68-release.jar | dungeons_arise | 0 | 40 | 0 | 0 | Elegant - and likely dangerous - structures and roguelike dungeons to lose yourself in...
dynamic-fps-3.11.4+minecraft-1.21.0-neoforge.jar | dynamic_fps | 0 | 0 | 0 | 0 | Reduce resource usage while Minecraft is in the background or idle.
emi-1.1.24+1.21.1+neoforge.jar | emi | 0 | 0 | 0 | 0 | A featureful and accessible item and recipe viewer
emiffect-neoforge-2.1.6+mc1.21.1.jar | emiffect | 0 | 0 | 0 | 0 | EMI addon that appends status effects in EMI and provides information about each status effect.
emotecraft-for-MC1.21.1-2.4.12-neoforge.jar | emotecraft | 0 | 0 | 0 | 0 | Play emotes in Minecraft Open the menu to setup your fast-choose wheel You can add custom emotes, and you can play these even if nobody else has them Special thanks: Kale Ko for cr
entityculling-neoforge-1.12.3-mc1.21.1.jar | entityculling | 0 | 0 | 0 | 0 | This mod uses async path-tracing to hide Tiles/Entities that are not visible.
EpheroLib-1.21.1-NEO-FORGE-1.2.0.jar | epherolib | 0 | 0 | 0 | 0 | Epherolib for all Epherical Mods
extra-mod-integrations-all-neoforge-1.0.3+1.21.1.jar | extra_mod_integrations | 0 | 0 | 0 | 0 | EMI addon adding support for as many mods as possible
extra_copycats-1.0.2.jar | extra_copycats | 0 | 0 | 3 | 0 | 
ExtraBounties-universal.jar | extrabounties | 0 | 0 | 0 | 0 | Bountiful addon to make it compatible with other mods
FarmersDelight-1.21.1-1.3.4.jar | farmersdelight | 0 | 0 | 9 | 333 | A cozy farming and cooking expansion for Minecraft!
ferritecore-7.0.3-neoforge.jar | ferritecore | 0 | 0 | 0 | 0 | Reduces memory usage.
fighting-arts-0.1.0.jar | fightingarts | 0 | 0 | 0 | 2 | Extensible combat styles with custom player animations.
fishermans_haven-3.0507-neoforge-1.21.1.jar | fishermans_haven | 0 | 1 | 12 | 56 | A huge expansion for fishing and ocean exploration in Minecraft
fragmentum-5.6.0+1.21.1-neoforge.jar | fragmentum | 0 | 0 | 0 | 0 | The lightweight framework for the Obscuria Collection multi-loader mods.
ftb-library-neoforge-2101.1.41.jar | ftblibrary | 0 | 0 | 0 | 0 | FTB Library adds nothing.
ftb-quests-neoforge-2101.1.41.jar | ftbquests | 0 | 0 | 0 | 7 | Lets you easily create and play with quests
ftb-teams-neoforge-2101.1.12.jar | ftbteams | 0 | 0 | 0 | 0 | FTB Teams adds ability to create your own teams that can be used for quests etc.
ftboceanmobs-21.1.4.jar | ftboceanmobs | 0 | 0 | 0 | 0 | A collection of interesting and dangerous mobs.
FTBQuestsOptimizer-neoforge-3.2.0-1.21.1.jar | ftbqopt | 0 | 0 | 0 | 0 | Performance fix for FTBQuests
fzzy_config-0.7.7+fix1+1.21+neoforge.jar | fzzy_config | 0 | 0 | 0 | 0 | Configuration engine with automatic GUI generation, client-server syncing, powerful validation and error handling, and much more.
geckolib-neoforge-1.21.1-4.9.6.jar | geckolib | 0 | 0 | 0 | 0 | GeckoLib is an animation engine for Minecraft Mods, with support for complex 3D keyframe-based animations, 30+ easings, concurrent animation support, sound and particle keyframes, 
GlitchCore-neoforge-1.21.1-2.1.0.2.jar | glitchcore | 0 | 0 | 0 | 0 | A library mod aimed at abstracting mod loaders and providing various utilities for our mods.
grapplemod-1.1+1.21.1.neoforge.jar | grapplemod | 0 | 0 | 0 | 11 | Grappling Hook Mod (NeoForge build via MultiLoader).
hapi-neoforge-1.21.1-1.2.1.jar | hapi | 0 | 0 | 0 | 1 | A library mod used by the Hybrid Labs suite
Heads-1.21.1-2.1.2.jar | heads | 0 | 0 | 0 | 0 | Adds more mob heads to the game
heralds_luna-2.5.1-neoforge-1.21.1.jar | heralds_luna | 0 | 0 | 0 | 5073 | Heralds II, the definitive minecraft mod for banners & flags
HopoBetterUnderwaterRuins-[1.21.1-1.21.3]-1.2.1b.jar | hopour | 0 | 6 | 0 | 0 | A mod that makes explore oceans rewarding
hybrid_aquatic-neoforge-1.21.1-1.7.5.jar | hybrid_aquatic | 14 | 1 | 415 | 288 | A mod that enhances Minecraft's aquatic environments
IllagerInvasion-v21.1.6-1.21.1-NeoForge.jar | illagerinvasion | 0 | 5 | 0 | 4 | The illagers are back! Be ready to fight new foes. A port of Illager Expansion.
incontrol-1.21-10.3.2.jar | incontrol | 0 | 0 | 0 | 0 | Be in control of spawns
integrated_simply_swords-1.4.0+1.21.1-neoforge.jar | integrated_simply_swords | 0 | 0 | 0 | 569 | Additional swords for Simply Swords.
interiors-1.21.1-neoforge-0.6.1.jar | interiors | 0 | 0 | 0 | 128 | Create: Interiors is a new take on furniture, adding functional blocks that mesh seamlessly with the aesthetic and principles of the Create mod.
iris-neoforge-1.8.14-beta.1+mc1.21.1.jar | iris | 0 | 0 | 0 | 0 | Iris is a modern shaders mod for Minecraft intended to be compatible with existing OptiFine shader packs.
irons_lib-1.21.1-2.4.0.jar | irons_lib | 0 | 0 | 0 | 2 | Provides common functionality and content for Iron431's mods.
irons_spellbooks-1.21.1-3.16.4.jar | irons_spellbooks | 0 | 9 | 2 | 262 | A magic mod for Minecraft returning to the classic RPG spellcasting fantasy.
ironssablecompat-1.0.4.jar | ironssablecompat | 0 | 0 | 0 | 0 | Fixes Iron's Spells teleport spells breaking on Sable/Aeronautics ships.
Jade-1.21.1-NeoForge-15.11.0.jar | jade | 0 | 0 | 0 | 0 | Minecraft mod shows what you are looking at. (Hwyla fork)
JadeAddons-1.21.1-NeoForge-6.1.2.jar | jadeaddons | 0 | 0 | 0 | 0 | Jade additional mod supports
kambrik-neoforge-8.0.0-beta.2.jar | kambrik | 0 | 0 | 0 | 0 | A Light-weight Kotlin Library Mod!
kotlinforforge-5.13.0-all.jar |  | 0 | 0 | 0 | 0 | 
KotlinLangForge-2.20.2-k2.5.0-3.0+neoforge.jar | klf | 0 | 0 | 0 | 0 | Provides a Kotlin language adapter for Forge and Neoforge
L_Ender's Cataclysm 1.21.1-3.33.jar | cataclysm | 0 | 15 | 1 | 210 | https://www.curseforge.com/minecraft/texture-packs/cataclysmic-tunes
lendersdelight-1.21.1-1.0.10d.jar | lendersdelight | 0 | 0 | 0 | 82 | Adds 50+ foods, linking L_Ender's Cataclysm and Farmer's Delight in a Vanilla style.
letmedespawn-neoforge-1.21.1-1.26.11.1.jar | letmedespawn | 0 | 0 | 0 | 0 | Tweaks mob despawn rules to prevent accidental persistent mobs to increase performance.
letsdo-foundation-neoforge-1.1.0.jar | foundation | 0 | 0 | 0 | 0 | The shared heart of all Let's Do mods. Look at a block and see what to do next, sit on chairs and sofas, fill shelves that show their items, enjoy food with effects, fireflies arou
letsdo-furniture-neoforge-1.1.11.jar | furniture | 0 | 0 | 0 | 336 | Furnish your world with chairs, sofas, clocks, lamps, fish tanks, telescopes and much more, all in the cozy Let's Do style. Website: https://www.lets-do.ch Wiki: https://lets-do.ch
lionfishapi-3.1.jar | lionfishapi | 0 | 0 | 0 | 0 | 
lithium-neoforge-0.15.4+mc1.21.1.jar | lithium | 0 | 0 | 0 | 0 | Lithium is a free and open-source optimization mod for Minecraft which makes a wide range of performance improvements to the game.
lithostitched-1.8.1-neoforge-21.1.jar | lithostitched | 0 | 0 | 0 | 0 | A library mod with new configurability and compatibility enhancements for worldgen
Loot Beams Refork-neoforge-1.21.1-3.4.7.jar | lootbeams | 0 | 0 | 0 | 0 | Loot items, guided by light!
Loot Plus V1.1.3-neoforge-1.21.1 (FIXED).jar | lootboxesplus | 0 | 0 | 1 | 0 | 
Luminous Beasts V1.2.8 - NeoForge 1.21.1.jar | luminous_beasts | 0 | 0 | 26 | 20 | Illuminate your world with 28 new LEGENDARY beasts to hunt down!
Luminous Monsters V1.3.1 - NeoForge 1.21.1.jar | luminous_monsters | 0 | 0 | 16 | 0 | Bring in 16 new zombie/skeleton variants to your minecraft world!
Luminous Nether V1.3.4 - NeoForge 1.21.1.jar | luminous_nether | 2 | 0 | 58 | 130 | Explore a new nether with 2 new biomes, 16 new mobs, 6 LEGENDARY creatures to find and fight, tons of new decorative blocks, and more! Join my Discord Server linked above to report
Luminous Overworld V1.5.52 -NeoForge 1.21.1.jar | luminousworld | 1 | 0 | 113 | 330 | Illuminate your Minecraft world with new mobs, blocks, and monsters!
macu_lib-2.0.6+1.21.1-neoforge.jar | macu_lib | 0 | 0 | 0 | 0 | Common library for my mods
mcqoy-0.4.1+neo-1.21.jar | mcqoy | 0 | 0 | 0 | 0 | A minimal compatibility layer that generates YACL configuration screens for QConfig mods.
mob_better_config-1.0.2-beta.jar | mob_better_config | 0 | 0 | 0 | 0 | Mob Better Config allows you to fully configure all vanilla Minecraft mobs via Cloth Config â Health, Attack Damage, Movement Speed, Follow Range, Reinforcement Chance, Door Brea
modernfix-neoforge-5.28.0+mc1.21.1.jar | modernfix | 0 | 0 | 0 | 0 | Egregious, yet effective performance improvements for modern Minecraft
ModpackUtils-1.2.0+neoforge.1.21.1.jar | mutils | 0 | 0 | 0 | 0 | Various utilities for modpacks!
MoogsSoaringStructures-universal-1.21-2.3.1.jar | mss | 0 | 35 | 0 | 0 | Moogs Soaring Structures brings life, fun and variety to your Minecraft world! Explore awesome new structures made with vanilla blocks and entities, and discover loot, enemies, and
MoogsStructureLib-neoforge-1.21.1-4.1.1.jar | moogs_structures | 0 | 0 | 0 | 0 | Moogs Structure Lib is a library mod used to generate the structures from the moog structure mods. Feel free to use it for your own projects and mods.
MoogsVoyagerStructures-universal-1.21-5.2.1.jar | mvs | 0 | 130 | 0 | 0 | 160+ structures made with vanilla blocks and entities bringing life to your world! Discover loot, enemies, & villagers along the way!
moonlight-1.21.1-3.9.6-neoforge.jar | moonlight | 0 | 0 | 0 | 0 | A small library with many cool unique features, from dynamic asset generation to dynamic villager schedules, data driven trades and Map Markers, simple multi loader utilities and m
MouseTweaks-neoforge-mc1.21-2.26.1.jar | mousetweaks | 0 | 0 | 0 | 0 | A mod that enhances the inventory management by adding various additional functions to the usual mouse buttons.
mowzies_cataclysm-1.2.2.jar | mowzies_cataclysm | 0 | 0 | 0 | 4 | Mowzie's Cataclysm is a mod that connects L_Enders_Catclysm and Mowzie's Mobs with new and missing content
mowziesmobs-1.21.1-1.8.2.jar | mowziesmobs | 0 | 4 | 1 | 12 | Mowzie's Mobs adds a variety of high-quality fantasy creatures to your Minecraft world.
mru-1.0.41+1.21.1-neoforge.jar | mru | 0 | 0 | 0 | 0 | A library mod which provides various utilities for Cassian and IMB11's mods.
musicregions-1.2.3.jar | musicregions | 0 | 0 | 0 | 0 | Paint custom music regions, assign multiple tracks, and enjoy seamless transitions between areas.
musketmod-1.21.1-neoforge-1.5.4.jar | musketmod | 0 | 0 | 0 | 9 | Small mod that adds craftable muskets and pistols.
naturalist-2.0.4-neoforge-1.21.1.jar | naturalist | 0 | 0 | 5 | 106 | Enhances the overworld by adding new wildlife with unique behavior!
Nirvana Lib-neoforge-1.21.1-2.2.0.jar | nirvana_lib | 0 | 0 | 0 | 0 | Library mod for Clefal
nordic_structures-1.7.2-neoforge-1.21.1.jar | nordic_structures | 0 | 14 | 2 | 8 | A mod based off of Norse mythology.
noreteams-0.1.2.jar | noreteams | 0 | 0 | 0 | 0 | OPAC-backed teams and alliances for the Nore modpack.
nowheel-2.1.1+1.21.1neoforge.jar | nowheel | 0 | 0 | 0 | 0 | A lightweight optimization mod for Create, unifying Flywheel and Entity Culling to improve frame rates, reduce micro-stutter, and fix bugs.
obese_crops-1.0.9+1.21.1-neoforge.jar | obese_crops | 0 | 0 | 1 | 17 | Bigger crops, that bring a bountiful harvest!
OctoLib-NEOFORGE-0.6.3.3+1.21.jar | octolib | 0 | 0 | 0 | 0 | Collection of shared code for OctoStudios' mods
Oh-The-Biomes-Weve-Gone-NeoForge-2.6.4.jar | biomeswevegone | 55 | 18 | 5 | 816 | Sequel to Oh The Biomes You'll Go, this mod adds a variety of new biomes to the game.
Oh-The-Trees-Youll-Grow-neoforge-1.21.1-5.3.6.jar | ohthetreesyoullgrow | 0 | 0 | 0 | 0 | A Minecraft library that aims to give users incredible configurability by allowing the creation of trees with Minecraft's structure template `.nbt` files.
open-parties-and-claims-neoforge-1.21.1-0.34.1.jar | openpartiesandclaims | 0 | 0 | 0 | 0 | This mod adds the ability to claim and to forceload world chunks, as well as create and manage player parties. It also gives server owners powerful controls over their players' usa
owo-lib-neoforge-0.12.15.6-beta.1+1.21.jar | owo | 0 | 0 | 0 | 0 | yes its bad i know thanks
ParCool-1.21.1-4.0.2.0.jar | parcool | 0 | 0 | 0 | 10 | This enable us act like parkour players. Enjoy Minecraft with cool actions! If Patchouli mod is installed, let's read ParCool Guide!
ParCool-CompatibilityAddon-1.21.1-3.4.3.3-1.2.1.jar | parcool_compat_addon | 0 | 0 | 0 | 0 | An addon for ParCool, which support compatibility of animation with some mods
Patchouli-1.21.1-93-NEOFORGE.jar | patchouli | 0 | 0 | 0 | 0 | Accessible, Data-Driven, Dependency-Free Documentation for Minecraft Modders and Pack Makers
Placebo-1.21.1-9.9.4.jar | placebo | 0 | 0 | 0 | 0 | 1 (one) library boi
player-animation-lib-forge-2.0.4+1.21.1.jar | playeranimator | 0 | 0 | 0 | 0 | A lightweight library to easily animate the player
preloading-tricks-3.8.1.jar | preloading_tricks | 0 | 0 | 0 | 0 | PreloadingTricks
progressivestages-3.2.0.jar | progressivestages | 0 | 0 | 0 | 0 | A deeply customizable stage progression framework with declarative triggers, comprehensive content gating, scripting APIs, and a vanilla-style in-game stage map.
puffish_attributes-0.8.4-1.21-neoforge.jar | puffish_attributes | 0 | 0 | 0 | 0 | Adds more attributes to the game.
punchy-3.2c-neoforge-1.21.1.jar | punchy | 0 | 0 | 0 | 0 | First-person animations. Special thanks to Godku for the support.
punchy-moves-1.1-neoforge-1.21.1.jar | punchy_moves | 0 | 0 | 0 | 0 | Third-person character animation, shoulder camera, expressions and emotes.
puzzleslib-v21.1.66-mc1.21.1+neoforge.jar | puzzleslib | 0 | 0 | 0 | 0 | Why it's called Puzzles, you ask? That's the puzzle!
Quark-4.1-490.jar | quark | 1 | 0 | 0 | 1521 | Small things, improving Minecraft bit by bit.
regions-unexplored-0.6.3-neoforge-21.1.jar | regions_unexplored | 78 | 0 | 0 | 620 | A stack of new biomes spread across the Overworld and Nether!
relics-1.21.1-0.12.14.jar | relics | 0 | 0 | 0 | 5 | Just a mod about useful relics with unique mechanics ;)
resourcefullib-neoforge-1.21-3.0.12.jar | resourcefullib | 0 | 0 | 0 | 0 | Team Resourceful Library
ritchiesprojectilelib-2.1.2+mc.1.21.1-neoforge.jar | ritchiesprojectilelib | 0 | 0 | 0 | 0 | A Minecraft modding library for better projectiles.
sable-neoforge-1.21.1-2.0.6.jar | sable | 0 | 0 | 0 | 0 | Interactive moving block structures with physics.
sablebeyond-neoforge-1.21.1-v0.5.0.jar | sable_beyond | 0 | 0 | 0 | 0 | Sable Beyond expands the Sable mod with additional features, quality-of-life improvements, and compatibility support. It is designed to add ideas that are not part of the main mod 
sabledramaticimpact-1.0.0.jar | sabledramaticimpact | 0 | 0 | 0 | 0 | Add explosion effects to sable physics collisions!
sablejade-1.3.0.jar | sablejade | 0 | 0 | 0 | 0 | Fixes Jade block targeting and tooltip selection for blocks on Sable sublevels and moving constructions.
sablephysicscompat-1.3.0.jar | sablephysicscompat | 0 | 0 | 0 | 0 | A Compat mod for Sable/Aeronautics providing tags for several modded blocks.
seadwellers-1.0.0-neoforge-1.21.1.jar | seadwellers | 0 | 5 | 7 | 30 | 
SeaLife-v21.1.0-mc1.21.1-NeoForge.jar | sealife | 0 | 0 | 1 | 9 | Bring oceans and rivers to life with new fish, items, and underwater machinery.
Searchables-neoforge-1.21.1-1.0.2.jar | searchables | 0 | 0 | 0 | 0 | A library mod to facilitate adding search bars with auto complete and search types.
servercore-neoforge-1.5.19+1.21.1.jar | servercore | 0 | 0 | 0 | 0 | A NeoForge mod that aims to optimize the minecraft server.
simplehats-neoforge-1.21.1-0.4.1.jar | simplehats | 0 | 0 | 0 | 13 | Adds simple, customizable, cosmetic hats.
simplycataclysm-1.0.2+1.21.1+neoforge.jar | simplycataclysm | 0 | 0 | 0 | 81 | Addon for Simply Swords that adds compatibility with L_Ender's Cataclysm.
simplymore-neoforge-1.3.0_alpha5+1.21.1.jar | simplymore | 0 | 0 | 0 | 334 | An addon to Simply Swords which adds even more weapons variety and new uniques!
simplyswords-neoforge-1.70.2-1.21.1.jar | simplyswords | 0 | 0 | 0 | 370 | A variety of unique weapons to add to your minecraft repertoire
SimplyTooltips-neoforge-0.1.5.jar | simplytooltips | 0 | 0 | 0 | 0 | Modern data driven tooltip renderer for Simply mods. Optionally available for other vanilla and modded items.
sky_whale_ship-neoforge-1.21.1.jar | sky_whale_ship | 0 | 5 | 0 | 0 | 
SkyArena-1.3.6-1.21.1.jar | skyarena | 0 | 2 | 0 | 2 | Accept the challenge.
sodium-extra-neoforge-0.9.5+mc1.21.1.jar | sodium_extra | 0 | 0 | 0 | 0 | Features that shouldn't be in Sodium.
sodium-neoforge-0.8.13+mc1.21.1.jar | sodium | 0 | 0 | 0 | 0 | Sodium is a powerful rendering engine for Minecraft which improves frame rates and reduces lag spikes.
sound-physics-remastered-neoforge-1.21.1-1.5.5.jar | sound_physics_remastered | 0 | 0 | 0 | 0 | Provides realistic sound attenuation, reverberation, and absorption through blocks.
sounds-2.4.22+lts+1.21.1-neoforge.jar | sounds | 0 | 0 | 0 | 0 | A highly configurable sound overhaul mod that adds new sound effects while improving vanilla sounds too.
spark-1.10.124-neoforge.jar | spark | 0 | 0 | 0 | 0 | spark is a performance profiling plugin/mod for Minecraft clients, servers and proxies.
spyglass_improvements-1.5.7+mc1.21+neoforge.jar | spyglass_improvements | 0 | 0 | 0 | 0 | Enhance Minecraft Spyglass with adjustable zoom, quick access and various spyglass overlays.
stabilized-1.0.3b.jar | stabilized | 0 | 0 | 0 | 1 | There's not enough gyroscopic and stabilization blocks in Create Simulated
starterkit-1.21.1-9.2.jar | starterkit | 0 | 0 | 0 | 0 | Gives players who join the world for the first time configurable starter gear.
sunken-spires-1.0.jar | mr_sunken_spires | 0 | 11 | 0 | 0 | Remnants of an advanced prismarine civilization are scattered throughout the ocean.
supplementaries-1.21.1-4.1.6-neoforge.jar | supplementaries | 0 | 2 | 5 | 321 | Many functional and useful Vanilla+ blocks
suppsquared-neoforge-1.21-1.2.18.jar | suppsquared | 0 | 0 | 0 | 54 | Additional block variations for Supplementaries
t_and_t-fabric-neoforge-1.13.11.jar | t_and_t | 0 | 60 | 0 | 0 | Spice up your world with new villages, pillager outposts, and even new ships!
takesapillage-neoforge-1.0.13+mc1.21.1.jar | takesapillage | 0 | 2 | 0 | 0 | The Pillagers have expanded their Civilization! They have set up encampments and fortresses all over the world! Do you have what it takes to overcome these new threats, and seize t
TerraBlender-neoforge-1.21.1-4.1.0.8.jar | terrablender | 1 | 0 | 0 | 0 | A library mod for adding biomes in a simple and compatible manner with Minecraft's new biome/terrain system.
tide-extra-compatibility-2.3.0.jar | mr_tide_extracompatibility | 0 | 0 | 0 | 0 | Adds Tide compatibility for fish, loot tables and crates from over 25 different mods.
tide-neoforge-1.21.1-2.1.1.jar | tide | 0 | 0 | 74 | 99 | Expands the fishing system and adds 100+ new fish.
Toin-Pirate-Sable-Seas-0.1.0.jar | sableseas | 0 | 0 | 0 | 10 | Production-grade, zero-network-overhead ocean wave physics and rendering mod for Minecraft NeoForge 1.21.1. Features analytical Gerstner wave spectrum, player & boat hydrodynamics,
treasures_of_the_dead-0.9.0-1.21.1.jar | treasures_of_the_dead | 0 | 2 | 4 | 53 | Treasures of the dead is a mod that adds new pirate enemies and many other features, inspired by Sea of thieves.
tunes_n_tomes-1.1.0-HOTFIX.jar | tunes_n_tomes | 0 | 0 | 0 | 8 | Example mod description.
u_sea-1.2.5+mc1.19-1.21.11.jar | u_sea | 0 | 14 | 0 | 0 | Additional structures for the sea and beach biomes, focusing on an immersive expansion for the vanilla game.
undead_unleashed-2.0.6-hotfix-neoforge-1.21.1.jar | undead_unleashed | 0 | 0 | 3 | 8 | Adds new formidable enemies with unique traits and behaviors.
unseaworthy-neoforge-1.21.1-1.4.0.jar | unseaworthy | 0 | 0 | 0 | 0 | The description of your mod. Accepts multilines.
upgrade_aquatic-1.21.1-7.0.3.jar | upgrade_aquatic | 0 | 0 | 20 | 421 | Expands upon Update Aquatic and aquatic life as a whole with new enemies, sea creatures, and building blocks.
villagersreborn-1.0.9b.jar | slimpatch | 0 | 0 | 0 | 13 | Replaces vanilla villagers with custom human-like player models.
visualhealth-neoforge-1.21.1-2.0.4.jar | visual_health | 0 | 0 | 0 | 0 | Add visible damage to hurt mobs! Support me on Ko-Fi: https://ko-fi.com/hstorm Discord: https://discord.gg/7uttzPbTGq
voicechat-neoforge-1.21.1-2.6.28.jar | voicechat, voicechat_api | 0 | 0 | 0 | 0 | A working voice chat in Minecraft! The Simple Voice Chat API
wildex-3.0.0.jar | wildex | 0 | 0 | 0 | 3 | Wildex is an in-game bestiary that automatically tracks all creatures you encounter, including modded mobs.
winter_drop_ruined_1.21.1_(v.1.108).jar | winter_drop_ruined | 0 | 0 | 3 | 13 | An upgraded Mounts of Mayhem drop
yet_another_config_lib_v3-3.8.2+1.21.1-neoforge.jar | yet_another_config_lib_v3 | 0 | 0 | 0 | 0 | YetAnotherConfigLib (yacl) is just that. A builder-based configuration library for Minecraft.
YungsApi-1.21.1-NeoForge-5.1.9.jar | yungsapi | 0 | 0 | 0 | 0 | API Library for YUNG's minecraft mods.
YungsBetterOceanMonuments-1.21.1-NeoForge-4.1.2.jar | betteroceanmonuments | 0 | 1 | 0 | 0 | A complete redesign of Minecraft's ocean monuments!
Zeta-1.1-41.jar | zeta | 0 | 0 | 1 | 0 | A fully featured Library designed around loading highly configurable, agile developed. modular mods
