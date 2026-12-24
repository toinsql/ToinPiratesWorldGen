package com.com.toin.tpirateswg.tpirateswg;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.Music;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.SelectMusicEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** O som de estar ali: passaro na copa de verdade, grilo no capim, gaivota sobre a costa, gota na gruta, e uma musica para cada lugar. Vento e mar sao do Sable Seas. */
final class SmpAmbience {
    static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(Registries.SOUND_EVENT, tpirateswg.MODID);
    private static final Map<String, DeferredHolder<SoundEvent, SoundEvent>> ALL = new HashMap<>();

    static {
        for (var id : List.of("ambiente.passaros", "ambiente.grilos", "ambiente.gruta", "ambiente.mata", "bicho.passaro", "bicho.passaro_noite", "bicho.gaivota", "bicho.corvo", "bicho.sapo",
                "musica.salmoura", "musica.larimar", "musica.heliotropio", "musica.polo", "musica.vila", "musica.selva", "musica.vela", "musica.aurora", "musica.eclipse", "musica.noite", "musica.ceu", "musica.sombria", "musica.gruta"))
            ALL.put(id, SOUNDS.register(id, () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(tpirateswg.MODID, id))));
    }

    private SmpAmbience() {}

    static Holder<SoundEvent> sound(String id) { return ALL.get(id); }

    @EventBusSubscriber(modid = tpirateswg.MODID, value = Dist.CLIENT)
    static final class Client {
        private static final RandomSource RANDOM = RandomSource.create();
        private static final Map<String, Bed> BEDS = new HashMap<>();
        private static final List<BlockPos> CROWNS = new ArrayList<>(), PONDS = new ArrayList<>();
        private static float trees, grass, water, cave, night, people;
        private static String place = "", biome = "";

        private static boolean has(String... parts) { for (var p : parts) if (biome.contains(p)) return true; return false; }

        /** Leito continuo que entra e sai devagar. */
        private static final class Bed extends AbstractTickableSoundInstance {
            float goal;
            int age;
            Bed(SoundEvent e) { super(e, SoundSource.AMBIENT, SoundInstance.createUnseededRandom()); looping = true; delay = 0; volume = .01f; relative = true; attenuation = Attenuation.NONE; }
            @Override public void tick() {
                volume += Math.clamp(goal - volume, -.012f, .008f);
                if (goal <= 0 && volume <= .012f) stop();
            }
            @Override public boolean canStartSilent() { return true; }
        }

        private static void bed(String id, float goal) {
            var b = BEDS.get(id);
            // Sem canal livre o jogo descarta o som em silencio: tenta de novo mais tarde.
            if (b != null && (b.isStopped() || ++b.age % 60 == 0 && !Minecraft.getInstance().getSoundManager().isActive(b))) { BEDS.remove(id); b = null; }
            if (b == null) {
                if (goal <= .05f) return;
                b = new Bed(sound(id).value());
                BEDS.put(id, b);
                Minecraft.getInstance().getSoundManager().play(b);
            }
            b.goal = goal;
        }

        private static void at(String id, double x, double y, double z, float volume, float pitch) {
            Minecraft.getInstance().getSoundManager().play(new SimpleSoundInstance(sound(id).value(), SoundSource.AMBIENT, volume, pitch, RandomSource.create(RANDOM.nextLong()), x, y, z));
        }

        @SubscribeEvent static void logout(ClientPlayerNetworkEvent.LoggingOut event) { BEDS.clear(); CROWNS.clear(); PONDS.clear(); trees = grass = water = cave = people = 0; }

        @SubscribeEvent static void tick(ClientTickEvent.Post event) {
            var mc = Minecraft.getInstance();
            var level = mc.level;
            if (level == null || mc.player == null || mc.isPaused() || !SmpClimate.rules(level)) { if (!BEDS.isEmpty()) BEDS.values().forEach(b -> b.goal = 0); return; }
            long now = level.getGameTime();
            var me = mc.player.blockPosition();
            if (now % 20 == 0) look(mc, me);
            if (now % 5 != 0) return;
            night = (float) SmpClimate.night(level.getDayTime());
            float calm = 1 - Math.max(SmpClimateClient.rain, SmpClimateClient.eclipse), open = 1 - cave;
            boolean cold = place.startsWith("polo") || has("snow", "frozen", "ice", "tundra"), dead = has("radioativo", "wasteland", "haunted", "barren", "dead", "desert", "dune", "badlands", "volcan");
            float day = (1 - night) * calm * open * (dead || cold ? .15f : 1), dive = mc.player.isUnderWater() ? .15f : 1;
            float leafy = Math.min(1, trees * 2.4f);
            boolean jungle = has("jungle", "rainforest", "tropical", "mangrove", "selva");
            bed("ambiente.passaros", .55f * leafy * day * dive * (jungle ? .5f : 1));
            bed("ambiente.mata", .5f * leafy * (jungle ? 1 : .35f) * open * calm * dive * (cold ? .2f : 1));
            bed("ambiente.grilos", .5f * night * Math.min(1, grass * 2) * open * (cold || dead ? 0 : 1) * (1 - SmpClimateClient.rain) * dive);
            bed("ambiente.gruta", .6f * cave * dive);
            // Um passaro de verdade canta da copa onde ele estaria.
            if (!CROWNS.isEmpty() && day * leafy > .1f && RANDOM.nextInt(Math.max(4, (int) (22 / (leafy + .2f)))) == 0) {
                var p = CROWNS.get(RANDOM.nextInt(CROWNS.size()));
                at("bicho.passaro", p.getX() + .5, p.getY() + 1, p.getZ() + .5, .9f, .88f + .28f * RANDOM.nextFloat());
            }
            if (!CROWNS.isEmpty() && night * leafy * open > .3f && !cold && RANDOM.nextInt(90) == 0) {
                var p = CROWNS.get(RANDOM.nextInt(CROWNS.size()));
                at("bicho.passaro_noite", p.getX() + .5, p.getY() + 1, p.getZ() + .5, .5f, .7f + .15f * RANDOM.nextFloat());
            }
            if (water > .2f && !place.startsWith("polo") && !place.equals("ceu") && night < .4f && calm > .5f && open > .5f && RANDOM.nextInt(people > 0 || grass > .02f ? 60 : 170) == 0) {
                double a = RANDOM.nextDouble() * Math.TAU, d = 12 + 26 * RANDOM.nextDouble();
                at("bicho.gaivota", me.getX() + d * Math.cos(a), Math.max(me.getY(), 64) + 10 + 14 * RANDOM.nextDouble(), me.getZ() + d * Math.sin(a), 1.5f, .9f + .2f * RANDOM.nextFloat());
            }
            if ((has("haunted", "dark", "dead", "wasteland", "spooky") || place.equals("sombria")) && open > .5f && RANDOM.nextInt(70) == 0) {
                double a = RANDOM.nextDouble() * Math.TAU;
                at("bicho.corvo", me.getX() + 18 * Math.cos(a), me.getY() + 9, me.getZ() + 18 * Math.sin(a), 1.1f, .85f + .2f * RANDOM.nextFloat());
            }
            if (!PONDS.isEmpty() && has("swamp", "mangrove", "marsh", "bayou", "bog", "pantano") && (night > .3f || calm < .6f) && RANDOM.nextInt(10) == 0) {
                var p = PONDS.get(RANDOM.nextInt(PONDS.size()));
                at("bicho.sapo", p.getX(), p.getY() + 1, p.getZ(), .6f, .8f + .4f * RANDOM.nextFloat());
            }
        }

        /** Olha o que existe em volta: copas, capim, agua, teto. */
        private static void look(Minecraft mc, BlockPos me) {
            var level = mc.level;
            CROWNS.clear();
            PONDS.clear();
            int leaves = 0, green = 0, wet = 0, n = 64;
            var pos = new BlockPos.MutableBlockPos();
            for (int k = 0; k < n; k++) {
                int x = me.getX() + RANDOM.nextInt(57) - 28, z = me.getZ() + RANDOM.nextInt(57) - 28, y = level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z) - 1;
                var s = level.getBlockState(pos.set(x, y, z));
                if (s.is(BlockTags.LEAVES)) { leaves++; CROWNS.add(new BlockPos(x, Math.clamp(y, me.getY() - 24, me.getY() + 20), z)); }
                else if (s.is(BlockTags.DIRT) || s.is(BlockTags.CROPS)) green++;
                else if (level.getFluidState(pos).is(FluidTags.WATER)) { wet++; if (Math.abs(y - me.getY()) < 8) PONDS.add(pos.immutable()); }
            }
            // Media das ultimas olhadas: uma arvore solta nao liga e desliga o canto.
            float leaf = leaves / (float) n, turf = (green + leaves * .5f) / n;
            boolean jumped = biome.isEmpty();
            trees = jumped ? leaf : trees + (leaf - trees) * .3f;
            grass = jumped ? turf : grass + (turf - grass) * .3f;
            water = wet / (float) n;
            int surface = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, me.getX(), me.getZ());
            cave = level.getBrightness(LightLayer.SKY, me) == 0 && me.getY() < surface - 7 ? 1 : 0;
            people = level.getEntitiesOfClass(net.minecraft.world.entity.LivingEntity.class, mc.player.getBoundingBox().inflate(44, 16, 44), SmpNpcs::person).size();
            biome = level.getBiome(me).unwrapKey().map(k -> k.location().getPath()).orElse("");
            var r = SmpClimate.CLIENT.rules;
            double x = me.getX(), z = Math.abs(me.getZ());
            place = x < -47000 ? "inferno" : x > 47000 ? "ceu" : has("radioativo", "wasteland", "haunted", "dead_", "spooky") ? "sombria" : z > r.polar() ? me.getZ() < 0 ? "polo_n" : "polo_s" : z > r.barrier() ? me.getZ() < 0 ? "larimar" : "heliotropio" : "salmoura";
        }

        static String state() { var beds = new java.util.TreeMap<String, Float>(); BEDS.forEach((k, b) -> beds.put(k, b.getVolume())); return beds + String.format(" lugar %s bioma %s copas %.2f capim %.2f agua %.2f gruta %.0f gente %.0f noite %.2f", place, biome, trees, grass, water, cave, people, night); }

        private static final Map<String, Music> TRACKS = new HashMap<>();

        /** Silencio tambem faz parte: cada lugar toca, para, e volta minutos depois. */
        private static Music track(String id, int min, int max, boolean now) { return TRACKS.computeIfAbsent(id + now, k -> new Music(sound(id), min, max, now)); }

        @SubscribeEvent(priority = EventPriority.LOW) static void music(SelectMusicEvent event) {
            var mc = Minecraft.getInstance();
            if (mc.level == null || mc.player == null) return;
            if (FbScore.busy()) { event.setMusic(null); return; }
            if (!SmpClimate.rules(mc.level)) return;
            var old = event.getOriginalMusic();
            // Chefe e creditos mandam; o Inferno fica com a trilha dos biomas dele.
            if (place.isEmpty() || place.equals("inferno") || old != null && old.getEvent().value().getLocation().getPath().contains("dragon")) return;
            boolean sailing = mc.player.isPassenger() || net.neoforged.fml.ModList.get().isLoaded("sable") && water > .75f && mc.player.onGround();
            String id;
            if (SmpClimateClient.eclipse > .25f) id = "musica.eclipse";
            else if (SmpClimateClient.aurora > .35f) id = "musica.aurora";
            else if (cave > 0) id = "musica.gruta";
            else if (place.equals("ceu")) id = "musica.ceu";
            else if (place.equals("sombria")) id = "musica.sombria";
            else if (people >= 3) id = "musica.vila";
            else if (place.startsWith("polo")) id = "musica.polo";
            else if (sailing && night < .5f) id = "musica.vela";
            else if (has("jungle", "rainforest", "tropical", "mangrove", "bamboo") && trees > .15f) id = "musica.selva";
            else if (night > .6f) id = "musica.noite";
            else id = "musica." + place;
            boolean strong = id.endsWith("eclipse") || id.endsWith("aurora");
            event.setMusic(strong ? track(id, 20, 200, true) : track(id, 1800, 6000, false));
        }
    }
}
