/**
 * Pirate Biome Creator Studio - Comprehensive Engine
 * Misode Worldgen Spec, 3D Articulated Mob Viewer, Block Textures,
 * Custom Ore Deposits & Structure Island Zone Positioning
 */

(function () {
  'use strict';

  const API_BASE = window.location.origin.includes('localhost') || window.location.origin.includes('127.0.0.1')
    ? window.location.origin
    : 'http://localhost:25599';

  let REGISTRY = { mobs: [], blocks: [], blockColors: {}, particles: [], sounds: [] };
  let IN_GAME_BIOMES = [];
  let DISCOVERED_STRUCTURES = [];
  let VANILLA_STRUCTURES = [];

  // Offline Fallbacks
  const OFFLINE_MOBS = [
    'minecraft:drowned', 'minecraft:zombie', 'minecraft:skeleton', 'minecraft:creeper', 'minecraft:spider',
    'minecraft:cave_spider', 'minecraft:witch', 'minecraft:slime', 'minecraft:enderman', 'minecraft:phantom',
    'minecraft:parrot', 'minecraft:pig', 'minecraft:wolf', 'minecraft:cat', 'minecraft:cow', 'minecraft:sheep',
    'minecraft:chicken', 'minecraft:horse', 'minecraft:turtle', 'minecraft:frog', 'minecraft:allay',
    'minecraft:dolphin', 'minecraft:squid', 'minecraft:glow_squid', 'minecraft:tropical_fish', 'minecraft:cod',
    'minecraft:salmon', 'minecraft:pufferfish', 'minecraft:axolotl', 'minecraft:bat', 'minecraft:iron_golem'
  ];

  const OFFLINE_BLOCKS = [
    'minecraft:grass_block', 'minecraft:dirt', 'minecraft:coarse_dirt', 'minecraft:sand', 'minecraft:gravel',
    'minecraft:clay', 'minecraft:stone', 'minecraft:deepslate', 'minecraft:tuff', 'minecraft:andesite',
    'minecraft:diorite', 'minecraft:granite', 'minecraft:mud', 'minecraft:podzol', 'minecraft:jungle_log',
    'minecraft:oak_log', 'minecraft:birch_log', 'minecraft:dark_oak_log', 'minecraft:acacia_log', 'minecraft:cherry_log',
    'minecraft:mangrove_log', 'minecraft:spruce_log', 'minecraft:jungle_leaves', 'minecraft:oak_leaves',
    'minecraft:cherry_leaves', 'minecraft:mangrove_leaves', 'minecraft:azalea_leaves', 'minecraft:coal_ore',
    'minecraft:iron_ore', 'minecraft:copper_ore', 'minecraft:gold_ore', 'minecraft:diamond_ore', 'minecraft:redstone_ore',
    'minecraft:lapis_ore', 'minecraft:emerald_ore', 'minecraft:slime_block', 'minecraft:oak_planks', 'minecraft:white_wool'
  ];

  const OFFLINE_SOUNDS = [
    'minecraft:music.overworld.forest', 'minecraft:music.under_water', 'minecraft:music.overworld.lush_caves',
    'minecraft:music.overworld.jungle_and_forest', 'minecraft:music.overworld.deep_dark', 'none'
  ];

  const OFFLINE_PARTICLES = [
    'none', 'minecraft:cherry_leaves', 'minecraft:spore_blossom_air', 'minecraft:warped_spore',
    'minecraft:crimson_spore', 'minecraft:ash', 'minecraft:underwater'
  ];

  const DEFAULT_VANILLA_STRUCTURES = [
    { id: 'minecraft:village_plains', name: 'Village (Plains)', category: 'village' },
    { id: 'minecraft:village_desert', name: 'Village (Desert)', category: 'village' },
    { id: 'minecraft:pillager_outpost', name: 'Pillager Outpost', category: 'outpost' },
    { id: 'minecraft:shipwreck', name: 'Shipwreck (Sunken)', category: 'ship' },
    { id: 'minecraft:shipwreck_beached', name: 'Shipwreck (Beached)', category: 'ship' },
    { id: 'minecraft:monument', name: 'Ocean Monument', category: 'monument' },
    { id: 'minecraft:mansion', name: 'Woodland Mansion', category: 'mansion' },
    { id: 'minecraft:ancient_city', name: 'Ancient City', category: 'ruins' },
    { id: 'minecraft:trail_ruins', name: 'Trail Ruins', category: 'ruins' },
    { id: 'minecraft:desert_pyramid', name: 'Desert Pyramid', category: 'temple' },
    { id: 'minecraft:jungle_pyramid', name: 'Jungle Pyramid', category: 'temple' },
    { id: 'minecraft:buried_treasure', name: 'Buried Treasure Chest', category: 'treasure' }
  ];

  const DEFAULT_MODDED_STRUCTURES = [
    { id: 'alexscaves:cake_cave', name: "Cake Cave (Alex's Caves)", mod: 'alexscaves' },
    { id: 'alexscaves:donut_arch', name: "Donut Arch (Alex's Caves)", mod: 'alexscaves' },
    { id: 'alexscaves:gingerbread_town', name: "Gingerbread Town (Alex's Caves)", mod: 'alexscaves' },
    { id: 'alexscaves:licowitch_tower', name: "Licowitch Tower (Alex's Caves)", mod: 'alexscaves' },
    { id: 'alexscaves:soda_bottle', name: "Soda Bottle (Alex's Caves)", mod: 'alexscaves' },
    { id: 'alexscaves:abyssal_ruins', name: "Abyssal Ruins (Alex's Caves)", mod: 'alexscaves' },
    { id: 'alexscaves:toxic_ruins', name: "Toxic Ruins (Alex's Caves)", mod: 'alexscaves' },
    { id: 'cataclysm:sunken_city', name: "Sunken City (Cataclysm)", mod: 'cataclysm' },
    { id: 'cataclysm:ancient_factory', name: "Ancient Factory (Cataclysm)", mod: 'cataclysm' },
    { id: 'cataclysm:burning_arena', name: "Burning Arena (Cataclysm)", mod: 'cataclysm' },
    { id: 'cataclysm:soul_black_smith', name: "Soul Blacksmith (Cataclysm)", mod: 'cataclysm' },
    { id: 'cataclysm:frosted_citadel', name: "Frosted Citadel (Cataclysm)", mod: 'cataclysm' },
    { id: 'dungeons_arise:illager_corsair', name: "Illager Corsair (Dungeons Arise)", mod: 'dungeons_arise' },
    { id: 'dungeons_arise:illager_galley', name: "Illager Galley (Dungeons Arise)", mod: 'dungeons_arise' },
    { id: 'dungeons_arise:undead_pirate_ship', name: "Undead Pirate Ship (Dungeons Arise)", mod: 'dungeons_arise' },
    { id: 'dungeons_arise:heavenly_challenger', name: "Heavenly Challenger (Dungeons Arise)", mod: 'dungeons_arise' },
    { id: 'dungeons_arise:foundry', name: "Foundry (Dungeons Arise)", mod: 'dungeons_arise' },
    { id: 't_and_t:village_ocean', name: "Ocean Village (Towns & Towers)", mod: 't_and_t' },
    { id: 't_and_t:outpost_ocean', name: "Ocean Outpost (Towns & Towers)", mod: 't_and_t' },
    { id: 'takesapillage:bastille', name: "Bastille (It Takes a Pillage)", mod: 'takesapillage' },
    { id: 'takesapillage:siege_engine', name: "Siege Engine (It Takes a Pillage)", mod: 'takesapillage' },
    { id: 'betteroceanmonuments:ocean_monument', name: "Better Ocean Monument (YUNG's)", mod: 'betteroceanmonuments' },
    { id: 'illagerinvasion:illusioner_tower', name: "Illusioner Tower (Illager Invasion)", mod: 'illagerinvasion' },
    { id: 'mvs:voyager_ship', name: "Voyager Ship (Moog's Structures)", mod: 'mvs' },
    { id: 'mss:floating_island', name: "Floating Island (Moog's Soaring)", mod: 'mss' },
    { id: 'unseaworthy:sunken_galleon', name: "Sunken Galleon (Unseaworthy)", mod: 'unseaworthy' },
    { id: 'tpirateswg:pirate_ship_sable', name: "Pirate Galleon (Create/Sable)", mod: 'tpirateswg' },
    { id: 'tpirateswg:pirate_outpost', name: "Pirate Outpost (Toin Pirates)", mod: 'tpirateswg' }
  ];

  let MODDED_STRUCTURES = DEFAULT_MODDED_STRUCTURES;

  // Presets Catalog (Full Misode Parity)
  const PRESETS = {
    tropical_lagoon: {
      id: 'tropical_lagoon',
      category: 'island_land',
      targetSea: 'mar_salmoura',
      temperature: 0.85,
      temperatureModifier: 'none',
      downfall: 0.9,
      hasPrecipitation: true,
      creatureSpawnProbability: 0.12,
      grassColorModifier: 'none',
      music: 'minecraft:music.under_water',
      skyColor: '#6EB5FF',
      fogColor: '#A8D8FF',
      waterColor: '#17C0EB',
      waterFogColor: '#0A4B6B',
      foliageColor: '#2ED573',
      grassColor: '#2ED573',
      particle: 'minecraft:spore_blossom_air',
      particleProb: 0.012,
      surfaceBlocks: {
        top: 'minecraft:grass_block',
        under: 'minecraft:dirt',
        underwater: 'minecraft:sand',
        stone: 'minecraft:stone'
      },
      treeConfig: {
        mode: 'procedural',
        thickness: 1,
        taper: true,
        bendAngle: 22,
        curveDir: 45,
        wavyFactor: 0.25,
        branchSplits: 1,
        foliagePattern: 'palm',
        trunk: 'minecraft:jungle_log',
        leaf: 'minecraft:jungle_leaves',
        height: 9,
        radius: 4,
        density: 8,
        schematicFile: ''
      },
      configuredStructures: [
        { source: 'custom', name: 'pirate_ship_sable.nbt', placement: 'ocean_surface', zone: 'outer_ring', enableZone: true, weight: 35 },
        { source: 'custom', name: 'pirate_outpost.nbt', placement: 'island_surface', zone: 'borders', enableZone: true, weight: 20 },
        { source: 'vanilla', name: 'minecraft:shipwreck_beached', placement: 'island_surface', zone: 'borders', enableZone: true, weight: 15 }
      ],
      customOres: [
        { block: 'minecraft:coal_ore', target: 'minecraft:stone', size: 17, count: 20, minY: 0, maxY: 192, triangle: false },
        { block: 'minecraft:iron_ore', target: 'minecraft:stone', size: 9, count: 12, minY: -32, maxY: 80, triangle: true },
        { block: 'minecraft:gold_ore', target: 'minecraft:stone', size: 9, count: 6, minY: -64, maxY: 32, triangle: true },
        { block: 'minecraft:diamond_ore', target: 'minecraft:deepslate', size: 6, count: 4, minY: -64, maxY: 16, triangle: true }
      ],
      patches: { sugarCane: true, pumpkins: false, flowers: true, seagrass: true, claySand: true },
      carvers: { cave: true, canyon: true, dungeon: true, lavaLakes: true },
      mobs: {
        monster: [
          { type: 'minecraft:drowned', minCount: 2, maxCount: 4, weight: 100 },
          { type: 'minecraft:skeleton', minCount: 2, maxCount: 4, weight: 70 },
          { type: 'minecraft:creeper', minCount: 1, maxCount: 2, weight: 50 }
        ],
        creature: [
          { type: 'minecraft:parrot', minCount: 2, maxCount: 4, weight: 15 },
          { type: 'minecraft:pig', minCount: 2, maxCount: 4, weight: 10 }
        ],
        ambient: [
          { type: 'minecraft:bat', minCount: 2, maxCount: 6, weight: 10 }
        ],
        water_creature: [
          { type: 'minecraft:dolphin', minCount: 1, maxCount: 3, weight: 10 },
          { type: 'minecraft:tropical_fish', minCount: 8, maxCount: 16, weight: 25 }
        ],
        underground_water_creature: [
          { type: 'minecraft:glow_squid', minCount: 2, maxCount: 6, weight: 10 }
        ],
        water_ambient: [
          { type: 'minecraft:cod', minCount: 4, maxCount: 8, weight: 15 }
        ],
        axolotls: [
          { type: 'minecraft:axolotl', minCount: 1, maxCount: 3, weight: 5 }
        ],
        misc: []
      },
      shapeDistribution: { round: 35, star: 10, trilobe: 20, pentagon: 15, hexagon: 10, atoll: 10 },
      shape: { lobes: 5, amp: 0.3, microFreq: 10, atollHole: 0.25 }
    },

    forestnew: {
      id: 'forestnew',
      category: 'island_land',
      temperature: 0.7,
      temperatureModifier: 'none',
      downfall: 0.8,
      hasPrecipitation: true,
      creatureSpawnProbability: 0.1,
      grassColorModifier: 'none',
      music: 'minecraft:music.overworld.forest',
      skyColor: '#79A6FF',
      fogColor: '#C0D8FF',
      waterColor: '#3F76E4',
      waterFogColor: '#050533',
      foliageColor: '#59C93C',
      grassColor: '#59C93C',
      particle: 'none',
      particleProb: 0.01,
      surfaceBlocks: {
        top: 'minecraft:grass_block',
        under: 'minecraft:dirt',
        underwater: 'minecraft:gravel',
        stone: 'minecraft:stone'
      },
      treeConfig: {
        mode: 'procedural',
        thickness: 1,
        taper: false,
        bendAngle: 0,
        curveDir: 0,
        wavyFactor: 0.0,
        branchSplits: 0,
        foliagePattern: 'sphere',
        trunk: 'minecraft:oak_log',
        leaf: 'minecraft:oak_leaves',
        height: 6,
        radius: 3,
        density: 6,
        schematicFile: ''
      },
      configuredStructures: [
        { source: 'custom', name: 'pirate_outpost.nbt', placement: 'island_surface', zone: 'center', enableZone: true, weight: 15 }
      ],
      customOres: [
        { block: 'minecraft:coal_ore', target: 'minecraft:stone', size: 17, count: 20, minY: 0, maxY: 192, triangle: false },
        { block: 'minecraft:iron_ore', target: 'minecraft:stone', size: 9, count: 12, minY: -32, maxY: 80, triangle: true },
        { block: 'minecraft:copper_ore', target: 'minecraft:stone', size: 12, count: 8, minY: -16, maxY: 112, triangle: true }
      ],
      patches: { sugarCane: true, pumpkins: true, flowers: true, seagrass: false, claySand: true },
      carvers: { cave: true, canyon: true, dungeon: true, lavaLakes: true },
      mobs: {
        monster: [
          { type: 'minecraft:zombie', minCount: 4, maxCount: 4, weight: 95 },
          { type: 'minecraft:skeleton', minCount: 4, maxCount: 4, weight: 100 },
          { type: 'minecraft:creeper', minCount: 4, maxCount: 4, weight: 100 }
        ],
        creature: [
          { type: 'minecraft:pig', minCount: 4, maxCount: 4, weight: 10 },
          { type: 'minecraft:wolf', minCount: 4, maxCount: 4, weight: 5 }
        ],
        ambient: [
          { type: 'minecraft:bat', minCount: 8, maxCount: 8, weight: 10 }
        ],
        water_creature: [
          { type: 'minecraft:glow_squid', minCount: 4, maxCount: 6, weight: 10 }
        ],
        underground_water_creature: [],
        water_ambient: [],
        axolotls: [],
        misc: []
      },
      shapeDistribution: { round: 40, star: 5, trilobe: 25, pentagon: 10, hexagon: 15, atoll: 5 },
      shape: { lobes: 3, amp: 0.15, microFreq: 6, atollHole: 0.0 }
    }
  };

  // State Variables
  let currentBiome = JSON.parse(JSON.stringify(PRESETS.tropical_lagoon));
  let currentMobCategory = 'monster';
  let current3DMode = 'island'; // 'island' | 'tree' | 'structure' | 'mob'
  let activeMobToPreview = 'minecraft:drowned';
  let parsedNbtCache = {};

  // Three.js Globals
  let scene, camera, renderer, controls;
  let previewGroup;

  /** Returns the URL to fetch a block's texture PNG from the server */
  function getBlockTextureUrl(blockId) {
    return `${API_BASE}/api/texture/block?id=${encodeURIComponent(blockId)}`;
  }

  /** Returns the URL to fetch a mob's skin texture PNG from the server */
  function getMobTextureUrl(entityId) {
    return `${API_BASE}/api/texture/mob?id=${encodeURIComponent(entityId)}`;
  }

  // ====================================================================
  // 1. INITIALIZATION
  // ====================================================================
  document.addEventListener('DOMContentLoaded', async () => {
    initTabs();
    init3DModeSwitchers();
    initColorSync();
    initSliders();
    initSurfaceBlocksBuilder();
    initMobManager();
    initAdvancedTreeDesigner();
    initCustomOreManager();
    initStructureManager();
    initIslandShapeDistribution();
    initIslandCustomFormula();
    init3DViewer();
    init2DMapViewer();
    initActionButtons();
    initPresetSelector();
    initOccurrenceModal();
    initBlockHovercards();

    await checkModServerConnection();
    loadBiomeState(currentBiome);
  });

  // Universal Block Color Resolver
  function hexToDecimal(hex) { return parseInt(hex.replace('#', ''), 16); }
  function decimalToHex(dec) { return '#' + ('000000' + ((dec & 0xFFFFFF).toString(16))).slice(-6).toUpperCase(); }

  function getBlockColor(blockId, fallbackType = 'stone') {
    if (!blockId) return 0x777777;

    // 1. Live MapColor
    if (REGISTRY.blockColors && REGISTRY.blockColors[blockId]) {
      return hexToDecimal(REGISTRY.blockColors[blockId]);
    }

    const n = blockId.toLowerCase();

    // 2. Biome Palette Overrides
    if ((n.includes('leaf') || n.includes('leaves')) && currentBiome.foliageColor) {
      return hexToDecimal(currentBiome.foliageColor);
    }
    if ((n.includes('grass_block') || n.includes('short_grass') || n.includes('grass')) && !n.includes('seagrass') && currentBiome.grassColor) {
      return hexToDecimal(currentBiome.grassColor);
    }
    if (n.includes('water') && currentBiome.waterColor) {
      return hexToDecimal(currentBiome.waterColor);
    }

    // 3. Keywords Heuristic
    if (n.includes('slime')) return 0x76FF03;
    if (n.includes('wool') || n.includes('sail') || n.includes('white') || n.includes('bone') || n.includes('snow') || n.includes('calcite')) return 0xE9ECEF;
    if (n.includes('brass') || n.includes('gold') || n.includes('butter') || n.includes('yellow')) return 0xD9A036;
    if (n.includes('zinc') || n.includes('iron') || n.includes('steel') || n.includes('chain') || n.includes('anvil')) return 0x92A6A8;
    if (n.includes('copper') || n.includes('raw_copper')) return 0xE0734D;
    if (n.includes('diamond') || n.includes('prismarine') || n.includes('cyan')) return 0x4DEDB8;
    if (n.includes('emerald')) return 0x17DD62;
    if (n.includes('redstone') || n.includes('ruby') || n.includes('crimson') || n.includes('lava') || n.includes('fire') || n.includes('red')) return 0xDD2D2D;
    if (n.includes('lapis') || n.includes('sapphire') || n.includes('blue') || n.includes('ice')) return 0x3F76E4;
    if (n.includes('amethyst') || n.includes('purpur') || n.includes('shulker') || n.includes('purple')) return 0x9B59B6;
    if (n.includes('obsidian') || n.includes('netherite') || n.includes('black') || n.includes('coal') || n.includes('basalt')) return 0x222222;
    if (n.includes('leaf') || n.includes('leaves') || n.includes('moss') || n.includes('vine') || n.includes('foliage') || n.includes('green')) return 0x59C93C;
    if (n.includes('log') || n.includes('stem') || n.includes('wood') || n.includes('bark') || n.includes('casing')) return 0x5A3D28;
    if (n.includes('plank')) return 0x8B5A2B;
    if (n.includes('sand') || n.includes('end_stone')) return 0xDEC179;
    if (n.includes('deepslate') || n.includes('tuff') || n.includes('bedrock')) return 0x444444;
    if (n.includes('stone') || n.includes('andesite') || n.includes('cobble')) return 0x777777;
    if (n.includes('diorite') || n.includes('quartz')) return 0xCCCCCC;
    if (n.includes('granite') || n.includes('terracotta') || n.includes('brick') || n.includes('mud')) return 0x9A6C58;
    if (n.includes('coral') || n.includes('sponge') || n.includes('pink')) return 0xFF6B81;
    if (n.includes('glow') || n.includes('lantern') || n.includes('sea_lantern') || n.includes('froglight')) return 0x7BED9F;
    if (n.includes('glass')) return 0xCCE5FF;

    // 4. Hash fallback
    let hash = 0;
    for (let i = 0; i < blockId.length; i++) hash = (hash << 5) - hash + blockId.charCodeAt(i);
    hash = Math.abs(hash);
    const r = Math.floor(((hash & 0xFF) * 140 / 255) + 60);
    const g = Math.floor((((hash >> 8) & 0xFF) * 140 / 255) + 60);
    const b = Math.floor((((hash >> 16) & 0xFF) * 140 / 255) + 60);
    return (r << 16) | (g << 8) | b;
  }

  async function checkModServerConnection() {
    const pill = document.getElementById('connection-pill');
    const dot = pill.querySelector('.status-indicator-dot');
    const text = document.getElementById('connection-text');

    try {
      const resp = await fetch(`${API_BASE}/api/status`, { signal: AbortSignal.timeout(2500) });
      if (resp.ok) {
        const data = await resp.json();
        dot.className = 'status-indicator-dot online';
        text.textContent = `🟢 Connected to Minecraft (${data.modId})`;
        pill.title = `Live connection active! Registry querying, structure parsing, and direct mod saving enabled.`;

        await fetchLiveRegistries();
        await fetchVanillaStructures();
        await fetchModdedStructures();
        await fetchInGameBiomes();
        await fetchStructures();
        await fetchRawGameStructures();
        return;
      }
    } catch (e) {
      // Offline fallback
    }

    dot.className = 'status-indicator-dot offline';
    text.textContent = '🟡 Offline Mode (Local File)';
    pill.title = 'Mod server not detected at http://localhost:25599. Launch Minecraft with /pirates studio to enable live sync.';

    REGISTRY.mobs = OFFLINE_MOBS;
    REGISTRY.blocks = OFFLINE_BLOCKS;
    REGISTRY.sounds = OFFLINE_SOUNDS;
    REGISTRY.particles = OFFLINE_PARTICLES;
    VANILLA_STRUCTURES = DEFAULT_VANILLA_STRUCTURES;
    MODDED_STRUCTURES = DEFAULT_MODDED_STRUCTURES;
    populateRegistryDropdowns();
    renderStructuresUI();
    if (window.PWG_refreshAllDropdowns) window.PWG_refreshAllDropdowns();
  }

  async function fetchLiveRegistries() {
    try {
      const resp = await fetch(`${API_BASE}/api/registry/all`);
      if (resp.ok) {
        REGISTRY = await resp.json();
        document.getElementById('reg-mob-count').textContent = `${REGISTRY.mobs.length} Mobs`;
        populateRegistryDropdowns();
      }
    } catch (e) {
      console.warn('Failed to fetch live registries', e);
    }
  }

  async function fetchVanillaStructures() {
    try {
      const resp = await fetch(`${API_BASE}/api/structures/vanilla`);
      if (resp.ok) {
        VANILLA_STRUCTURES = await resp.json();
      }
    } catch (e) {
      VANILLA_STRUCTURES = DEFAULT_VANILLA_STRUCTURES;
    }
  }

  async function fetchModdedStructures() {
    try {
      const resp = await fetch(`${API_BASE}/api/structures/modded`);
      if (resp.ok) {
        MODDED_STRUCTURES = await resp.json();
        populateRegistryDropdowns();
      }
    } catch (e) {
      MODDED_STRUCTURES = DEFAULT_MODDED_STRUCTURES;
    }
  }

  async function fetchStructures() {
    try {
      const resp = await fetch(`${API_BASE}/api/structures`);
      if (resp.ok) {
        DISCOVERED_STRUCTURES = await resp.json();
        renderStructuresUI();
        if (window.PWG_refreshAllDropdowns) window.PWG_refreshAllDropdowns();
      }
    } catch (e) {
      console.warn('Failed to fetch structures', e);
    }
  }

  let LIVE_GAME_STRUCTURES = [];

  async function fetchRawGameStructures() {
    try {
      const resp = await fetch(`${API_BASE}/api/structures/raw`);
      if (resp.ok) {
        const data = await resp.json();
        LIVE_GAME_STRUCTURES = (data.structures || []).slice().sort();
        if (window.PWG_refreshAllDropdowns) window.PWG_refreshAllDropdowns();
      }
    } catch (e) {
      console.warn('Could not fetch raw live structures', e);
    }
  }

  window.PWG_setLiveStructures = function (list) {
    if (Array.isArray(list)) {
      LIVE_GAME_STRUCTURES = list;
      if (window.PWG_refreshAllDropdowns) window.PWG_refreshAllDropdowns();
    }
  };

  function populateRegistryDropdowns() {
    // 1. Dynamic Mob Selector
    const mobSelect = document.getElementById('dynamic-mob-select');
    mobSelect.innerHTML = '';
    REGISTRY.mobs.forEach(mobId => {
      const opt = document.createElement('option');
      opt.value = mobId;
      opt.textContent = mobId;
      mobSelect.appendChild(opt);
    });
    setupSearchableSelect('mob-search-input', 'dynamic-mob-select', REGISTRY.mobs);

    // 2. Music & Sounds
    const musicSelect = document.getElementById('music-track');
    musicSelect.innerHTML = '<option value="none">none (Silence)</option>';
    REGISTRY.sounds.filter(s => s.includes('music') || s.includes('ambient')).forEach(soundId => {
      const opt = document.createElement('option');
      opt.value = soundId;
      opt.textContent = soundId;
      musicSelect.appendChild(opt);
    });
    setupSearchableSelect('music-search', 'music-track', REGISTRY.sounds);

    // 3. Particles
    const particleSelect = document.getElementById('particle-type');
    particleSelect.innerHTML = '';
    REGISTRY.particles.forEach(pId => {
      const opt = document.createElement('option');
      opt.value = pId;
      opt.textContent = pId;
      particleSelect.appendChild(opt);
    });
    setupSearchableSelect('particle-search', 'particle-type', REGISTRY.particles);

    // 4. Tree Blocks
    populateBlockSelect('tree-trunk-block', 'trunk-search', b => b.includes('log') || b.includes('stem') || b.includes('wood') || b.includes('pillar'));
    populateBlockSelect('tree-leaf-block', 'leaf-search', b => b.includes('leaves') || b.includes('wart') || b.includes('coral') || b.includes('shroom'));

    // 5. Surface Ground Blocks
    populateBlockSelect('surface-top-block', 'surface-top-search', b => b.includes('grass') || b.includes('sand') || b.includes('podzol') || b.includes('dirt') || b.includes('stone'));
    populateBlockSelect('surface-under-block', 'surface-under-search', b => b.includes('dirt') || b.includes('sand') || b.includes('stone') || b.includes('terracotta'));
    populateBlockSelect('surface-underwater-block', 'surface-underwater-search', b => b.includes('sand') || b.includes('gravel') || b.includes('clay') || b.includes('dirt'));
    populateBlockSelect('surface-stone-block', 'surface-stone-search', b => b.includes('stone') || b.includes('deepslate') || b.includes('tuff') || b.includes('basalt'));

    // 6. Ore Block Selector
    populateBlockSelect('ore-select-dropdown', 'ore-search-input', () => true);

    // 7. Vanilla Structures Selector
    const vSelect = document.getElementById('struct-vanilla-select');
    if (vSelect) {
      vSelect.innerHTML = '';
      VANILLA_STRUCTURES.forEach(v => {
        const opt = document.createElement('option');
        opt.value = v.id;
        opt.textContent = `${v.name} [${v.id}]`;
        vSelect.appendChild(opt);
      });
      setupSearchableSelect('vanilla-struct-search', 'struct-vanilla-select', () => VANILLA_STRUCTURES);
    }

    // 8. Modded Structures Selector
    const mSelect = document.getElementById('struct-modded-select');
    if (mSelect) {
      mSelect.innerHTML = '';
      MODDED_STRUCTURES.forEach(m => {
        const opt = document.createElement('option');
        opt.value = m.id;
        opt.textContent = `${m.name || m.id} [${m.id}]`;
        mSelect.appendChild(opt);
      });
      setupSearchableSelect('modded-struct-search', 'struct-modded-select', () => MODDED_STRUCTURES);
    }
    if (window.PWG_refreshAllDropdowns) {
      window.PWG_refreshAllDropdowns();
    }
  }

  function populateBlockSelect(selectId, searchId, filterFn) {
    const select = document.getElementById(selectId);
    if (!select) return;
    select.innerHTML = '';

    const matching = REGISTRY.blocks.filter(filterFn);
    const listToUse = matching.length > 0 ? matching : REGISTRY.blocks;

    listToUse.slice(0, 150).forEach(bId => {
      const opt = document.createElement('option');
      opt.value = bId;
      opt.textContent = bId;
      select.appendChild(opt);
    });

    setupSearchableSelect(searchId, selectId, () => listToUse);
  }

  function setupSearchableSelect(inputId, selectId, dataSupplier) {
    const input = document.getElementById(inputId);
    const select = document.getElementById(selectId);
    if (!input || !select) return;

    input.oninput = (e) => {
      const q = e.target.value.toLowerCase().trim();
      select.innerHTML = '';
      const list = (typeof dataSupplier === 'function' ? dataSupplier() : dataSupplier) || [];
      const filtered = list.filter(item => {
        if (!q) return true;
        if (typeof item === 'string') return item.toLowerCase().includes(q);
        const id = (item.id || '').toLowerCase();
        const name = (item.name || '').toLowerCase();
        const mod = (item.mod || '').toLowerCase();
        const cat = (item.category || '').toLowerCase();
        return id.includes(q) || name.includes(q) || mod.includes(q) || cat.includes(q);
      });

      if (filtered.length === 0) {
        const opt = document.createElement('option');
        opt.disabled = true;
        opt.textContent = `(No match for "${e.target.value}")`;
        select.appendChild(opt);
      } else {
        filtered.slice(0, 150).forEach(item => {
          const val = typeof item === 'string' ? item : item.id;
          const text = typeof item === 'string' ? item : `${item.name || item.id} [${item.id}]`;
          const opt = document.createElement('option');
          opt.value = val;
          opt.textContent = text;
          select.appendChild(opt);
        });
      }
    };

    select.onchange = () => {
      if (select.value && !select.value.startsWith('(')) {
        input.value = select.value;
      }
    };
  }

  // ====================================================================
  // UNIFIED REGISTRY DATA PROVIDERS & SEARCHABLE DROPDOWNS
  // ====================================================================
  window.PWG_getAllStructures = function () {
    const items = [];
    const seen = new Set();

    // 1. Custom / Player-uploaded .NBT / .Litematic structures
    const nbtList = (DISCOVERED_STRUCTURES || []).filter(s => s.category !== 'tree');
    if (nbtList.length > 0) {
      nbtList.forEach(s => {
        seen.add(s.name);
        items.push({
          id: s.name,
          name: `${s.name} [${(s.type || 'NBT').toUpperCase()}]`,
          group: '📁 Custom .NBT Files'
        });
      });
    } else {
      items.push({
        id: 'pirate_ship_sable.nbt',
        name: 'pirate_ship_sable.nbt [NBT]',
        group: '📁 Custom .NBT Files'
      });
      seen.add('pirate_ship_sable.nbt');
    }

    // 2. Modded structures
    const modded = (MODDED_STRUCTURES && MODDED_STRUCTURES.length > 0) ? MODDED_STRUCTURES : DEFAULT_MODDED_STRUCTURES;
    modded.forEach(m => {
      seen.add(m.id);
      items.push({
        id: m.id,
        name: `${m.name || m.id} [${m.id}]`,
        group: '⚡ Modded Structures'
      });
    });

    // 3. Vanilla structures
    const vanilla = (VANILLA_STRUCTURES && VANILLA_STRUCTURES.length > 0) ? VANILLA_STRUCTURES : DEFAULT_VANILLA_STRUCTURES;
    vanilla.forEach(v => {
      seen.add(v.id);
      items.push({
        id: v.id,
        name: `${v.name || v.id} [${v.id}]`,
        group: '🏛️ Vanilla Structures'
      });
    });

    // 4. Live In-Game structures (from /api/structures/raw)
    if (LIVE_GAME_STRUCTURES && LIVE_GAME_STRUCTURES.length > 0) {
      LIVE_GAME_STRUCTURES.forEach(id => {
        if (!seen.has(id)) {
          seen.add(id);
          const mod = id.includes(':') ? id.split(':')[0] : 'minecraft';
          items.push({
            id: id,
            name: `${id} (${mod})`,
            group: '🌐 Live Game Registry'
          });
        }
      });
    }

    // 5. Template pool pieces from catalog
    if (window._PWG_CATALOG_POOLS && window._PWG_CATALOG_POOLS.length > 0) {
      window._PWG_CATALOG_POOLS.forEach(id => {
        if (!seen.has(id)) {
          seen.add(id);
          const mod = id.includes(':') ? id.split(':')[0] : 'minecraft';
          items.push({
            id: id,
            name: `${id} (${mod})`,
            group: '📦 Template Pool Pieces'
          });
        }
      });
    }

    return items;
  };

  window.PWG_getAllMobs = function () {
    const items = [];
    const seen = new Set();

    const BOSS_LIST = [
      'cataclysm:ignis', 'cataclysm:netherite_monstrosity', 'cataclysm:ender_golem',
      'cataclysm:void_forge', 'cataclysm:ender_guardian', 'cataclysm:ignited_revenant',
      'alexscaves:hullbreaker', 'alexscaves:licowitch', 'tpirateswg:pirate_captain',
      'minecraft:warden', 'minecraft:elder_guardian', 'minecraft:wither', 'minecraft:ender_dragon'
    ];

    const DUNGEON_MOBS = [
      'tpirateswg:pirate_skeleton', 'minecraft:witch', 'minecraft:drowned', 'minecraft:zombie',
      'minecraft:skeleton', 'minecraft:creeper', 'minecraft:spider', 'minecraft:cave_spider',
      'minecraft:slime', 'minecraft:enderman', 'minecraft:phantom', 'minecraft:pillager',
      'minecraft:vindicator', 'minecraft:evoker', 'minecraft:wither_skeleton', 'minecraft:blaze',
      'minecraft:piglin', 'minecraft:piglin_brute', 'minecraft:zombified_piglin', 'minecraft:guardian',
      'minecraft:husk', 'minecraft:stray', 'alexscaves:gingerbread_man'
    ];

    const allCandidateIds = new Set();
    if (typeof GAME_ENTITIES !== 'undefined' && Array.isArray(GAME_ENTITIES)) {
      GAME_ENTITIES.forEach(e => allCandidateIds.add(e));
    }
    if (REGISTRY && Array.isArray(REGISTRY.mobs)) {
      REGISTRY.mobs.forEach(e => allCandidateIds.add(e));
    }
    OFFLINE_MOBS.forEach(e => allCandidateIds.add(e));
    BOSS_LIST.forEach(e => allCandidateIds.add(e));
    DUNGEON_MOBS.forEach(e => allCandidateIds.add(e));

    // Boss group
    BOSS_LIST.forEach(id => {
      if (allCandidateIds.has(id) && !seen.has(id)) {
        seen.add(id);
        const clean = id.split(':')[1] || id;
        items.push({ id: id, name: `⚔️ ${clean} [${id}]`, group: '⚔️ Boss Entities' });
      }
    });

    // Dungeon & Hostile group
    DUNGEON_MOBS.forEach(id => {
      if (allCandidateIds.has(id) && !seen.has(id)) {
        seen.add(id);
        const clean = id.split(':')[1] || id;
        items.push({ id: id, name: `👾 ${clean} [${id}]`, group: '👾 Dungeon & Hostile Mobs' });
      }
    });

    // Other In-Game Entities group
    Array.from(allCandidateIds).sort().forEach(id => {
      if (!seen.has(id)) {
        seen.add(id);
        const clean = id.split(':')[1] || id;
        items.push({ id: id, name: `${clean} [${id}]`, group: '🐾 Other Entities' });
      }
    });

    return items;
  };

  window.PWG_getAllBlocks = function () {
    const items = [];
    const seen = new Set();

    const POPULAR_PATH_BLOCKS = [
      'minecraft:dirt_path', 'minecraft:gravel', 'minecraft:cobblestone', 'minecraft:mossy_cobblestone',
      'minecraft:stone_bricks', 'minecraft:mossy_stone_bricks', 'minecraft:cracked_stone_bricks', 'minecraft:chiseled_stone_bricks',
      'minecraft:sandstone', 'minecraft:smooth_sandstone', 'minecraft:red_sandstone', 'minecraft:oak_planks',
      'minecraft:spruce_planks', 'minecraft:birch_planks', 'minecraft:jungle_planks', 'minecraft:acacia_planks',
      'minecraft:dark_oak_planks', 'minecraft:mangrove_planks', 'minecraft:cherry_planks', 'minecraft:bamboo_planks',
      'minecraft:packed_ice', 'minecraft:blue_ice', 'minecraft:smooth_stone', 'minecraft:stone',
      'minecraft:andesite', 'minecraft:polished_andesite', 'minecraft:granite', 'minecraft:polished_granite',
      'minecraft:diorite', 'minecraft:polished_diorite', 'minecraft:bricks', 'minecraft:mud_bricks',
      'minecraft:deepslate_bricks', 'minecraft:deepslate_tiles', 'minecraft:polished_deepslate',
      'minecraft:blackstone', 'minecraft:polished_blackstone', 'minecraft:polished_blackstone_bricks',
      'minecraft:nether_bricks', 'minecraft:red_nether_bricks', 'minecraft:prismarine', 'minecraft:prismarine_bricks',
      'minecraft:dark_prismarine', 'minecraft:purpur_block', 'minecraft:end_stone_bricks', 'minecraft:quartz_block',
      'minecraft:terracotta', 'minecraft:white_concrete', 'minecraft:gray_concrete', 'minecraft:copper_block'
    ];

    // 1. Popular / Recommended Path Blocks
    POPULAR_PATH_BLOCKS.forEach(b => {
      seen.add(b);
      const clean = b.replace('minecraft:', '').replace(/_/g, ' ');
      items.push({
        id: b,
        name: `🟫 ${clean} [${b}]`,
        group: '⭐ Popular Road & Path Blocks'
      });
    });

    // 2. Modded Blocks from REGISTRY.blocks (Live Game or Offline)
    const allBlocks = (REGISTRY && Array.isArray(REGISTRY.blocks) && REGISTRY.blocks.length > 0)
      ? REGISTRY.blocks
      : OFFLINE_BLOCKS;

    const moddedBlocks = [];
    const vanillaBlocks = [];

    allBlocks.forEach(b => {
      if (!seen.has(b)) {
        seen.add(b);
        if (b.startsWith('minecraft:')) {
          vanillaBlocks.push(b);
        } else {
          moddedBlocks.push(b);
        }
      }
    });

    moddedBlocks.sort().forEach(b => {
      const parts = b.split(':');
      const mod = parts[0] || 'modded';
      const clean = (parts[1] || b).replace(/_/g, ' ');
      items.push({
        id: b,
        name: `⚡ ${clean} [${b}]`,
        group: `⚡ Modded Blocks (${mod})`
      });
    });

    vanillaBlocks.sort().forEach(b => {
      const clean = b.replace('minecraft:', '').replace(/_/g, ' ');
      items.push({
        id: b,
        name: `🏛️ ${clean} [${b}]`,
        group: '🏛️ All Vanilla Blocks'
      });
    });

    return items;
  };

  window.PWG_getBlockColorHex = function (blockId) {
    try {
      return decimalToHex(getBlockColor(blockId));
    } catch (e) {
      return '#B4823C';
    }
  };

  const _boundSearchableDropdowns = [];

  window.bindSearchableDropdown = function (inputId, selectId, listProvider, options) {
    options = options || {};
    const input = document.getElementById(inputId);
    const select = document.getElementById(selectId);
    if (!input || !select) return null;

    function renderOptions(filterText) {
      const q = (filterText || '').toLowerCase().trim();
      const allItems = (typeof listProvider === 'function' ? listProvider() : listProvider) || [];
      const filtered = allItems.filter(item => {
        if (!q) return true;
        const id = (item.id || (typeof item === 'string' ? item : '')).toLowerCase();
        const name = (item.name || '').toLowerCase();
        const group = (item.group || '').toLowerCase();
        return id.includes(q) || name.includes(q) || group.includes(q);
      });

      const currentVal = input.value ? input.value.trim() : '';
      select.innerHTML = '';

      const placeholder = document.createElement('option');
      placeholder.value = '';
      placeholder.textContent = options.placeholder || '-- Select from all options --';
      select.appendChild(placeholder);

      if (filtered.length === 0) {
        const noMatch = document.createElement('option');
        noMatch.disabled = true;
        noMatch.textContent = `(No matches found for "${filterText}")`;
        select.appendChild(noMatch);
        return;
      }

      const groups = {};
      filtered.forEach(item => {
        const grp = item.group || 'Options';
        if (!groups[grp]) groups[grp] = [];
        groups[grp].push(item);
      });

      Object.entries(groups).forEach(([grpName, groupItems]) => {
        const optgroup = document.createElement('optgroup');
        optgroup.label = grpName;
        groupItems.forEach(item => {
          const val = item.id || (typeof item === 'string' ? item : '');
          const label = item.name || val;
          const opt = document.createElement('option');
          opt.value = val;
          opt.textContent = label;
          if (!options.isMulti && currentVal === val) {
            opt.selected = true;
          }
          optgroup.appendChild(opt);
        });
        select.appendChild(optgroup);
      });
    }

    renderOptions('');

    input.addEventListener('input', e => {
      const val = options.isMulti ? (e.target.value.split(',').pop() || '').trim() : e.target.value;
      renderOptions(val);
    });

    select.addEventListener('change', () => {
      const val = select.value;
      if (!val) return;

      if (options.isMulti) {
        let existing = input.value.split(',').map(s => s.trim()).filter(Boolean);
        if (!existing.includes(val)) {
          existing.push(val);
          input.value = existing.join(', ');
          showToast(`Added ${val} to list!`);
        }
      } else {
        input.value = val;
      }

      input.dispatchEvent(new Event('input', { bubbles: true }));
      input.dispatchEvent(new Event('change', { bubbles: true }));
      if (typeof options.onSelect === 'function') options.onSelect(val);
    });

    const handle = {
      refresh: () => {
        const filterVal = options.isMulti ? '' : input.value;
        renderOptions(filterVal);
      }
    };
    _boundSearchableDropdowns.push(handle);
    return handle;
  };

  window.PWG_refreshAllDropdowns = function () {
    _boundSearchableDropdowns.forEach(h => {
      try { h.refresh(); } catch (e) {}
    });
  };

  // ====================================================================
  // 2. SURFACE GROUND BLOCKS & MISODE CLIMATE
  // ====================================================================
  function initSurfaceBlocksBuilder() {
    ['surface-top-block', 'surface-under-block', 'surface-underwater-block', 'surface-stone-block'].forEach(id => {
      const el = document.getElementById(id);
      if (el) {
        el.addEventListener('change', () => {
          if (!currentBiome.surfaceBlocks) currentBiome.surfaceBlocks = {};
          currentBiome.surfaceBlocks.top = document.getElementById('surface-top-block').value;
          currentBiome.surfaceBlocks.under = document.getElementById('surface-under-block').value;
          currentBiome.surfaceBlocks.underwater = document.getElementById('surface-underwater-block').value;
          currentBiome.surfaceBlocks.stone = document.getElementById('surface-stone-block').value;
          if (current3DMode === 'island') rebuild3DScene();
          updateJsonOutput();
        });
      }
    });

    document.getElementById('temperature-modifier').addEventListener('change', e => {
      currentBiome.temperatureModifier = e.target.value;
      updateJsonOutput();
    });

    document.getElementById('grass-color-modifier').addEventListener('change', e => {
      currentBiome.grassColorModifier = e.target.value;
      updateJsonOutput();
    });

    const creatureProbSlider = document.getElementById('creature-spawn-prob');
    creatureProbSlider.addEventListener('input', e => {
      document.getElementById('creature-prob-val').textContent = parseFloat(e.target.value).toFixed(2);
      currentBiome.creatureSpawnProbability = parseFloat(e.target.value);
      updateJsonOutput();
    });
  }

  // ====================================================================
  // 3. PREDEFINED ISLAND SHAPE DISTRIBUTION (WORKING SLIDERS)
  // ====================================================================
  function initIslandShapeDistribution() {
    const shapeKeys = ['round', 'star', 'trilobe', 'pentagon', 'hexagon', 'atoll'];

    shapeKeys.forEach(key => {
      const slider = document.getElementById(`slider-shape-${key}`);
      const pctSpan = document.getElementById(`pct-${key}`);
      if (!slider || !pctSpan) return;

      slider.addEventListener('input', () => {
        if (!currentBiome.shapeDistribution) {
          currentBiome.shapeDistribution = { round: 35, star: 10, trilobe: 20, pentagon: 15, hexagon: 10, atoll: 10 };
        }

        currentBiome.shapeDistribution[key] = parseInt(slider.value, 10);
        pctSpan.textContent = `${slider.value}%`;

        // Calculate total
        const total = Object.values(currentBiome.shapeDistribution).reduce((a, b) => a + b, 0);
        const totalPill = document.getElementById('total-shape-pct');
        totalPill.textContent = `Total: ${total}%`;
        totalPill.style.color = total === 100 ? 'var(--accent-emerald)' : 'var(--accent-gold)';

        draw2DIslandMap();
        if (current3DMode === 'island') rebuild3DScene();
        updateJsonOutput();
      });
    });
  }

  function initIslandCustomFormula() {
    const shapeCanvas = document.getElementById('shape-curve-canvas');
    if (!shapeCanvas) return;
    const shapeCtx = shapeCanvas.getContext('2d');

    const lobesSlider = document.getElementById('shape-lobes');
    const lobesVal = document.getElementById('lobes-val');
    const ampSlider = document.getElementById('shape-amplitude');
    const ampVal = document.getElementById('amp-val');
    const microSlider = document.getElementById('shape-micro-freq');
    const microVal = document.getElementById('micro-freq-val');
    const atollSlider = document.getElementById('shape-atoll-hole');
    const atollVal = document.getElementById('atoll-val');

    function drawCustomCurve() {
      const lobes = parseInt(lobesSlider.value, 10);
      const amp = parseFloat(ampSlider.value);
      const micro = parseInt(microSlider.value, 10);
      const atoll = parseFloat(atollSlider.value);

      lobesVal.textContent = lobes;
      ampVal.textContent = amp.toFixed(2);
      microVal.textContent = micro;
      atollVal.textContent = atoll.toFixed(2);

      const w = shapeCanvas.width;
      const h = shapeCanvas.height;
      const cx = w / 2;
      const cy = h / 2;
      const baseR = w * 0.38;

      shapeCtx.clearRect(0, 0, w, h);
      shapeCtx.strokeStyle = 'rgba(255, 255, 255, 0.08)';
      shapeCtx.lineWidth = 1;
      shapeCtx.beginPath();
      shapeCtx.arc(cx, cy, baseR, 0, Math.PI * 2);
      shapeCtx.stroke();

      if (atoll > 0) {
        shapeCtx.strokeStyle = 'rgba(43, 217, 217, 0.35)';
        shapeCtx.beginPath();
        shapeCtx.arc(cx, cy, baseR * atoll, 0, Math.PI * 2);
        shapeCtx.stroke();
      }

      shapeCtx.beginPath();
      const steps = 180;
      for (let i = 0; i <= steps; i++) {
        const angle = (i / steps) * Math.PI * 2;
        const wave = Math.sin(angle * lobes) * amp + Math.cos(angle * micro) * 0.05;
        const r = baseR * (1 + wave);
        const x = cx + Math.cos(angle) * r;
        const y = cy + Math.sin(angle) * r;
        if (i === 0) shapeCtx.moveTo(x, y);
        else shapeCtx.lineTo(x, y);
      }
      shapeCtx.closePath();

      const grad = shapeCtx.createRadialGradient(cx, cy, 10, cx, cy, baseR * 1.3);
      grad.addColorStop(0, 'rgba(255, 200, 59, 0.25)');
      grad.addColorStop(1, 'rgba(63, 118, 228, 0.05)');
      shapeCtx.fillStyle = grad;
      shapeCtx.fill();

      shapeCtx.strokeStyle = '#ffc83b';
      shapeCtx.lineWidth = 2.5;
      shapeCtx.stroke();

      let snippet = `double baseWave = Math.sin(angle * ${lobes}.0 + phase1) * (islandRadius * ${amp.toFixed(2)});`;
      if (micro > 0) snippet += `\n            double microWave = Math.cos(angle * ${micro}.0 + phase2) * (islandRadius * 0.05);`;
      if (atoll > 0) snippet += `\n            boolean inLagoon = (distance < islandRadius * ${atoll.toFixed(2)});`;
      document.getElementById('island-java-snippet').textContent = snippet;
    }

    [lobesSlider, ampSlider, microSlider, atollSlider].forEach(slider => slider.addEventListener('input', drawCustomCurve));
    document.getElementById('btn-apply-custom-shape').addEventListener('click', () => {
      currentBiome.shape = {
        lobes: parseInt(lobesSlider.value, 10),
        amp: parseFloat(ampSlider.value),
        microFreq: parseInt(microSlider.value, 10),
        atollHole: parseFloat(atollSlider.value)
      };
      draw2DIslandMap();
      if (current3DMode === 'island') rebuild3DScene();
      showToast('Custom shape formula applied to live preview!');
    });

    document.getElementById('btn-copy-java-code').addEventListener('click', () => {
      navigator.clipboard.writeText(document.getElementById('island-java-snippet').textContent);
      showToast('Copied IslandMath.java formula to clipboard!');
    });

    drawCustomCurve();
  }

  // ====================================================================
  // 4. MOBS & 3D ARTICULATED MOB MODEL VIEWER
  // ====================================================================
  function initMobManager() {
    const catButtons = document.querySelectorAll('.mob-cat-btn');
    catButtons.forEach(btn => {
      btn.addEventListener('click', () => {
        catButtons.forEach(b => b.classList.remove('active'));
        btn.classList.add('active');
        currentMobCategory = btn.dataset.cat;
        renderMobList();
      });
    });

    document.getElementById('btn-add-mob').addEventListener('click', () => {
      const select = document.getElementById('dynamic-mob-select');
      const mobType = select.value;
      if (!mobType) return;
      if (!currentBiome.mobs[currentMobCategory]) currentBiome.mobs[currentMobCategory] = [];
      currentBiome.mobs[currentMobCategory].push({
        type: mobType, minCount: 2, maxCount: 4, weight: 80
      });
      renderMobList();
      activeMobToPreview = mobType;
      switch3DMode('mob');
      updateJsonOutput();
    });
  }

  function renderMobList() {
    const container = document.getElementById('mob-list-container');
    container.innerHTML = '';
    const list = currentBiome.mobs[currentMobCategory] || [];

    const allCats = ['monster', 'creature', 'ambient', 'water_creature', 'underground_water_creature', 'water_ambient', 'axolotls', 'misc'];
    allCats.forEach(cat => {
      const el = document.getElementById(`count-${cat}`);
      if (el) el.textContent = (currentBiome.mobs[cat] || []).length;
    });

    if (list.length === 0) {
      container.innerHTML = `<div style="color:var(--text-dim); text-align:center; padding:20px; font-size:0.85rem;">No spawns configured in this category.</div>`;
      return;
    }

    list.forEach((mob, idx) => {
      const card = document.createElement('div');
      card.className = 'mob-card';
      const cleanName = mob.type.replace('minecraft:', '').replace('tpirateswg:', '🏴‍☠️ ').toUpperCase();

      card.innerHTML = `
        <div class="mob-card-info">
          <span class="mob-card-name">${cleanName}</span>
          <span class="mob-card-type">${mob.type}</span>
        </div>
        <div class="mob-card-params">
          <div class="param-input-group">
            <span>Min:</span>
            <input type="number" min="1" max="16" value="${mob.minCount}" data-idx="${idx}" data-field="minCount">
          </div>
          <div class="param-input-group">
            <span>Max:</span>
            <input type="number" min="1" max="32" value="${mob.maxCount}" data-idx="${idx}" data-field="maxCount">
          </div>
          <div class="param-input-group">
            <span>Weight:</span>
            <input type="number" min="1" max="200" value="${mob.weight}" data-idx="${idx}" data-field="weight">
          </div>
          <button class="btn btn-secondary btn-tiny btn-mob-view-3d" data-mob="${mob.type}" title="View articulated 3D Model">
            👁️ 3D Model
          </button>
          <button class="btn-remove-mob" data-idx="${idx}" title="Remove mob">✕</button>
        </div>
      `;

      card.querySelectorAll('input').forEach(input => {
        input.addEventListener('input', e => {
          const index = parseInt(e.target.dataset.idx, 10);
          const field = e.target.dataset.field;
          list[index][field] = parseInt(e.target.value, 10) || 1;
          updateJsonOutput();
        });
      });

      card.querySelector('.btn-mob-view-3d').addEventListener('click', () => {
        activeMobToPreview = mob.type;
        switch3DMode('mob');
        showToast(`Viewing 3D model for ${mob.type}`);
      });

      card.querySelector('.btn-remove-mob').addEventListener('click', () => {
        list.splice(idx, 1);
        renderMobList();
        if (current3DMode === 'mob') rebuild3DScene();
        updateJsonOutput();
      });

      container.appendChild(card);
    });
  }

  function initCustomOreManager() {
    const btnAdd = document.getElementById('btn-add-custom-ore');
    if (btnAdd) {
      btnAdd.addEventListener('click', () => {
        const input = document.getElementById('ore-search-input');
        const select = document.getElementById('ore-select-dropdown');
        const targetStone = document.getElementById('ore-target-stone')?.value || 'minecraft:stone';
        const pattern = document.getElementById('ore-pattern-type')?.value || 'triangle';
        const oreBlock = (input?.value.trim()) || select?.value;
        if (!oreBlock) {
          showToast('Please select or type a block ID to add as ore!');
          return;
        }

        if (!currentBiome.customOres) currentBiome.customOres = [];

        currentBiome.customOres.push({
          block: oreBlock,
          target: targetStone,
          size: 9,
          count: 8,
          minY: -32,
          maxY: 80,
          pattern: pattern,
          triangle: pattern === 'triangle'
        });

        renderCustomOres();
        if (current3DMode === 'island') rebuild3DScene();
        updateJsonOutput();
        showToast(`Added custom ore deposit: ${oreBlock}`);
      });
    }

    // Universal Block Explorer Modal Trigger
    const btnOpenExplorer = document.getElementById('btn-open-ore-block-explorer');
    const modalExplorer = document.getElementById('modal-block-explorer');
    const btnCloseExplorer = document.getElementById('btn-close-block-explorer');

    if (btnOpenExplorer && modalExplorer) {
      btnOpenExplorer.addEventListener('click', () => {
        populateBlockExplorerGrid();
        modalExplorer.style.display = 'flex';
      });
    }

    if (btnCloseExplorer && modalExplorer) {
      btnCloseExplorer.addEventListener('click', () => {
        modalExplorer.style.display = 'none';
      });
    }

    const filterInput = document.getElementById('block-explorer-filter');
    const modSelect = document.getElementById('block-explorer-mod-filter');
    if (filterInput) {
      filterInput.addEventListener('input', () => populateBlockExplorerGrid());
    }
    if (modSelect) {
      modSelect.addEventListener('change', () => populateBlockExplorerGrid());
    }
  }

  function populateBlockExplorerGrid() {
    const grid = document.getElementById('block-explorer-grid');
    const filter = (document.getElementById('block-explorer-filter')?.value || '').toLowerCase().trim();
    const modFilter = document.getElementById('block-explorer-mod-filter')?.value || 'all';
    const modSelect = document.getElementById('block-explorer-mod-filter');
    if (!grid) return;

    grid.innerHTML = '';

    // Collect all mods represented in REGISTRY.blocks
    const modsSet = new Set(['minecraft']);
    REGISTRY.blocks.forEach(b => {
      if (b.includes(':')) modsSet.add(b.split(':')[0]);
    });

    if (modSelect && modSelect.options.length <= 2) {
      modSelect.innerHTML = '<option value="all">All Mods & Vanilla</option>';
      Array.from(modsSet).sort().forEach(m => {
        const opt = document.createElement('option');
        opt.value = m;
        opt.textContent = m === 'minecraft' ? 'Minecraft (Vanilla)' : m;
        modSelect.appendChild(opt);
      });
      modSelect.value = modFilter;
    }

    const filtered = REGISTRY.blocks.filter(b => {
      const bLower = b.toLowerCase();
      const mod = b.includes(':') ? b.split(':')[0] : 'minecraft';
      if (modFilter !== 'all' && mod !== modFilter) return false;
      if (filter && !bLower.includes(filter)) return false;
      return true;
    });

    if (filtered.length === 0) {
      grid.innerHTML = `<div style="grid-column: 1/-1; text-align: center; color: var(--text-dim); padding: 20px;">No blocks found for "${filter}".</div>`;
      return;
    }

    filtered.slice(0, 180).forEach(bId => {
      const card = document.createElement('div');
      card.style.cssText = 'background: rgba(255,255,255,0.05); border: 1px solid var(--border-subtle); border-radius: 6px; padding: 8px; display: flex; flex-direction: column; align-items: center; cursor: pointer; text-align: center; gap: 4px; transition: 0.15s;';
      card.onmouseenter = () => card.style.borderColor = 'var(--accent-gold)';
      card.onmouseleave = () => card.style.borderColor = 'var(--border-subtle)';

      const col = decimalToHex(getBlockColor(bId));
      const shortName = bId.includes(':') ? bId.split(':')[1] : bId;
      const mod = bId.includes(':') ? bId.split(':')[0] : 'minecraft';

      card.innerHTML = `
        <div style="width: 28px; height: 28px; border-radius: 4px; background-color: ${col}; background-image: url('${getBlockTextureUrl(bId)}'); background-size: contain; background-repeat: no-repeat; image-rendering: pixelated; border: 1px solid rgba(255,255,255,0.2);"></div>
        <span style="font-size: 0.72rem; font-weight: bold; color: var(--text-main); word-break: break-all;">${shortName}</span>
        <span style="font-size: 0.62rem; color: var(--text-dim);">${mod}</span>
      `;

      card.addEventListener('click', () => {
        document.getElementById('ore-search-input').value = bId;
        const select = document.getElementById('ore-select-dropdown');
        if (select) {
          select.innerHTML = `<option value="${bId}" selected>${bId}</option>`;
        }
        document.getElementById('modal-block-explorer').style.display = 'none';
        showToast(`Selected ${bId} as ore!`);
      });

      grid.appendChild(card);
    });
  }

  function renderCustomOres() {
    const container = document.getElementById('dynamic-ores-container');
    container.innerHTML = '';
    const ores = currentBiome.customOres || [];

    if (ores.length === 0) {
      container.innerHTML = `<div style="color:var(--text-dim); text-align:center; padding:16px; font-size:0.85rem;">No custom ores added. Select a block above and click "+ Add Custom Ore Deposit".</div>`;
      return;
    }

    ores.forEach((ore, idx) => {
      const card = document.createElement('div');
      card.className = 'ore-card-detailed';
      const col = decimalToHex(getBlockColor(ore.block));

      card.innerHTML = `
        <div class="ore-card-header">
          <div style="display: flex; align-items: center; gap: 8px;">
            <div style="width: 18px; height: 18px; border-radius: 3px; background-color: ${col}; background-image: url('${getBlockTextureUrl(ore.block)}'); background-size: contain; background-repeat: no-repeat; image-rendering: pixelated; border: 1px solid rgba(255,255,255,0.3);"></div>
            <div>
              <strong style="color: var(--accent-gold); font-size: 0.88rem;">${ore.block}</strong>
              <div style="font-size: 0.68rem; color: var(--text-dim);">Replaces: ${ore.target || 'minecraft:stone'} | Pattern: ${ore.pattern || (ore.triangle ? 'triangle' : 'uniform')}</div>
            </div>
          </div>
          <button class="btn btn-secondary btn-tiny btn-remove-ore" data-idx="${idx}" style="color: var(--accent-ruby);">✕ Remove</button>
        </div>

        <div class="ore-card-controls">
          <div class="form-group" style="margin: 0;">
            <label style="font-size: 0.72rem;">Vein Cluster Size: <span id="ore-size-${idx}">${ore.size}</span></label>
            <input type="range" min="1" max="64" value="${ore.size}" data-idx="${idx}" data-field="size">
          </div>
          <div class="form-group" style="margin: 0;">
            <label style="font-size: 0.72rem;">Veins Per Chunk: <span id="ore-count-${idx}">${ore.count}</span></label>
            <input type="range" min="1" max="32" value="${ore.count}" data-idx="${idx}" data-field="count">
          </div>
          <div class="form-group" style="margin: 0;">
            <label style="font-size: 0.72rem;">Min Y Level: <span id="ore-min-${idx}">${ore.minY}</span></label>
            <input type="number" min="-64" max="320" value="${ore.minY}" data-idx="${idx}" data-field="minY" style="padding: 4px 8px; font-size: 0.75rem;">
          </div>
          <div class="form-group" style="margin: 0;">
            <label style="font-size: 0.72rem;">Max Y Level: <span id="ore-max-${idx}">${ore.maxY}</span></label>
            <input type="number" min="-64" max="320" value="${ore.maxY}" data-idx="${idx}" data-field="maxY" style="padding: 4px 8px; font-size: 0.75rem;">
          </div>
          <div class="form-group" style="margin: 0; grid-column: 1 / -1;">
            <label style="font-size: 0.72rem;">Pattern Type:</label>
            <select data-idx="${idx}" data-field="pattern" style="padding: 4px 8px; font-size: 0.75rem;">
              <option value="uniform" ${(ore.pattern === 'uniform' || (!ore.pattern && !ore.triangle)) ? 'selected' : ''}>Uniform</option>
              <option value="triangle" ${(ore.pattern === 'triangle' || ore.triangle) ? 'selected' : ''}>Triangle (Peak at Center)</option>
              <option value="buried" ${ore.pattern === 'buried' ? 'selected' : ''}>Buried</option>
            </select>
          </div>
        </div>
      `;

      card.querySelectorAll('input[type="range"]').forEach(slider => {
        slider.addEventListener('input', e => {
          const index = parseInt(e.target.dataset.idx, 10);
          const field = e.target.dataset.field;
          ores[index][field] = parseInt(e.target.value, 10);
          document.getElementById(`ore-${field}-${index}`).textContent = e.target.value;
          updateJsonOutput();
        });
      });

      card.querySelectorAll('input[type="number"]').forEach(num => {
        num.addEventListener('input', e => {
          const index = parseInt(e.target.dataset.idx, 10);
          const field = e.target.dataset.field;
          ores[index][field] = parseInt(e.target.value, 10) || 0;
          updateJsonOutput();
        });
      });

      card.querySelectorAll('select').forEach(sel => {
        sel.addEventListener('change', e => {
          const index = parseInt(e.target.dataset.idx, 10);
          const field = e.target.dataset.field;
          ores[index][field] = e.target.value;
          if (field === 'pattern') {
            ores[index].triangle = (e.target.value === 'triangle');
          }
          updateJsonOutput();
        });
      });

      card.querySelector('.btn-remove-ore').addEventListener('click', () => {
        ores.splice(idx, 1);
        renderCustomOres();
        if (current3DMode === 'island') rebuild3DScene();
        updateJsonOutput();
      });

      container.appendChild(card);
    });
  }

  // ====================================================================
  // 6. STRUCTURES & SCHEMATICS + ISLAND ZONE POSITIONING
  // ====================================================================
  function initStructureManager() {
    setupFileDropzone('structure-dropzone', 'structure-file-input', false);

    // Source toggle (Custom vs Modded vs Vanilla)
    document.querySelectorAll('input[name="struct-source"]').forEach(r => {
      r.addEventListener('change', e => {
        const val = e.target.value;
        const gCustom = document.getElementById('group-custom-struct');
        const gModded = document.getElementById('group-modded-struct');
        const gVanilla = document.getElementById('group-vanilla-struct');

        if (gCustom) gCustom.style.display = (val === 'custom') ? 'block' : 'none';
        if (gModded) gModded.style.display = (val === 'modded') ? 'block' : 'none';
        if (gVanilla) gVanilla.style.display = (val === 'vanilla') ? 'block' : 'none';
      });
    });

    // Zone positioning checkbox toggle
    const zoneToggle = document.getElementById('enable-zone-restriction');
    const zoneContainer = document.getElementById('zone-options-container');
    zoneToggle.addEventListener('change', e => {
      zoneContainer.style.display = e.target.checked ? 'grid' : 'none';
    });

    document.getElementById('struct-spawn-weight').addEventListener('input', e => {
      document.getElementById('struct-weight-val').textContent = e.target.value;
    });

    const maxSlider = document.getElementById('struct-max-count');
    if (maxSlider) {
      maxSlider.addEventListener('input', e => {
        const v = parseInt(e.target.value, 10);
        document.getElementById('struct-max-val').textContent = v === 0 ? 'Unlimited' : `${v} per Island`;
      });
    }

    const editMaxSlider = document.getElementById('edit-struct-max');
    if (editMaxSlider) {
      editMaxSlider.addEventListener('input', e => {
        const v = parseInt(e.target.value, 10);
        document.getElementById('edit-struct-max-val').textContent = v === 0 ? 'Unlimited' : `${v} per Island`;
      });
    }

    const editWeightSlider = document.getElementById('edit-struct-weight');
    if (editWeightSlider) {
      editWeightSlider.addEventListener('input', e => {
        document.getElementById('edit-struct-weight-val').textContent = e.target.value;
      });
    }

    document.getElementById('btn-close-edit-struct').addEventListener('click', () => {
      document.getElementById('modal-edit-structure').style.display = 'none';
    });
    document.getElementById('btn-cancel-edit-struct').addEventListener('click', () => {
      document.getElementById('modal-edit-structure').style.display = 'none';
    });

    document.getElementById('btn-save-edit-struct').addEventListener('click', () => {
      const idx = parseInt(document.getElementById('edit-struct-idx').value, 10);
      if (idx >= 0 && currentBiome.configuredStructures && currentBiome.configuredStructures[idx]) {
        const st = currentBiome.configuredStructures[idx];
        st.name = document.getElementById('edit-struct-id').value.trim() || st.name;
        st.placement = document.getElementById('edit-struct-placement').value;
        const z = document.getElementById('edit-struct-zone').value;
        st.enableZone = z !== 'uniform';
        st.zone = z;
        st.max_count = parseInt(document.getElementById('edit-struct-max').value, 10) || 0;
        st.weight = parseInt(document.getElementById('edit-struct-weight').value, 10) || 40;
        st.boss = document.getElementById('edit-struct-boss-id').value.trim();
        st.mobs = document.getElementById('edit-struct-mob-id').value.trim();

        document.getElementById('modal-edit-structure').style.display = 'none';
        renderConfiguredStructures();
        updateJsonOutput();
        showToast(`Saved changes for ${st.name}!`);
      }
    });

    document.getElementById('btn-add-structure-to-biome').addEventListener('click', () => {
      const source = document.querySelector('input[name="struct-source"]:checked').value;
      let name = '';
      if (source === 'custom') {
        name = document.getElementById('struct-file-select').value;
      } else if (source === 'modded') {
        const inputVal = document.getElementById('modded-struct-search').value.trim();
        const selVal = document.getElementById('struct-modded-select').value;
        name = inputVal || selVal;
      } else {
        const inputVal = document.getElementById('vanilla-struct-search').value.trim();
        const selVal = document.getElementById('struct-vanilla-select').value;
        name = inputVal || selVal;
      }

      if (!name) {
        showToast('Please select or enter a structure ID!');
        return;
      }

      const placement = document.getElementById('struct-placement-type').value;
      const enableZone = document.getElementById('enable-zone-restriction').checked;
      const zone = enableZone ? document.querySelector('input[name="struct-zone"]:checked').value : 'uniform';
      const weight = parseInt(document.getElementById('struct-spawn-weight').value, 10) || 40;
      const maxCount = parseInt(document.getElementById('struct-max-count').value, 10) || 0;
      const bossId = document.getElementById('struct-boss-id').value.trim();
      const mobId = document.getElementById('struct-mob-id').value.trim();

      if (!currentBiome.configuredStructures) currentBiome.configuredStructures = [];

      currentBiome.configuredStructures.push({
        source: source,
        name: name,
        placement: placement,
        enableZone: enableZone,
        zone: zone,
        max_count: maxCount,
        weight: weight,
        boss: bossId,
        mobs: mobId
      });

      renderConfiguredStructures();
      updateJsonOutput();
      showToast(`Added ${name} to biome placements!`);
    });

    document.getElementById('btn-refresh-structures').addEventListener('click', async () => {
      await fetchStructures();
      showToast('Refreshed structure files from disk!');
    });

    // Searchable dropdown bindings for Structures tab
    bindSearchableDropdown('struct-boss-id', 'struct-boss-select', window.PWG_getAllMobs, {
      placeholder: '⚔️ Choose Boss Entity...',
      isMulti: false
    });
    bindSearchableDropdown('struct-mob-id', 'struct-mob-select', window.PWG_getAllMobs, {
      placeholder: '👾 Click to add Dungeon Mob...',
      isMulti: true
    });
    bindSearchableDropdown('edit-struct-id', 'edit-struct-select', window.PWG_getAllStructures, {
      placeholder: '🏛️ Choose Structure / .NBT...',
      isMulti: false
    });
    bindSearchableDropdown('edit-struct-boss-id', 'edit-struct-boss-select', window.PWG_getAllMobs, {
      placeholder: '⚔️ Choose Boss Entity...',
      isMulti: false
    });
    bindSearchableDropdown('edit-struct-mob-id', 'edit-struct-mob-select', window.PWG_getAllMobs, {
      placeholder: '👾 Click to add Dungeon Mob...',
      isMulti: true
    });

    const nbtFilter = document.getElementById('custom-struct-search');
    const nbtSelect = document.getElementById('struct-file-select');
    if (nbtFilter && nbtSelect) {
      nbtFilter.addEventListener('input', e => {
        const q = e.target.value.toLowerCase().trim();
        Array.from(nbtSelect.options).forEach(opt => {
          opt.style.display = (!q || opt.textContent.toLowerCase().includes(q)) ? '' : 'none';
        });
      });
    }
  }

  function setupFileDropzone(dropzoneId, inputId, isTree) {
    const dropzone = document.getElementById(dropzoneId);
    const fileInput = document.getElementById(inputId);
    if (!dropzone || !fileInput) return;

    dropzone.addEventListener('click', () => fileInput.click());
    dropzone.addEventListener('dragover', e => { e.preventDefault(); dropzone.classList.add('dragover'); });
    dropzone.addEventListener('dragleave', () => dropzone.classList.remove('dragover'));
    dropzone.addEventListener('drop', e => {
      e.preventDefault();
      dropzone.classList.remove('dragover');
      if (e.dataTransfer.files.length > 0) handleStructureFileUpload(e.dataTransfer.files[0], isTree);
    });

    fileInput.addEventListener('change', e => {
      if (e.target.files.length > 0) handleStructureFileUpload(e.target.files[0], isTree);
    });
  }

  async function handleStructureFileUpload(file, isTree) {
    showToast(`Uploading ${file.name}...`);
    const reader = new FileReader();
    reader.onload = async evt => {
      const base64 = evt.target.result;
      const payload = { filename: file.name, isTree: isTree, base64: base64 };

      try {
        const resp = await fetch(`${API_BASE}/api/structures/upload`, {
          method: 'POST',
          headers: { 'Content-Type': 'application/json' },
          body: JSON.stringify(payload)
        });

        if (resp.ok) {
          showToast(`✅ Uploaded ${file.name} successfully!`);
          await fetchStructures();

          if (isTree) {
            currentBiome.treeConfig.schematicFile = file.name;
            document.getElementById('select-nbt-tree').value = file.name;
            switch3DMode('tree');
          } else {
            document.getElementById('struct-file-select').value = file.name;
            switch3DMode('structure');
          }
          return;
        }
      } catch (e) {
        console.warn('Upload failed on server', e);
      }

      DISCOVERED_STRUCTURES.push({
        name: file.name,
        type: file.name.endsWith('.litematic') ? 'litematica' : 'nbt',
        category: isTree ? 'tree' : 'structure',
        size: file.size
      });
      renderStructuresUI();
      showToast(`Added ${file.name} to local browser cache.`);
    };
    reader.readAsDataURL(file);
  }

  function renderStructuresUI() {
    const treeSelect = document.getElementById('select-nbt-tree');
    treeSelect.innerHTML = '';
    const treeStructs = DISCOVERED_STRUCTURES.filter(s => s.category === 'tree' || s.name.includes('tree'));
    treeStructs.forEach(s => {
      const opt = document.createElement('option');
      opt.value = s.name;
      opt.textContent = `${s.name} (${(s.size / 1024).toFixed(1)} KB)`;
      treeSelect.appendChild(opt);
    });
    if (treeSelect.children.length === 0) {
      const opt = document.createElement('option');
      opt.value = 'tropical_palm_tree.nbt';
      opt.textContent = 'tropical_palm_tree.nbt (Built-in)';
      treeSelect.appendChild(opt);
    }

    const structSelect = document.getElementById('struct-file-select');
    structSelect.innerHTML = '';
    DISCOVERED_STRUCTURES.forEach(s => {
      const opt = document.createElement('option');
      opt.value = s.name;
      opt.textContent = `${s.name} [${s.type.toUpperCase()}]`;
      structSelect.appendChild(opt);
    });
    if (structSelect.children.length === 0) {
      const opt = document.createElement('option');
      opt.value = 'pirate_ship_sable.nbt';
      opt.textContent = 'pirate_ship_sable.nbt [NBT]';
      structSelect.appendChild(opt);
    }

    const grid = document.getElementById('discovered-structures-grid');
    grid.innerHTML = '';
    DISCOVERED_STRUCTURES.forEach(s => {
      const card = document.createElement('div');
      card.className = 'struct-library-card';
      card.innerHTML = `
        <div>
          <div class="struct-title">${s.name}</div>
          <div class="struct-meta">${s.type.toUpperCase()} • ${(s.size / 1024).toFixed(1)} KB • ${s.category.toUpperCase()}</div>
        </div>
        <button class="btn btn-secondary btn-tiny btn-inspect-struct" style="width: 100%; justify-content: center;">
          🔍 Inspect in 3D
        </button>
      `;

      card.querySelector('.btn-inspect-struct').addEventListener('click', () => {
        loadAndInspect3DStructure(s.name);
      });

      grid.appendChild(card);
    });

    renderConfiguredStructures();
    if (window.PWG_refreshAllDropdowns) window.PWG_refreshAllDropdowns();
  }

  function renderConfiguredStructures() {
    const list = document.getElementById('active-structures-list');
    list.innerHTML = '';
    const structs = currentBiome.configuredStructures || [];

    if (structs.length === 0) {
      list.innerHTML = `<div style="color: var(--text-dim); text-align: center; padding: 14px; font-size: 0.82rem;">No structures placed in this biome yet. Select above and click "+ Add Structure".</div>`;
      return;
    }

    structs.forEach((item, idx) => {
      const card = document.createElement('div');

      // ---- Special rendering for village_config entries ----
      if (item._type === 'village_config') {
        card.className = 'struct-item-card';
        card.style.borderColor = 'rgba(255,200,59,0.45)';
        card.style.background = 'rgba(255,200,59,0.06)';
        const buildCount = (item.buildings || []).length;
        card.innerHTML = `
          <div style="display: flex; flex-direction: column; flex:1;">
            <div style="display: flex; align-items: center; gap:8px;">
              <strong style="color: var(--accent-gold); font-size: 0.88rem;">🏘️ Procedural Village</strong>
              <span style="background: rgba(255,200,59,0.2); border: 1px solid rgba(255,200,59,0.4); color: var(--accent-gold); font-size: 0.68rem; padding: 1px 6px; border-radius: 4px;">Village Config</span>
            </div>
            <span style="font-size: 0.75rem; color: var(--text-muted);">
              ${buildCount} building type${buildCount !== 1 ? 's' : ''} • Spawn: ${item.spawnChance || 60}% • Min: ${item.minBuildings || 3} Max: ${item.maxBuildings || 8} bldgs • Zone: ${(item.zone || 'center').toUpperCase()}
              ${item.pathEnabled ? ' • 🛤️ ' + (item.pathBlock || 'minecraft:dirt_path') : ' • No Path'}
            </span>
          </div>
          <div style="display: flex; gap: 6px;">
            <button class="btn btn-secondary btn-tiny btn-remove-struct" style="color: var(--accent-ruby);">✕ Remove</button>
          </div>
        `;

        card.querySelector('.btn-remove-struct').addEventListener('click', () => {
          structs.splice(idx, 1);
          renderConfiguredStructures();
          updateJsonOutput();
          // Also update the village apply status in the sim panel
          if (window.updateVillageApplyStatus) window.updateVillageApplyStatus();
        });

        list.appendChild(card);
        return; // Skip normal rendering for this entry
      }

      // ---- Normal structure card ----
      card.className = 'struct-item-card';
      const zoneText = item.enableZone ? ` • Zone: ${item.zone.toUpperCase()}` : '';
      const maxText = item.max_count > 0 ? ` • Max: ${item.max_count}/island` : '';
      const isModded = item.source === 'modded' || (item.name && item.name.includes(':') && !item.name.startsWith('minecraft:'));
      const badgeHtml = isModded
        ? `<span style="background: rgba(142, 68, 173, 0.25); border: 1px solid #9b59b6; color: #d2b4de; font-size: 0.68rem; padding: 1px 6px; border-radius: 4px; margin-left: 6px;">⚡ Modded</span>`
        : (item.source === 'vanilla' ? `<span style="background: rgba(41, 128, 185, 0.25); border: 1px solid #3498db; color: #85c1e9; font-size: 0.68rem; padding: 1px 6px; border-radius: 4px; margin-left: 6px;">🏛️ Vanilla</span>` : '');

      card.innerHTML = `
        <div style="display: flex; flex-direction: column;">
          <div style="display: flex; align-items: center;">
            <strong style="color: var(--accent-gold); font-size: 0.88rem;">${item.name}</strong>
            ${badgeHtml}
          </div>
          <span style="font-size: 0.75rem; color: var(--text-muted);">${item.placement.replace('_', ' ').toUpperCase()}${zoneText}${maxText} • Weight: ${item.weight}</span>
        </div>
        <div style="display: flex; gap: 6px;">
          <button class="btn btn-secondary btn-tiny btn-edit-struct">✏️ Edit</button>
          <button class="btn btn-secondary btn-tiny btn-view-struct">👁️ 3D</button>
          <button class="btn btn-secondary btn-tiny btn-remove-struct" style="color: var(--accent-ruby);">✕</button>
        </div>
      `;

      card.querySelector('.btn-edit-struct').addEventListener('click', () => {
        document.getElementById('edit-struct-idx').value = idx;
        document.getElementById('edit-struct-id').value = item.name;
        document.getElementById('edit-struct-placement').value = item.placement || 'island_surface';
        document.getElementById('edit-struct-zone').value = item.enableZone ? (item.zone || 'center') : 'uniform';
        const mCount = item.max_count || 0;
        document.getElementById('edit-struct-max').value = mCount;
        document.getElementById('edit-struct-max-val').textContent = mCount === 0 ? 'Unlimited' : `${mCount} per Island`;
        const w = item.weight || 40;
        document.getElementById('edit-struct-weight').value = w;
        document.getElementById('edit-struct-weight-val').textContent = w;
        document.getElementById('edit-struct-boss-id').value = item.boss || '';
        document.getElementById('edit-struct-mob-id').value = item.mobs || '';
        document.getElementById('edit-struct-id').dispatchEvent(new Event('input', { bubbles: true }));
        document.getElementById('edit-struct-boss-id').dispatchEvent(new Event('input', { bubbles: true }));
        document.getElementById('edit-struct-mob-id').dispatchEvent(new Event('input', { bubbles: true }));
        document.getElementById('modal-edit-structure').style.display = 'flex';
      });

      card.querySelector('.btn-view-struct').addEventListener('click', () => {
        loadAndInspect3DStructure(item.name);
      });

      card.querySelector('.btn-remove-struct').addEventListener('click', () => {
        structs.splice(idx, 1);
        renderConfiguredStructures();
        updateJsonOutput();
      });

      list.appendChild(card);
    });
  }

  async function loadAndInspect3DStructure(name) {
    activeStructurePreview = name;
    showToast(`Loading 3D model for ${name}...`);
    try {
      const resp = await fetch(`${API_BASE}/api/structures/parse?name=${encodeURIComponent(name)}`);
      if (resp.ok) {
        const parsed = await resp.json();
        parsedNbtCache[name] = parsed;
        switch3DMode('structure');
        return;
      }
    } catch (e) {
      console.warn('Failed to parse on server', e);
    }
    switch3DMode('structure');
  }

  // ====================================================================
  // 7. 3D MULTI-MODE PREVIEW ENGINE (ISLAND, TREE, STRUCTURE, MOB)
  // ====================================================================
  function init3DViewer() {
    const container = document.getElementById('three-canvas-wrapper');
    if (!container || !window.THREE) return;
    document.getElementById('native-tree-feature').onchange = rebuild3DScene;
    document.getElementById('native-block-state').onchange = rebuild3DScene;
    for (const field of ['seed', 'x', 'z']) {
      document.getElementById('native-island-' + field).onchange = () => {
        islandSample = null;
        rebuild3DScene();
      };
    }

    scene = new THREE.Scene();
    camera = new THREE.PerspectiveCamera(45, container.clientWidth / container.clientHeight, 0.1, 1000);
    camera.position.set(24, 20, 24);

    renderer = new THREE.WebGLRenderer({ antialias: true, alpha: true });
    renderer.setSize(container.clientWidth, container.clientHeight);
    renderer.setPixelRatio(window.devicePixelRatio);
    renderer.shadowMap.enabled = true;
    container.appendChild(renderer.domElement);

    if (window.THREE.OrbitControls) {
      controls = new THREE.OrbitControls(camera, renderer.domElement);
      controls.enableDamping = true;
      controls.dampingFactor = 0.05;
      controls.maxPolarAngle = Math.PI / 2 + 0.1;
      controls.target.set(0, 4, 0);
    }

    const ambientLight = new THREE.AmbientLight(0xffffff, 0.85);
    scene.add(ambientLight);

    const dirLight = new THREE.DirectionalLight(0xfffaed, 0.95);
    dirLight.position.set(25, 45, 25);
    dirLight.castShadow = true;
    scene.add(dirLight);

    previewGroup = new THREE.Group();
    scene.add(previewGroup);

    window.addEventListener('resize', onWindowResize);

    animate3D();
    rebuild3DScene();
    update3DAtmosphere();
  }

  function onWindowResize() {
    const container = document.getElementById('three-canvas-wrapper');
    if (!container || !camera || !renderer) return;
    camera.aspect = container.clientWidth / container.clientHeight;
    camera.updateProjectionMatrix();
    renderer.setSize(container.clientWidth, container.clientHeight);
  }

  function animate3D() {
    requestAnimationFrame(animate3D);
    if (controls) controls.update();
    if (renderer && scene && camera) renderer.render(scene, camera);
  }

  function update3DAtmosphere() {
    if (!scene) return;
    const skyHex = currentBiome.skyColor || '#79A6FF';
    const fogHex = currentBiome.fogColor || '#C0D8FF';
    scene.background = new THREE.Color(skyHex);
    scene.fog = new THREE.FogExp2(new THREE.Color(fogHex), 0.015);
  }

  function rebuild3DScene() {
    if (!previewGroup) return;
    renderedRevision++;
    previewMessage('');
    document.getElementById('native-tree-picker').hidden = current3DMode !== 'tree';
    document.getElementById('native-block-picker').hidden = current3DMode !== 'block';
    document.getElementById('native-island-picker').hidden = current3DMode !== 'island';
    while (previewGroup.children.length > 0) {
      const child = previewGroup.children[0];
      disposeMesh(child);
      previewGroup.remove(child);
    }

    if (current3DMode === 'island') {
      render3DIsland();
    } else if (current3DMode === 'tree') {
      render3DTreeStandalone();
    } else if (current3DMode === 'ocean') {
      render3DOceanStandalone();
    } else if (current3DMode === 'structure') {
      render3DStructure();
    } else if (current3DMode === 'mob') {
      render3DMobs();
    } else if (current3DMode === 'block') {
      previewMesh(() => StudioModels.blocks({
        palette: [document.getElementById('native-block-state').value.trim()],
        blocks: [{ state: 0, pos: [0, 0, 0] }]
      }));
    }
  }

  function render3DOceanStandalone() {
    return previewMesh(() => {
      const config = currentBiome.oceanConfig || {};
      const palette = [config.floorBlock || currentBiome.surfaceBlocks?.underwater || 'minecraft:sand',
        'minecraft:water', 'minecraft:tube_coral_fan', 'minecraft:kelp', 'minecraft:sea_pickle'];
      const blocks = [];
      for (let x = -6; x <= 6; x++) {
        for (let z = -6; z <= 6; z++) {
          blocks.push({ pos: [x, 0, z], state: 0 }, { pos: [x, 3, z], state: 1 });
          if ((x * x + z * z) % 7 === 0) {
            if (config.corals) blocks.push({ pos: [x, 1, z], state: 2 });
            else if (config.kelp) blocks.push({ pos: [x, 1, z], state: 3 });
            else if (config.seaPickles) blocks.push({ pos: [x, 1, z], state: 4 });
          }
        }
      }
      return StudioModels.blocks({ palette, blocks });
    });
  }

  let renderedRevision = 0;
  let activeStructurePreview = '';
  let islandSample;
  let fittedMode;

  function previewMessage(message) {
    const note = document.getElementById('native-preview-status');
    note.textContent = message;
    note.hidden = !message;
  }

  async function previewMesh(make) {
    const revision = ++renderedRevision;
    previewMessage('Carregando os modelos do Minecraft…');
    try {
      const mesh = await make();
      if (revision !== renderedRevision) {
        disposeMesh(mesh);
        return;
      }
      const bounds = new THREE.Box3().setFromObject(mesh);
      if (bounds.isEmpty()) throw new Error('O Minecraft não forneceu geometria para essa prévia.');
      mesh.position.sub(bounds.getCenter(new THREE.Vector3()));
      previewGroup.add(mesh);
      if (fittedMode !== current3DMode) {
        const size = bounds.getSize(new THREE.Vector3());
        const distance = Math.max(size.x, size.y, size.z, 1) * 1.45;
        camera.position.set(distance, distance * .72, distance);
        camera.near = Math.max(.01, distance / 200);
        camera.updateProjectionMatrix();
        controls?.target.set(0, 0, 0);
        fittedMode = current3DMode;
      }
      previewMessage(mesh.userData.notice || '');
    } catch (error) {
      if (revision === renderedRevision) previewMessage(error.message);
    }
  }

  function disposeMesh(root) {
    root.traverse(mesh => {
      if (mesh.userData.previewGeometry) mesh.geometry.dispose();
    });
  }

  async function fetchAssetData(url, request) {
    const response = await fetch(url, request);
    const data = await response.json();
    if (!response.ok) throw new Error(data.error || 'Prévia indisponível.');
    return data;
  }

  function render3DIsland() {
    return previewMesh(async () => {
      if (!islandSample) {
        const field = name => document.getElementById('native-island-' + name);
        if (!/^[-+]?\d+$/.test(field('seed').value.trim()) || !field('x').checkValidity() || !field('z').checkValidity()) {
          throw new Error('Informe uma seed inteira e coordenadas válidas.');
        }
        islandSample = fetchAssetData(API_BASE + '/api/terrain/preview', {
          method: 'POST', headers: { 'Content-Type': 'application/json' },
          body: JSON.stringify({ cell_x: field('x').valueAsNumber, cell_z: field('z').valueAsNumber,
            seed: field('seed').value.trim(), version: 4 })
        }).catch(error => { islandSample = null; throw error; });
      }
      const sample = await islandSample;
      const sides = Math.sqrt(sample.heights.length);
      const palette = [currentBiome.surfaceBlocks?.top || 'minecraft:grass_block',
        currentBiome.surfaceBlocks?.under || 'minecraft:dirt',
        currentBiome.surfaceBlocks?.underwater || 'minecraft:sand', 'minecraft:water'];
      const blocks = [];
      const spacing = 3;
      for (let z = 0; z < sides; z += spacing) {
        for (let x = 0; x < sides; x += spacing) {
          const height = sample.heights[z * sides + x] - 1;
          const y = Math.floor((height - 62) / 7);
          const pos = [x / spacing, y, z / spacing];
          blocks.push({ state: height < 62 ? 2 : height < 65 ? 2 : 0, pos });
          for (let depth = y - 1; depth >= -5; depth--) {
            blocks.push({ state: 1, pos: [pos[0], depth, pos[2]] });
          }
          if (height < 62) blocks.push({ state: 3, pos: [pos[0], 0, pos[2]] });
        }
      }
      return StudioModels.blocks({ palette, blocks });
    });
  }

  function render3DTreeStandalone() {
    return previewMesh(async () => {
      const config = currentBiome.treeConfig;
      if (config?.mode === 'schematic' && config.schematicFile) {
        const template = await fetchAssetData(API_BASE + '/api/structures/parse?' + new URLSearchParams({ name: config.schematicFile }));
        return StudioModels.blocks(template);
      }
      const trunk = (config?.trunk || 'minecraft:oak_log').split(':')[1]?.replace(/_(?:log|wood)$/, '');
      const vanillaTrees = { oak: 'oak', birch: 'birch', spruce: 'spruce', jungle: 'jungle_tree',
        acacia: 'acacia', dark_oak: 'dark_oak', cherry: 'cherry', mangrove: 'mangrove' };
      const feature = document.getElementById('native-tree-feature').value.trim()
        || 'minecraft:' + (vanillaTrees[trunk] || 'oak');
      const tree = await fetchAssetData(API_BASE + '/api/model/tree?' + new URLSearchParams({ id: feature }));
      return StudioModels.blocks(tree);
    });
  }

  function render3DStructure() {
    return previewMesh(async () => {
      if (!activeStructurePreview) throw new Error('Escolha uma estrutura para visualizar seu NBT.');
      const structure = parsedNbtCache[activeStructurePreview];
      if (!structure) throw new Error('Nenhum template foi encontrado para essa estrutura.');
      const mesh = await StudioModels.blocks(structure);
      if (structure.unsupported_pieces || structure.truncated) {
        mesh.userData.notice = structure.truncated ? 'Prévia parcial de uma estrutura grande.'
          : structure.unsupported_pieces + ' peças exigem contexto adicional do mundo.';
      }
      return mesh;
    });
  }

  function render3DMobs() {
    return previewMesh(() => StudioModels.entity(activeMobToPreview));
  }

  function init2DMapViewer() { draw2DIslandMap(); }

  function draw2DIslandMap() {
    const canvas = document.getElementById('island-map-canvas');
    if (!canvas) return;
    const ctx = canvas.getContext('2d');
    const w = canvas.width;
    const h = canvas.height;
    const cx = w / 2;
    const cy = h / 2;

    ctx.fillStyle = currentBiome.waterColor || '#3F76E4';
    ctx.fillRect(0, 0, w, h);

    const radius = 140;
    const shape = currentBiome.shape || { lobes: 5, amp: 0.25, microFreq: 9, atollHole: 0 };

    ctx.beginPath();
    const steps = 180;
    for (let i = 0; i <= steps; i++) {
      const angle = (i / steps) * Math.PI * 2;
      const wave = Math.sin(angle * shape.lobes) * shape.amp + Math.cos(angle * shape.microFreq) * 0.05;
      const r = (radius + 18) * (1 + wave);
      const x = cx + Math.cos(angle) * r;
      const y = cy + Math.sin(angle) * r;
      if (i === 0) ctx.moveTo(x, y);
      else ctx.lineTo(x, y);
    }
    ctx.fillStyle = '#e5d38f';
    ctx.fill();

    ctx.beginPath();
    for (let i = 0; i <= steps; i++) {
      const angle = (i / steps) * Math.PI * 2;
      const wave = Math.sin(angle * shape.lobes) * shape.amp + Math.cos(angle * shape.microFreq) * 0.05;
      const r = radius * (1 + wave);
      const x = cx + Math.cos(angle) * r;
      const y = cy + Math.sin(angle) * r;
      if (i === 0) ctx.moveTo(x, y);
      else ctx.lineTo(x, y);
    }
    ctx.fillStyle = currentBiome.grassColor || '#55a83b';
    ctx.fill();

    ctx.beginPath();
    for (let i = 0; i <= steps; i++) {
      const angle = (i / steps) * Math.PI * 2;
      const wave = Math.sin(angle * shape.lobes) * (shape.amp * 0.6);
      const r = (radius * 0.45) * (1 + wave);
      const x = cx + Math.cos(angle) * r;
      const y = cy + Math.sin(angle) * r;
      if (i === 0) ctx.moveTo(x, y);
      else ctx.lineTo(x, y);
    }
    ctx.fillStyle = 'rgba(70, 70, 70, 0.45)';
    ctx.fill();

    if (shape.atollHole > 0) {
      ctx.beginPath();
      ctx.arc(cx, cy, radius * shape.atollHole, 0, Math.PI * 2);
      ctx.fillStyle = currentBiome.waterColor || '#3F76E4';
      ctx.fill();
    }
  }

  // ====================================================================
  // 9. OCCURRENCE INSPECTOR MODAL & BLOCK HOVERCARDS
  // ====================================================================
  function initOccurrenceModal() {
    const modal = document.getElementById('occurrence-modal');
    document.getElementById('btn-global-occurrence').addEventListener('click', () => {
      openOccurrenceModal(null);
    });
    document.getElementById('btn-close-occurrence-modal').addEventListener('click', () => {
      modal.style.display = 'none';
    });
  }

  function openOccurrenceModal(filterBiomeId) {
    const modal = document.getElementById('occurrence-modal');
    const container = document.getElementById('occurrence-modal-content');
    modal.style.display = 'flex';

    const matrix = buildGlobalOccurrenceMatrix();

    let html = `
      <div style="margin-bottom: 16px;">
        <h4 style="color: var(--accent-gold); margin-bottom: 6px;">🌍 Global Biome Spawns & Ores Occurrence Summary</h4>
        <p style="font-size: 0.8rem; color: var(--text-dim);">Aggregated across ${IN_GAME_BIOMES.length} loaded biome archives in your game.</p>
      </div>

      <h5 style="color: var(--accent-teal); margin-top: 14px;">👾 Mobs Occurrence Frequency</h5>
      <table class="occurrence-table">
        <thead>
          <tr><th>Entity Type</th><th>Biomes Count</th><th>Found In Biomes</th></tr>
        </thead>
        <tbody>
    `;

    Object.entries(matrix.mobs).forEach(([mobId, biomes]) => {
      if (filterBiomeId && !biomes.includes(filterBiomeId)) return;
      html += `
        <tr>
          <td><strong>${mobId}</strong></td>
          <td><span class="occurrence-count-badge">${biomes.length} Biomes</span></td>
          <td style="color: var(--text-muted); font-size: 0.78rem;">${biomes.join(', ')}</td>
        </tr>
      `;
    });

    html += `
        </tbody>
      </table>

      <h5 style="color: var(--accent-gold); margin-top: 20px;">💎 Configured Ores Occurrence</h5>
      <table class="occurrence-table">
        <thead>
          <tr><th>Ore Feature</th><th>Biomes Count</th><th>Found In Biomes</th></tr>
        </thead>
        <tbody>
    `;

    Object.entries(matrix.ores).forEach(([oreId, biomes]) => {
      if (filterBiomeId && !biomes.includes(filterBiomeId)) return;
      html += `
        <tr>
          <td><strong>${oreId}</strong></td>
          <td><span class="occurrence-count-badge">${biomes.length} Biomes</span></td>
          <td style="color: var(--text-muted); font-size: 0.78rem;">${biomes.join(', ')}</td>
        </tr>
      `;
    });

    html += `</tbody></table>`;
    container.innerHTML = html;
  }

  function buildGlobalOccurrenceMatrix() {
    const mobMap = {};
    const oreMap = {};

    IN_GAME_BIOMES.forEach(b => {
      const bId = b.id;
      const spawners = b.data?.spawners || {};
      Object.values(spawners).forEach(catList => {
        if (Array.isArray(catList)) {
          catList.forEach(m => {
            const type = m.type;
            if (!mobMap[type]) mobMap[type] = [];
            if (!mobMap[type].includes(bId)) mobMap[type].push(bId);
          });
        }
      });

      const feats = b.data?.features || [];
      if (feats[6] && Array.isArray(feats[6])) {
        feats[6].forEach(ore => {
          if (!oreMap[ore]) oreMap[ore] = [];
          if (!oreMap[ore].includes(bId)) oreMap[ore].push(bId);
        });
      }
    });

    return { mobs: mobMap, ores: oreMap };
  }

  function initBlockHovercards() {
    const card = document.getElementById('block-hovercard');
    const preview = document.getElementById('hovercard-img');
    const title = document.getElementById('hovercard-title');
    const idSpan = document.getElementById('hovercard-id');

    document.addEventListener('mousemove', e => {
      if (card.style.display !== 'none') {
        card.style.left = `${e.clientX + 16}px`;
        card.style.top = `${e.clientY + 16}px`;
      }
    });

    document.querySelectorAll('select').forEach(select => {
      select.addEventListener('mouseover', e => {
        const val = e.target.value;
        if (val && (val.includes(':') || REGISTRY.blocks.includes(val))) {
          // Show the real texture image from server
          const imgUrl = getBlockTextureUrl(val);
          preview.style.backgroundImage = `url('${imgUrl}')`;
          preview.style.backgroundSize = 'contain';
          preview.style.backgroundRepeat = 'no-repeat';
          preview.style.backgroundPosition = 'center';
          preview.style.backgroundColor = decimalToHex(getBlockColor(val));
          preview.style.imageRendering = 'pixelated';
          title.textContent = val.split(':')[1] || val;
          idSpan.textContent = val;
          card.style.display = 'flex';
        }
      });
      select.addEventListener('mouseleave', () => {
        card.style.display = 'none';
      });
    });
  }

  // ====================================================================
  // 10. JSON GENERATOR & ACTIONS (FULL MISODE PARITY)
  // ====================================================================
  function generateMinecraftBiomeJson() {
    const effects = {
      sky_color: hexToDecimal(currentBiome.skyColor || '#79A6FF'),
      fog_color: hexToDecimal(currentBiome.fogColor || '#C0D8FF'),
      water_color: hexToDecimal(currentBiome.waterColor || '#3F76E4'),
      water_fog_color: hexToDecimal(currentBiome.waterFogColor || '#050533'),
      mood_sound: {
        sound: 'minecraft:ambient.cave',
        tick_delay: 6000,
        offset: 2.0,
        block_search_extent: 8
      }
    };

    if (currentBiome.foliageColor) effects.foliage_color = hexToDecimal(currentBiome.foliageColor);
    if (currentBiome.grassColor) effects.grass_color = hexToDecimal(currentBiome.grassColor);
    if (currentBiome.grassColorModifier && currentBiome.grassColorModifier !== 'none') {
      effects.grass_color_modifier = currentBiome.grassColorModifier;
    }
    if (currentBiome.music && currentBiome.music !== 'none') {
      effects.music = { sound: currentBiome.music, min_delay: 12000, max_delay: 24000, replace_current_music: false };
    }
    if (currentBiome.particle && currentBiome.particle !== 'none') {
      effects.particle = { options: { type: currentBiome.particle }, probability: currentBiome.particleProb || 0.014 };
    }

    const airCarvers = [];
    if (currentBiome.carvers.cave) airCarvers.push('minecraft:cave');
    if (currentBiome.carvers.canyon) airCarvers.push('minecraft:canyon');

    const features = [[], [], [], [], [], [], [], [], [], [], []];
    if (currentBiome.carvers.lavaLakes) features[1].push('minecraft:lake_lava_underground', 'minecraft:lake_lava_surface');
    if (currentBiome.carvers.dungeon) features[3].push('minecraft:monster_room', 'minecraft:monster_room_deep');

    // 11 Feature Step 6: Underground Ores (100% Valid 1.21.1 Placed Features)
    const oreMap = {
      'minecraft:coal_ore': ['minecraft:ore_coal_upper', 'minecraft:ore_coal_lower'],
      'minecraft:iron_ore': ['minecraft:ore_iron_upper', 'minecraft:ore_iron_middle', 'minecraft:ore_iron_small'],
      'minecraft:copper_ore': ['minecraft:ore_copper', 'minecraft:ore_copper_large'],
      'minecraft:gold_ore': ['minecraft:ore_gold', 'minecraft:ore_gold_lower'],
      'minecraft:redstone_ore': ['minecraft:ore_redstone', 'minecraft:ore_redstone_lower'],
      'minecraft:diamond_ore': ['minecraft:ore_diamond', 'minecraft:ore_diamond_large', 'minecraft:ore_diamond_buried'],
      'minecraft:lapis_ore': ['minecraft:ore_lapis', 'minecraft:ore_lapis_buried'],
      'minecraft:emerald_ore': ['minecraft:ore_emerald'],
      'minecraft:dirt': ['minecraft:ore_dirt'],
      'minecraft:gravel': ['minecraft:ore_gravel'],
      'minecraft:tuff': ['minecraft:ore_tuff'],
      'minecraft:granite': ['minecraft:ore_granite_upper', 'minecraft:ore_granite_lower'],
      'minecraft:diorite': ['minecraft:ore_diorite_upper', 'minecraft:ore_diorite_lower'],
      'minecraft:andesite': ['minecraft:ore_andesite_upper', 'minecraft:ore_andesite_lower']
    };

    const oreFeaturesSet = new Set(['minecraft:ore_dirt', 'minecraft:ore_gravel', 'minecraft:ore_tuff']);

    (currentBiome.customOres || []).forEach(o => {
      const blockId = o.block;
      if (oreMap[blockId]) {
        oreMap[blockId].forEach(f => oreFeaturesSet.add(f));
      } else {
        oreFeaturesSet.add('minecraft:ore_iron_middle');
      }
    });

    // Canonical Minecraft WorldGen Step Sorter to prevent FeatureSorter cycle errors
    const canonicalOreOrder = [
      'minecraft:ore_dirt',
      'minecraft:ore_gravel',
      'minecraft:ore_granite_upper',
      'minecraft:ore_granite_lower',
      'minecraft:ore_diorite_upper',
      'minecraft:ore_diorite_lower',
      'minecraft:ore_andesite_upper',
      'minecraft:ore_andesite_lower',
      'minecraft:ore_tuff',
      'minecraft:ore_coal_upper',
      'minecraft:ore_coal_lower',
      'minecraft:ore_iron_upper',
      'minecraft:ore_iron_middle',
      'minecraft:ore_iron_small',
      'minecraft:ore_gold',
      'minecraft:ore_gold_lower',
      'minecraft:ore_redstone',
      'minecraft:ore_redstone_lower',
      'minecraft:ore_diamond',
      'minecraft:ore_diamond_medium',
      'minecraft:ore_diamond_large',
      'minecraft:ore_diamond_buried',
      'minecraft:ore_lapis',
      'minecraft:ore_lapis_buried',
      'minecraft:ore_copper',
      'minecraft:ore_copper_large',
      'minecraft:underwater_magma',
      'minecraft:disk_sand',
      'minecraft:disk_clay',
      'minecraft:disk_gravel',
      'minecraft:ore_emerald'
    ];

    const canonicalVegOrder = [
      'minecraft:glow_lichen',
      'minecraft:flower_cherry',
      'minecraft:flower_meadow',
      'minecraft:patch_sunflower',
      'minecraft:forest_flowers',
      'minecraft:trees_birch_and_oak',
      'minecraft:trees_birch',
      'minecraft:trees_taiga',
      'minecraft:trees_water',
      'minecraft:flower_default',
      'minecraft:patch_grass_forest',
      'minecraft:patch_grass_taiga_2',
      'minecraft:patch_grass_badlands',
      'minecraft:patch_dead_bush',
      'minecraft:patch_waterlily',
      'minecraft:brown_mushroom_normal',
      'minecraft:red_mushroom_normal',
      'minecraft:brown_mushroom_taiga',
      'minecraft:red_mushroom_taiga',
      'minecraft:patch_large_fern',
      'minecraft:patch_sugar_cane',
      'minecraft:patch_pumpkin',
      'minecraft:patch_berry_rare',
      'minecraft:seagrass_normal',
      'minecraft:seagrass_river',
      'minecraft:seagrass_warm',
      'minecraft:seagrass_simple',
      'minecraft:seagrass_deep',
      'minecraft:kelp_cold',
      'minecraft:sea_pickle',
      'minecraft:kelp_warm'
    ];

    const sortWithMasterList = (arr, master) => {
      return [...arr].sort((a, b) => {
        const idxA = master.indexOf(a);
        const idxB = master.indexOf(b);
        if (idxA !== -1 && idxB !== -1) return idxA - idxB;
        if (idxA !== -1) return -1;
        if (idxB !== -1) return 1;
        return a.localeCompare(b);
      });
    };

    features[6] = sortWithMasterList(Array.from(oreFeaturesSet), canonicalOreOrder);

    // Step 9: Vegetal Decoration
    const vegList = ['minecraft:glow_lichen', 'minecraft:trees_birch_and_oak'];
    if (currentBiome.patches.flowers) vegList.push('minecraft:forest_flowers');
    if (currentBiome.patches.sugarCane) vegList.push('minecraft:patch_sugar_cane');
    if (currentBiome.patches.seagrass) vegList.push('minecraft:seagrass_normal');
    vegList.push('minecraft:patch_grass_forest');

    features[9] = sortWithMasterList(vegList, canonicalVegOrder);

    const result = {
      target_sea: currentBiome.targetSea || 'mar_salmoura',
      temperature: currentBiome.temperature,
      downfall: currentBiome.downfall,
      has_precipitation: currentBiome.hasPrecipitation,
      creature_spawn_probability: Math.min(0.99, Math.max(0.0, currentBiome.creatureSpawnProbability ?? 0.1)),
      effects: effects,
      carvers: { air: airCarvers },
      features: features,
      spawners: currentBiome.mobs,
      spawn_costs: {},
      surface_blocks: currentBiome.surfaceBlocks || {
        top: 'minecraft:grass_block', under: 'minecraft:dirt', underwater: 'minecraft:sand', stone: 'minecraft:stone'
      },
      structures: currentBiome.configuredStructures || [],
      custom_ores: currentBiome.customOres || [],
      shape_distribution: currentBiome.shapeDistribution || { round: 35, star: 10, trilobe: 20, pentagon: 15, hexagon: 10, atoll: 10 }
    };

    if (currentBiome.temperatureModifier && currentBiome.temperatureModifier !== 'none') {
      result.temperature_modifier = currentBiome.temperatureModifier;
    }

    return currentBiome.template ? applyTemplateEdits(result, currentBiome.template) : result;
  }

  function applyTemplateEdits(result, { original, projection }) {
    const biome = structuredClone(original);
    const equal = (a, b) => JSON.stringify(a) === JSON.stringify(b);
    for (const key of new Set([...Object.keys(result), ...Object.keys(projection)])) {
      if (key === 'effects' || key === 'features' || key === 'carvers' || equal(result[key], projection[key])) continue;
      if (Object.hasOwn(result, key)) biome[key] = result[key];
      else delete biome[key];
    }
    for (const key of new Set([...Object.keys(result.effects), ...Object.keys(projection.effects)])) {
      if (equal(result.effects[key], projection.effects[key])) continue;
      if (Object.hasOwn(result.effects, key)) biome.effects[key] = result.effects[key];
      else delete biome.effects[key];
    }
    const mergeFeatures = (source, before, after) => {
      if (equal(before, after) || !Array.isArray(source)) return source;
      return [...source.filter(feature => !before.includes(feature) || after.includes(feature)),
        ...after.filter(feature => !before.includes(feature) && !source.includes(feature))];
    };
    if (Array.isArray(biome.features)) {
      biome.features = biome.features.map((step, i) =>
        mergeFeatures(step, projection.features[i] || [], result.features[i] || []));
    }
    if (biome.carvers && !equal(projection.carvers.air, result.carvers.air)) {
      biome.carvers.air = biome.carvers.air
        ? mergeFeatures(biome.carvers.air, projection.carvers.air, result.carvers.air)
        : result.carvers.air.filter(carver => !projection.carvers.air.includes(carver));
    }
    return biome;
  }

  function updateJsonOutput() {
    const json = generateMinecraftBiomeJson();
    const formatted = JSON.stringify(json, null, 2);
    const codeBlock = document.getElementById('json-code-block');
    if (codeBlock) codeBlock.textContent = formatted;
  }

  function initActionButtons() {
    document.getElementById('btn-biome-book').addEventListener('click', async () => {
      try {
        const result = await sendBiome('/api/studio/code', currentDraft());
        showToast(result.message);
      } catch (error) {
        showToast(error.message);
      }
    });
    const dialog = document.getElementById('biome-code-dialog');
    const codeError = document.getElementById('biome-code-error');
    document.getElementById('btn-biome-code').addEventListener('click', () => {
      codeError.hidden = true;
      dialog.showModal();
    });
    document.getElementById('btn-cancel-biome-code').addEventListener('click', () => dialog.close());
    document.getElementById('biome-code-form').addEventListener('submit', async event => {
      event.preventDefault();
      const form = event.currentTarget;
      event.submitter.disabled = true;
      codeError.hidden = true;
      try {
        const result = await sendBiome('/api/studio/import', {
          code: document.getElementById('biome-code').value,
          publish_server: document.getElementById('biome-publish-server').checked
        });
        form.reset();
        dialog.close();
        showToast(result.message);
        await fetchInGameBiomes();
      } catch (error) {
        codeError.textContent = error.message;
        codeError.hidden = false;
      } finally {
        event.submitter.disabled = false;
      }
    });

    document.getElementById('btn-save-to-mod').addEventListener('click', saveDirectlyToMod);
    document.getElementById('btn-save-to-mod-json').addEventListener('click', saveDirectlyToMod);
    document.getElementById('btn-copy-json-tab').addEventListener('click', () => {
      navigator.clipboard.writeText(JSON.stringify(generateMinecraftBiomeJson(), null, 2));
      showToast('Biome JSON copied to clipboard!');
    });

    document.getElementById('btn-download-json').addEventListener('click', () => {
      const json = generateMinecraftBiomeJson();
      const str = JSON.stringify(json, null, 2);
      const blob = new Blob([str], { type: 'application/json' });
      const url = URL.createObjectURL(blob);
      const a = document.createElement('a');
      a.href = url;
      a.download = `${currentBiome.id || 'biome'}.json`;
      a.click();
      URL.revokeObjectURL(url);
    });

    document.getElementById('btn-export-datapack').addEventListener('click', () => {
      if (!window.JSZip) { showToast('JSZip loading, please try again.'); return; }
      const zip = new JSZip();
      const biomeJson = JSON.stringify(generateMinecraftBiomeJson(), null, 2);
      const packMeta = {
        pack: { pack_format: 48, description: `Custom Biomes for Toin's Pirates World Gen (${currentBiome.id})` }
      };

      zip.file('pack.mcmeta', JSON.stringify(packMeta, null, 2));
      zip.file(`data/${currentBiome.namespace || 'tpirateswg'}/worldgen/biome/${currentBiome.id}.json`, biomeJson);

      zip.generateAsync({ type: 'blob' }).then(content => {
        const url = URL.createObjectURL(content);
        const a = document.createElement('a');
        a.href = url;
        a.download = `tpirateswg_datapack_${currentBiome.id}.zip`;
        a.click();
        URL.revokeObjectURL(url);
        showToast('Exported Datapack .ZIP successfully!');
      });
    });

    const fileInput = document.getElementById('file-import-input');
    document.getElementById('btn-import-json').addEventListener('click', () => fileInput.click());

    fileInput.addEventListener('change', e => {
      const file = e.target.files[0];
      if (!file) return;
      const reader = new FileReader();
      reader.onload = evt => {
        try {
          const parsed = JSON.parse(evt.target.result);
          importMinecraftJson(file.name.replace('.json', ''), parsed);
          showToast(`Successfully imported ${file.name}!`);
        } catch (err) {
          alert('Invalid JSON file format.');
        }
      };
      reader.readAsText(file);
    });
  }

  function currentDraft() {
    const filename = currentBiome.namespace === 'tpirateswg_studio'
      ? currentBiome.namespace + ':' + currentBiome.id : currentBiome.id.replace(/^tpirateswg:/, '');
    return { filename, json: generateMinecraftBiomeJson() };
  }

  async function sendBiome(path, payload) {
    const response = await fetch(API_BASE + path, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(payload)
    });
    const data = await response.json();
    if (!response.ok) throw new Error(data.error || 'O Studio não conseguiu salvar o bioma.');
    return data;
  }

  async function saveDirectlyToMod() {
    try {
      const data = await sendBiome('/api/save', currentDraft());
      showToast(data.message);
      await fetchInGameBiomes();
    } catch (error) {
      if (error instanceof TypeError) {
        document.getElementById('btn-download-json').click();
        showToast(`Studio desconectado. JSON de ${currentBiome.id} baixado.`);
      } else {
        showToast(error.message);
      }
    }
  }

  function showToast(message) {
    const container = document.getElementById('toast-container');
    const toast = document.createElement('div');
    toast.className = 'toast';
    toast.textContent = message;
    container.appendChild(toast);
    setTimeout(() => {
      toast.style.opacity = '0';
      toast.style.transform = 'translateY(10px)';
      setTimeout(() => toast.remove(), 300);
    }, 3500);
  }

  function initPresetSelector() {
    const selector = document.getElementById('preset-selector');
    selector.addEventListener('change', e => {
      const presetKey = e.target.value;
      if (PRESETS[presetKey]) {
        document.getElementById('sculpt-studio-link').href = 'terrain.html';
        currentBiome = JSON.parse(JSON.stringify(PRESETS[presetKey]));
        loadBiomeState(currentBiome);
      } else {
        const template = IN_GAME_BIOMES.find(item => item.readOnly && item.id === presetKey);
        if (template) importModTemplate(template);
      }
    });
  }

  function importModTemplate(item) {
    const slug = item.id.split(':')[1].replace(/[^a-z0-9_]/g, '_');
    document.getElementById('preset-selector').value = item.id;
    document.getElementById('sculpt-studio-link').href = 'terrain.html?template=' + encodeURIComponent(item.id);
    const prefix = item.source === 'biomeswevegone' ? 'bwg_' : 'ru_';
    importMinecraftJson(prefix + slug, item.data, true);
    showToast(`${item.id} carregado. O relevo Tectonic está em Esculpir ilha.`);
  }

  function loadBiomeState(biome) {
    document.getElementById('biome-id').value = biome.id;
    document.getElementById('json-filename-display').textContent = `${biome.id}.json`;
    document.getElementById('biome-category').value = biome.category || 'island_land';
    if (document.getElementById('target-sea')) {
      document.getElementById('target-sea').value = biome.targetSea || 'mar_salmoura';
    }

    document.getElementById('biome-temp').value = biome.temperature;
    document.getElementById('temp-val').textContent = biome.temperature.toFixed(2);

    document.getElementById('temperature-modifier').value = biome.temperatureModifier || 'none';
    document.getElementById('grass-color-modifier').value = biome.grassColorModifier || 'none';

    document.getElementById('biome-downfall').value = biome.downfall;
    document.getElementById('downfall-val').textContent = biome.downfall.toFixed(2);

    document.getElementById('creature-spawn-prob').value = biome.creatureSpawnProbability || 0.1;
    document.getElementById('creature-prob-val').textContent = (biome.creatureSpawnProbability || 0.1).toFixed(2);

    document.getElementById('has-precipitation').checked = biome.hasPrecipitation;
    document.getElementById('music-track').value = biome.music || 'none';

    // Surface blocks
    if (biome.surfaceBlocks) {
      if (document.getElementById('surface-top-block')) document.getElementById('surface-top-block').value = biome.surfaceBlocks.top || 'minecraft:grass_block';
      if (document.getElementById('surface-under-block')) document.getElementById('surface-under-block').value = biome.surfaceBlocks.under || 'minecraft:dirt';
      if (document.getElementById('surface-underwater-block')) document.getElementById('surface-underwater-block').value = biome.surfaceBlocks.underwater || 'minecraft:sand';
      if (document.getElementById('surface-stone-block')) document.getElementById('surface-stone-block').value = biome.surfaceBlocks.stone || 'minecraft:stone';
    }

    // Color fields
    const colorFields = ['sky', 'fog', 'water', 'water-fog', 'foliage', 'grass'];
    const colorProps = ['skyColor', 'fogColor', 'waterColor', 'waterFogColor', 'foliageColor', 'grassColor'];

    colorFields.forEach((id, i) => {
      const hex = biome[colorProps[i]] || '#3F76E4';
      const picker = document.getElementById(`color-${id}`);
      const hexText = document.getElementById(`hex-${id}`);
      const decSpan = document.getElementById(`dec-${id}`);
      const preview = document.getElementById(`preview-${id}`);

      if (picker) picker.value = hex;
      if (hexText) hexText.value = hex;
      if (decSpan) decSpan.textContent = `Decimal: ${hexToDecimal(hex)}`;
      if (preview) preview.style.backgroundColor = hex;
    });

    document.getElementById('particle-type').value = biome.particle || 'none';
    document.getElementById('particle-probability').value = biome.particleProb || 0.014;
    document.getElementById('particle-prob-val').textContent = (biome.particleProb || 0.014).toFixed(3);

    // Tree settings
    if (biome.treeConfig) {
      const tc = biome.treeConfig;
      const thickRadio = document.querySelector(`input[name="tree-thickness"][value="${tc.thickness || 1}"]`);
      if (thickRadio) thickRadio.checked = true;
      document.getElementById('tree-taper-base').checked = tc.taper !== false;

      document.getElementById('tree-bend-angle').value = tc.bendAngle || 0;
      document.getElementById('tree-bend-val').textContent = `${tc.bendAngle || 0}°`;

      document.getElementById('tree-curve-dir').value = tc.curveDir || 0;
      document.getElementById('tree-dir-val').textContent = `${tc.curveDir || 0}°`;

      document.getElementById('tree-wavy-factor').value = tc.wavyFactor || 0;
      document.getElementById('tree-wavy-val').textContent = (tc.wavyFactor || 0).toFixed(2);

      document.getElementById('tree-branch-splits').value = tc.branchSplits || 0;
      document.getElementById('tree-branches-val').textContent = `${tc.branchSplits || 0} Splits`;

      const patRadio = document.querySelector(`input[name="foliage-pattern"][value="${tc.foliagePattern || 'palm'}"]`);
      if (patRadio) patRadio.checked = true;

      document.getElementById('tree-height').value = tc.height || 8;
      document.getElementById('tree-height-val').textContent = `${tc.height || 8} blocks`;

      document.getElementById('tree-radius').value = tc.radius || 4;
      document.getElementById('tree-radius-val').textContent = `${tc.radius || 4} blocks`;

      document.getElementById('tree-density').value = tc.density || 6;
      document.getElementById('tree-density-val').textContent = `Density (${tc.density || 6})`;
    }

    // Shape distribution sliders
    if (biome.shapeDistribution) {
      ['round', 'star', 'trilobe', 'pentagon', 'hexagon', 'atoll'].forEach(k => {
        const slider = document.getElementById(`slider-shape-${k}`);
        const pctSpan = document.getElementById(`pct-${k}`);
        if (slider && pctSpan) {
          slider.value = biome.shapeDistribution[k] ?? 10;
          pctSpan.textContent = `${slider.value}%`;
        }
      });
    }

    renderMobList();
    renderCustomOres();
    renderConfiguredStructures();
    update3DAtmosphere();
    rebuild3DScene();
    draw2DIslandMap();
    updateJsonOutput();
  }

  function importMinecraftJson(filename, json, preserveDefinition = false) {
    const imported = {
      id: filename?.replace(/^tpirateswg_studio:/, '') || 'custom_biome',
      namespace: filename?.startsWith('tpirateswg_studio:') ? 'tpirateswg_studio' : 'tpirateswg',
      category: json.category || 'island_land',
      targetSea: json.target_sea || json.targetSea || (filename?.includes('larimar') ? 'larimar' : (filename?.includes('heliotropio') ? 'mar_heliotropio' : (filename?.includes('americio') ? 'polo_americio' : (filename?.includes('selenio') ? 'polo_selenio' : 'mar_salmoura')))),
      temperature: json.temperature ?? 0.7,
      temperatureModifier: json.temperature_modifier || 'none',
      downfall: json.downfall ?? 0.8,
      hasPrecipitation: json.has_precipitation ?? true,
      creatureSpawnProbability: json.creature_spawn_probability ?? 0.1,
      grassColorModifier: json.effects?.grass_color_modifier || 'none',
      music: json.effects?.music?.sound || 'none',
      skyColor: decimalToHex(json.effects?.sky_color ?? 7972607),
      fogColor: decimalToHex(json.effects?.fog_color ?? 12638463),
      waterColor: decimalToHex(json.effects?.water_color ?? 4159204),
      waterFogColor: decimalToHex(json.effects?.water_fog_color ?? 329011),
      foliageColor: json.effects?.foliage_color ? decimalToHex(json.effects.foliage_color) : '#59C93C',
      grassColor: json.effects?.grass_color ? decimalToHex(json.effects.grass_color) : '#59C93C',
      particle: json.effects?.particle?.options?.type || 'none',
      particleProb: json.effects?.particle?.probability || 0.014,
      surfaceBlocks: json.surface_blocks || {
        top: 'minecraft:grass_block', under: 'minecraft:dirt', underwater: 'minecraft:sand', stone: 'minecraft:stone'
      },
      treeConfig: {
        mode: 'procedural',
        thickness: 1,
        taper: true,
        bendAngle: 15,
        curveDir: 45,
        wavyFactor: 0.2,
        branchSplits: 1,
        foliagePattern: 'palm',
        trunk: 'minecraft:oak_log',
        leaf: 'minecraft:oak_leaves',
        height: 8,
        radius: 4,
        density: 6,
        schematicFile: ''
      },
      configuredStructures: (json.structures || []).map(st => {
        if (typeof st === 'string') {
          return {
            source: st.startsWith('minecraft:') ? 'vanilla' : 'custom',
            name: st,
            placement: 'surface',
            enableZone: false,
            zone: 'uniform',
            max_count: 0,
            weight: 30
          };
        }
        return {
          source: st.source || (st.name && st.name.startsWith('minecraft:') ? 'vanilla' : 'custom'),
          name: st.name || 'minecraft:shipwreck',
          placement: st.placement || 'surface',
          enableZone: !!st.enableZone,
          zone: st.zone || 'uniform',
          max_count: st.max_count !== undefined ? st.max_count : (st.max !== undefined ? st.max : 0),
          weight: st.weight || 30,
          boss: st.boss || '',
          mobs: st.mobs || ''
        };
      }),
      customOres: (json.custom_ores || json.customOres) ? (json.custom_ores || json.customOres).map(o => ({
        block: o.block || 'minecraft:coal_ore',
        target: o.target || 'minecraft:stone',
        size: o.size !== undefined ? o.size : 17,
        count: o.count !== undefined ? o.count : 20,
        minY: o.minY !== undefined ? o.minY : 0,
        maxY: o.maxY !== undefined ? o.maxY : 192,
        pattern: o.pattern || (o.triangle ? 'triangle' : 'uniform'),
        triangle: !!o.triangle
      })) : [
        { block: 'minecraft:coal_ore', target: 'minecraft:stone', size: 17, count: 20, minY: 0, maxY: 192, pattern: 'uniform', triangle: false },
        { block: 'minecraft:iron_ore', target: 'minecraft:stone', size: 9, count: 12, minY: -32, maxY: 80, pattern: 'triangle', triangle: true }
      ],
      patches: { sugarCane: true, pumpkins: true, flowers: true, seagrass: true, claySand: true },
      carvers: { cave: true, canyon: true, dungeon: true, lavaLakes: true },
      mobs: structuredClone(json.spawners || { monster: [], creature: [], ambient: [], water_creature: [], underground_water_creature: [], water_ambient: [], axolotls: [], misc: [] }),
      shapeDistribution: json.shape_distribution || { round: 35, star: 10, trilobe: 20, pentagon: 15, hexagon: 10, atoll: 10 },
      shape: { lobes: 5, amp: 0.25, microFreq: 9, atollHole: 0 }
    };

    currentBiome = imported;
    if (preserveDefinition) {
      currentBiome.template = { original: structuredClone(json), projection: structuredClone(generateMinecraftBiomeJson()) };
    }
    loadBiomeState(currentBiome);
  }

  // ====================================================================
  // 11. TABS & 3D MODE CONTROLLERS
  // ====================================================================
  function initTabs() {
    const tabs = document.querySelectorAll('.nav-tab');
    tabs.forEach(tab => {
      tab.addEventListener('click', () => {
        tabs.forEach(t => t.classList.remove('active'));
        document.querySelectorAll('.tab-pane').forEach(p => p.classList.remove('active'));

        tab.classList.add('active');
        const targetPane = document.getElementById(tab.dataset.tab);
        if (targetPane) targetPane.classList.add('active');

        if (tab.dataset.tab === 'tab-trees') switch3DMode('tree');
        else if (tab.dataset.tab === 'tab-ocean') switch3DMode('ocean');
        else if (tab.dataset.tab === 'tab-structures') switch3DMode('structure');
        else if (tab.dataset.tab === 'tab-mobs') switch3DMode('mob');
        else if (tab.dataset.tab === 'tab-analytics') {
          renderAnalyticsInspector(IN_GAME_BIOMES);
        }
        else if (tab.dataset.tab === 'tab-colors' || tab.dataset.tab === 'tab-island-shapes' || tab.dataset.tab === 'tab-general' || tab.dataset.tab === 'tab-features') switch3DMode('island');
      });
    });
  }

  function init3DModeSwitchers() {
    const modes = {
      'view-mode-island': 'island',
      'view-mode-tree': 'tree',
      'view-mode-block': 'block',
      'view-mode-ocean': 'ocean',
      'view-mode-structure': 'structure',
      'view-mode-mob': 'mob'
    };

    Object.entries(modes).forEach(([btnId, modeKey]) => {
      const btn = document.getElementById(btnId);
      if (!btn) return;
      btn.addEventListener('click', () => {
        document.getElementById('container-3d').style.display = 'flex';
        document.getElementById('container-map').style.display = 'none';
        document.getElementById('container-json').style.display = 'none';
        switch3DMode(modeKey);
      });
    });

    document.getElementById('view-mode-map').addEventListener('click', () => {
      document.querySelectorAll('.btn-mode').forEach(b => b.classList.remove('active'));
      document.getElementById('view-mode-map').classList.add('active');
      document.getElementById('container-3d').style.display = 'none';
      document.getElementById('container-map').style.display = 'flex';
      document.getElementById('container-json').style.display = 'none';
      draw2DIslandMap();
    });

    document.getElementById('view-mode-json').addEventListener('click', () => {
      document.querySelectorAll('.btn-mode').forEach(b => b.classList.remove('active'));
      document.getElementById('view-mode-json').classList.add('active');
      document.getElementById('container-3d').style.display = 'none';
      document.getElementById('container-map').style.display = 'none';
      document.getElementById('container-json').style.display = 'flex';
      updateJsonOutput();
    });
  }

  function switch3DMode(mode) {
    current3DMode = mode;
    document.querySelectorAll('.btn-mode').forEach(b => b.classList.remove('active'));
    const activeBtn = document.getElementById(`view-mode-${mode}`);
    if (activeBtn) activeBtn.classList.add('active');

    const hudLabel = document.getElementById('hud-view-mode-label');
    if (hudLabel) hudLabel.textContent = `Mode: ${mode.toUpperCase()}`;

    rebuild3DScene();
  }

  function initColorSync() {
    const colorFields = [
      { id: 'sky', prop: 'skyColor' },
      { id: 'fog', prop: 'fogColor' },
      { id: 'water', prop: 'waterColor' },
      { id: 'water-fog', prop: 'waterFogColor' },
      { id: 'foliage', prop: 'foliageColor' },
      { id: 'grass', prop: 'grassColor' }
    ];

    colorFields.forEach(({ id, prop }) => {
      const picker = document.getElementById(`color-${id}`);
      const hexText = document.getElementById(`hex-${id}`);
      const decSpan = document.getElementById(`dec-${id}`);
      const preview = document.getElementById(`preview-${id}`);

      function update(val) {
        if (!/^#[0-9A-Fa-f]{6}$/.test(val)) return;
        picker.value = val;
        hexText.value = val.toUpperCase();
        const dec = hexToDecimal(val);
        decSpan.textContent = `Decimal: ${dec}`;
        preview.style.backgroundColor = val;
        currentBiome[prop] = val;

        update3DAtmosphere();
        updateJsonOutput();
      }

      picker.addEventListener('input', e => update(e.target.value));
      hexText.addEventListener('input', e => {
        let val = e.target.value;
        if (!val.startsWith('#')) val = '#' + val;
        if (val.length === 7) update(val);
      });
    });
  }

  function initSliders() {
    const tempSlider = document.getElementById('biome-temp');
    const tempVal = document.getElementById('temp-val');
    tempSlider.addEventListener('input', e => {
      tempVal.textContent = parseFloat(e.target.value).toFixed(2);
      currentBiome.temperature = parseFloat(e.target.value);
      updateJsonOutput();
    });

    const downfallSlider = document.getElementById('biome-downfall');
    const downfallVal = document.getElementById('downfall-val');
    downfallSlider.addEventListener('input', e => {
      downfallVal.textContent = parseFloat(e.target.value).toFixed(2);
      currentBiome.downfall = parseFloat(e.target.value);
      updateJsonOutput();
    });

    const particleSlider = document.getElementById('particle-probability');
    const particleVal = document.getElementById('particle-prob-val');
    particleSlider.addEventListener('input', e => {
      particleVal.textContent = parseFloat(e.target.value).toFixed(3);
      currentBiome.particleProb = parseFloat(e.target.value);
      updateJsonOutput();
    });

    document.getElementById('biome-id').addEventListener('input', e => {
      currentBiome.id = e.target.value.toLowerCase().replace(/[^a-z0-9_]/g, '');
      document.getElementById('json-filename-display').textContent = `${currentBiome.id}.json`;
      updateJsonOutput();
    });

    document.getElementById('has-precipitation').addEventListener('change', e => {
      currentBiome.hasPrecipitation = e.target.checked;
      updateJsonOutput();
    });

    document.getElementById('music-track').addEventListener('change', e => {
      currentBiome.music = e.target.value;
      updateJsonOutput();
    });

    document.getElementById('particle-type').addEventListener('change', e => {
      currentBiome.particle = e.target.value;
      updateJsonOutput();
    });

    const targetSeaEl = document.getElementById('target-sea');
    if (targetSeaEl) {
      targetSeaEl.addEventListener('change', e => {
        currentBiome.targetSea = e.target.value;
        updateJsonOutput();
      });
    }

    const categoryEl = document.getElementById('biome-category');
    if (categoryEl) {
      categoryEl.addEventListener('change', e => {
        currentBiome.category = e.target.value;
        updateJsonOutput();
      });
    }
  }

  function initAdvancedTreeDesigner() {
    const btnProc = document.getElementById('tree-mode-procedural');
    const btnSchem = document.getElementById('tree-mode-schematic');
    const procControls = document.getElementById('procedural-tree-controls');
    const schemControls = document.getElementById('schematic-tree-controls');

    btnProc.addEventListener('click', () => {
      btnProc.classList.add('active');
      btnSchem.classList.remove('active');
      procControls.style.display = 'grid';
      schemControls.style.display = 'none';
      currentBiome.treeConfig.mode = 'procedural';
      if (current3DMode === 'tree') rebuild3DScene();
      updateJsonOutput();
    });

    btnSchem.addEventListener('click', () => {
      btnSchem.classList.add('active');
      btnProc.classList.remove('active');
      procControls.style.display = 'none';
      schemControls.style.display = 'grid';
      currentBiome.treeConfig.mode = 'schematic';
      if (current3DMode === 'tree') rebuild3DScene();
      updateJsonOutput();
    });

    document.querySelectorAll('input[name="tree-thickness"]').forEach(r => {
      r.addEventListener('change', e => {
        currentBiome.treeConfig.thickness = parseInt(e.target.value, 10);
        if (current3DMode === 'tree' || current3DMode === 'island') rebuild3DScene();
        updateJsonOutput();
      });
    });

    document.getElementById('tree-taper-base').addEventListener('change', e => {
      currentBiome.treeConfig.taper = e.target.checked;
      if (current3DMode === 'tree') rebuild3DScene();
    });

    const bendSlider = document.getElementById('tree-bend-angle');
    bendSlider.addEventListener('input', e => {
      document.getElementById('tree-bend-val').textContent = `${e.target.value}°`;
      currentBiome.treeConfig.bendAngle = parseInt(e.target.value, 10);
      if (current3DMode === 'tree') rebuild3DScene();
      updateJsonOutput();
    });

    const dirSlider = document.getElementById('tree-curve-dir');
    dirSlider.addEventListener('input', e => {
      document.getElementById('tree-dir-val').textContent = `${e.target.value}°`;
      currentBiome.treeConfig.curveDir = parseInt(e.target.value, 10);
      if (current3DMode === 'tree') rebuild3DScene();
    });

    const wavySlider = document.getElementById('tree-wavy-factor');
    wavySlider.addEventListener('input', e => {
      document.getElementById('tree-wavy-val').textContent = parseFloat(e.target.value).toFixed(2);
      currentBiome.treeConfig.wavyFactor = parseFloat(e.target.value);
      if (current3DMode === 'tree') rebuild3DScene();
    });

    const branchSlider = document.getElementById('tree-branch-splits');
    branchSlider.addEventListener('input', e => {
      document.getElementById('tree-branches-val').textContent = `${e.target.value} Splits`;
      currentBiome.treeConfig.branchSplits = parseInt(e.target.value, 10);
      if (current3DMode === 'tree') rebuild3DScene();
    });

    document.querySelectorAll('input[name="foliage-pattern"]').forEach(r => {
      r.addEventListener('change', e => {
        currentBiome.treeConfig.foliagePattern = e.target.value;
        if (current3DMode === 'tree' || current3DMode === 'island') rebuild3DScene();
        updateJsonOutput();
      });
    });

    document.getElementById('tree-height').addEventListener('input', e => {
      document.getElementById('tree-height-val').textContent = `${e.target.value} blocks`;
      currentBiome.treeConfig.height = parseInt(e.target.value, 10);
      if (current3DMode === 'tree') rebuild3DScene();
      updateJsonOutput();
    });

    document.getElementById('tree-radius').addEventListener('input', e => {
      document.getElementById('tree-radius-val').textContent = `${e.target.value} blocks`;
      currentBiome.treeConfig.radius = parseInt(e.target.value, 10);
      if (current3DMode === 'tree') rebuild3DScene();
      updateJsonOutput();
    });

    document.getElementById('tree-density').addEventListener('input', e => {
      document.getElementById('tree-density-val').textContent = `Density (${e.target.value})`;
      currentBiome.treeConfig.density = parseInt(e.target.value, 10);
      if (current3DMode === 'island') rebuild3DScene();
      updateJsonOutput();
    });

    document.getElementById('tree-trunk-block').addEventListener('change', e => {
      currentBiome.treeConfig.trunk = e.target.value;
      if (current3DMode === 'tree') rebuild3DScene();
    });

    document.getElementById('tree-leaf-block').addEventListener('change', e => {
      currentBiome.treeConfig.leaf = e.target.value;
      if (current3DMode === 'tree') rebuild3DScene();
    });

    const beesSlider = document.getElementById('tree-beehives-chance');
    if (beesSlider) {
      beesSlider.addEventListener('input', e => {
        const val = parseFloat(e.target.value);
        document.getElementById('tree-beehives-val').textContent = `${Math.round(val * 100)}%`;
        currentBiome.treeConfig.beehivesChance = val;
        updateJsonOutput();
      });
    }

    const vinesToggle = document.getElementById('tree-vines-toggle');
    if (vinesToggle) {
      vinesToggle.addEventListener('change', e => {
        currentBiome.treeConfig.vines = e.target.checked;
        updateJsonOutput();
      });
    }

    const cocoaToggle = document.getElementById('tree-cocoa-toggle');
    if (cocoaToggle) {
      cocoaToggle.addEventListener('change', e => {
        currentBiome.treeConfig.cocoa = e.target.checked;
        updateJsonOutput();
      });
    }

    const trunkPlacer = document.getElementById('tree-trunk-placer');
    if (trunkPlacer) {
      trunkPlacer.addEventListener('change', e => {
        currentBiome.treeConfig.trunkPlacer = e.target.value;
        updateJsonOutput();
      });
    }

    const foliagePlacer = document.getElementById('tree-foliage-placer');
    if (foliagePlacer) {
      foliagePlacer.addEventListener('change', e => {
        currentBiome.treeConfig.foliagePlacer = e.target.value;
        updateJsonOutput();
      });
    }

    setupFileDropzone('tree-dropzone', 'tree-file-input', true);
  }

  function renderInGameBiomesList(biomes) {
    const grid = document.getElementById('explorer-grid');
    if (!grid) return;
    grid.innerHTML = '';

    if (!biomes || biomes.length === 0) {
      grid.innerHTML = `<div style="grid-column: 1/-1; text-align: center; color: var(--text-dim); padding: 30px;">
        No biome archives loaded yet. Click 'Refresh' or launch mod server.
      </div>`;
      return;
    }

    const sections = [
      ['Geram ilhas', item => item.island],
      ['Mares', item => !item.island && item.ocean],
      ['Cavernas atribuídas', item => !item.island && !item.ocean && item.cave],
      ['Disponíveis sem ilha atribuída', item => !item.island && !item.ocean && !item.cave]
    ];
    for (const [label, filter] of sections) {
      const members = biomes.filter(filter);
      if (!members.length) continue;
      const heading = document.createElement('h3');
      heading.className = 'biome-explorer-section';
      heading.textContent = label + ' (' + members.length + ')';
      grid.appendChild(heading);
      members.forEach(item => {
      const card = document.createElement('div');
      card.className = 'biome-explorer-card';
      const temp = item.data?.temperature ?? 0.7;
      const downfall = item.data?.downfall ?? 0.8;
      const waterColor = item.data?.effects?.water_color ? decimalToHex(item.data.effects.water_color) : '#3F76E4';

      card.innerHTML = `
        <div class="biome-explorer-header">
          <div>
            <div class="biome-explorer-id">${item.id}</div>
            <div class="biome-explorer-ns">${item.filename}</div>
          </div>
          <div style="width: 20px; height: 20px; border-radius: 4px; background-color: ${waterColor}; border: 1px solid rgba(255,255,255,0.3);" title="Water Color: ${waterColor}"></div>
        </div>
        <div class="biome-explorer-stats">
          <span class="stat-chip">🌡️ Temp: ${temp}</span>
          <span class="stat-chip">💧 Downfall: ${downfall}</span>
          <span class="stat-chip">🌧️ Rain: ${item.data?.has_precipitation ? 'Yes' : 'No'}</span>
        </div>
        <div style="display: flex; gap: 6px; margin-top: 6px;">
          <button class="btn btn-secondary btn-tiny btn-load-biome" style="flex: 1; justify-content: center;">
            ${item.source === 'alexscaves' ? 'Atribuir à caverna' : item.readOnly ? 'Usar como modelo' : 'Editar no Studio'}
          </button>
          <button class="btn btn-secondary btn-tiny btn-view-spawns" style="flex: 1; justify-content: center;">
            📊 View Spawns
          </button>
        </div>
      `;

      card.querySelector('.btn-load-biome').addEventListener('click', () => {
        if (item.readOnly) {
          if (item.source === 'alexscaves') {
            location.href = 'terrain.html?cave=' + encodeURIComponent(item.id);
          } else {
            importModTemplate(item);
          }
        } else {
          document.getElementById('sculpt-studio-link').href = 'terrain.html';
          importMinecraftJson(item.id.replace(/^tpirateswg:/, ''), item.data, true);
          showToast(`${item.id} carregado no Studio.`);
        }
        document.querySelector('.nav-tab[data-tab="tab-general"]').click();
      });

      card.querySelector('.btn-view-spawns').addEventListener('click', () => {
        openOccurrenceModal(item.id);
      });

      grid.appendChild(card);
      });
    }

    const searchInput = document.getElementById('explorer-search');
    if (searchInput) {
      searchInput.oninput = () => {
        const q = searchInput.value.toLowerCase();
        const cards = grid.querySelectorAll('.biome-explorer-card');
        cards.forEach(c => {
          const text = c.textContent.toLowerCase();
          c.style.display = text.includes(q) ? 'flex' : 'none';
        });
        grid.querySelectorAll('.biome-explorer-section').forEach(heading => {
          let card = heading.nextElementSibling;
          let matches = false;
          while (card?.classList.contains('biome-explorer-card')) {
            if (card.style.display !== 'none') matches = true;
            card = card.nextElementSibling;
          }
          heading.hidden = !matches;
        });
      };
      searchInput.oninput();
    }
  }

  // ====================================================================
  // REPETITIONS & DUPLICATES ANALYTICS ENGINE (TAB 2.5)
  // ====================================================================
  let currentAnalyticsFilter = 'mobs';
  let analyticsSearchQuery = '';

  function initAnalyticsInspector() {
    const subnavBtns = document.querySelectorAll('.analytics-filter-btn');
    subnavBtns.forEach(btn => {
      btn.addEventListener('click', () => {
        subnavBtns.forEach(b => b.classList.remove('active'));
        btn.classList.add('active');
        currentAnalyticsFilter = btn.dataset.filter;

        const mobsSec = document.getElementById('analytics-mobs-section');
        const oresSec = document.getElementById('analytics-ores-section');
        const woodSec = document.getElementById('analytics-wood-section');
        if (mobsSec) mobsSec.style.display = currentAnalyticsFilter === 'mobs' ? 'block' : 'none';
        if (oresSec) oresSec.style.display = currentAnalyticsFilter === 'ores' ? 'block' : 'none';
        if (woodSec) woodSec.style.display = currentAnalyticsFilter === 'wood' ? 'block' : 'none';
      });
    });

    const search = document.getElementById('analytics-search');
    if (search) {
      search.addEventListener('input', e => {
        analyticsSearchQuery = e.target.value.toLowerCase().trim();
        renderAnalyticsInspector(IN_GAME_BIOMES);
      });
    }
  }

  function renderAnalyticsInspector(biomes) {
    const list = (biomes && biomes.length > 0) ? biomes : Object.keys(PRESETS).map(k => ({
      id: `tpirateswg:${k}`,
      filename: `${k}.json`,
      data: PRESETS[k]
    }));

    const mobMap = {};
    const oreMap = {};
    const woodMap = {};

    list.forEach(b => {
      const bId = b.id.replace('tpirateswg:', '');
      const data = b.data || {};

      // Spawners
      const spawners = data.spawners || data.mobs || {};
      Object.keys(spawners).forEach(cat => {
        const arr = spawners[cat] || [];
        arr.forEach((m, idx) => {
          const type = m.type || m.entityId || 'minecraft:zombie';
          if (!mobMap[type]) mobMap[type] = [];
          mobMap[type].push({ biomeId: bId, rawBiome: b, category: cat, index: idx, weight: m.weight, minCount: m.minCount, maxCount: m.maxCount });
        });
      });

      // Ores
      if (data.customOres) {
        data.customOres.forEach(o => {
          const block = o.block || 'minecraft:coal_ore';
          if (!oreMap[block]) oreMap[block] = [];
          oreMap[block].push({ biomeId: bId, rawBiome: b, ...o });
        });
      }
      if (data.features && Array.isArray(data.features)) {
        data.features.forEach(stepArr => {
          if (Array.isArray(stepArr)) {
            stepArr.forEach(f => {
              if (typeof f === 'string' && f.includes('ore_')) {
                if (!oreMap[f]) oreMap[f] = [];
                oreMap[f].push({ biomeId: bId, rawBiome: b, block: f });
              }
            });
          }
        });
      }

      // Trees / Wood
      const tree = data.treeConfig || {};
      const trunk = tree.trunk || data.surfaceBlocks?.stone || 'minecraft:oak_log';
      const leaf = tree.leaf || 'minecraft:oak_leaves';
      if (!woodMap[trunk]) woodMap[trunk] = [];
      woodMap[trunk].push({ biomeId: bId, rawBiome: b, role: 'Tronco' });
      if (!woodMap[leaf]) woodMap[leaf] = [];
      woodMap[leaf].push({ biomeId: bId, rawBiome: b, role: 'Folha' });
    });

    const dupMobs = Object.keys(mobMap).filter(k => mobMap[k].length > 1).length;
    const dupOres = Object.keys(oreMap).filter(k => oreMap[k].length > 1).length;
    const dupWood = Object.keys(woodMap).filter(k => woodMap[k].length > 1).length;

    const elTotal = document.getElementById('stat-total-biomes');
    if (elTotal) elTotal.textContent = list.length;
    const elDupMobs = document.getElementById('stat-dup-mobs');
    if (elDupMobs) elDupMobs.textContent = dupMobs;
    const elDupOres = document.getElementById('stat-dup-ores');
    if (elDupOres) elDupOres.textContent = dupOres;
    const elDupWood = document.getElementById('stat-dup-wood');
    if (elDupWood) elDupWood.textContent = dupWood;

    const cMobs = document.getElementById('count-analytics-mobs');
    if (cMobs) cMobs.textContent = Object.keys(mobMap).length;
    const cOres = document.getElementById('count-analytics-ores');
    if (cOres) cOres.textContent = Object.keys(oreMap).length;
    const cWood = document.getElementById('count-analytics-wood');
    if (cWood) cWood.textContent = Object.keys(woodMap).length;

    // Render Mobs Section
    const mobsContainer = document.getElementById('analytics-mobs-list');
    if (mobsContainer) {
      mobsContainer.innerHTML = '';
      const sortedMobs = Object.keys(mobMap).sort((a, b) => mobMap[b].length - mobMap[a].length);

      sortedMobs.forEach(mobId => {
        if (analyticsSearchQuery && !mobId.toLowerCase().includes(analyticsSearchQuery)) return;
        const occurrences = mobMap[mobId];
        const isDup = occurrences.length > 1;

        const card = document.createElement('div');
        card.className = 'analytics-item-card';
        card.innerHTML = `
          <div class="analytics-item-header">
            <div class="analytics-item-name">
              <span class="icon">🦜</span>
              <strong>${mobId}</strong>
            </div>
            <span class="analytics-badge-count" style="${isDup ? 'background: rgba(255,200,59,0.15); color: var(--accent-gold); border-color: rgba(255,200,59,0.3);' : ''}">
              ${isDup ? '🔁 ' + occurrences.length + ' Biomas (Repetido)' : '1 Bioma Único'}
            </span>
          </div>
          <div class="analytics-biomes-wrap">
            ${occurrences.map(occ => `
              <div class="biome-occurrence-pill">
                <span>📍 <strong>${occ.biomeId}</strong> <small>(${occ.category})</small></span>
                <button class="btn-remove-occurrence" data-type="mob" data-key="${mobId}" data-cat="${occ.category}" data-biome="${occ.biomeId}">✕ Remover</button>
              </div>
            `).join('')}
          </div>
        `;
        mobsContainer.appendChild(card);
      });
    }

    // Render Ores Section
    const oresContainer = document.getElementById('analytics-ores-list');
    if (oresContainer) {
      oresContainer.innerHTML = '';
      const sortedOres = Object.keys(oreMap).sort((a, b) => oreMap[b].length - oreMap[a].length);

      sortedOres.forEach(oreBlock => {
        if (analyticsSearchQuery && !oreBlock.toLowerCase().includes(analyticsSearchQuery)) return;
        const occurrences = oreMap[oreBlock];
        const isDup = occurrences.length > 1;

        const card = document.createElement('div');
        card.className = 'analytics-item-card';
        card.innerHTML = `
          <div class="analytics-item-header">
            <div class="analytics-item-name">
              <span class="icon">💎</span>
              <strong>${oreBlock}</strong>
            </div>
            <span class="analytics-badge-count" style="${isDup ? 'background: rgba(255,200,59,0.15); color: var(--accent-gold); border-color: rgba(255,200,59,0.3);' : ''}">
              ${isDup ? '🔁 ' + occurrences.length + ' Biomas (Repetido)' : '1 Bioma Único'}
            </span>
          </div>
          <div class="analytics-biomes-wrap">
            ${occurrences.map(occ => `
              <div class="biome-occurrence-pill">
                <span>📍 <strong>${occ.biomeId}</strong></span>
                <button class="btn-remove-occurrence" data-type="ore" data-key="${oreBlock}" data-biome="${occ.biomeId}">✕ Remover</button>
              </div>
            `).join('')}
          </div>
        `;
        oresContainer.appendChild(card);
      });
    }

    // Render Wood Section
    const woodContainer = document.getElementById('analytics-wood-list');
    if (woodContainer) {
      woodContainer.innerHTML = '';
      const sortedWood = Object.keys(woodMap).sort((a, b) => woodMap[b].length - woodMap[a].length);

      sortedWood.forEach(woodBlock => {
        if (analyticsSearchQuery && !woodBlock.toLowerCase().includes(analyticsSearchQuery)) return;
        const occurrences = woodMap[woodBlock];
        const isDup = occurrences.length > 1;

        const card = document.createElement('div');
        card.className = 'analytics-item-card';
        card.innerHTML = `
          <div class="analytics-item-header">
            <div class="analytics-item-name">
              <span class="icon">🌳</span>
              <strong>${woodBlock}</strong>
            </div>
            <span class="analytics-badge-count" style="${isDup ? 'background: rgba(255,200,59,0.15); color: var(--accent-gold); border-color: rgba(255,200,59,0.3);' : ''}">
              ${isDup ? '🔁 ' + occurrences.length + ' Biomas (Repetido)' : '1 Bioma'}
            </span>
          </div>
          <div class="analytics-biomes-wrap">
            ${occurrences.map(occ => `
              <div class="biome-occurrence-pill">
                <span>📍 <strong>${occ.biomeId}</strong> <small>(${occ.role})</small></span>
                <button class="btn-remove-occurrence" data-type="wood" data-key="${woodBlock}" data-biome="${occ.biomeId}">✕ Remover</button>
              </div>
            `).join('')}
          </div>
        `;
        woodContainer.appendChild(card);
      });
    }

    // Wire Remove Buttons
    document.querySelectorAll('.btn-remove-occurrence').forEach(btn => {
      btn.addEventListener('click', async (e) => {
        const type = e.target.dataset.type;
        const key = e.target.dataset.key;
        const biomeId = e.target.dataset.biome;
        const cat = e.target.dataset.cat;
        await removeOccurrenceFromBiome(type, key, biomeId, cat);
      });
    });
  }

  async function removeOccurrenceFromBiome(type, key, biomeId, cat) {
    const biomeObj = IN_GAME_BIOMES.find(b => b.id.includes(biomeId) || b.filename.includes(biomeId));
    if (!biomeObj || !biomeObj.data) {
      showToast(`⚠️ Bioma ${biomeId} não encontrado.`);
      return;
    }

    if (biomeObj.readOnly) {
      showToast('Crie um bioma a partir desse modelo para editar suas ocorrências.');
      return;
    }
    const data = structuredClone(biomeObj.data);

    if (type === 'mob') {
      const spawners = data.spawners || data.mobs || {};
      if (cat && spawners[cat]) {
        spawners[cat] = spawners[cat].filter(m => (m.type || m.entityId) !== key);
      } else {
        Object.keys(spawners).forEach(c => {
          if (Array.isArray(spawners[c])) {
            spawners[c] = spawners[c].filter(m => (m.type || m.entityId) !== key);
          }
        });
      }
    } else if (type === 'ore') {
      if (data.customOres) {
        data.customOres = data.customOres.filter(o => o.block !== key);
      }
      if (data.features && Array.isArray(data.features)) {
        data.features.forEach(stepArr => {
          if (Array.isArray(stepArr)) {
            const idx = stepArr.indexOf(key);
            if (idx > -1) stepArr.splice(idx, 1);
          }
        });
      }
    }

    try {
      const resp = await fetch(`${API_BASE}/api/save`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ filename: `${biomeId}.json`, json: data })
      });
      if (resp.ok) {
        showToast(`✔ Removido "${key}" de "${biomeId}" com sucesso!`);
      }
    } catch (err) {
      showToast(`✔ Removido localmente: "${key}" de "${biomeId}".`);
    }

    if (currentBiome.id === biomeId) {
      importMinecraftJson(biomeId, data);
    }

    renderAnalyticsInspector(IN_GAME_BIOMES);
    renderInGameBiomesList(IN_GAME_BIOMES);
  }

  async function fetchInGameBiomes() {
    try {
      const resp = await fetch(`${API_BASE}/api/biomes`);
      if (resp.ok) {
        IN_GAME_BIOMES = await resp.json();
        const selector = document.getElementById('preset-selector');
        const previous = selector.value;
        for (const [namespace, groupId] of [['biomeswevegone', 'bwg-presets'], ['regions_unexplored', 'regions-presets']]) {
          const group = document.getElementById(groupId);
          const templates = IN_GAME_BIOMES.filter(item => item.source === namespace);
          group.replaceChildren(...templates.map(item => {
            const name = item.id.split(':')[1].replaceAll('_', ' ');
            return new Option(name.replace(/\b\w/g, letter => letter.toUpperCase()), item.id);
          }));
          group.hidden = templates.length === 0;
        }
        if ([...selector.options].some(option => option.value === previous)) selector.value = previous;
        const badge = document.getElementById('explorer-badge-count');
        if (badge) badge.textContent = IN_GAME_BIOMES.filter(item => item.island).length;
        renderInGameBiomesList(IN_GAME_BIOMES);
        renderAnalyticsInspector(IN_GAME_BIOMES);
        return;
      }
    } catch (e) {
      console.warn('Could not fetch in-game biomes from mod server', e);
    }

    IN_GAME_BIOMES = Object.keys(PRESETS).map(k => ({
      id: `tpirateswg:${k}`,
      filename: `${k}.json`,
      data: PRESETS[k]
    }));
    const badge = document.getElementById('explorer-badge-count');
    if (badge) badge.textContent = '—';
    renderInGameBiomesList(IN_GAME_BIOMES);
    renderAnalyticsInspector(IN_GAME_BIOMES);
  }

  // ====================================================================
  // OCEAN, CORALS, SEAWEED & MARINE CONTROLLERS
  // ====================================================================
  function initOceanControllers() {
    if (!currentBiome.oceanConfig) {
      currentBiome.oceanConfig = {
        corals: true,
        coralType: 'warm_ocean_vegetation',
        coralDensity: 8,
        kelp: true,
        seagrass: true,
        seaPickles: true,
        magmaVents: true,
        floorBlock: 'minecraft:sand',
        deepBedBlock: 'minecraft:gravel',
        stormsEvent: true,
        whirlpoolsEvent: true,
        biolumEvent: true,
        ghostShipEvent: false
      };
    }

    const cToggle = document.getElementById('ocean-corals-toggle');
    if (cToggle) cToggle.addEventListener('change', e => {
      currentBiome.oceanConfig.corals = e.target.checked;
      if (current3DMode === 'ocean') rebuild3DScene();
      updateJsonOutput();
    });

    const cType = document.getElementById('ocean-coral-type');
    if (cType) cType.addEventListener('change', e => {
      currentBiome.oceanConfig.coralType = e.target.value;
      updateJsonOutput();
    });

    const cDensity = document.getElementById('ocean-coral-density');
    if (cDensity) cDensity.addEventListener('input', e => {
      document.getElementById('ocean-coral-density-val').textContent = e.target.value;
      currentBiome.oceanConfig.coralDensity = parseInt(e.target.value, 10);
      updateJsonOutput();
    });

    const kToggle = document.getElementById('ocean-kelp-toggle');
    if (kToggle) kToggle.addEventListener('change', e => {
      currentBiome.oceanConfig.kelp = e.target.checked;
      if (current3DMode === 'ocean') rebuild3DScene();
      updateJsonOutput();
    });

    const sgToggle = document.getElementById('ocean-seagrass-toggle');
    if (sgToggle) sgToggle.addEventListener('change', e => {
      currentBiome.oceanConfig.seagrass = e.target.checked;
      updateJsonOutput();
    });

    const pToggle = document.getElementById('ocean-pickles-toggle');
    if (pToggle) pToggle.addEventListener('change', e => {
      currentBiome.oceanConfig.seaPickles = e.target.checked;
      if (current3DMode === 'ocean') rebuild3DScene();
      updateJsonOutput();
    });

    const mToggle = document.getElementById('ocean-magma-toggle');
    if (mToggle) mToggle.addEventListener('change', e => {
      currentBiome.oceanConfig.magmaVents = e.target.checked;
      if (current3DMode === 'ocean') rebuild3DScene();
      updateJsonOutput();
    });

    const fBlock = document.getElementById('ocean-floor-block');
    if (fBlock) fBlock.addEventListener('change', e => {
      currentBiome.oceanConfig.floorBlock = e.target.value;
      if (current3DMode === 'ocean') rebuild3DScene();
      updateJsonOutput();
    });

    const dbBlock = document.getElementById('ocean-deep-bed-block');
    if (dbBlock) dbBlock.addEventListener('change', e => {
      currentBiome.oceanConfig.deepBedBlock = e.target.value;
      if (current3DMode === 'ocean') rebuild3DScene();
      updateJsonOutput();
    });

    const stormToggle = document.getElementById('ocean-storms-event');
    if (stormToggle) stormToggle.addEventListener('change', e => {
      currentBiome.oceanConfig.stormsEvent = e.target.checked;
      updateJsonOutput();
    });

    const whirlToggle = document.getElementById('ocean-whirlpools-event');
    if (whirlToggle) whirlToggle.addEventListener('change', e => {
      currentBiome.oceanConfig.whirlpoolsEvent = e.target.checked;
      updateJsonOutput();
    });

    const bioToggle = document.getElementById('ocean-biolum-event');
    if (bioToggle) bioToggle.addEventListener('change', e => {
      currentBiome.oceanConfig.biolumEvent = e.target.checked;
      updateJsonOutput();
    });

    const ghostToggle = document.getElementById('ocean-ghost-ship-event');
    if (ghostToggle) ghostToggle.addEventListener('change', e => {
      currentBiome.oceanConfig.ghostShipEvent = e.target.checked;
      updateJsonOutput();
    });
  }

  // Initialize
  initOceanControllers();
  initAnalyticsInspector();
  fetchInGameBiomes();

  // ====================================================================
  // 🏡 APPLY VILLAGE TO BIOME — TASK-22
  // ====================================================================

  /**
   * Collect all SIM.pieces + config UI fields and produce a village_config object
   * that can be serialized into the biome JSON.
   */
  function serializeVillageConfig() {
    // Get the SIM state from the outer IIFE scope via window export
    const pieces = (window._SIM_PIECES && window._SIM_PIECES()) || [];
    const pathBlock = (document.getElementById('sim-path-block') || {}).value || 'minecraft:dirt_path';
    const pathWidth = parseInt((document.getElementById('sim-path-width') || {}).value) || 2;
    const pathEnabled = !!(document.getElementById('sim-village-path-enabled') || {}).checked;
    const centerPiece = (document.getElementById('sim-village-center') || {}).value || '';
    const spawnChance = parseInt((document.getElementById('sim-village-spawn-chance') || {}).value) || 60;
    const minBuildings = parseInt((document.getElementById('sim-village-min-buildings') || {}).value) || 3;
    const maxBuildings = parseInt((document.getElementById('sim-village-max-buildings') || {}).value) || 8;
    const zone = (document.getElementById('sim-village-zone') || {}).value || 'center';
    const seed = parseInt((document.getElementById('sim-seed') || {}).value) || 42;
    const mode = (window._SIM_MODE && window._SIM_MODE()) || 'village';

    return {
      _type: 'village_config',
      mode: mode,
      centerPiece: centerPiece,
      buildings: pieces.map(p => ({
        id: p.id,
        w: p.w,
        d: p.d,
        weight: p.weight,
        maxCount: p.maxCount || 0,
        placement: p.placement || 'along_path'
      })),
      pathBlock: pathEnabled ? pathBlock : '',
      pathWidth: pathEnabled ? pathWidth : 0,
      pathEnabled: pathEnabled,
      spawnChance: spawnChance,
      minBuildings: minBuildings,
      maxBuildings: maxBuildings,
      zone: zone,
      seed: seed
    };
  }

  function updateVillageApplyStatus() {
    const statusEl = document.getElementById('sim-village-active-status');
    const statusText = document.getElementById('sim-village-status-text');
    const removeBtn = document.getElementById('btn-remove-village-from-biome');
    const summaryEl = document.getElementById('sim-village-pieces-summary');

    if (!currentBiome || !currentBiome.configuredStructures) {
      if (statusEl) { statusEl.classList.remove('active'); }
      if (statusText) statusText.textContent = 'No village configured for this biome.';
      if (removeBtn) removeBtn.style.display = 'none';
      if (summaryEl) summaryEl.textContent = '';
      return;
    }

    const villageEntry = currentBiome.configuredStructures.find(s => s._type === 'village_config');
    if (villageEntry) {
      if (statusEl) { statusEl.classList.add('active'); }
      const icon = document.querySelector('#sim-village-active-status .sim-village-status-icon');
      if (icon) icon.textContent = '🏡';
      if (statusText) {
        statusText.textContent = `✅ Village active! ${villageEntry.buildings ? villageEntry.buildings.length : 0} building types, ${villageEntry.spawnChance}% spawn chance, zone: ${villageEntry.zone}`;
      }
      if (removeBtn) removeBtn.style.display = '';
      if (summaryEl && villageEntry.buildings) {
        summaryEl.textContent = villageEntry.buildings.slice(0, 4).map(b => b.id.split(':').pop()).join(', ') + (villageEntry.buildings.length > 4 ? `…+${villageEntry.buildings.length - 4} more` : '');
      }
    } else {
      if (statusEl) { statusEl.classList.remove('active'); }
      const icon = document.querySelector('#sim-village-active-status .sim-village-status-icon');
      if (icon) icon.textContent = '💤';
      if (statusText) statusText.textContent = 'No village configured for this biome.';
      if (removeBtn) removeBtn.style.display = 'none';
      if (summaryEl) summaryEl.textContent = '';
    }
  }

  async function applyVillageToCurrentBiome() {
    const pieces = (window._SIM_PIECES && window._SIM_PIECES()) || [];
    if (!pieces.length) {
      showToast('⚠️ Add at least one building piece to the simulator first!');
      return;
    }
    if (!currentBiome) {
      showToast('⚠️ No active biome selected!');
      return;
    }

    const config = serializeVillageConfig();
    config.biomeId = currentBiome.id || 'unknown';

    // Save to currentBiome in memory — remove old village_config if any
    if (!currentBiome.configuredStructures) currentBiome.configuredStructures = [];
    const existingIdx = currentBiome.configuredStructures.findIndex(s => s._type === 'village_config');
    if (existingIdx !== -1) {
      currentBiome.configuredStructures.splice(existingIdx, 1);
    }
    currentBiome.configuredStructures.push(config);

    // Show in structures list
    renderConfiguredStructures();
    updateJsonOutput();
    updateVillageApplyStatus();

    // Try to post to /api/village/apply (live server)
    try {
      const resp = await fetch(`${API_BASE}/api/village/apply`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ biomeId: currentDraft().filename, config })
      });
      if (resp.ok) {
        showToast(`🏡 Village applied to ${currentBiome.id}! Save to Mod to persist.`);
        return;
      }
    } catch (e) {
      // Server not running — silently proceed with local state
    }

    showToast(`🏡 Village configured! Click ⚡ Save to Mod to write to disk.`);
  }

  function removeVillageFromCurrentBiome() {
    if (!currentBiome || !currentBiome.configuredStructures) return;
    const idx = currentBiome.configuredStructures.findIndex(s => s._type === 'village_config');
    if (idx !== -1) {
      currentBiome.configuredStructures.splice(idx, 1);
      renderConfiguredStructures();
      updateJsonOutput();
      updateVillageApplyStatus();
      showToast('🗑️ Village configuration removed from biome.');
    }
  }

  function initApplyVillagePanel() {
    // Expose updateVillageApplyStatus globally so renderConfiguredStructures can call it
    window.updateVillageApplyStatus = updateVillageApplyStatus;

    const applyBtn = document.getElementById('btn-apply-village-to-biome');
    if (applyBtn) applyBtn.addEventListener('click', applyVillageToCurrentBiome);

    const removeBtn = document.getElementById('btn-remove-village-from-biome');
    if (removeBtn) removeBtn.addEventListener('click', removeVillageFromCurrentBiome);

    // Range sliders
    const spawnChanceEl = document.getElementById('sim-village-spawn-chance');
    if (spawnChanceEl) spawnChanceEl.addEventListener('input', e => {
      const el = document.getElementById('sim-village-spawn-chance-val');
      if (el) el.textContent = e.target.value;
    });
    const minBldEl = document.getElementById('sim-village-min-buildings');
    if (minBldEl) minBldEl.addEventListener('input', e => {
      const el = document.getElementById('sim-village-min-buildings-val');
      if (el) el.textContent = e.target.value;
    });
    const maxBldEl = document.getElementById('sim-village-max-buildings');
    if (maxBldEl) maxBldEl.addEventListener('input', e => {
      const el = document.getElementById('sim-village-max-buildings-val');
      if (el) el.textContent = e.target.value;
    });

    // Update status whenever biome loads
    updateVillageApplyStatus();
  }

  initApplyVillagePanel();

})();


// ============================================================
// 🔍 REGISTRY DEBUG PANEL — All Structures & Template Pools
// ============================================================
(function initRawRegistryDebugPanel() {
  let _rawStructures = [];
  let _rawPools = [];

  const API_BASE = window.location.origin.includes('localhost') || window.location.origin.includes('127.0.0.1')
    ? window.location.origin
    : 'http://localhost:25599';

  function renderFiltered(filter) {
    const f = (filter || '').toLowerCase();
    const filteredStructs = _rawStructures.filter(s => !f || s.includes(f));
    const filteredPools = _rawPools.filter(p => !f || p.includes(f));

    const structTA = document.getElementById('raw-structure-list');
    const poolTA = document.getElementById('raw-pool-list');
    const structCount = document.getElementById('raw-struct-count');
    const poolCount = document.getElementById('raw-pool-count');

    if (structTA) structTA.value = filteredStructs.join('\n');
    if (poolTA) poolTA.value = filteredPools.join('\n');
    if (structCount) structCount.textContent = filteredStructs.length;
    if (poolCount) poolCount.textContent = filteredPools.length;
  }

  function setStatus(msg, isError) {
    const el = document.getElementById('raw-registry-status');
    if (el) {
      el.textContent = msg;
      el.style.color = isError ? '#f87171' : '#6ee7b7';
    }
  }

  async function loadRawRegistry() {
    const btn = document.getElementById('btn-load-raw-registry');
    if (btn) { btn.disabled = true; btn.textContent = '⏳ Loading...'; }
    setStatus('Fetching from live Minecraft registry...', false);

    try {
      const res = await fetch(API_BASE + '/api/structures/raw');
      if (!res.ok) throw new Error('HTTP ' + res.status);
      const data = await res.json();

      _rawStructures = (data.structures || []).slice().sort();
      _rawPools = (data.templatePools || []).slice().sort();
      if (window.PWG_setLiveStructures) {
        window.PWG_setLiveStructures(_rawStructures);
      }

      const filter = (document.getElementById('raw-registry-filter') || {}).value || '';
      renderFiltered(filter);

      const note = data.note ? ` (${data.note})` : '';
      setStatus(`✅ Loaded ${_rawStructures.length} structures + ${_rawPools.length} template pools${note}`, false);
    } catch (e) {
      setStatus(`❌ Failed to load: ${e.message}. Is Minecraft running?`, true);
    } finally {
      if (btn) { btn.disabled = false; btn.textContent = '⚡ Load from Live Game'; }
    }
  }

  function copyToClipboard(text, what) {
    if (!text) return;
    navigator.clipboard.writeText(text).then(() => {
      setStatus(`✅ Copied ${what} to clipboard!`, false);
      setTimeout(() => setStatus('', false), 3000);
    }).catch(() => {
      // Fallback for older browsers
      const ta = document.createElement('textarea');
      ta.value = text;
      document.body.appendChild(ta);
      ta.select();
      document.execCommand('copy');
      document.body.removeChild(ta);
      setStatus(`✅ Copied ${what} to clipboard!`, false);
      setTimeout(() => setStatus('', false), 3000);
    });
  }

  document.addEventListener('DOMContentLoaded', () => {
    const loadBtn = document.getElementById('btn-load-raw-registry');
    if (loadBtn) loadBtn.addEventListener('click', loadRawRegistry);

    const filterInput = document.getElementById('raw-registry-filter');
    if (filterInput) filterInput.addEventListener('input', e => renderFiltered(e.target.value));

    const copyStructs = document.getElementById('btn-copy-raw-structures');
    if (copyStructs) copyStructs.addEventListener('click', () => {
      const ta = document.getElementById('raw-structure-list');
      copyToClipboard(ta ? ta.value : '', 'structure IDs');
    });

    const copyPools = document.getElementById('btn-copy-raw-pools');
    if (copyPools) copyPools.addEventListener('click', () => {
      const ta = document.getElementById('raw-pool-list');
      copyToClipboard(ta ? ta.value : '', 'template pool IDs');
    });
  });
})();

document.addEventListener('DOMContentLoaded', () => {
  if (typeof GAME_ENTITIES !== 'undefined' && Array.isArray(GAME_ENTITIES)) {
    const datalist = document.getElementById('common-entities');
    if (datalist) {
      datalist.innerHTML = GAME_ENTITIES.map(e => `<option value="${e}">`).join('');
    }
  }
});


/* ====================================================================
   🧩 TEMPLATE POOL STRUCTURE SIMULATOR ENGINE  (Tasks 04-11)
   ==================================================================== */
(function () {
  'use strict';

  const SIM_API = (window.location.origin.includes('localhost') || window.location.origin.includes('127.0.0.1'))
    ? window.location.origin : 'http://localhost:25599';

  // ------------------------------------------------------------------ //
  //  STATE
  // ------------------------------------------------------------------ //
  const SIM = {
    mode: 'village',
    pieces: [],
    layout: [],
    paths: [],
    pathBlock: 'minecraft:dirt_path',
    pathWidth: 2,
    seed: 42,
    stepIndex: 0,
    isAnimating: false,
    animTimer: null,
    zoom: 1.0,
    panX: 0,
    panY: 0,
    isDragging: false,
    dragStartX: 0,
    dragStartY: 0,
    poolCatalog: {},
    canvas: null,
    ctx: null,
  };

  const PIECE_COLORS = [
    '#fbbf24','#34d399','#60a5fa','#f87171','#a78bfa',
    '#fb923c','#38bdf8','#4ade80','#f472b6','#facc15',
    '#818cf8','#2dd4bf','#fb7185','#a3e635','#c084fc',
  ];
  function pieceColor(idx) { return PIECE_COLORS[idx % PIECE_COLORS.length]; }

  // ------------------------------------------------------------------ //
  //  SEEDED RNG  (mulberry32)
  // ------------------------------------------------------------------ //
  function makeRng(seed) {
    let s = seed >>> 0;
    return function () {
      s += 0x6D2B79F5;
      let t = s;
      t = Math.imul(t ^ (t >>> 15), t | 1);
      t ^= t + Math.imul(t ^ (t >>> 7), t | 61);
      return ((t ^ (t >>> 14)) >>> 0) / 4294967296;
    };
  }

  // ------------------------------------------------------------------ //
  //  COORDINATE HELPERS
  // ------------------------------------------------------------------ //
  function worldToCanvas(wx, wy) {
    const c = SIM.canvas;
    return {
      cx: wx * SIM.zoom + c.width / 2 + SIM.panX,
      cy: wy * SIM.zoom + c.height / 2 + SIM.panY,
    };
  }

  // ------------------------------------------------------------------ //
  //  RENDER
  // ------------------------------------------------------------------ //
  function render() {
    const canvas = SIM.canvas;
    const ctx = SIM.ctx;
    if (!canvas || !ctx) return;

    const wrap = document.getElementById('sim-canvas-wrap');
    if (wrap) {
      canvas.width = wrap.clientWidth || 800;
      canvas.height = wrap.clientHeight || 500;
    }

    ctx.clearRect(0, 0, canvas.width, canvas.height);
    ctx.fillStyle = '#080d1a';
    ctx.fillRect(0, 0, canvas.width, canvas.height);

    drawGrid(ctx, canvas);
    drawOrigin(ctx, canvas);

    if (!SIM.layout.length) return;

    if (SIM.paths.length) drawPaths(ctx, SIM.paths);

    const count = SIM.isAnimating ? SIM.stepIndex : SIM.layout.length;
    for (let i = 0; i < count; i++) drawPiece(ctx, SIM.layout[i], i);

    const statsEl = document.getElementById('sim-piece-stats');
    if (statsEl) statsEl.textContent = count + ' / ' + SIM.layout.length + ' pieces';
  }

  function drawGrid(ctx, canvas) {
    const step = 20 * SIM.zoom;
    if (step < 4) return;
    const ox = (canvas.width / 2 + SIM.panX) % step;
    const oy = (canvas.height / 2 + SIM.panY) % step;
    ctx.strokeStyle = 'rgba(255,255,255,0.04)';
    ctx.lineWidth = 1;
    ctx.beginPath();
    for (let x = ox; x < canvas.width; x += step) { ctx.moveTo(x, 0); ctx.lineTo(x, canvas.height); }
    for (let y = oy; y < canvas.height; y += step) { ctx.moveTo(0, y); ctx.lineTo(canvas.width, y); }
    ctx.stroke();
  }

  function drawOrigin(ctx, canvas) {
    const o = worldToCanvas(0, 0);
    ctx.strokeStyle = 'rgba(255,200,59,0.4)';
    ctx.lineWidth = 1.5;
    ctx.setLineDash([4, 4]);
    ctx.beginPath();
    ctx.moveTo(o.cx - 12, o.cy); ctx.lineTo(o.cx + 12, o.cy);
    ctx.moveTo(o.cx, o.cy - 12); ctx.lineTo(o.cx, o.cy + 12);
    ctx.stroke();
    ctx.setLineDash([]);
    ctx.fillStyle = 'rgba(255,200,59,0.9)';
    ctx.beginPath();
    ctx.arc(o.cx, o.cy, 3.5, 0, Math.PI * 2);
    ctx.fill();
  }

  function drawPaths(ctx, paths) {
    const colHex = (window.PWG_getBlockColorHex && window.PWG_getBlockColorHex(SIM.pathBlock)) || '#B4823C';
    ctx.strokeStyle = colHex;
    const widthVal = SIM.pathWidth || parseInt((document.getElementById('sim-path-width') || {}).value) || 2;
    ctx.lineWidth = Math.max(1, SIM.zoom * widthVal);
    ctx.setLineDash([]);
    paths.forEach(function (edge) {
      const a = worldToCanvas(edge.ax, edge.ay);
      const b = worldToCanvas(edge.bx, edge.by);
      ctx.beginPath();
      ctx.moveTo(a.cx, a.cy);
      ctx.lineTo(b.cx, a.cy);
      ctx.lineTo(b.cx, b.cy);
      ctx.stroke();
    });
  }

  function drawPiece(ctx, piece, idx) {
    const color = pieceColor(idx);
    const p = worldToCanvas(piece.x, piece.y);
    const w = piece.w * SIM.zoom;
    const d = piece.d * SIM.zoom;

    ctx.shadowColor = color;
    ctx.shadowBlur = 8;
    ctx.globalAlpha = 0.22;
    ctx.fillStyle = color;
    ctx.fillRect(p.cx, p.cy, w, d);
    ctx.globalAlpha = 1.0;
    ctx.strokeStyle = color;
    ctx.lineWidth = 1.5;
    ctx.strokeRect(p.cx, p.cy, w, d);
    ctx.shadowBlur = 0;

    if (w > 24) {
      ctx.fillStyle = color;
      ctx.font = Math.max(8, Math.min(11, SIM.zoom * 10)) + 'px JetBrains Mono, monospace';
      ctx.textAlign = 'center';
      ctx.textBaseline = 'middle';
      const parts = piece.id.split(':');
      const path = parts[parts.length - 1].split('/');
      const shortId = path[path.length - 1];
      ctx.fillText(shortId.length > 14 ? shortId.slice(0, 13) + '…' : shortId, p.cx + w / 2, p.cy + d / 2);
    }

    if (SIM.mode === 'jigsaw' && piece.sockets && document.getElementById('sim-jigsaw-sockets') && document.getElementById('sim-jigsaw-sockets').checked) {
      drawSockets(ctx, p, w, d, piece.sockets, color);
    }

    if (piece.label) {
      ctx.fillStyle = 'rgba(0,0,0,0.75)';
      ctx.fillRect(p.cx + 3, p.cy + 3, Math.min(w - 6, 72), 13);
      ctx.fillStyle = color;
      ctx.font = '9px Outfit, sans-serif';
      ctx.textAlign = 'left';
      ctx.textBaseline = 'top';
      ctx.fillText(piece.label, p.cx + 5, p.cy + 4);
      ctx.textAlign = 'center'; ctx.textBaseline = 'middle';
    }
  }

  function drawSockets(ctx, canvasPos, w, d, sockets, color) {
    const positions = {
      north: { x: canvasPos.cx + w / 2, y: canvasPos.cy },
      south: { x: canvasPos.cx + w / 2, y: canvasPos.cy + d },
      east:  { x: canvasPos.cx + w,     y: canvasPos.cy + d / 2 },
      west:  { x: canvasPos.cx,         y: canvasPos.cy + d / 2 },
    };
    const arrows = { north: '↑', south: '↓', east: '→', west: '←' };
    sockets.forEach(function (s) {
      const pos = positions[s];
      if (!pos) return;
      ctx.strokeStyle = color;
      ctx.fillStyle = '#0a0f1e';
      ctx.lineWidth = 2;
      ctx.beginPath();
      ctx.arc(pos.x, pos.y, 5, 0, Math.PI * 2);
      ctx.fill();
      ctx.stroke();
      ctx.fillStyle = color;
      ctx.font = '9px sans-serif';
      ctx.textAlign = 'center'; ctx.textBaseline = 'middle';
      ctx.fillText(arrows[s] || '', pos.x, pos.y);
    });
  }

  // ------------------------------------------------------------------ //
  //  AABB COLLISION
  // ------------------------------------------------------------------ //
  function aabbOverlaps(a, b) {
    return !(a.x + a.w <= b.x || b.x + b.w <= a.x || a.y + a.d <= b.y || b.y + b.d <= a.y);
  }

  function hasCollision(placed, candidate) {
    for (var i = 0; i < placed.length; i++) {
      if (aabbOverlaps(placed[i], candidate)) return true;
    }
    return false;
  }

  function weightedSelect(pieces, rng) {
    if (!pieces.length) return null;
    var total = pieces.reduce(function (s, p) { return s + (p.weight || 1); }, 0);
    var r = rng() * total;
    for (var i = 0; i < pieces.length; i++) {
      r -= (pieces[i].weight || 1);
      if (r <= 0) return pieces[i];
    }
    return pieces[pieces.length - 1];
  }

  // ------------------------------------------------------------------ //
  //  MODE A — VILLAGE GENERATOR
  // ------------------------------------------------------------------ //
  function generateVillage(seed, pieces, options) {
    var rng = makeRng(seed);
    var layout = [];
    var paths = [];
    if (!pieces.length) return { layout: layout, paths: paths };

    var radius = options.randomArea
      ? options.minRadius + rng() * (options.maxRadius - options.minRadius)
      : options.radius;

    var centerDef = pieces.find(function (p) { return p.id === options.centerPieceId; }) || pieces[0];
    var center = { id: centerDef.id, w: centerDef.w, d: centerDef.d, x: -centerDef.w / 2, y: -centerDef.d / 2, label: 'CENTER' };
    layout.push(center);

    var candidates = pieces.filter(function (p) { return p.id !== centerDef.id; });
    if (!candidates.length) candidates = pieces.slice();

    var usageCounts = {};
    var maxAttempts = 300;
    var targetCount = Math.max(3, Math.floor(radius / 16));

    for (var attempt = 0; attempt < maxAttempts && layout.length <= targetCount; attempt++) {
      var angle = rng() * Math.PI * 2;
      var dist = radius * 0.25 + rng() * radius * 0.75;
      var piece = weightedSelect(candidates, rng);
      if (!piece) continue;

      var used = usageCounts[piece.id] || 0;
      if (piece.maxCount > 0 && used >= piece.maxCount) continue;

      var px = Math.cos(angle) * dist - piece.w / 2;
      var py = Math.sin(angle) * dist - piece.d / 2;
      var candidate = { id: piece.id, w: piece.w, d: piece.d, x: px, y: py, placement: piece.placement };

      if (!hasCollision(layout, candidate)) {
        layout.push(candidate);
        usageCounts[piece.id] = used + 1;

        if (options.pathEnabled) {
          var connect = options.pathPlacement === 'both'
            || options.pathPlacement === 'random'
            || (options.pathPlacement === 'side' && piece.placement !== 'path_terminal')
            || (options.pathPlacement === 'terminal' && piece.placement === 'path_terminal');
          if (connect) {
            paths.push({ ax: 0, ay: 0, bx: px + piece.w / 2, by: py + piece.d / 2 });
          }
        }
      }
    }

    return { layout: layout, paths: paths };
  }

  // ------------------------------------------------------------------ //
  //  MODE B — JIGSAW ASSEMBLER
  // ------------------------------------------------------------------ //
  function generateJigsaw(seed, pieces, options) {
    var rng = makeRng(seed);
    var layout = [];
    if (!pieces.length) return { layout: layout, paths: [] };

    var rootDef = pieces.find(function (p) { return p.id === options.rootPieceId; }) || pieces[0];
    var root = Object.assign({}, rootDef, { x: 0, y: 0, depth: 0, label: 'ROOT' });
    layout.push(root);

    var DIRS = [
      { side: 'north', opp: 'south', dx: 0, dy: -1 },
      { side: 'south', opp: 'north', dx: 0, dy: 1 },
      { side: 'east',  opp: 'west',  dx: 1, dy: 0 },
      { side: 'west',  opp: 'east',  dx: -1, dy: 0 },
    ];

    var queue = [root];
    var qi = 0;

    while (qi < queue.length) {
      var current = queue[qi++];
      if (current.depth >= options.depth) continue;

      var socketList = current.sockets || ['north', 'south', 'east', 'west'];
      for (var si = 0; si < socketList.length; si++) {
        var side = socketList[si];
        var dir = null;
        for (var di = 0; di < DIRS.length; di++) { if (DIRS[di].side === side) { dir = DIRS[di]; break; } }
        if (!dir) continue;

        var compatible = pieces.filter(function (p) { return p.sockets && p.sockets.indexOf(dir.opp) !== -1; });
        if (!compatible.length) compatible = pieces;
        if (!compatible.length) continue;

        var picked = compatible[Math.floor(rng() * compatible.length)];
        var nx = current.x + (dir.dx > 0 ? current.w : dir.dx < 0 ? -picked.w : 0);
        var ny = current.y + (dir.dy > 0 ? current.d : dir.dy < 0 ? -picked.d : 0);
        var candidate = Object.assign({}, picked, { x: nx, y: ny, depth: current.depth + 1 });

        if (!options.aabbCheck || !hasCollision(layout, candidate)) {
          layout.push(candidate);
          queue.push(candidate);
        }
      }
    }

    return { layout: layout, paths: [] };
  }

  // ------------------------------------------------------------------ //
  //  MODE C — BRANCHING DUNGEON
  // ------------------------------------------------------------------ //
  function generateDungeon(seed, options) {
    var rng = makeRng(seed);
    var layout = [];

    var DIRS = [
      { dx: 30, dy: 0 }, { dx: -30, dy: 0 },
      { dx: 0, dy: 30 }, { dx: 0, dy: -30 },
    ];

    function placeRoom(x, y, depth) {
      if (depth > options.maxDepth || layout.length >= options.maxRooms) return;
      var isBoss = depth === options.maxDepth && options.bossAtEnd;
      var w = isBoss ? 26 : 12 + Math.floor(rng() * 12);
      var d = isBoss ? 22 : 10 + Math.floor(rng() * 14);
      var label = depth === 0 ? 'ENTRANCE' : isBoss ? '☠ BOSS' : 'Room D' + depth;
      var room = {
        id: isBoss ? 'boss_chamber' : 'room_' + depth,
        x: x - w / 2, y: y - d / 2, w: w, d: d,
        label: label, depth: depth,
      };
      if (hasCollision(layout, room)) return;
      layout.push(room);
      if (isBoss) return;

      var dirs = DIRS.slice().sort(function () { return rng() - 0.5; });
      var branches = 0;
      for (var i = 0; i < dirs.length; i++) {
        if (branches >= options.branchFactor) break;
        if (rng() < 0.7) {
          placeRoom(x + dirs[i].dx, y + dirs[i].dy, depth + 1);
          branches++;
        }
      }
    }

    placeRoom(0, 0, 0);
    return { layout: layout, paths: [] };
  }

  // ------------------------------------------------------------------ //
  //  SIMULATE (INSTANT)
  // ------------------------------------------------------------------ //
  function simulate() {
    stopAnimation();
    if (!SIM.pieces.length && SIM.mode !== 'dungeon') { setStatus('Add at least one piece to the pool first.', 'error'); return; }

    var seed = parseInt(document.getElementById('sim-seed') && document.getElementById('sim-seed').value) || 42;
    SIM.seed = seed;
    setStatus('Simulating…', '');

    if (SIM.mode === 'village') {
      var pathBlockEl = document.getElementById('sim-path-block');
      var pathBlockVal = (pathBlockEl && pathBlockEl.value && pathBlockEl.value.trim()) ? pathBlockEl.value.trim() : 'minecraft:dirt_path';
      var pathWidthVal = parseInt((document.getElementById('sim-path-width') || {}).value) || 2;
      SIM.pathBlock = pathBlockVal;
      SIM.pathWidth = pathWidthVal;

      var opts = {
        centerPieceId: (document.getElementById('sim-village-center') || {}).value || '',
        radius: parseInt((document.getElementById('sim-village-radius') || {}).value) || 80,
        randomArea: (document.getElementById('sim-village-area-mode') || {}).value === 'random',
        minRadius: parseInt((document.getElementById('sim-village-min-radius') || {}).value) || 40,
        maxRadius: parseInt((document.getElementById('sim-village-max-radius') || {}).value) || 120,
        pathEnabled: !!(document.getElementById('sim-village-path-enabled') || {}).checked,
        pathPlacement: (document.getElementById('sim-path-placement') || {}).value || 'both',
        pathBlock: pathBlockVal,
        pathWidth: pathWidthVal,
      };
      var res = generateVillage(seed, SIM.pieces, opts);
      SIM.layout = res.layout; SIM.paths = res.paths;

    } else if (SIM.mode === 'jigsaw') {
      var opts2 = {
        rootPieceId: (document.getElementById('sim-jigsaw-root') || {}).value || '',
        depth: parseInt((document.getElementById('sim-jigsaw-depth') || {}).value) || 4,
        aabbCheck: !!(document.getElementById('sim-jigsaw-aabb') || {}).checked,
      };
      var res2 = generateJigsaw(seed, SIM.pieces, opts2);
      SIM.layout = res2.layout; SIM.paths = res2.paths;

    } else if (SIM.mode === 'dungeon') {
      var opts3 = {
        maxRooms: parseInt((document.getElementById('sim-dungeon-rooms') || {}).value) || 12,
        branchFactor: parseInt((document.getElementById('sim-dungeon-branch') || {}).value) || 2,
        maxDepth: parseInt((document.getElementById('sim-dungeon-depth') || {}).value) || 5,
        bossAtEnd: !!(document.getElementById('sim-dungeon-boss') || {}).checked,
      };
      var res3 = generateDungeon(seed, opts3);
      SIM.layout = res3.layout; SIM.paths = res3.paths;
    }

    var overlay = document.getElementById('sim-canvas-overlay');
    if (overlay) overlay.classList.add('hidden');
    fitView(); render();
    setStatus('✅ Layout generated — ' + SIM.layout.length + ' pieces, seed ' + seed + '.', 'success');
  }

  function fitView() {
    if (!SIM.layout.length || !SIM.canvas) return;
    var minX = Infinity, minY = Infinity, maxX = -Infinity, maxY = -Infinity;
    SIM.layout.forEach(function (p) {
      minX = Math.min(minX, p.x); minY = Math.min(minY, p.y);
      maxX = Math.max(maxX, p.x + p.w); maxY = Math.max(maxY, p.y + p.d);
    });
    var pw = maxX - minX, ph = maxY - minY;
    if (pw === 0 || ph === 0) return;
    var cw = SIM.canvas.width || 800, ch = SIM.canvas.height || 500;
    SIM.zoom = Math.min(cw / (pw + 60), ch / (ph + 60), 6);
    SIM.panX = -((minX + pw / 2) * SIM.zoom);
    SIM.panY = -((minY + ph / 2) * SIM.zoom);
    updateZoomLabel();
  }

  function updateZoomLabel() {
    var el = document.getElementById('sim-zoom-label');
    if (el) el.textContent = Math.round(SIM.zoom * 100) + '%';
  }

  // ------------------------------------------------------------------ //
  //  STEP ANIMATION
  // ------------------------------------------------------------------ //
  function startStepAnimation() {
    if (!SIM.layout.length) { setStatus('Simulate first!', 'error'); return; }
    if (SIM.isAnimating) { stopAnimation(); return; }
    SIM.isAnimating = true;
    SIM.stepIndex = 0;
    var btn = document.getElementById('sim-btn-step');
    if (btn) btn.textContent = '⏸ Pause';

    function tick() {
      if (!SIM.isAnimating) return;
      SIM.stepIndex = Math.min(SIM.stepIndex + 1, SIM.layout.length);
      render();
      setStatus('Placing piece ' + SIM.stepIndex + ' / ' + SIM.layout.length + '…', '');
      if (SIM.stepIndex < SIM.layout.length) {
        SIM.animTimer = setTimeout(tick, 400);
      } else {
        SIM.isAnimating = false;
        if (btn) btn.textContent = '⏭ Step';
        setStatus('✅ Animation complete — ' + SIM.layout.length + ' pieces placed.', 'success');
      }
    }
    tick();
  }

  function stopAnimation() {
    SIM.isAnimating = false;
    if (SIM.animTimer) clearTimeout(SIM.animTimer);
    SIM.stepIndex = SIM.layout.length;
    var btn = document.getElementById('sim-btn-step');
    if (btn) btn.textContent = '⏭ Step';
    render();
  }

  // ------------------------------------------------------------------ //
  //  PIECE MANAGEMENT
  // ------------------------------------------------------------------ //
  function addPiece() {
    var id = ((document.getElementById('sim-piece-id') || {}).value || '').trim();
    if (!id) { setStatus('Enter a structure ID.', 'error'); return; }
    var w = parseInt((document.getElementById('sim-piece-w') || {}).value) || 16;
    var d = parseInt((document.getElementById('sim-piece-d') || {}).value) || 16;
    var weight = parseInt((document.getElementById('sim-piece-weight') || {}).value) || 1;
    var maxCount = parseInt((document.getElementById('sim-piece-max') || {}).value) || 0;
    var placement = (document.getElementById('sim-piece-placement') || {}).value || 'along_path';
    var sockets = SIM.mode === 'jigsaw'
      ? Array.from(document.querySelectorAll('.sim-socket:checked')).map(function (cb) { return cb.value; })
      : null;
    var socketType = (document.getElementById('sim-piece-socket-type') || {}).value || 'corridor_joint';

    SIM.pieces.push({ id: id, w: w, d: d, weight: weight, maxCount: maxCount, placement: placement, sockets: sockets, socketType: socketType });
    renderPieceList();
    setStatus('Added: ' + id, 'success');
    saveState();
  }

  function removePiece(idx) {
    SIM.pieces.splice(idx, 1);
    renderPieceList();
    saveState();
  }

  function renderPieceList() {
    var list = document.getElementById('sim-piece-list');
    var countEl = document.getElementById('sim-piece-count');
    if (!list) return;
    if (countEl) countEl.textContent = SIM.pieces.length + ' piece' + (SIM.pieces.length !== 1 ? 's' : '');
    if (!SIM.pieces.length) {
      list.innerHTML = '<div style="color:var(--text-dim);font-size:0.75rem;text-align:center;padding:10px;">No pieces yet</div>';
      return;
    }
    list.innerHTML = SIM.pieces.map(function (p, i) {
      return '<div class="sim-piece-card">'
        + '<div class="sim-piece-card-label" title="' + p.id + '">' + p.id + '</div>'
        + '<div class="sim-piece-card-meta">' + p.w + 'x' + p.d + ' w:' + p.weight + '</div>'
        + '<button class="sim-piece-card-remove" data-idx="' + i + '">✕</button>'
        + '</div>';
    }).join('');
    list.querySelectorAll('.sim-piece-card-remove').forEach(function (btn) {
      btn.addEventListener('click', function () { removePiece(parseInt(btn.dataset.idx)); });
    });
  }

  // ------------------------------------------------------------------ //
  //  EXPORT
  // ------------------------------------------------------------------ //
  function downloadJSON(obj, filename) {
    var blob = new Blob([JSON.stringify(obj, null, 2)], { type: 'application/json' });
    var url = URL.createObjectURL(blob);
    var a = document.createElement('a');
    a.href = url; a.download = filename; a.click();
    URL.revokeObjectURL(url);
  }

  function exportDatapackJSON() {
    if (!SIM.pieces.length) { setStatus('Add pieces first.', 'error'); return; }
    var pool = {
      fallback: 'tpirateswg:empty',
      elements: SIM.pieces.map(function (p) {
        return {
          weight: p.weight,
          element: {
            element_type: 'minecraft:single_pool_element',
            location: p.id,
            processors: 'minecraft:empty',
            projection: 'rigid',
          },
        };
      }),
    };
    downloadJSON(pool, 'tpirateswg_simulator_pool.json');
    setStatus('✅ Datapack template_pool JSON downloaded.', 'success');
  }

  function exportModConfig() {
    if (!SIM.pieces.length) { setStatus('Add pieces first.', 'error'); return; }
    var config = {
      _comment: 'Paste into the "structures" array in your tpirateswg biome JSON.',
      structures: SIM.pieces.map(function (p) {
        return { source: 'modded', name: p.id, placement: 'island_surface', zone: 'center', enableZone: true, weight: p.weight };
      }),
    };
    downloadJSON(config, 'tpirateswg_biome_structures.json');
    setStatus('✅ Mod config JSON downloaded.', 'success');
  }

  function savePreset() {
    var preset = {
      version: 1,
      mode: SIM.mode,
      seed: SIM.seed,
      pieces: SIM.pieces,
      pathBlock: (document.getElementById('sim-path-block') || {}).value || 'minecraft:dirt_path',
      pathWidth: parseInt((document.getElementById('sim-path-width') || {}).value) || 2,
      savedAt: new Date().toISOString()
    };
    try { localStorage.setItem('tpwg_sim_state', JSON.stringify(preset)); } catch (e) {}
    downloadJSON(preset, 'tpwg_sim_preset_' + SIM.mode + '_' + SIM.seed + '.json');
    setStatus('✅ Preset saved and downloaded.', 'success');
  }

  function saveState() {
    try {
      localStorage.setItem('tpwg_sim_state', JSON.stringify({
        version: 1,
        mode: SIM.mode,
        seed: SIM.seed,
        pieces: SIM.pieces,
        pathBlock: (document.getElementById('sim-path-block') || {}).value || 'minecraft:dirt_path',
        pathWidth: parseInt((document.getElementById('sim-path-width') || {}).value) || 2,
      }));
    } catch (e) {}
  }

  function loadState() {
    try {
      var raw = localStorage.getItem('tpwg_sim_state');
      if (!raw) return;
      var preset = JSON.parse(raw);
      if (preset.pieces) SIM.pieces = preset.pieces;
      if (preset.seed) { SIM.seed = preset.seed; var seedEl = document.getElementById('sim-seed'); if (seedEl) seedEl.value = preset.seed; }
      if (preset.pathBlock) {
        var pb = document.getElementById('sim-path-block');
        if (pb) { pb.value = preset.pathBlock; SIM.pathBlock = preset.pathBlock; }
      }
      if (preset.pathWidth) {
        var pw = document.getElementById('sim-path-width');
        if (pw) { pw.value = preset.pathWidth; SIM.pathWidth = preset.pathWidth; }
      }
      if (preset.mode) switchMode(preset.mode);
    } catch (e) {}
  }

  function loadPresetFile(file) {
    var reader = new FileReader();
    reader.onload = function (e) {
      try {
        var preset = JSON.parse(e.target.result);
        if (preset.pieces) SIM.pieces = preset.pieces;
        if (preset.seed) { SIM.seed = preset.seed; var seedEl = document.getElementById('sim-seed'); if (seedEl) seedEl.value = preset.seed; }
        if (preset.pathBlock) {
          var pb = document.getElementById('sim-path-block');
          if (pb) { pb.value = preset.pathBlock; SIM.pathBlock = preset.pathBlock; pb.dispatchEvent(new Event('input')); }
        }
        if (preset.pathWidth) {
          var pw = document.getElementById('sim-path-width');
          if (pw) { pw.value = preset.pathWidth; SIM.pathWidth = preset.pathWidth; pw.dispatchEvent(new Event('input')); }
        }
        if (preset.mode) switchMode(preset.mode);
        renderPieceList();
        setStatus('✅ Preset loaded.', 'success');
      } catch (err) { setStatus('❌ Invalid preset file.', 'error'); }
    };
    reader.readAsText(file);
  }

  // ------------------------------------------------------------------ //
  //  POOL BROWSER
  // ------------------------------------------------------------------ //
  async function loadPoolCatalog() {
    var btn = document.getElementById('sim-btn-load-pools');
    var catalog = document.getElementById('sim-pool-catalog');
    if (btn) { btn.disabled = true; btn.textContent = '⏳ Loading…'; }
    if (catalog) catalog.innerHTML = '<div class="sim-browser-empty">Loading…</div>';
    try {
      var res = await fetch(SIM_API + '/api/structures/pools/detail');
      if (!res.ok) throw new Error('HTTP ' + res.status);
      SIM.poolCatalog = await res.json();
      var allPoolIds = [];
      Object.values(SIM.poolCatalog).forEach(function (m) {
        if (Array.isArray(m.pools)) allPoolIds.push.apply(allPoolIds, m.pools);
      });
      window._PWG_CATALOG_POOLS = allPoolIds;
      if (window.PWG_refreshAllDropdowns) window.PWG_refreshAllDropdowns();
      renderPoolCatalog('');
      setStatus('✅ Pool catalog loaded.', 'success');
    } catch (e) {
      setStatus('⚠️ Could not connect — showing offline catalog.', '');
      renderPoolCatalog('');
    } finally {
      if (btn) { btn.disabled = false; btn.textContent = '⚡ Load from Live Game'; }
    }
  }

  function renderPoolCatalog(filter) {
    var catalog = document.getElementById('sim-pool-catalog');
    if (!catalog) return;
    var mods = Object.values(SIM.poolCatalog);
    if (!mods.length) {
      catalog.innerHTML = '<div class="sim-browser-empty">No data. Click "Load from Live Game".</div>';
      return;
    }
    var fl = filter.toLowerCase();
    var filtered = !filter ? mods : mods.filter(function (m) {
      return (m.displayName || m.namespace || '').toLowerCase().includes(fl) ||
        (m.pools || []).some(function (p) { return p.toLowerCase().includes(fl); });
    });

    catalog.innerHTML = filtered.map(function (m) {
      var pools = (m.pools || []).filter(function (p) { return !filter || p.toLowerCase().includes(fl); });
      var ns = m.namespace || 'unknown';
      var badge = m.live ? '<span class="sim-mod-live-badge">● LIVE</span>' : '<span class="sim-mod-offline-badge">OFFLINE</span>';
      return '<div class="sim-mod-group">'
        + '<div class="sim-mod-group-header" data-ns="' + ns + '">'
        + '<span>📦 ' + (m.displayName || ns) + ' <small style="opacity:0.4;font-family:monospace;font-size:0.68rem;">' + ns + '</small></span>'
        + '<div style="display:flex;align-items:center;gap:8px;"><span style="font-size:0.68rem;opacity:0.5;">' + pools.length + ' pools</span>' + badge + '</div>'
        + '</div>'
        + '<div class="sim-mod-pool-list" id="sim-pool-list-' + ns + '" style="display:none;">'
        + pools.slice(0, 60).map(function (pid) {
            return '<div class="sim-pool-entry">'
              + '<span class="sim-pool-entry-id">' + pid + '</span>'
              + '<button class="sim-pool-import-btn" data-pool="' + pid + '">+ Import</button>'
              + '</div>';
          }).join('')
        + (pools.length > 60 ? '<div class="sim-browser-empty">…and ' + (pools.length - 60) + ' more</div>' : '')
        + '</div></div>';
    }).join('');

    catalog.querySelectorAll('.sim-mod-group-header').forEach(function (h) {
      h.addEventListener('click', function () {
        var list = document.getElementById('sim-pool-list-' + h.dataset.ns);
        if (list) list.style.display = list.style.display === 'none' ? 'flex' : 'none';
      });
    });
    catalog.querySelectorAll('.sim-pool-import-btn').forEach(function (btn) {
      btn.addEventListener('click', function (e) {
        e.stopPropagation();
        importPoolPiece(btn.dataset.pool);
      });
    });
  }

  function importPoolPiece(poolId) {
    var w = poolId.includes('corridor') ? 10 : poolId.includes('boss') ? 24 : 16;
    var d = poolId.includes('corridor') ? 6 : poolId.includes('boss') ? 20 : 16;
    SIM.pieces.push({ id: poolId, w: w, d: d, weight: 1, maxCount: 0, placement: 'along_path', sockets: ['north', 'south'], socketType: 'corridor_joint' });
    renderPieceList();
    setStatus('✅ Imported: ' + poolId, 'success');
    saveState();
    var pl = document.getElementById('sim-piece-list');
    if (pl) pl.scrollIntoView({ behavior: 'smooth', block: 'nearest' });
  }

  // ------------------------------------------------------------------ //
  //  MODE SWITCHING & HELPERS
  // ------------------------------------------------------------------ //
  function switchMode(mode) {
    SIM.mode = mode;
    document.querySelectorAll('.sim-mode-tab').forEach(function (t) {
      t.classList.toggle('active', t.dataset.simMode === mode);
    });
    document.querySelectorAll('.sim-mode-panel').forEach(function (p) { p.style.display = 'none'; });
    var panel = document.getElementById('sim-panel-' + mode);
    if (panel) panel.style.display = '';
    var sg = document.getElementById('sim-piece-sockets-group');
    var pg = document.getElementById('sim-piece-placement-group');
    if (sg) sg.style.display = mode === 'jigsaw' ? '' : 'none';
    if (pg) pg.style.display = mode === 'jigsaw' ? 'none' : '';
    saveState();
  }

  function setStatus(msg, type) {
    var el = document.getElementById('sim-status-text');
    if (!el) return;
    el.textContent = msg;
    el.className = 'sim-status-text' + (type ? ' ' + type : '');
  }

  // ------------------------------------------------------------------ //
  //  EVENT WIRING
  // ------------------------------------------------------------------ //
  function wireEvents() {
    // Mode tabs
    document.querySelectorAll('.sim-mode-tab').forEach(function (tab) {
      tab.addEventListener('click', function () { switchMode(tab.dataset.simMode); });
    });

    // Section collapse
    var simHeader = document.getElementById('sim-toggle-header');
    var simBody = document.getElementById('sim-body');
    var simCollapseBtn = document.getElementById('sim-collapse-btn');
    if (simHeader) {
      simHeader.addEventListener('click', function () {
        if (!simBody) return;
        var hidden = simBody.classList.toggle('hidden');
        if (simCollapseBtn) simCollapseBtn.classList.toggle('collapsed', hidden);
      });
    }

    // Browser collapse
    var bHeader = document.getElementById('sim-browser-toggle');
    var bBody = document.getElementById('sim-pool-browser-body');
    var bBtn = document.getElementById('sim-browser-collapse-btn');
    if (bHeader) bHeader.addEventListener('click', function () {
      if (!bBody) return;
      var hidden = bBody.classList.toggle('hidden');
      if (bBtn) bBtn.classList.toggle('collapsed', hidden);
    });

    // Playback
    var simBtn = document.getElementById('sim-btn-simulate');
    if (simBtn) simBtn.addEventListener('click', simulate);

    var stepBtn = document.getElementById('sim-btn-step');
    if (stepBtn) stepBtn.addEventListener('click', startStepAnimation);

    var resetBtn = document.getElementById('sim-btn-reset');
    if (resetBtn) resetBtn.addEventListener('click', function () {
      stopAnimation();
      SIM.layout = []; SIM.paths = []; SIM.stepIndex = 0;
      render();
      var ov = document.getElementById('sim-canvas-overlay');
      if (ov) ov.classList.remove('hidden');
      setStatus('Canvas cleared.', '');
    });

    var randBtn = document.getElementById('sim-btn-randomize-seed');
    if (randBtn) randBtn.addEventListener('click', function () {
      var el = document.getElementById('sim-seed');
      if (el) el.value = Math.floor(Math.random() * 999999999);
    });

    // Zoom
    var ziBtn = document.getElementById('sim-btn-zoom-in');
    if (ziBtn) ziBtn.addEventListener('click', function () { SIM.zoom = Math.min(SIM.zoom * 1.25, 10); updateZoomLabel(); render(); });
    var zoBtn = document.getElementById('sim-btn-zoom-out');
    if (zoBtn) zoBtn.addEventListener('click', function () { SIM.zoom = Math.max(SIM.zoom / 1.25, 0.05); updateZoomLabel(); render(); });
    var zfBtn = document.getElementById('sim-btn-zoom-fit');
    if (zfBtn) zfBtn.addEventListener('click', function () { fitView(); render(); });

    // Canvas pan/zoom
    var wrap = document.getElementById('sim-canvas-wrap');
    if (wrap) {
      wrap.addEventListener('wheel', function (e) {
        e.preventDefault();
        SIM.zoom = Math.max(0.05, Math.min(10, SIM.zoom * (e.deltaY < 0 ? 1.12 : 0.89)));
        updateZoomLabel(); render();
      }, { passive: false });

      wrap.addEventListener('mousedown', function (e) {
        SIM.isDragging = true;
        SIM.dragStartX = e.clientX - SIM.panX;
        SIM.dragStartY = e.clientY - SIM.panY;
      });
      window.addEventListener('mousemove', function (e) {
        if (!SIM.isDragging) return;
        SIM.panX = e.clientX - SIM.dragStartX;
        SIM.panY = e.clientY - SIM.dragStartY;
        render();
      });
      window.addEventListener('mouseup', function () { SIM.isDragging = false; });
    }

    // Add piece
    var addBtn = document.getElementById('sim-btn-add-piece');
    if (addBtn) addBtn.addEventListener('click', addPiece);

    // Village area mode
    var areaMode = document.getElementById('sim-village-area-mode');
    if (areaMode) areaMode.addEventListener('change', function (e) {
      var f = document.getElementById('sim-village-fixed-area');
      var r = document.getElementById('sim-village-random-area');
      if (f) f.style.display = e.target.value === 'fixed' ? '' : 'none';
      if (r) r.style.display = e.target.value === 'random' ? '' : 'none';
    });

    // Path toggle
    var pathChk = document.getElementById('sim-village-path-enabled');
    if (pathChk) pathChk.addEventListener('change', function (e) {
      var po = document.getElementById('sim-path-options');
      if (po) po.style.display = e.target.checked ? '' : 'none';
    });

    // Range slider labels
    [
      ['sim-village-radius','sim-radius-val'],
      ['sim-village-min-radius','sim-min-radius-val'],
      ['sim-village-max-radius','sim-max-radius-val'],
      ['sim-path-width','sim-path-width-val'],
      ['sim-jigsaw-depth','sim-jigsaw-depth-val'],
      ['sim-dungeon-rooms','sim-dungeon-rooms-val'],
      ['sim-dungeon-branch','sim-dungeon-branch-val'],
      ['sim-dungeon-depth','sim-dungeon-depth-val'],
      ['sim-piece-w','sim-pw-val'],
      ['sim-piece-d','sim-pd-val'],
      ['sim-piece-weight','sim-pweight-val'],
      ['sim-piece-max','sim-pmax-val'],
    ].forEach(function (pair) {
      var inp = document.getElementById(pair[0]);
      var lbl = document.getElementById(pair[1]);
      if (inp && lbl) inp.addEventListener('input', function () {
        lbl.textContent = (inp.value === '0' && pair[1] === 'sim-pmax-val') ? '∞' : inp.value;
      });
    });

    // Export
    var edBtn = document.getElementById('sim-btn-export-datapack');
    if (edBtn) edBtn.addEventListener('click', exportDatapackJSON);
    var emBtn = document.getElementById('sim-btn-export-modconfig');
    if (emBtn) emBtn.addEventListener('click', exportModConfig);
    var spBtn = document.getElementById('sim-btn-save-preset');
    if (spBtn) spBtn.addEventListener('click', savePreset);
    var lpBtn = document.getElementById('sim-btn-load-preset');
    if (lpBtn) lpBtn.addEventListener('click', function () {
      var fi = document.getElementById('sim-preset-file-input');
      if (fi) fi.click();
    });
    var fi = document.getElementById('sim-preset-file-input');
    if (fi) fi.addEventListener('change', function (e) { if (e.target.files[0]) loadPresetFile(e.target.files[0]); });

    // Pool browser
    var lp = document.getElementById('sim-btn-load-pools');
    if (lp) lp.addEventListener('click', loadPoolCatalog);
    var bs = document.getElementById('sim-browser-search');
    if (bs) bs.addEventListener('input', function (e) { renderPoolCatalog(e.target.value); });

    // Searchable dropdown bindings for Simulator
    if (typeof window.bindSearchableDropdown === 'function') {
      window.bindSearchableDropdown('sim-piece-id', 'sim-piece-select', window.PWG_getAllStructures, {
        placeholder: '📦 Select in-game structure or .nbt piece...',
        isMulti: false,
        onSelect: function (val) {
          if (!val) return;
          if (val.includes('corridor') || val.includes('hallway')) {
            var w = document.getElementById('sim-piece-w'); if (w) { w.value = 10; w.dispatchEvent(new Event('input')); }
            var d = document.getElementById('sim-piece-d'); if (d) { d.value = 6; d.dispatchEvent(new Event('input')); }
          } else if (val.includes('boss') || val.includes('temple') || val.includes('mansion') || val.includes('citadel')) {
            var w2 = document.getElementById('sim-piece-w'); if (w2) { w2.value = 28; w2.dispatchEvent(new Event('input')); }
            var d2 = document.getElementById('sim-piece-d'); if (d2) { d2.value = 24; d2.dispatchEvent(new Event('input')); }
          } else if (val.includes('house') || val.includes('butcher') || val.includes('library') || val.includes('farm')) {
            var w3 = document.getElementById('sim-piece-w'); if (w3) { w3.value = 14; w3.dispatchEvent(new Event('input')); }
            var d3 = document.getElementById('sim-piece-d'); if (d3) { d3.value = 14; d3.dispatchEvent(new Event('input')); }
          }
        }
      });

      window.bindSearchableDropdown('sim-village-center', 'sim-village-center-select', window.PWG_getAllStructures, {
        placeholder: '🎯 Select village center structure...',
        isMulti: false
      });

      window.bindSearchableDropdown('sim-jigsaw-root', 'sim-jigsaw-root-select', window.PWG_getAllStructures, {
        placeholder: '🧩 Select jigsaw root piece...',
        isMulti: false
      });

      window.bindSearchableDropdown('sim-path-block', 'sim-path-block-select', window.PWG_getAllBlocks, {
        placeholder: '🧱 Select path block (vanilla or modded)...',
        isMulti: false,
        onSelect: function (val) {
          SIM.pathBlock = val;
          render();
        }
      });
    }

    var pathBlockInp = document.getElementById('sim-path-block');
    if (pathBlockInp) {
      pathBlockInp.addEventListener('input', function (e) {
        SIM.pathBlock = e.target.value.trim();
        render();
      });
    }

    var pathWidthInp = document.getElementById('sim-path-width');
    if (pathWidthInp) {
      pathWidthInp.addEventListener('input', function (e) {
        SIM.pathWidth = parseInt(e.target.value) || 2;
        render();
      });
    }

    window.addEventListener('resize', render);
  }

  // ------------------------------------------------------------------ //
  //  INIT
  // ------------------------------------------------------------------ //
  document.addEventListener('DOMContentLoaded', function () {
    SIM.canvas = document.getElementById('sim-canvas');
    if (!SIM.canvas) return;
    SIM.ctx = SIM.canvas.getContext('2d');

    wireEvents();
    switchMode('village');
    loadState();
    renderPieceList();
    render();

    // Auto-load offline pool catalog on init
    setTimeout(loadPoolCatalog, 1000);

    // Expose SIM accessors for the outer IIFE (Apply Village panel)
    window._SIM_PIECES = function () { return SIM.pieces; };
    window._SIM_MODE = function () { return SIM.mode; };
  });

})();
