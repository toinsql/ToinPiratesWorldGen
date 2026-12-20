'use strict';

const size = 1000;
let draftVersion = 4;
let previewOrigin = { x: 0, z: 0 };
let previewHasIsland = true;
const sea = 62;
const spacing = 8;
const side = size / spacing + 1;
const presets = {
  tectonic: { relief: 1, roughness: 1, elevation: 0 },
  mountains: { relief: 1.65, roughness: 1.35, elevation: 16 },
  hills: { relief: .8, roughness: 1.05, elevation: 4 },
  plains: { relief: .4, roughness: .35, elevation: 0 },
  valleys: { relief: 1.25, roughness: .7, elevation: -16 }
};
const margin = 32;
const minHeight = -64;
const maxHeight = 319;
const el = id => document.getElementById(id);
const map = el('map');
const preview = el('preview');
const texture = document.createElement('canvas');
texture.width = texture.height = size;
const textureContext = texture.getContext('2d');
const pixels = textureContext.createImageData(size, size);
const view = { x: 0, z: 0, scale: 1 };
const orbit = { angle: -.74, tilt: .51, scale: 1 };
const history = [];
const future = [];
let heights;
let active;
let baseBiome;
let terrain = { biomes: {}, islands: [] };
let biomeDefinitions = {};
let catalogBiomes = [];
let regionsTemplates = new Set();
let bwgTemplates = new Set();
let caveTemplates = [];
let proceduralBiome = 'minecraft:plains';
let profileBiome = '';
let islandCenter = { x: 500, z: 500 };
let tool = 'raise';
let hover;
let stroke;
let pan;
let orbitDrag;
let dirty = false;
let pending = false;
let frame = 0;
let bounds;
let previewPending = true;

function status(message, error = false) {
  el('status').textContent = message;
  el('status').dataset.error = error;
}

async function api(path, data, binary = false) {
  const response = await fetch('/api/terrain/' + path, data === undefined ? {} : {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(data)
  });
  if (!response.ok) {
    const failure = await response.json().catch(() => ({}));
    throw new Error(failure.error || response.statusText);
  }
  return binary ? response.blob() : response.json();
}

function clamp(value, low, high) {
  return Math.max(low, Math.min(high, value));
}

function color(y) {
  if (y <= sea) {
    const shallow = clamp((y + 2) / 64, 0, 1);
    return [22 + 34 * shallow, 53 + 64 * shallow, 67 + 59 * shallow];
  }
  if (y < 68) return [177, 159, 105];
  if (y < 155) return [83 + (y - 68) * .3, 126 + (y - 68) * .17, 72];
  if (y < 226) return [128, 138, 114].map(value => value + (y - 155) * .19);
  return [186, 197, 190].map(value => value + (y - 226) * .44);
}

function updateTexture(area) {
  for (let z = area.z0; z <= area.z1; z++) {
    for (let x = area.x0; x <= area.x1; x++) {
      const i = z * size + x;
      const land = heights[i] > sea;
      const slope = clamp((heights[i] - heights[i - (z > 0 ? size : 0)]) * .035, -.24, .23);
      const shade = (land ? 1 + slope : 1) * (editable(x, z) ? 1 : .68);
      const [r, g, b] = color(heights[i]);
      pixels.data[4 * i] = r * shade;
      pixels.data[4 * i + 1] = g * shade;
      pixels.data[4 * i + 2] = b * shade;
      pixels.data[4 * i + 3] = 255;
    }
  }
  textureContext.putImageData(pixels, 0, 0, area.x0, area.z0, area.x1 - area.x0 + 1, area.z1 - area.z0 + 1);
}

function invalidate(x0, z0, x1, z1) {
  previewPending = true;
  z1 = Math.min(size - 1, z1 + 1);
  bounds = bounds ? {
    x0: Math.min(x0, bounds.x0), z0: Math.min(z0, bounds.z0),
    x1: Math.max(x1, bounds.x1), z1: Math.max(z1, bounds.z1)
  } : { x0, z0, x1, z1 };
  schedule();
}

function schedule() {
  if (frame) return;
  frame = requestAnimationFrame(() => {
    frame = 0;
    if (bounds && heights) {
      updateTexture(bounds);
      bounds = undefined;
    }
    drawMap();
    if (previewPending) {
      previewPending = false;
      drawPreview();
    }
  });
}

function resetView() {
  view.scale = Math.min(map.width, map.height) / (size + 36);
  view.x = (map.width - size * view.scale) / 2;
  view.z = (map.height - size * view.scale) / 2;
  schedule();
}

function drawMap() {
  const ctx = map.getContext('2d');
  ctx.clearRect(0, 0, map.width, map.height);
  if (!heights) return;
  ctx.imageSmoothingEnabled = false;
  ctx.drawImage(texture, view.x, view.z, size * view.scale, size * view.scale);
  ctx.strokeStyle = '#e8ce8d99';
  ctx.setLineDash([5, 4]);
  ctx.strokeRect(view.x + margin * view.scale, view.z + margin * view.scale,
    (size - 2 * margin) * view.scale, (size - 2 * margin) * view.scale);
  ctx.setLineDash([]);
  if (hover) {
    ctx.beginPath();
    ctx.strokeStyle = editable(hover.x, hover.z) ? '#fff1ad' : '#ff917a';
    ctx.arc(view.x + (hover.x + .5) * view.scale, view.z + (hover.z + .5) * view.scale,
      Math.max(2, Number(el('radius').value) * view.scale), 0, Math.PI * 2);
    ctx.stroke();
  }
}

function drawPreview() {
  const ctx = preview.getContext('2d');
  ctx.clearRect(0, 0, preview.width, preview.height);
  if (!heights) return;
  const sin = Math.sin(orbit.angle);
  const cos = Math.cos(orbit.angle);
  const scale = Math.min(preview.width, preview.height) * orbit.scale / 1500;
  const resolution = stroke ? 32 : 16;
  const rows = [];
  let min = maxHeight;
  let max = minHeight;
  for (let z = 0; z <= size; z += resolution) {
    const row = [];
    for (let x = 0; x <= size; x += resolution) {
      const y = heights[Math.min(z, size - 1) * size + Math.min(x, size - 1)];
      min = Math.min(min, y);
      max = Math.max(max, y);
      const dx = x - size / 2;
      const dz = z - size / 2;
      const depth = dx * sin + dz * cos;
      row.push({ x: preview.width / 2 + (dx * cos - dz * sin) * scale,
        y: preview.height * .58 + (depth * orbit.tilt - (Math.max(y, sea) - sea) * .85) * scale,
        depth, height: y });
    }
    rows.push(row);
  }
  const tiles = [];
  for (let j = 0; j < rows.length - 1; j++) {
    for (let i = 0; i < rows[j].length - 1; i++) {
      const a = rows[j][i];
      const b = rows[j][i + 1];
      const c = rows[j + 1][i + 1];
      const d = rows[j + 1][i];
      tiles.push({ a, b, c, d, depth: (a.depth + c.depth) / 2 });
    }
  }
  tiles.sort((a, b) => a.depth - b.depth);
  for (const { a, b, c, d } of tiles) {
    const height = (a.height + b.height + c.height + d.height) / 4;
    const light = height <= sea ? 1 : clamp(1 + (a.height - c.height) * .009, .65, 1.25);
    ctx.fillStyle = ctx.strokeStyle = 'rgb(' + color(height).map(value => Math.round(value * light)).join(',') + ')';
    ctx.beginPath();
    ctx.moveTo(a.x, a.y);
    ctx.lineTo(b.x, b.y);
    ctx.lineTo(c.x, c.y);
    ctx.lineTo(d.x, d.y);
    ctx.closePath();
    ctx.fill();
    ctx.stroke();
  }
  el('range').textContent = 'Amostra Y=' + min + ' a ' + max;
}

function editable(x, z) {
  return x >= margin && z >= margin && x < size - margin && z < size - margin;
}

function point(event) {
  const rect = map.getBoundingClientRect();
  return { x: Math.floor((event.clientX - rect.left - view.x) / view.scale),
    z: Math.floor((event.clientY - rect.top - view.z) / view.scale) };
}

function updateCursor(event) {
  hover = point(event);
  const { x, z } = hover;
  if (heights && x >= 0 && z >= 0 && x < size && z < size) {
    const wx = previewOrigin.x + x;
    const wz = previewOrigin.z + z;
    el('coordinates').textContent = 'X ' + wx + ' · Z ' + wz + ' · Y ' + heights[z * size + x]
      + (editable(x, z) ? '' : ' · Margem reservada');
  } else {
    el('coordinates').textContent = 'Passe o cursor sobre o terreno';
  }
  schedule();
}

function selectedIsland(create = false) {
  if (create && draftVersion === 4 && !previewHasIsland) throw new Error('Escolha uma célula com ilha.');
  let island = terrain.islands.find(entry => entry.cell_x === active.cell_x && entry.cell_z === active.cell_z);
  if (!island && create) {
    if (terrain.islands.length >= 32) throw new Error('Este projeto já tem 32 ilhas personalizadas.');
    island = { cell_x: active.cell_x, cell_z: active.cell_z, layer: {} };
    terrain.islands.push(island);
  }
  return island;
}

function selectedProfile() {
  return profileBiome || selectedIsland()?.biome || proceduralBiome;
}

function editLayer(create = false) {
  if (!active) return undefined;
  if (el('scope').value === 'island') return selectedIsland(create)?.layer;
  const biome = selectedProfile();
  if (create && !Object.hasOwn(terrain.biomes, biome)) terrain.biomes[biome] = {};
  return terrain.biomes[biome];
}

function projectTerrain() {
  const compact = layer => {
    if (!layer.paint || layer.paint.some(value => value !== 0)) return layer;
    const { paint, ...rest } = layer;
    return rest;
  };
  const biomes = Object.fromEntries(Object.entries(terrain.biomes)
    .map(([id, layer]) => [id, compact(layer)]).filter(([, layer]) => Object.keys(layer).length));
  const islands = terrain.islands.map(island => ({ ...island, layer: compact(island.layer) }))
    .filter(island => island.biome || Object.keys(island.layer).length);
  return { biomes, islands };
}

function profileOffset() {
  return el('scope').value === 'biome' ? { x: size / 2 - islandCenter.x, z: size / 2 - islandCenter.z }
    : { x: 0, z: 0 };
}

function strokeOffset(x, z) {
  const px = x + stroke.offset.x;
  const pz = z + stroke.offset.z;
  if (!editable(px, pz)) return 0;
  const a = px / spacing;
  const b = pz / spacing;
  const col = Math.floor(a);
  const row = Math.floor(b);
  const dx = a - col;
  const dz = b - row;
  const i = row * side + col;
  const delta = index => stroke.grid[index] - (stroke.previous.get(index) ?? stroke.grid[index]);
  return (delta(i) * (1 - dx) + delta(i + 1) * dx) * (1 - dz)
    + (delta(i + side) * (1 - dx) + delta(i + side + 1) * dx) * dz;
}

function paint(center) {
  const radius = Number(el('radius').value);
  const strength = Number(el('strength').value) / 100;
  const x0 = clamp(center.x - radius, margin, size - margin - 1);
  const z0 = clamp(center.z - radius, margin, size - margin - 1);
  const x1 = clamp(center.x + radius, margin, size - margin - 1);
  const z1 = clamp(center.z + radius, margin, size - margin - 1);
  const { grid, previous, offset } = stroke;
  const changes = [];
  for (let z = Math.ceil((z0 + offset.z) / spacing); z <= Math.floor((z1 + offset.z) / spacing); z++) {
    for (let x = Math.ceil((x0 + offset.x) / spacing); x <= Math.floor((x1 + offset.x) / spacing); x++) {
      if (!editable(x * spacing, z * spacing)) continue;
      const distance = Math.hypot(x * spacing - offset.x - center.x, z * spacing - offset.z - center.z);
      if (distance >= radius) continue;
      const t = 1 - distance / radius;
      const weight = t * t * (3 - 2 * t);
      const index = z * side + x;
      const old = grid[index];
      let goal = 0;
      if (tool === 'raise') goal = old + 28;
      if (tool === 'lower') goal = old - 28;
      if (tool === 'smooth') goal = (grid[index - 1] + grid[index + 1] + grid[index - side] + grid[index + side]) / 4;
      const next = clamp(Math.round(old + (goal - old) * strength * weight), -96, 96);
      if (next === old) continue;
      if (!previous.has(index)) previous.set(index, old);
      changes.push([index, next]);
    }
  }
  for (const [index, value] of changes) grid[index] = value;
  const left = Math.max(margin, x0 - spacing);
  const top = Math.max(margin, z0 - spacing);
  const right = Math.min(size - margin - 1, x1 + spacing);
  const bottom = Math.min(size - margin - 1, z1 + spacing);
  for (let z = top; z <= bottom; z++) {
    for (let x = left; x <= right; x++) {
      const index = z * size + x;
      heights[index] = clamp(stroke.before[index] + Math.round(strokeOffset(x, z)), minHeight, maxHeight);
    }
  }
  invalidate(left, top, right, bottom);
}

map.addEventListener('pointerdown', event => {
  if (!heights || pending) return;
  const p = point(event);
  if (event.button === 2) {
    pan = { x: event.clientX - view.x, z: event.clientY - view.z };
    map.setPointerCapture(event.pointerId);
    return;
  }
  if (event.button !== 0 || !editable(p.x, p.z)) return;
  try {
    const layer = editLayer(true);
    layer.paint ??= Array(side * side).fill(0);
    map.setPointerCapture(event.pointerId);
    stroke = { grid: layer.paint, previous: new Map(), last: p, before: heights.slice(), offset: profileOffset() };
    paint(p);
  } catch (error) {
    status(error.message, true);
  }
});

map.addEventListener('contextmenu', event => event.preventDefault());

map.addEventListener('pointermove', event => {
  if (pan) {
    view.x = event.clientX - pan.x;
    view.z = event.clientY - pan.z;
  }
  updateCursor(event);
  if (!stroke) return;
  const p = point(event);
  const delta = Math.hypot(p.x - stroke.last.x, p.z - stroke.last.z);
  if (delta < 1) return;
  const steps = Math.ceil(delta / Math.max(1, Number(el('radius').value) * .26));
  for (let step = 1; step <= steps; step++) {
    const x = Math.round(stroke.last.x + (p.x - stroke.last.x) * step / steps);
    const z = Math.round(stroke.last.z + (p.z - stroke.last.z) * step / steps);
    paint({ x, z });
  }
  stroke.last = p;
});

function finishStroke() {
  pan = undefined;
  const edited = stroke?.previous.size;
  if (edited) {
    const changes = Array.from(stroke.previous, ([i, before]) => [i, before, stroke.grid[i]]);
    history.push({ grid: stroke.grid, changes });
    if (history.length > 24) history.shift();
    future.length = 0;
    dirty = true;
  }
  stroke = undefined;
  previewPending = true;
  updateHistory();
  schedule();
  if (edited) refreshPreview();
}

for (const event of ['pointerup', 'pointercancel', 'lostpointercapture']) map.addEventListener(event, finishStroke);
map.addEventListener('pointerleave', () => { hover = undefined; schedule(); });
map.addEventListener('wheel', event => {
  event.preventDefault();
  const rect = map.getBoundingClientRect();
  const x = event.clientX - rect.left;
  const z = event.clientY - rect.top;
  const oldScale = view.scale;
  view.scale = clamp(oldScale * Math.exp(-event.deltaY * .002), .14, 24);
  view.x = x - (x - view.x) * view.scale / oldScale;
  view.z = z - (z - view.z) * view.scale / oldScale;
  updateCursor(event);
}, { passive: false });

preview.addEventListener('pointerdown', event => {
  orbitDrag = { x: event.clientX, y: event.clientY };
  preview.setPointerCapture(event.pointerId);
});
preview.addEventListener('pointermove', event => {
  if (!orbitDrag) return;
  orbit.angle += (event.clientX - orbitDrag.x) * .009;
  orbit.tilt = clamp(orbit.tilt + (event.clientY - orbitDrag.y) * .004, .12, .92);
  orbitDrag = { x: event.clientX, y: event.clientY };
  previewPending = true;
  schedule();
});
for (const event of ['pointerup', 'pointercancel', 'lostpointercapture']) {
  preview.addEventListener(event, () => { orbitDrag = undefined; });
}
preview.addEventListener('wheel', event => {
  event.preventDefault();
  orbit.scale = clamp(orbit.scale * Math.exp(-event.deltaY * .002), .5, 2.5);
  previewPending = true;
  schedule();
}, { passive: false });

const observer = new ResizeObserver(entries => {
  for (const { target, contentRect } of entries) {
    target.width = Math.round(contentRect.width);
    target.height = Math.round(contentRect.height);
    if (target === map) resetView();
    else previewPending = true;
  }
  schedule();
});
observer.observe(map);
observer.observe(preview);

function changeHistory(from, to, valueIndex) {
  const edit = from.pop();
  if (!edit) return;
  for (const change of edit.changes) edit.grid[change[0]] = change[valueIndex];
  to.push(edit);
  dirty = true;
  updateHistory();
  refreshPreview();
}

function updateHistory() {
  el('undo').disabled = !history.length || pending;
  el('redo').disabled = !future.length || pending;
}

el('undo').onclick = () => changeHistory(history, future, 1);
el('redo').onclick = () => changeHistory(future, history, 2);
el('reset-view').onclick = resetView;
el('brushes').addEventListener('click', event => {
  if (!event.target.dataset.tool) return;
  tool = event.target.dataset.tool;
  el('brushes').querySelectorAll('button').forEach(button => {
    button.setAttribute('aria-pressed', button.dataset.tool === tool);
  });
});
el('radius').oninput = () => { el('radius-value').value = el('radius').value; schedule(); };
el('strength').oninput = () => { el('strength-value').value = el('strength').value + '%'; };

function selected() {
  return { cell_x: Number(el('cell-x').value), cell_z: Number(el('cell-z').value), seed: el('seed').value.trim() };
}

function fillFromPreview(data) {
  const step = data.step;
  const width = size / step + 1;
  const input = data.heights;
  const result = new Int16Array(size * size);
  for (let z = 0; z < size; z++) {
    const gridZ = Math.floor(z / step);
    const dz = z / step - gridZ;
    for (let x = 0; x < size; x++) {
      const gridX = Math.floor(x / step);
      const dx = x / step - gridX;
      const i = gridZ * width + gridX;
      const a = input[i] + (input[i + 1] - input[i]) * dx;
      const b = input[i + width] + (input[i + width + 1] - input[i + width]) * dx;
      result[z * size + x] = clamp(Math.round(a + (b - a) * dz), minHeight,
        editable(x, z) ? maxHeight : sea - 2);
    }
  }
  return result;
}

function setTerrain(next, data, reset = false) {
  active = next;
  heights = fillFromPreview(data);
  if (reset) {
    history.length = future.length = 0;
    hover = undefined;
    el('coordinates').textContent = 'Passe o cursor sobre o terreno';
    resetView();
  }
  if (data.procedural_biome) proceduralBiome = data.procedural_biome;
  islandCenter = { x: data.center_x, z: data.center_z };
  previewOrigin = { x: data.origin_x, z: data.origin_z };
  previewHasIsland = data.island;
  el('cell-map').style.gridTemplateColumns = 'repeat(' + data.map_width + ', minmax(0, 1fr))';
  const items = data.cells.map(cell => {
    const button = document.createElement('button');
    button.type = 'button';
    button.className = cell.island ? 'land' : 'ocean';
    button.textContent = cell.x + ',' + cell.z;
    button.setAttribute('aria-pressed', cell.x === active.cell_x && cell.z === active.cell_z);
    button.onclick = () => generate({ ...selected(), cell_x: cell.x, cell_z: cell.z });
    return button;
  });
  el('cell-map').replaceChildren(...items);
  el('cell-x').value = active.cell_x;
  el('cell-z').value = active.cell_z;
  el('seed').value = active.seed;
  syncControls();
  invalidate(0, 0, size - 1, size - 1);
}

async function work(message, job) {
  if (pending || stroke) return;
  pending = true;
  status(message);
  const controls = ['generate', 'save', 'export', 'open-draft', 'clone', 'apply-biome', 'book-biome',
    'scope', 'assigned-biome', 'style-preset', 'relief', 'roughness', 'elevation'];
  for (const control of controls) el(control).disabled = true;
  updateHistory();
  try { await job(); } catch (error) { status(error.message, true); }
  finally {
    pending = false;
    for (const control of controls) el(control).disabled = false;
    updateHistory();
  }
}

function sample(next) {
  const request = { ...next, version: draftVersion, terrain: projectTerrain(), biome_definitions: biomeDefinitions };
  if (el('scope').value === 'biome' && profileBiome) request.preview_biome = profileBiome;
  return api('preview', request);
}

function refreshPreview() {
  return work('Atualizando o relevo procedural…', async () => {
    setTerrain(active, await sample(active));
    status('Prévia atualizada.');
  });
}

function generate(next) {
  return work('Amostrando o relevo da seed…', async () => {
    setTerrain(next, await sample(next), true);
    status('Célula ' + next.cell_x + ', ' + next.cell_z + ' carregada.');
  });
}

el('cell-form').onsubmit = event => { event.preventDefault(); generate(selected()); };

function syncControls() {
  const byBiome = el('scope').value === 'biome';
  const choices = [...new Set([...catalogBiomes, ...Object.keys(biomeDefinitions), selectedProfile()])].sort();
  const assigned = el('assigned-biome');
  options(assigned, choices, byBiome ? '' : 'Automático · ' + proceduralBiome);
  assigned.value = byBiome ? selectedProfile() : selectedIsland()?.biome || '';
  const layer = editLayer();
  const inherited = byBiome ? presets.tectonic : terrain.biomes[selectedProfile()]?.style || presets.tectonic;
  const current = layer?.style || inherited;
  const match = Object.entries(presets).find(([, preset]) => Object.keys(preset).every(key => preset[key] === current[key]));
  el('style-preset').value = layer?.style ? match?.[0] || 'custom' : 'inherit';
  for (const [key, value] of Object.entries(current)) el(key).value = value;
  const cave = layer?.caves;
  options(el('cave-biome'), ['', 'none', ...new Set([...caveTemplates, ...(cave?.biome ? [cave.biome] : [])])]);
  el('cave-biome').options[0].textContent = byBiome ? 'Regras padrão' : 'Herdar do bioma da ilha';
  el('cave-biome').options[1].textContent = 'Manter bioma da superfície';
  el('cave-biome').value = cave ? cave.biome || 'none' : '';
  el('cave-min-y').value = cave?.min_y ?? -56;
  el('cave-max-y').value = cave?.max_y ?? 16;
  el('cave-shore').value = cave?.shore_buffer ?? 48;
  for (const id of ['cave-min-y', 'cave-max-y', 'cave-shore']) el(id).disabled = !cave?.biome;
  el('cave-availability').hidden = caveTemplates.length > 0;
}

for (const id of ['cave-biome', 'cave-min-y', 'cave-max-y', 'cave-shore']) {
  el(id).onchange = () => editSettings(() => {
    const biome = el('cave-biome').value;
    if (biome === '') {
      const layer = editLayer();
      if (layer) delete layer.caves;
    } else if (biome === 'none') {
      editLayer(true).caves = {};
    } else {
      const fields = ['cave-min-y', 'cave-max-y', 'cave-shore'].map(el);
      if (fields.some(field => !field.value || !field.checkValidity()) || fields[0].valueAsNumber >= fields[1].valueAsNumber) {
        throw new Error('Revise a faixa de altura e o afastamento da costa.');
      }
      const [min_y, max_y, shore_buffer] = fields.map(field => field.valueAsNumber);
      editLayer(true).caves = { biome, min_y, max_y, shore_buffer };
    }
  });
}

function clearHistory() {
  history.length = future.length = 0;
  updateHistory();
}

el('scope').onchange = () => {
  profileBiome = el('scope').value === 'biome' ? selectedIsland()?.biome || proceduralBiome : '';
  clearHistory();
  refreshPreview();
};

function editSettings(change) {
  if (!active || pending || stroke) return;
  try { change(); }
  catch (error) {
    syncControls();
    status(error.message, true);
    return;
  }
  dirty = true;
  refreshPreview();
}

el('assigned-biome').onchange = event => {
  const biome = event.target.value;
  if (el('scope').value === 'biome') {
    profileBiome = biome;
    clearHistory();
    refreshPreview();
    return;
  }
  editSettings(() => {
    if (biome) selectedIsland(true).biome = biome;
    else delete selectedIsland().biome;
  });
};

el('style-preset').onchange = event => editSettings(() => {
  const value = event.target.value;
  if (value === 'inherit') {
    const layer = editLayer();
    if (layer) delete layer.style;
  } else if (value === 'custom') {
    editLayer(true).style = readStyle();
  } else {
    editLayer(true).style = { ...presets[value] };
  }
});

function readStyle() {
  const style = {};
  for (const key of ['relief', 'roughness', 'elevation']) {
    const input = el(key);
    if (!input.value || !input.checkValidity()) throw new Error('Revise os valores de relevo.');
    style[key] = input.valueAsNumber;
  }
  return style;
}

for (const key of ['relief', 'roughness', 'elevation']) {
  el(key).onchange = () => editSettings(() => { editLayer(true).style = readStyle(); });
}

function loadBiomeForm(biome, id, surface = biome.surface_blocks || {}) {
  baseBiome = biome;
  el('biome-id').value = id;
  el('temperature').value = biome.temperature;
  el('downfall').value = biome.downfall;
  el('rain').checked = biome.has_precipitation;
  for (const key of ['sky', 'water', 'fog']) {
    el(key + '-color').value = '#' + biome.effects[key + '_color'].toString(16).padStart(6, '0');
  }
  el('surface-top').value = surface.top || 'minecraft:grass_block';
  el('surface-under').value = surface.under || 'minecraft:dirt';
  el('surface-underwater').value = surface.underwater || 'minecraft:sand';
  el('plants').value = JSON.stringify(biome.features, null, 2);
  el('spawners').value = JSON.stringify(biome.spawners, null, 2);
  el('biome-form').hidden = false;
}

el('clone').onclick = () => work('Carregando modelo de bioma…', async () => {
  const id = el('biome').value;
  const saved = biomeDefinitions[id];
  const biome = saved || await api('template', { biome: id });
  const surface = terrain.biomes[id]?.surface;
  const path = id.split(':')[1];
  const model = bwgTemplates.has(id) ? 'bwg_' : regionsTemplates.has(id) ? 'ru_' : '';
  const slug = model ? (model + path.replace(/[^a-z0-9_]/g, '_')).slice(0, 48) : el('project').value;
  loadBiomeForm(biome, saved || id.startsWith('tpirateswg_studio:') ? path : slug,
    surface && Object.fromEntries(Object.entries(surface).map(([key, state]) => [key, state.Name])));
  status(model ? 'Modelo carregado sobre o relevo Tectonic.'
    : 'Modelo carregado. Use Aplicar bioma para incluir as mudanças no projeto.');
});
el('discard-biome').onclick = () => { baseBiome = undefined; el('biome-form').hidden = true; };
el('biome-form').addEventListener('input', () => { dirty = true; });


async function decodeHeights(segments) {
  const bytes = Uint8Array.from(atob(segments.join('')), character => character.charCodeAt(0));
  const stream = new Blob([bytes]).stream().pipeThrough(new DecompressionStream('deflate'));
  const data = new DataView(await new Response(stream).arrayBuffer());
  if (data.byteLength !== size * size * 2) throw new Error('O rascunho contém um mapa inválido.');
  return Int16Array.from({ length: size * size }, (_, i) => data.getInt16(i * 2));
}

function readBiomeForm() {
    const id = el('biome-id').value.trim();
    if (!/^[a-z0-9_]{1,48}$/.test(id)) throw new Error('O ID do bioma aceita letras minúsculas, números e _.');
    const biome = structuredClone(baseBiome);
    biome.temperature = el('temperature').valueAsNumber;
    biome.downfall = el('downfall').valueAsNumber;
    if (!Number.isFinite(biome.temperature) || !(biome.downfall >= 0 && biome.downfall <= 1)) {
      throw new Error('Revise a temperatura e a precipitação.');
    }
    biome.has_precipitation = el('rain').checked;
    for (const key of ['sky', 'water', 'fog']) {
      biome.effects[key + '_color'] = Number.parseInt(el(key + '-color').value.slice(1), 16);
    }
    try {
      biome.features = JSON.parse(el('plants').value);
      biome.spawners = JSON.parse(el('spawners').value);
    } catch {
      throw new Error('Revise o JSON de vegetação e criaturas.');
    }
    const surface = Object.fromEntries(['top', 'under', 'underwater'].map(key => [key, { Name: el('surface-' + key).value.trim() }]));
    return { id: 'tpirateswg_studio:' + id, biome, surface };
}

el('book-biome').onclick = () => work('Preparando livro do bioma…', async () => {
  const editing = baseBiome && readBiomeForm();
  const selectedId = selectedProfile();
  const id = editing ? editing.id : selectedId;
  const biome = editing ? editing.biome
    : structuredClone(biomeDefinitions[id] || await api('template', { biome: id }));
  const profile = projectTerrain().biomes[id] || (editing && projectTerrain().biomes[selectedId]) || {};
  const surface = editing?.surface || profile.surface;
  if (surface) {
    biome.surface_blocks = { ...biome.surface_blocks,
      ...Object.fromEntries(Object.entries(surface).map(([key, state]) => [key, state.Name])) };
  }
  const layer = { ...biome.pirate_studio_terrain, ...profile };
  if (surface) layer.surface = surface;
  if (Object.keys(layer).length) biome.pirate_studio_terrain = layer;
  const [namespace, name] = id.split(':');
  const filename = namespace === 'tpirateswg_studio' ? id
    : namespace === 'tpirateswg' ? name : ((bwgTemplates.has(id) ? 'bwg_' : 'ru_') + name.replace(/[^a-z0-9_]/g, '_')).slice(0, 48);
  const response = await fetch('/api/studio/code', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ filename, json: biome })
  });
  const result = await response.json();
  if (!response.ok) throw new Error(result.error);
  status(result.message);
});

el('apply-biome').onclick = () => editSettings(() => {
  if (!baseBiome) return;
  const { id, biome, surface } = readBiomeForm();
  if (el('scope').value === 'island') selectedIsland(true).biome = id;
  else profileBiome = id;
  biomeDefinitions[id] = biome;
  const layer = terrain.biomes[id] ??= {};
  if (biome.pirate_studio_terrain) {
    for (const field of ['style', 'paint', 'caves']) {
      layer[field] ??= biome.pirate_studio_terrain[field];
      if (layer[field] === undefined) delete layer[field];
    }
  }
  layer.surface = surface;
  if (el('scope').value === 'biome') layer.style ??= { ...presets.tectonic };
  el('discard-biome').click();
  options(el('biome'), [...new Set([...catalogBiomes, ...Object.keys(biomeDefinitions)])].sort());
  el('biome').value = id;
});

function buildDraft() {
  if (!active || !heights) throw new Error('Carregue uma célula primeiro.');
  if (baseBiome) throw new Error('Aplique ou cancele as alterações no formulário do bioma.');
  const project = el('project').value.trim();
  if (!/^[a-z0-9_]{1,48}$/.test(project)) throw new Error('O nome do projeto aceita letras minúsculas, números e _.');
  return { version: draftVersion, project, ...active, terrain: projectTerrain(), biome_definitions: biomeDefinitions };
}

function options(select, values, placeholder) {
  const previous = select.value;
  const group = document.createElement('optgroup');
  group.label = 'Regions Unexplored · Tectonic';
  const bwg = document.createElement('optgroup');
  bwg.label = 'Oh The Biomes We’ve Gone · Tectonic';
  const entries = [];
  for (const value of values) {
    const option = new Option(value);
    if ((select.id === 'biome' || select.id === 'assigned-biome') && bwgTemplates.has(value)) bwg.append(option);
    else if ((select.id === 'biome' || select.id === 'assigned-biome') && regionsTemplates.has(value)) group.append(option);
    else entries.push(option);
  }
  if (bwg.childElementCount) entries.unshift(bwg);
  if (placeholder) entries.unshift(new Option(placeholder, ''));
  if (group.childElementCount) entries.push(group);
  select.replaceChildren(...entries);
  if (values.includes(previous)) select.value = previous;
}

async function refreshCatalog() {
  const data = await api('catalog');
  catalogBiomes = data.biomes.filter(id => !id.startsWith('alexscaves:'));
  regionsTemplates = new Set(data.regions_unexplored || []);
  bwgTemplates = new Set(data.biomes_weve_gone || []);
  caveTemplates = data.alex_caves || [];
  options(el('biome'), [...new Set([...catalogBiomes, ...Object.keys(biomeDefinitions)])].sort());
  if (active) syncControls();
  options(el('drafts'), data.drafts, 'Escolher…');
}

el('save').onclick = () => work('Salvando rascunho…', async () => {
  const project = await api('save', buildDraft());
  dirty = false;
  await refreshCatalog();
  el('drafts').value = project;
  status('Rascunho salvo no perfil do Minecraft.');
});

el('open-draft').onclick = () => {
  if (!el('drafts').value || (dirty && !confirm('Abrir o rascunho e descartar as alterações do terreno?'))) return;
  work('Abrindo rascunho…', async () => {
    const draft = await api('load', { project: el('drafts').value });
    const next = { cell_x: draft.cell_x, cell_z: draft.cell_z, seed: draft.seed };
    if (![1, 2, 3, 4].includes(draft.version)) throw new Error('Versão de rascunho desconhecida.');
    let project = draft;
    if (draft.version < 3) {
      const [previous, original] = await Promise.all([
        decodeHeights(draft.heights), api('preview', { ...next, legacy_base: true })
      ]);
      const paint = original.heights.map((height, index) => {
        const x = (index % side) * spacing;
        const z = Math.floor(index / side) * spacing;
        if (!editable(x, z)) return 0;
        const old = previous[z * size + x] - (draft.version === 1 ? 130 : 0);
        return clamp(old - height, -96, 96);
      });
      const layer = { paint };
      const biomes = draft.surface ? { [draft.biome]: { surface: Object.fromEntries(
        Object.entries(draft.surface).map(([key, Name]) => [key, { Name }])) } } : {};
      project = { terrain: { biomes, islands: [{ ...next, biome: draft.biome, layer }] },
        biome_definitions: draft.biome_json ? { [draft.biome]: draft.biome_json } : {} };
    }
    const version = Math.max(3, draft.version);
    const data = await api('preview', { ...next, version, terrain: project.terrain, biome_definitions: project.biome_definitions });
    draftVersion = version;
    terrain = project.terrain;
    biomeDefinitions = project.biome_definitions || {};
    el('project').value = draft.project;
    el('scope').value = 'island';
    el('discard-biome').click();
    profileBiome = '';
    options(el('biome'), [...new Set([...catalogBiomes, ...Object.keys(biomeDefinitions)])].sort());
    setTerrain(next, data, true);
    dirty = draft.version < 3;
    status(dirty ? 'As alturas do rascunho antigo foram aproximadas como influências de relevo.' : 'Rascunho aberto.');
  });
};

el('export').onclick = () => work('Validando o terreno e gerando o datapack…', async () => {
  const draft = buildDraft();
  const archive = await api('export', draft, true);
  const url = URL.createObjectURL(archive);
  const link = document.createElement('a');
  link.href = url;
  link.download = draft.project + '.zip';
  link.click();
  setTimeout(() => URL.revokeObjectURL(url), 1000);
  status('Datapack exportado. Adicione-o ao criar um mundo, escolha Piratas — Ilhas naturais e use a seed ' + draft.seed + '.');
});

(async () => {
  await generate(selected());
  try {
    await refreshCatalog();
    const model = new URLSearchParams(location.search).get('template');
    if (regionsTemplates.has(model) || bwgTemplates.has(model)) {
      el('biome').value = model;
      el('clone').click();
    }
    const cave = new URLSearchParams(location.search).get('cave');
    if (caveTemplates.includes(cave) && active && previewHasIsland) {
      el('cave-biome').value = cave;
      el('cave-biome').onchange();
    }
  } catch (error) {
    status(error.message, true);
  }
})();
