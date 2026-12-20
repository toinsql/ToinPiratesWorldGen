'use strict';

// Meshes use the block or entity renderer's quads and the client resource pack's PNGs.
window.StudioModels = (() => {
  const blockModels = new Map();
  const materials = new Map();
  const offsets = { down: [0, -1, 0], up: [0, 1, 0], north: [0, 0, -1],
    south: [0, 0, 1], west: [-1, 0, 0], east: [1, 0, 0] };
  const key = (x, y, z) => x + ',' + y + ',' + z;

  async function model(route, name, value) {
    const response = await fetch('/api/model/' + route + '?' + new URLSearchParams({ [name]: value }));
    const data = await response.json();
    if (!response.ok) throw new Error(data.error || 'O Minecraft não forneceu o modelo.');
    return data;
  }

  function block(state) {
    if (!blockModels.has(state)) {
      blockModels.set(state, model('block', 'state', state).catch(error => {
        blockModels.delete(state);
        throw error;
      }));
    }
    return blockModels.get(state);
  }

  function material(face) {
    const id = [face.texture, face.tint, face.translucent, face.frame_width, face.frame_height].join('|');
    if (!materials.has(id)) {
      const tex = new THREE.TextureLoader().load(window.faunaTextures?.[face.texture] || '/api/model/texture?' + new URLSearchParams({ id: face.texture }), texture => {
        if (face.frame_width && face.frame_height) {
          texture.repeat.set(face.frame_width / texture.image.width, face.frame_height / texture.image.height);
        }
      });
      tex.flipY = false;
      tex.magFilter = THREE.NearestFilter;
      tex.minFilter = THREE.NearestFilter;
      tex.encoding = THREE.sRGBEncoding;
      const mat = new THREE.MeshLambertMaterial({
        map: tex, color: face.tint ?? 0xffffff, vertexColors: true, alphaTest: face.translucent ? .03 : .5,
        side: THREE.DoubleSide, transparent: !!face.translucent, depthWrite: !face.translucent
      });
      materials.set(id, mat);
    }
    return materials.get(id);
  }

  function writeFace(batches, face, origin) {
    const mat = material(face);
    if (!batches.has(mat)) batches.set(mat, { positions: [], uv: [], color: [] });
    const batch = batches.get(mat);
    for (const i of [0, 1, 2, 0, 2, 3]) {
      const [x, y, z, u, v, r = 1, g = 1, b = 1] = face.vertices[i];
      if (![x, y, z, u, v].every(Number.isFinite)) continue;
      batch.positions.push(x + origin[0], y + origin[1], z + origin[2]);
      batch.uv.push(u, v);
      batch.color.push(r, g, b);
    }
  }

  function build(batches) {
    const result = new THREE.Group();
    for (const [mat, data] of batches) {
      const geometry = new THREE.BufferGeometry();
      geometry.setAttribute('position', new THREE.Float32BufferAttribute(data.positions, 3));
      geometry.setAttribute('uv', new THREE.Float32BufferAttribute(data.uv, 2));
      geometry.setAttribute('color', new THREE.Float32BufferAttribute(data.color, 3));
      geometry.computeVertexNormals();
      const mesh = new THREE.Mesh(geometry, mat);
      mesh.userData.previewGeometry = true;
      result.add(mesh);
    }
    return result;
  }

  async function blocks(data) {
    const palette = new Array(data.palette.length);
    let position = 0;
    const workers = Array.from({ length: Math.min(8, palette.length) }, async () => {
      while (position < palette.length) {
        const index = position++;
        palette[index] = await block(data.palette[index]);
      }
    });
    await Promise.all(workers);
    const occupancy = new Map(data.blocks.map(entry => [key(...entry.pos), entry.state]));
    const batches = new Map();
    for (const entry of data.blocks) {
      const [x, y, z] = entry.pos;
      const block = palette[entry.state];
      if (!block) continue;
      for (const face of block.faces) {
        const offset = offsets[face.cull];
        if (offset && palette[occupancy.get(key(x + offset[0], y + offset[1], z + offset[2]))]?.opaque) continue;
        writeFace(batches, face, entry.pos);
      }
    }
    return build(batches);
  }

  async function entity(id, saved) {
    const data = saved || await model('entity', 'id', id);
    const batches = new Map();
    for (const face of data.faces) writeFace(batches, face, [0, 0, 0]);
    return build(batches);
  }

  return { blocks, entity };
})();
