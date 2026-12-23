package com.com.toin.tpirateswg.tpirateswg;

import com.com.toin.tpirateswg.tpirateswg.NaturalIslands.Island;
import com.com.toin.tpirateswg.tpirateswg.SmpAtlas.Definition;
import com.com.toin.tpirateswg.tpirateswg.SmpAtlas.Site;
import com.com.toin.tpirateswg.tpirateswg.SmpEncounters.Spot;
import com.com.toin.tpirateswg.tpirateswg.SmpFleet.Mooring;
import com.com.toin.tpirateswg.tpirateswg.SmpModels.Cell;
import com.com.toin.tpirateswg.tpirateswg.SmpModels.Companion;
import com.com.toin.tpirateswg.tpirateswg.SmpModels.Model;
import com.com.toin.tpirateswg.tpirateswg.SmpModels.Placement;
import com.com.toin.tpirateswg.tpirateswg.SmpPorts.Plot;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;
import java.util.WeakHashMap;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.inventory.MerchantScreen;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.commands.arguments.EntityAnchorArgument.Anchor;
import net.minecraft.core.BlockPos;
import net.minecraft.core.DefaultedRegistry;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.Direction.Plane;
import net.minecraft.core.Holder.Reference;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.NoiseColumn;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.WorldDimensions;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.level.levelgen.presets.WorldPreset;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent.Post;
import net.neoforged.neoforge.event.entity.living.FinalizeSpawnEvent;

@EventBusSubscriber(
   modid = "tpirateswg",
   value = {Dist.CLIENT}
)
public final class NaturalClientQa {
   private static final Map<Mob, NaturalClientQa.SpawnSample> origins = Collections.synchronizedMap(new WeakHashMap<>());
   private static final String WORLD = System.getProperty("tpirateswg.clientQa", "");
   private static final String FRESH_SEED = System.getProperty("tpirateswg.clientFreshQaSeed", "");
   private static final boolean ARCHIVED_TERRAIN = Boolean.getBoolean("tpirateswg.compareArchivedTerrain");
   private static final boolean LOG_POSE_QA = Boolean.getBoolean("tpirateswg.logPoseQa");
   private static final boolean WALL_QA = Boolean.getBoolean("tpirateswg.wallQa");
   private static final boolean SMP_QA = Boolean.getBoolean("tpirateswg.smpClientQa");
   private static final boolean COAST_QA = SMP_QA && Boolean.getBoolean("tpirateswg.coastQa");
   private static final boolean APPROACHES = COAST_QA && Boolean.getBoolean("tpirateswg.approachesQa");
   private static final boolean INTERIORS = COAST_QA && Boolean.getBoolean("tpirateswg.interiorsQa");
   private static final boolean BEACHES = COAST_QA && Boolean.getBoolean("tpirateswg.beachesQa");
   private static final boolean DISTRICTS = COAST_QA && Boolean.getBoolean("tpirateswg.districtsQa");
   private static int pendingFrames;
   private static final int SETTLE_TICKS = 100;
   private static final String PREFIX = "qa-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss"));
   private static CompletableFuture<List<NaturalClientQa.Shot>> preparing;
   private static List<NaturalClientQa.Shot> shots;
   private static int next;
   private static int ticks;
   private static boolean dispatched;
   private static CompletableFuture<Void> cameraMove;
   private static int stableTicks;
   private static boolean previousHideGui;
   private static CameraType previousCameraType;
   private static boolean finished;
   private static boolean freshWorldStarted;
   private static boolean returnedToSpawn;
   private static boolean verifyPoses;
   private static String logPoseCapture;
   private static int logPoseSlot;
   private static long creationNanos;
   private static long joinMillis;
   private static final List<String> sceneSamples = new ArrayList<>();
   private static int measureTicks;
   private static final List<Integer> measuredFps = new ArrayList<>();
   private static final List<Long> measuredTickNanos = new ArrayList<>();
   private static SmpBlockMap blockMap;
   private static CompletableFuture<Boolean> mapping;

   @SubscribeEvent
   static void sampleSpawn(FinalizeSpawnEvent event) {
      if (SMP_QA && !System.getProperty("tpirateswg.islandsQa", "").isEmpty()) {
         origins.put(event.getEntity(), new NaturalClientQa.SpawnSample(event.getEntity().blockPosition().immutable(), event.getSpawnType()));
      }
   }

   private NaturalClientQa() {
   }

   @SubscribeEvent
   // Drive disposable QA on client ticks. Schedule world reads and player changes on the server.
   public static void afterClientTick(Post event) {
      if (WORLD.isEmpty() || finished) return;
      Minecraft client = Minecraft.getInstance();
      client.options.pauseOnLostFocus = false;
      if (!FRESH_SEED.isEmpty() && !freshWorldStarted && client.getOverlay() == null && client.screen != null
         && (client.screen instanceof TitleScreen || client.screen.getClass().getSimpleName().equals("DependencyWelcomeScreen"))) {
         // Com o pacote completo, o AnalogLib poe a tela de boas-vindas dele na frente do menu.
         var title = client.screen;
         freshWorldStarted = true;
         if (WORLD.matches("qa-[a-z0-9-]+") && !client.getLevelSource().levelExists(WORLD)) {
            client.options.renderDistance().set(SMP_QA ? 7 : (LOG_POSE_QA ? 16 : 12));
            client.options.simulationDistance().set(5);
            LevelSettings settings = new LevelSettings(
               WORLD,
               !SMP_QA && !LOG_POSE_QA ? GameType.CREATIVE : GameType.SURVIVAL,
               false,
               Difficulty.NORMAL,
               true,
               new GameRules(),
               WorldDataConfiguration.DEFAULT
            );
            ResourceKey<WorldPreset> preset = ResourceKey.create(
               Registries.WORLD_PRESET, ResourceLocation.fromNamespaceAndPath("tpirateswg", SMP_QA ? "smp" : "natural_islands")
            );
            WorldOptions options = new WorldOptions(Long.parseLong(FRESH_SEED), true, false);
            creationNanos = System.nanoTime();
            LogUtils.getLogger().warn("[PiratesWG QA] Criando mundo novo {} pela tela inicial com seed {}", WORLD, FRESH_SEED);
            client.createWorldOpenFlows()
               .createFreshLevel(
                  WORLD,
                  settings,
                  options,
                  registries -> {
                     WorldDimensions dimensions = ((WorldPreset)registries.registryOrThrow(Registries.WORLD_PRESET).getHolderOrThrow(preset).value())
                        .createWorldDimensions();
                     if (!ARCHIVED_TERRAIN) {
                        return dimensions;
                     } else {
                        NaturalBiomeSource source = ((NaturalChunkGenerator)dimensions.overworld()).naturalBiomes().withSubmergedShelf(false);
                        Reference<NoiseGeneratorSettings> archived = registries.registryOrThrow(Registries.NOISE_SETTINGS)
                           .getHolderOrThrow(NaturalNoise.TECTONIC_SETTINGS);
                        return dimensions.replaceOverworldGenerator(registries, new NaturalChunkGenerator(source, archived));
                     }
                  },
                  title
               );
         } else {
            finished = true;
            LogUtils.getLogger().error("[PiratesWG QA] Use um nome qa-* novo para a criação automatizada");
         }
         return;
      }
      IntegratedServer server = client.getSingleplayerServer();
      boolean guide = COAST_QA && Boolean.getBoolean("tpirateswg.guideQa");
      boolean market = COAST_QA && Boolean.getBoolean("tpirateswg.marketQa");
      String single = System.getProperty("tpirateswg.islandsQa", "");
      boolean voyage="1".equals(System.getenv("PIRATES_QA_VOYAGE"));
      boolean activity = voyage || SMP_QA && COAST_QA && freshWorldStarted
            && !"1".equals(System.getenv("PIRATES_QA_ACTIVITY_ONLY")) && switch (single) {
         case "ilha_do_coliseu", "ilha_dos_pequeninos", "ilha_real_dominada", "ilha_das_mares" -> true;
         default -> false;
      };
      if (server == null || client.player == null || client.level == null
            || !server.getWorldPath(LevelResource.ROOT).normalize().getFileName().toString().equals(WORLD)) return;

      if (SmpCinemaQa.ON) {
         SmpCinemaQa.tick(client, server);
         return;
      }

      if (SmpLodQa.ON) {
         SmpLodQa.tick(client, server);
         return;
      }
      if (SmpSurvivalQa.ON) {
         SmpSurvivalQa.tick(client, server);
         return;
      }
      // Leave menus open during the network test. Finish captures before touching the inventory.
      if (activity && shots != null && next == shots.size() && mapping == null && pendingFrames == 0) {
         try {
            if (!(voyage ? SmpClientQaVoyage.tick(client,server,single) : single.equals("ilha_das_mares") ? SmpClientQaTide.tick(client,server)
                    : SmpClientQaIslandTrade.tick(client, server, single, WORLD))) {
               return;
            }

            LogUtils.getLogger().warn("SMP coast completed");
         } catch (RuntimeException activityFailure) {
            client.options.keyShift.setDown(false);
            client.options.keyUp.setDown(false);
            client.options.keySprint.setDown(false);
            LogUtils.getLogger().error("SMP island activity failed", activityFailure);
         }

         finished = true;
         client.stop();
         return;
      }
      if (client.screen != null && !guide && !market) {
         if (Boolean.getBoolean("tpirateswg.volcanoGateQa") && client.level != null && client.level.getGameTime() % 40 == 0)
            LogUtils.getLogger().warn("SMP volcano gate QA screen open: {}", client.screen.getClass().getName());
         return;
      }
      if (market && (client.screen == null || client.screen instanceof MerchantScreen)) {
         SmpClientQaMarket.tick(client, server);
         return;
      }
      if (guide && SmpClientQa.readyForSurvey()) {
         SmpClientQaGuide.tick(client, server);
         return;
      }
      if (client.screen != null) {
         if (Boolean.getBoolean("tpirateswg.volcanoGateQa") && client.level != null && client.level.getGameTime() % 40 == 0)
            LogUtils.getLogger().warn("SMP volcano gate QA screen open: {}", client.screen.getClass().getName());
         return;
      }
      if (Boolean.getBoolean("tpirateswg.volcanoGateQa") && SmpVolcanoGateQa.tick(client, server, PREFIX)) return;
      if (SMP_QA && !APPROACHES && !INTERIORS && !DISTRICTS && !BEACHES
            && !(COAST_QA && SmpClientQa.readyForSurvey())) {
         if (freshWorldStarted || System.getProperty("tpirateswg.rejoinHull") != null)
            SmpClientQa.tick(client, server);
         return;
      }
      if (INTERIORS || COAST_QA && Boolean.getBoolean("tpirateswg.walkQa")) {
         SmpClientQaWalk.tick(client, server);
         return;
      }
      if (LOG_POSE_QA && (verifyPoses || FRESH_SEED.isEmpty() && !WALL_QA)) {
         verifyExistingLogPoses(client);
         return;
      }
      UUID player = client.player.getUUID();
      if (preparing == null) {
         if (creationNanos != 0L) {
            joinMillis = (System.nanoTime() - creationNanos) / 1000000L;
         }

         if (COAST_QA) {
            if (!APPROACHES && !DISTRICTS && !BEACHES) {
               System.out.println("SMP client completed local return");
            }

            preparing = server.submit(() -> coastShots(server));
         } else {
            preparing = server.submit(() -> prepare(server));
         }
         return;
      }
      if (shots == null) {
         if (!preparing.isDone()) {
            return;
         }

         try {
            shots = preparing.join();
            previousHideGui = client.options.hideGui;
            previousCameraType = client.options.getCameraType();
            client.options.setCameraType(CameraType.FIRST_PERSON);
            client.options.hideGui = true;
         } catch (RuntimeException verificationFailure) {
            finished = true;
            LogUtils.getLogger().error("[PiratesWG QA] A verificação do mundo falhou", verificationFailure);
            client.gui.getChat().addMessage(Component.literal("Pirates QA falhou. Consulte logs/latest.log."));
            if (!System.getProperty("tpirateswg.islandsQa", "").isEmpty()) {
               client.stop();
            }

            return;
         }
      }

      if (mapping != null) {
         if (!mapping.isDone()) {
            return;
         }

         if (!mapping.join()) {
            mapping = server.submit(() -> blockMap.finish(server.overworld(), true));
            return;
         }

         mapping = null;
      }
      if (next != shots.size()) {
         captureScene(client, server, player, shots.get(next));
      } else if (COAST_QA) {
         if (pendingFrames == 0) {
            if (!activity) {
               finished = true;
               LogUtils.getLogger().warn("SMP coast completed");
               client.stop();
            }
         }
      } else if (FRESH_SEED.isEmpty() || finishFreshRun(client, server, player)) {
         finished = !LOG_POSE_QA;
         client.options.hideGui = previousHideGui;
         client.options.setCameraType(previousCameraType);
         if (WALL_QA) {
            server.execute(() -> restoreSurvival(server, player));
         } else if (FRESH_SEED.isEmpty()) {
            server.execute(() -> position(server, player, shots.get(1)));
         }

         verifyPoses = LOG_POSE_QA;
         client.gui.getChat().addMessage(Component.literal("Pirates QA concluído. Capturas na pasta screenshots."));
         LogUtils.getLogger().warn("[PiratesWG QA] Capturas concluídas com prefixo {}", PREFIX);
      }
   }

   private static final java.util.Set<BlockPos> photographedNests = new java.util.HashSet<>();

   private static void nestView(Minecraft client, Shot shot) {
      boolean pasture=shot.name().startsWith("ilha_do_ovo-posto-");
      boolean canopy=shot.name().startsWith("ilha_dos_papagaios-");
      if ((!pasture && !canopy) || shot.name().contains("-ninho-") || shot.name().endsWith("-noite"))return;
      var level=client.level;
      if(level==null)return;
      String id=pasture?"ilha_do_ovo":"ilha_dos_papagaios";
      var middle=BlockPos.containing(shot.subject());
      var found=new java.util.ArrayList<BlockPos>();
      for(int dx=-5;dx<=5;dx++)for(int dz=-5;dz<=5;dz++) {
         int cx=(middle.getX()>>4)+dx, cz=(middle.getZ()>>4)+dz;
         var chunk=level.getChunkSource().getChunk(cx,cz,net.minecraft.world.level.chunk.status.ChunkStatus.FULL,false);
         if(chunk==null)continue;
         for(int sy=0;sy<chunk.getSections().length;sy++) {
            var section=chunk.getSections()[sy];
            if(!section.maybeHas(s->pasture?s.getBlock() instanceof SmpPastureNest:s.getBlock() instanceof SmpCanopyNest))continue;
            for(int y=0;y<16;y++)for(int x=0;x<16;x++)for(int z=0;z<16;z++) {
               var state=section.getBlockState(x,y,z);
               if(!(pasture?state.getBlock() instanceof SmpPastureNest:state.getBlock() instanceof SmpCanopyNest))continue;
               if(state.getValues().values().stream().noneMatch(Integer.valueOf(0)::equals))continue;
               var base=new BlockPos(cx*16+x,level.getSectionYFromSectionIndex(sy)*16+y,cz*16+z);
               if(!photographedNests.contains(base))found.add(base);
            }
         }
      }
      found.sort(java.util.Comparator.comparingDouble(p->p.distSqr(middle)));
      for(var base:found) {
         var egg=Vec3.atLowerCornerOf(base).add(1,1,1);
         for(int angle:new int[]{0,1,-1,2,-2,3,-3,4}) {
            var offset=new Vec3(0,pasture?.65:1.45,3.6).yRot((float)(angle*Math.PI/4));
            boolean clear=true;
            for(int i=4;i<=10;i++) {
               var p=BlockPos.containing(egg.add(offset.scale(i*.1)));
               if(!level.hasChunkAt(p) || !level.getBlockState(p).isAir()) {clear=false;break;}
            }
            if(!clear)continue;
            photographedNests.add(base);
            shots=new java.util.ArrayList<>(shots);
            shots.add(next+1,new Shot(id+"-ninho-"+photographedNests.size(),egg.add(offset),egg,false));
            LogUtils.getLogger().warn("SMP nest {} {}",id,base);
            return;
         }
      }
   }

   private static void captureScene(Minecraft client, IntegratedServer server, UUID player, Shot shot) {
      if (!dispatched) {
         if (COAST_QA
            && (
               shot.name().equals("reino-cais")
                  || next == 0
                     && (shot.name().startsWith("reino-") || !System.getProperty("tpirateswg.islandsQa", "").isEmpty())
            )) {
            client.options
               .renderDistance()
               .set(DISTRICTS ? 22 : (!System.getProperty("tpirateswg.islandsQa", "").isEmpty() ? 11 : 16));
            client.options.broadcastOptions();
         }

         if (!System.getProperty("tpirateswg.islandsQa", "").isEmpty()) {
            boolean approach = shot.name().equals("ilha_real_dominada-fundeio");
            boolean backdrop = royalBackdrop(shot.name());
            boolean tideView=shot.name().startsWith("ilha_das_mares-");
            boolean baratieView=shot.name().startsWith("baratie-");
            int distance = tideView ? 17 : baratieView ? 15 : approach ? 18 : (backdrop ? 14 : 11);
            if ((
                  baratieView || next > 0 && shots.get(next-1).name().startsWith("baratie-")
                     || tideView || next > 0 && shots.get(next-1).name().startsWith("ilha_das_mares-")
                     || shot.name().startsWith("ilha_real_dominada-")
                     || next > 0 && shots.get(next - 1).name().startsWith("ilha_real_dominada-")
               )
               && (Integer)client.options.renderDistance().get() != distance) {
               client.options.renderDistance().set(distance);
               client.options.broadcastOptions();
            }

            boolean wide = approach
               || shot.name().equals("ilha_real_dominada-posto-archery")
               || shot.name().endsWith("-posto-rt_shepherd_1")
               || shot.name().equals("ilha_do_coliseu-panorama")
               || shot.name().equals("ilha_das_mares-panorama")
               || shot.name().endsWith("-aerea") && !shot.name().startsWith("ilha_da_preguica-");
            client.options.fov().set(wide ? 100 : 70);
            int remake = shot.name().lastIndexOf("-rk");
            if (remake > 0) {
               client.options.renderDistance().set(Integer.parseInt(shot.name().substring(remake + 3)));
               client.options.broadcastOptions();
            }
         }

         dispatched = true;
         ticks = 0;
         stableTicks = 0;
         cameraMove = server.submit(() -> position(server, player, shot));
      } else if (cameraMove.isDone()) {
         cameraMove.join();
         ticks++;
         boolean arrived = client.player.position().distanceToSqr(shot.camera()) < 10.0;
         if (arrived) {
            client.player.lookAt(Anchor.EYES, shot.subject());
         }

         if (shot.name().contains("-rk")) {
            // Espera todos os chunks em volta da câmera, com limite de 100 s por vista.
            int far = (Integer)client.options.renderDistance().get() - 1, missing = 0;
            var eye = new net.minecraft.world.level.ChunkPos(BlockPos.containing(shot.camera()));
            for (int u = -far; u <= far; u++) for (int w = -far; w <= far; w++)
               if (u * u + w * w <= far * far && !client.level.getChunkSource().hasChunk(eye.x + u, eye.z + w)) missing++;
            stableTicks = arrived && missing == 0 ? stableTicks + 1 : 0;
            if (stableTicks < 60 && ticks < (shot.name().endsWith("-rk26") ? 2800 : 1300)) return;
            LogUtils.getLogger().warn("SMP remake QA {} ticks={} faltam={}", shot.name(), ticks, missing);
            pendingFrames++;
            Screenshot.grab(client.gameDirectory, PREFIX + "-" + shot.name().substring(0, shot.name().lastIndexOf("-rk")) + ".png", client.getMainRenderTarget(), outcome -> client.execute(() -> pendingFrames--));
            next++;
            dispatched = false;
            return;
         }
         boolean wall = shot.name().contains("muralha");
         BlockPos target = BlockPos.containing(shot.subject());
         boolean seaShot = !System.getProperty("tpirateswg.islandsQa", "").isEmpty() && shot.name().endsWith("-mar");
         boolean royalView = royalBackdrop(shot.name());
         // Inferno: lava animada impede a cena de estabilizar; fotografa apos 20 s em vez de esperar 50-150 s e perder a foto.
         boolean hellScene = shot.name().startsWith("anel_") || shot.name().startsWith("trono_do_nucleo") || shot.name().startsWith("ilha_da_lua")
            || shot.name().contains("-fumaca-"); // o alvo da pluma fica alem dos chunks carregados
         boolean landscape = royalView
            || shot.name().endsWith("-tracado")
            || shot.name().endsWith("-panorama")
            || shot.name().endsWith("-vila")
            || shot.name().contains("-borda-")
            || shot.name().endsWith("-crista");
         if ((seaShot || landscape && !(shot.name().startsWith("anel_") || shot.name().startsWith("trono_do_nucleo")) || shot.name().endsWith("-posto-apiary")) && client.level.hasChunkAt(target)
                 && !shot.name().startsWith("ilha_do_guarda_chuva-")) {
            target = client.level.getHeightmapPos(Types.WORLD_SURFACE, target).below();
         }

         boolean rendered = client.levelRenderer.countRenderedSections() >= (shot.nightVision() ? 1 : 8)
            && (wall ? wallChunksLoaded(client, (int)shot.subject().z) : client.levelRenderer.isSectionCompiled(target));
         if (rendered && shot.name().contains("tectonic") && !shot.name().contains("costa")) {
            BlockPos center = BlockPos.containing(shot.subject());

            for (int dz = -112; dz <= 112 && rendered; dz += 112) {
               for (int dx = -112; dx <= 112 && rendered; dx += 112) {
                  BlockPos tile = center.offset(dx, 0, dz);
                  LevelChunk chunk = client.level
                     .getChunkSource()
                     .getChunk(tile.getX() >> 4, tile.getZ() >> 4, ChunkStatus.FULL, false);
                  rendered = chunk != null;
               }
            }
         }

         boolean aerial = COAST_QA && shot.name().endsWith("-aerea");
         boolean kingdom = COAST_QA && shot.name().startsWith("reino-");
         if ((aerial || kingdom) && rendered) {
            BlockPos center = BlockPos.containing(shot.subject());

            for (int dx = -48; dx <= 48; dx += 16) {
               for (int dz = -48; dz <= 48; dz += 16) {
                  BlockPos tile = center.offset(dx, -5, dz);
                  rendered &= client.level.getChunkSource().hasChunk(tile.getX() >> 4, tile.getZ() >> 4);
               }
            }
         }

         if (aerial && shot.name().startsWith("ilha_")) {
            BlockPos center = BlockPos.containing(shot.subject());
            int radius = (int)Math.min(240.0, shot.camera().y - 76.0);

            for (int x = -radius; x <= radius && rendered; x += 16) {
               for (int z = -radius; z <= radius; z += 16) {
                  if (x * x + z * z <= radius * radius) {
                     rendered &= client.level.getChunkSource().hasChunk(center.getX() + x >> 4, center.getZ() + z >> 4);
                  }
               }
            }

            stableTicks = arrived && rendered ? stableTicks + 1 : 0;
            rendered &= stableTicks >= 35;
         }

         if (shot.name().equals("ilha_real_dominada-fundeio")) {
            for (int u = -32; u <= 32 && rendered; u += 16) {
               for (int v = -64; v <= 144; v += 16) {
                  rendered &= client.level.getChunkSource().hasChunk(target.getX() + u >> 4, target.getZ() + v >> 4);
               }
            }

            stableTicks = arrived && rendered ? stableTicks + 1 : 0;
            rendered &= stableTicks >= 110;
         }

         if (seaShot) {
            BlockPos center = BlockPos.containing(shot.subject());

            for (int dx = -64; dx <= 64 && rendered; dx += 16) {
               for (int dz = -64; dz <= 32; dz += 16) {
                  rendered &= client.level.getChunkSource().hasChunk(center.getX() + dx >> 4, center.getZ() + dz >> 4);
               }
            }

            stableTicks = arrived && rendered ? stableTicks + 1 : 0;
            rendered &= stableTicks >= 55;
         }

         if ((
               landscape
                  || shot.name().endsWith("-atividade")
                  || shot.name().contains("-achado-")
                  || shot.name().contains("-posto-")
                  || shot.name().contains("-frota-")
            )
            && !kingdom) {
            BlockPos center = BlockPos.containing(shot.subject());

            for (int dx = -80; dx <= 80 && rendered; dx += 16) {
               for (int dz = -80; dz <= 80; dz += 16) {
                  rendered &= client.level.getChunkSource().hasChunk(center.getX() + dx >> 4, center.getZ() + dz >> 4);
               }
            }

            stableTicks = arrived && rendered ? stableTicks + 1 : 0;
            boolean backgroundReady = true;
            if (royalView) {
               BlockPos eye = BlockPos.containing(shot.camera());

               for (int u = -12; u <= 12 && backgroundReady; u++) {
                  for (int v = -12; v <= 12; v++) {
                     if (u * u + v * v <= 144
                        && !client.level.getChunkSource().hasChunk((eye.getX() >> 4) + u, (eye.getZ() >> 4) + v)) {
                        backgroundReady = false;
                     }
                  }
               }
            }

            if (!backgroundReady) {
               stableTicks = 0;
            }

            rendered &= stableTicks >= (royalView ? 155 : (landscape ? 125 : 30));
         }

         if (kingdom && rendered && (shot.name().equals("reino-porto") || shot.name().equals("reino-cais"))) {
            for (int x = -256; x <= -128; x += 16) {
               for (int zx = -80; zx <= 80; zx += 16) {
                  rendered &= client.level.getChunkSource().hasChunk(x >> 4, zx >> 4);
               }
            }
         }

         if (kingdom) {
            stableTicks = arrived && rendered ? stableTicks + 1 : 0;
            int required = shot.name().equals("reino-cais") ? 260 : 60;
            if (stableTicks < required && ticks < 1000) {
               return;
            }

            rendered &= stableTicks >= required;
         }

         if (System.getProperty("tpirateswg.islandsQa", "").isEmpty() || !shot.name().endsWith("-noite") || ticks >= 145) {
            if (ticks >= (kingdom ? 215 : (aerial ? 135 : (COAST_QA ? 55 : (wall ? 200 : 100))))
               && (
                  arrived && rendered
                     || ticks >= 100 * (!landscape && !shot.name().contains("-posto-") ? (aerial ? 22 : 10) : 30)
                     || hellScene && ticks >= 400
               )) {
               if (arrived && rendered || hellScene && arrived) {
                  if (!System.getProperty("tpirateswg.islandsQa", "").isEmpty()) {
                     if (shot.name().endsWith("-panorama") || shot.name().endsWith("-noite")) {
                        inspectIsland(client, shot);
                        if(shot.name().equals("bioma_clover_plains-panorama")) {
                           var extra=new java.util.ArrayList<Shot>();
                           var seen=new java.util.HashSet<String>();
                           var centre=shot.subject();
                           var samples=NaturalChunkGenerator.CLOVER_SAMPLES.stream()
                              .filter(s->s.foot().closerToCenterThan(centre,140))
                              .sorted(java.util.Comparator.comparingDouble(s->s.foot().distToCenterSqr(centre))).toList();
                           for(var tree:samples) {
                              if(!seen.add(tree.name()))continue;
                              var foot=Vec3.atCenterOf(tree.foot());
                              double h=tree.height();
                              var camera=foot.add(new Vec3(9,h+17,24).yRot((float)(-tree.turn()*Math.PI/2)));
                              extra.add(new Shot("bioma_clover_plains-"+tree.name(),camera,foot.add(0,h*.63,0),false));
                              if(tree.name().equals("clover_giant"))
                                 extra.add(new Shot("bioma_clover_plains-copa",foot.add(0,h+24,1),foot.add(0,h-6,0),false));
                           }
                           shots=new java.util.ArrayList<>(shots);
                           shots.addAll(next+1,extra);
                        }
                     }

                     nestView(client,shot);
                     mapping = server.submit(() -> surveyBlocks(server, shot));
                  }

                  if (shot.name().equals("reino-guindaste-noite")) {
                     int lit = 0;
                     int min = 15;

                     for (int x = -198; x <= -174; x++) {
                        BlockPos feet = new BlockPos(x, 64, 29);
                        int light = client.level.getBrightness(LightLayer.BLOCK, feet);
                        Block floor = x <= -176 ? Blocks.STONE_BRICKS : Blocks.GRASS_BLOCK;
                        if (light > 0
                           && client.level.isEmptyBlock(feet)
                           && client.level.isEmptyBlock(feet.above())
                           && client.level.getBlockState(feet.below()).is(floor)) {
                           lit++;
                        } else {
                           System.out
                              .println(
                                 "SMP quay failure "
                                    + feet
                                    + " light="
                                    + light
                                    + " floor="
                                    + client.level.getBlockState(feet.below())
                              );
                        }

                        min = Math.min(min, light);
                     }

                     System.out.println("SMP quay lit " + lit + "/25 min=" + min);
                  }

                  if (APPROACHES || DISTRICTS) {
                     System.out
                        .println(
                           "SMP approach "
                              + shot.name()
                              + " camera="
                              + shot.camera()
                              + " target="
                              + shot.subject()
                              + " chunks="
                              + client.options.renderDistance().get()
                        );
                  }

                  if (!FRESH_SEED.isEmpty()) {
                     sceneSamples.add(
                        shot.name()
                           + "="
                           + client.getFps()
                           + " FPS/"
                           + (double)server.getAverageTickTimeNanos() / 1000000.0
                           + " ms/tick"
                     );
                  }

                  if (!shot.name().startsWith("vistoria-")) {
                     String name = PREFIX + "-" + shot.name() + ".png";
                     if (COAST_QA) {
                        pendingFrames++;
                     }

                     Screenshot.grab(client.gameDirectory, name, client.getMainRenderTarget(), outcome -> {
                        if (COAST_QA) {
                           client.execute(() -> pendingFrames--);
                        }

                        LogUtils.getLogger().warn("[PiratesWG QA] {}", outcome.getString());
                     });
                  }
               } else {
                  LogUtils.getLogger().warn("[PiratesWG QA] A cena {} não terminou de renderizar", shot.name());
               }

               next++;
               dispatched = false;
            }
         }
      }
   }

   // Require the distant tree line and the keep to render before taking a coastal shot.
   private static boolean royalBackdrop(String name) {
      return name.equals("ilha_real_dominada-panorama")
         || name.equals("ilha_real_dominada-vila")
         || name.equals("ilha_real_dominada-destino")
         || name.startsWith("ilha_real_dominada-frota-");
   }

   @SubscribeEvent(
      priority = EventPriority.LOWEST
   )
   public static void captureLogPose(net.neoforged.neoforge.client.event.RenderGuiEvent.Post event) {
      if (logPoseCapture != null) {
         Minecraft client = Minecraft.getInstance();
         Screenshot.grab(
            client.gameDirectory,
            PREFIX + "-" + logPoseCapture + ".png",
            client.getMainRenderTarget(),
            outcome -> LogUtils.getLogger().warn("[PiratesWG QA] {}", outcome.getString())
         );
         logPoseCapture = null;
      }
   }

   private static void verifyExistingLogPoses(Minecraft client) {
      Inventory inventory = client.player.getInventory();
      if (logPoseSlot >= ModRegistries.LOG_POSES.size()) {
         inventory.selected = 3;
         finished = true;
      } else {
         LoguePoseItem pose = (LoguePoseItem)((Supplier)ModRegistries.LOG_POSES.get(logPoseSlot)).get();
         if (!inventory.getItem(logPoseSlot).is(pose)) {
            LogUtils.getLogger().error("[PiratesWG QA] Log Pose ausente no slot {}", logPoseSlot);
            finished = true;
         } else {
            if (++ticks == 1) {
               inventory.selected = logPoseSlot;
            }

            if (ticks >= 30) {
               logPoseCapture = "log-pose-" + pose.sea().name().toLowerCase(Locale.ROOT) + "-" + pose.heads();
               logPoseSlot++;
               ticks = 0;
            }
         }
      }
   }

   private static List<NaturalClientQa.Shot> prepare(IntegratedServer server) {
      ServerLevel level = server.overworld();
      if (level.getChunkSource().getGenerator() instanceof NaturalChunkGenerator generator) {
         LogUtils.getLogger().warn("[PiratesWG QA] Gerador natural carregado no cliente; conferindo os chunks da prova.");
         if (WALL_QA) {
            return wallShots(level, generator);
         } else if (generator.usesCoastalSettings() || !FRESH_SEED.isEmpty()) {
            ArrayList<NaturalClientQa.Shot> scenes = new ArrayList<>(prepareCoast(generator, level));
            if (LOG_POSE_QA && generator.hasSeaBarriers()) {
               scenes.addAll(wallShots(level, generator));
            }

            return List.copyOf(scenes);
         } else if (generator.usesTectonic()) {
            return prepareTectonic(generator, level);
         } else {
            BlockPos summit = new BlockPos(502, 203, 503);
            ChunkAccess summitChunk = level.getChunk(summit);
            int ground = summitChunk.getHeight(Types.OCEAN_FLOOR, summit.getX() & 15, summit.getZ() & 15);
            Holder<Biome> summitBiome = level.getBiome(summit);
            Holder<Biome> deepBiome = level.getBiome(summit.atY(-25));
            BlockPos sea = new BlockPos(-3, 62, -3);
            ChunkAccess seaChunk = level.getChunk(sea);
            BlockState seaSurface = seaChunk.getBlockState(sea);
            boolean ice = seaSurface.is(Blocks.ICE) || seaSurface.is(Blocks.PACKED_ICE) || seaSurface.is(Blocks.BLUE_ICE);
            boolean seaMatches = level.getSeaLevel() == 63
               && (ice || seaSurface.getFluidState().is(Fluids.WATER))
               && seaChunk.getFluidState(sea.above()).isEmpty();
            if (ground == summit.getY()
               && summitBiome.equals(deepBiome)
               && ((ResourceKey)summitBiome.unwrapKey().orElseThrow()).location().toString().equals("tpirateswg_studio:qa_enseada")
               && seaMatches) {
               LogUtils.getLogger()
                  .warn(
                     "[PiratesWG QA] Coluna esculpida Y={}, mar Y=62, bioma {} verticalmente uniforme",
                     ground,
                     ((ResourceKey)summitBiome.unwrapKey().orElseThrow()).location()
                  );
               NaturalIslands layout = generator.naturalBiomes().layout();
               Island island = layout.cell(0, -1);
               if (!island.occupied()) {
                  island = layout.cell(-1, 0);
               }

               if (!island.occupied()) {
                  for (int z = -4; z <= 4 && !island.occupied(); z++) {
                     for (int x = -4; x <= 4 && !island.occupied(); x++) {
                        if (x != 0 || z != 0) {
                           island = layout.cell(x, z);
                        }
                     }
                  }
               }

               if (!island.occupied()) {
                  throw new IllegalStateException("Ilha procedural para avaliação não encontrada.");
               } else {
                  RandomState random = level.getChunkSource().randomState();
                  int xx = island.x();
                  int z = island.z();
                  int top = generator.getBaseHeight(xx, z, Types.OCEAN_FLOOR_WG, level, random) - 1;
                  Vec3 land = new Vec3((double)xx, (double)top, (double)z);
                  int coast = xx;

                  while (coast > xx - 420 && generator.getBaseHeight(coast, z, Types.OCEAN_FLOOR_WG, level, random) > 63) {
                     coast -= 8;
                  }

                  ArrayList<NaturalClientQa.Shot> result = new ArrayList<>();
                  result.add(
                     new NaturalClientQa.Shot("01-vista-aerea", new Vec3((double)(xx + 4), (double)Math.min(295, top + 59), (double)(z + 9)), land, false)
                  );
                  result.add(
                     new NaturalClientQa.Shot(
                        "02-costa", new Vec3((double)(coast - 31), 70.0, (double)z), new Vec3((double)(coast + 30), 74.0, (double)z), false
                     )
                  );
                  NaturalClientQa.Shot cave = cave(generator, level, xx, z);
                  if (cave != null) {
                     result.add(cave);
                  } else {
                     LogUtils.getLogger().warn("[PiratesWG QA] Não foi encontrado espaço aberto para a câmera subterrânea");
                  }

                  return List.copyOf(result);
               }
            } else {
               throw new IllegalStateException(
                  "Esperava Y=203 e o bioma da escultura. Y medido="
                     + ground
                     + ", biomas="
                     + ((ResourceKey)summitBiome.unwrapKey().orElseThrow()).location()
                     + "/"
                     + ((ResourceKey)deepBiome.unwrapKey().orElseThrow()).location()
                     + ", mar Y=62="
                     + seaMatches
               );
            }
         }
      } else {
         throw new IllegalStateException("O mundo de testes não usa o gerador natural.");
      }
   }

   private static boolean wallChunksLoaded(Minecraft client, int z) {
      for (int dz : new int[]{-64, 0, 64}) {
         for (int dx : new int[]{-64, 0, 64}) {
            if (client.level.getChunkSource().getChunk(dx >> 4, z + dz >> 4, ChunkStatus.FULL, false) == null) {
               return false;
            }
         }
      }

      return true;
   }

   private static List<NaturalClientQa.Shot> wallShots(ServerLevel level, NaturalChunkGenerator generator) {
      if (!generator.hasSeaBarriers()) {
         throw new IllegalStateException("Muralhas desativadas no save de teste.");
      } else {
         ArrayList<NaturalClientQa.Shot> scenes = new ArrayList<>();
         int sea = generator.getSeaLevel();

         for (int z : new int[]{-2000, 2000}) {
            BlockPos passage = new BlockPos(0, sea - 1, z);
            ChunkAccess channel = level.getChunk(passage);
            if (!channel.getFluidState(passage).is(Fluids.WATER)
               || !channel.getBlockState(passage.above()).isAir()
               || !channel.getBlockState(passage.atY(sea + 140)).blocksMotion()) {
               throw new IllegalStateException("Parede ou canal navegável ausente em Z=" + z);
            }

            int side = Integer.signum(z);
            String label = side < 0 ? "04-muralha-larimar" : "05-muralha-heliotropio";
            scenes.add(
               new NaturalClientQa.Shot(
                  label, new Vec3((double)(side * 46), (double)(sea + 46), (double)(z + side * 142)), new Vec3(0.0, (double)(sea + 70), (double)z), false
               )
            );
         }

         return List.copyOf(scenes);
      }
   }

   private static void restoreSurvival(IntegratedServer server, UUID playerId) {
      ServerPlayer player = server.getPlayerList().getPlayer(playerId);
      if (player != null) {
         ServerLevel world = server.overworld();
         BlockPos spawn = world.getSharedSpawnPos();
         player.removeEffect(MobEffects.NIGHT_VISION);
         player.setGameMode(GameType.SURVIVAL);
         player.teleportTo(world, (double)spawn.getX() + 0.5, (double)(spawn.getY() + 1), (double)spawn.getZ() + 0.5, 0.0F, 0.0F);
      }
   }

   private static boolean finishFreshRun(Minecraft client, IntegratedServer server, UUID playerId) {
      if (!returnedToSpawn) {
         returnedToSpawn = true;
         server.execute(() -> {
            ServerPlayer player = server.getPlayerList().getPlayer(playerId);
            if (player != null) {
               ServerLevel world = server.overworld();
               BlockPos spawn = world.getSharedSpawnPos();
               player.removeEffect(MobEffects.NIGHT_VISION);
               player.setGameMode(LOG_POSE_QA ? GameType.SURVIVAL : GameType.CREATIVE);
               player.teleportTo(world, (double)spawn.getX() + 0.5, (double)(spawn.getY() + 1), (double)spawn.getZ() + 0.5, 0.0F, 0.0F);
               if (LOG_POSE_QA) {
                  ModRegistries.LOG_POSES.forEach(pose -> player.getInventory().add(((LoguePoseItem)pose.get()).getDefaultInstance()));
                  player.getInventory().add(Items.OAK_BOAT.getDefaultInstance());
                  player.displayClientMessage(Component.literal("Log Poses no inventário. Use /logpose info para inspecionar a bússola."), false);
               }
            }
         });
         if (LOG_POSE_QA) {
            client.player.getInventory().selected = 3;
         }
      }

      measureTicks++;
      if (measureTicks >= 60 && measureTicks % 20 == 0) {
         measuredFps.add(client.getFps());
         measuredTickNanos.add(server.getAverageTickTimeNanos());
      }

      if (measureTicks < 300) {
         return false;
      } else {
         measuredFps.sort(Integer::compareTo);
         measuredTickNanos.sort(Long::compareTo);
         long[] snapshot = (long[])server.getTickTimesNanos().clone();
         Arrays.sort(snapshot);
         JsonObject stats = new JsonObject();
         stats.addProperty("world", WORLD);
         stats.addProperty("seed", FRESH_SEED);
         stats.addProperty("render_distance", (Number)client.options.renderDistance().get());
         stats.addProperty("join_ms", joinMillis);
         stats.addProperty("median_fps", measuredFps.get(measuredFps.size() / 2));
         stats.addProperty("min_fps", measuredFps.getFirst());
         stats.addProperty("median_mspt", (double)measuredTickNanos.get(measuredTickNanos.size() / 2).longValue() / 1000000.0);
         stats.addProperty("p95_mspt", (double)snapshot[95] / 1000000.0);
         stats.addProperty("committed_heap_mb", Runtime.getRuntime().totalMemory() / 1048576L);
         stats.add("scenes", new Gson().toJsonTree(sceneSamples));
         Path folder = client.gameDirectory.toPath().resolve("qa").resolve(WORLD);

         try {
            Files.createDirectories(folder);
            Files.writeString(folder.resolve("desempenho.json"), new GsonBuilder().setPrettyPrinting().create().toJson(stats));
         } catch (IOException writeFailure) {
            LogUtils.getLogger().warn("[PiratesWG QA] Não foi possível salvar as medidas", writeFailure);
         }

         LogUtils.getLogger().warn("[PiratesWG QA] {}", stats);
         server.execute(() -> server.saveEverything(true, true, false));
         return true;
      }
   }

   private static List<NaturalClientQa.Shot> prepareCoast(NaturalChunkGenerator generator, ServerLevel level) {
      BlockPos spawn = level.getSharedSpawnPos();
      Island island = generator.naturalBiomes().layout().cellAt(spawn.getX(), spawn.getZ());
      Holder<Biome> biome = generator.naturalBiomes().islandBiome(spawn.getX(), spawn.getZ());
      if (level.getBiome(spawn).equals(biome) && level.getBiome(spawn.atY(-24)).equals(biome)) {
         int x = spawn.getX();
         int z = spawn.getZ();
         int y = spawn.getY();
         int shore = x;
         RandomState state = level.getChunkSource().randomState();

         while (shore > x - 360 && generator.getBaseHeight(shore, z, Types.OCEAN_FLOOR_WG, level, state) > 64) {
            shore -= 12;
         }

         ArrayList<NaturalClientQa.Shot> scenes = new ArrayList<>();
         scenes.add(new NaturalClientQa.Shot("01-ilha-aerea", new Vec3((double)(x - 65), (double)(y + 54), (double)(z - 45)), Vec3.atCenterOf(spawn), false));
         scenes.add(
            new NaturalClientQa.Shot("02-praia", new Vec3((double)(shore - 28), 70.0, (double)(z - 25)), new Vec3((double)(shore + 20), 71.0, (double)z), false)
         );
         NaturalClientQa.Shot cavern = cave(generator, level, island.x(), island.z());
         if (cavern != null) {
            scenes.add(cavern);
         }

         for (int dz : new int[]{-148, 148}) {
            for (int dx : new int[]{-148, 148}) {
               int px = island.x() + dx;
               int pz = island.z() + dz;
               int top = generator.getBaseHeight(px, pz, Types.OCEAN_FLOOR_WG, level, state);
               scenes.add(
                  new NaturalClientQa.Shot(
                     "vistoria-" + dx + "-" + dz,
                     new Vec3((double)px, (double)(top + 47), (double)pz),
                     new Vec3((double)(px + 10), (double)(top - 1), (double)(pz + 15)),
                     false
                  )
               );
            }
         }

         LogUtils.getLogger().warn("[PiratesWG QA] Spawn novo {} e bioma {}", spawn, ((ResourceKey)biome.unwrapKey().orElseThrow()).location());
         return List.copyOf(scenes);
      } else {
         throw new IllegalStateException("O spawn saiu do bioma da ilha");
      }
   }

   private static List<NaturalClientQa.Shot> prepareTectonic(NaturalChunkGenerator generator, ServerLevel level) {
      BlockPos peak = new BlockPos(480, 120, 512);
      ChunkAccess chunk = level.getChunk(peak);
      int ground = chunk.getHeight(Types.OCEAN_FLOOR, peak.getX() & 15, peak.getZ() & 15);
      Holder<Biome> surface = level.getBiome(peak.atY(ground));
      Holder<Biome> deep = level.getBiome(peak.atY(-25));
      String studioBiome = ((ResourceKey)surface.unwrapKey().orElseThrow()).location().toString();
      if (ground > generator.getSeaLevel() && surface.equals(deep) && studioBiome.equals("tpirateswg_studio:qa_tectonic")) {
         LogUtils.getLogger().warn("[PiratesWG QA] Tectonic ativo, cume Y={}, bioma uniforme {}", ground, studioBiome);
         int x = peak.getX();
         int z = peak.getZ();
         Vec3 land = Vec3.atCenterOf(peak.atY(ground));
         int coast = x;
         RandomState random = level.getChunkSource().randomState();

         while (coast > x - 420 && generator.getBaseHeight(coast, z, Types.OCEAN_FLOOR_WG, level, random) > 63) {
            coast -= 8;
         }

         ArrayList<NaturalClientQa.Shot> result = new ArrayList<>();
         result.add(new NaturalClientQa.Shot("01-tectonic-vista-superior", new Vec3((double)x, (double)(ground + 200), (double)(z + 1)), land, false));
         result.add(
            new NaturalClientQa.Shot(
               "02-tectonic-relevo", new Vec3((double)(x - 169), (double)(ground + 46), (double)(z + 122)), land.subtract(0.0, 38.0, 0.0), false
            )
         );
         result.add(
            new NaturalClientQa.Shot(
               "03-tectonic-costa", new Vec3((double)(coast - 31), 70.0, (double)z), new Vec3((double)(coast + 30), 74.0, (double)z), false
            )
         );
         NaturalClientQa.Shot underground = cave(generator, level, x, z);
         if (underground != null) {
            result.add(underground);
         }

         return List.copyOf(result);
      } else {
         throw new IllegalStateException("Tectonic: cume Y=" + ground + ", bioma " + studioBiome);
      }
   }

   private static NaturalClientQa.Shot cave(NaturalChunkGenerator generator, ServerLevel level, int x, int z) {
      RandomState random = level.getChunkSource().randomState();

      for (int dz = -84; dz <= 84; dz += 12) {
         for (int dx = -84; dx <= 84; dx += 12) {
            int targetX = x + dx;
            int targetZ = z + dz;
            NoiseColumn column = generator.getBaseColumn(targetX, targetZ, level, random);

            for (int y = 52; y >= -45; y -= 3) {
               if (column.getBlock(y - 1).isAir() && column.getBlock(y + 2).isAir()) {
                  BlockPos p = new BlockPos(targetX, y, targetZ);
                  if (level.isEmptyBlock(p) && level.isEmptyBlock(p.above()) && level.isEmptyBlock(p.north(3))) {
                     return new NaturalClientQa.Shot("03-caverna", Vec3.atCenterOf(p), new Vec3((double)targetX + 0.5, (double)y, (double)(targetZ - 10)), true);
                  }
               }
            }
         }
      }

      return null;
   }

   // Read only chunks delivered to the disposable client. Keep missing map pixels transparent.
   private static boolean surveyBlocks(IntegratedServer server, NaturalClientQa.Shot shot) {
      ServerLevel level = server.overworld();
      NaturalBiomeSource source = ((NaturalChunkGenerator)level.getChunkSource().getGenerator()).naturalBiomes();
      String id = shot.name().split("-", 2)[0];
      if (shot.name().endsWith("-visita-atividade"))return true;
      if (shot.name().endsWith("-atividade")) {
         if(id.equals("ilha_dos_correios") || id.equals("ilha_dos_moinhos")) {
            var gen=(NaturalChunkGenerator)level.getChunkSource().getGenerator();
            var at=BlockPos.containing(shot.subject());
            var island=source.layout().cellAt(at.getX(),at.getZ());
            var sites=gen.routes.plan(gen,island,level,level.getChunkSource().randomState());
            if(shot.name().endsWith("-entrada-atividade")) {
               int checked=0,blocked=0;
               var lot=sites.getFirst();
               for(var cell:lot.model().cells()) {
                  if(cell.y()!=1 || !(cell.state().getBlock() instanceof net.minecraft.world.level.block.DoorBlock))continue;
                  checked++;
                  var door=lot.at(cell);
                  var normal=cell.state().getValue(net.minecraft.world.level.block.DoorBlock.FACING);
                  if(!level.hasChunkAt(door) || !level.getBlockState(door).is(cell.state().getBlock())
                        || !level.getBlockState(door.above()).is(cell.state().getBlock()))blocked++;
                  for(int side:new int[]{-1,1}) {
                     var feet=door.relative(normal,side);
                     if(!level.hasChunkAt(feet)) {blocked++;continue;}
                     for(int h=0;h<2;h++) {
                        var atFace=feet.above(h);
                        var state=level.getBlockState(atFace);
                        if(!state.getCollisionShape(level,atFace).isEmpty()
                              && !(state.getBlock() instanceof net.minecraft.world.level.block.DoorBlock)) {
                           LogUtils.getLogger().warn("SMP doorway obstruction {} {} {}",id,atFace,state);
                           blocked++;
                        }
                     }
                     if(level.getBlockState(feet.below()).getCollisionShape(level,feet.below()).isEmpty()
                           && level.getBlockState(feet.below(2)).getCollisionShape(level,feet.below(2)).isEmpty())blocked++;
                  }
               }
               LogUtils.getLogger().warn("SMP doorway {} checked={} blocked={}",id,checked,blocked);
               return true;
            }
            for(var lot:sites) {
               if(!lot.name().equals("grain_workshop") && !lot.name().equals("mail_tower"))continue;
               int active=0;
               for(var cell:lot.model().cells()) {
                  if(!cell.state().hasBlockEntity())continue;
                  var pos=lot.at(cell);
                  if(!level.hasChunkAt(pos) || level.getBlockEntity(pos)==null
                        || !level.getBlockState(pos).is(cell.state().getBlock()))
                     throw new IllegalStateException("Missing station entity "+cell.state()+" at "+pos);
                  active++;
               }
               if(active==0)throw new IllegalStateException("Empty station "+lot.name());
               LogUtils.getLogger().warn("SMP active station {} entities={}",lot.name(),active);
            }
         }
         return true;
      }
      if (shot.name().endsWith("-panorama") || blockMap == null) {
         Site site = source.chart().sites().filter(s -> s.definition().id().equals(id)).findFirst().orElseThrow();
         blockMap = new SmpBlockMap(level, site);
      }

      if (shot.name().equals("ilha_real_dominada-destino")) {
         BlockPos base = BlockPos.containing(shot.subject()).below(7);
         int accessible = 0;

         for (Cell cell : SmpModels.coastal("keep", 0).cells()) {
            if (cell.state().is(Blocks.CHEST) || cell.state().is(Blocks.BARREL)) {
               BlockPos at = base.offset(cell.x() - 17, cell.y(), cell.z() - 15);
               LevelChunk chunk = level.getChunkSource().getChunkNow(at.getX() >> 4, at.getZ() >> 4);
               if (chunk != null && chunk.getBlockState(at).is(cell.state().getBlock()) && chunk.getBlockState(at).getMenuProvider(level, at) != null) {
                  accessible++;
               } else {
                  LogUtils.getLogger().warn("SMP blocked treasury {}", at);
               }
            }
         }

         LogUtils.getLogger().warn("SMP royal menu providers {}", accessible);
      }

      blockMap.visible(level, BlockPos.containing(shot.camera()));
      return !shot.name().endsWith("-noite") || blockMap.finish(level, Boolean.getBoolean("tpirateswg.wholeMap"));
   }

   private static void inspectIsland(Minecraft client, NaturalClientQa.Shot shot) {
      BlockPos center = BlockPos.containing(shot.subject());
      MutableBlockPos pos = new MutableBlockPos();
      TreeMap<String, Integer> blocks = new TreeMap<>();
      DefaultedRegistry<Block> ids = BuiltInRegistries.BLOCK;

      for (int dx = -120; dx <= 120; dx += 4) {
         for (int dz = -120; dz <= 120; dz += 4) {
            int x = center.getX() + dx;
            int z = center.getZ() + dz;
            LevelChunk chunk = client.level.getChunkSource().getChunk(x >> 4, z >> 4, ChunkStatus.FULL, false);
            if (chunk != null) {
               int h = chunk.getHeight(Types.WORLD_SURFACE, x & 15, z & 15);

               for (int y = h; y >= Math.max(63, h - 12); y--) {
                  BlockState state = chunk.getBlockState(pos.set(x, y, z));
                  if (!state.isAir()) {
                     ResourceLocation key = ids.getKey(state.getBlock());
                     if (!key.getNamespace().equals("minecraft") || key.getPath().equals("bamboo") || key.getPath().equals("wheat")) {
                        blocks.merge(key.toString(), 1, Integer::sum);
                     }
                  }
               }
            }
         }
      }

      ResourceLocation biome = ((ResourceKey)client.level.getBiome(center.atY(80)).unwrapKey().orElseThrow()).location();
      LogUtils.getLogger().warn("SMP sampled {} biome={} blocks={}", new Object[]{shot.name(), biome, blocks});
      IntegratedServer server = client.getSingleplayerServer();
      if (server != null) {
         server.execute(
            () -> {
               ServerLevel level = server.overworld();
               TreeMap<String, Integer> residents = new TreeMap<>();

               for (Animal animal : level.getEntitiesOfClass(Animal.class, new AABB(center.atY(85)).inflate(220.0, 70.0, 220.0))) {
                  ResourceLocation keyxx = BuiltInRegistries.ENTITY_TYPE.getKey(animal.getType());
                  residents.merge(keyxx.toString(), 1, Integer::sum);
               }

               LogUtils.getLogger().warn("SMP resident sample {} {}", shot.name(), residents);
               if (level.getChunkSource().getGenerator() instanceof NaturalChunkGenerator generator) {
                  NaturalBiomeSource source = generator.naturalBiomes();
                  if (source.chart() != null) {
                     if (shot.name().equals("ilha_dos_moinhos-panorama")) {
                        Island island = source.layout().cellAt(center.getX(), center.getZ());

                        for (int[] offset : new int[][]{{16, 1}, {17, 1}, {17, 2}}) {
                           BlockPos at = new BlockPos(island.x() + offset[0], 80 + offset[1], island.z() - 34);
                           if (level.hasChunkAt(at)) {
                              LogUtils.getLogger()
                                 .warn("SMP mill {} {} entity={}", new Object[]{at, level.getBlockState(at), level.getBlockEntity(at) != null});
                           }
                        }
                     }

                     TreeMap<String, Integer> layers = new TreeMap<>();

                     for (Mob mob : level.getEntitiesOfClass(Mob.class, new AABB(center.atY(64)).inflate(220.0, 128.0, 220.0))) {
                        BlockPos p = mob.blockPosition();
                        Island island = source.layout().cellAt(p.getX(), p.getZ());
                        Definition def = source.chart().definition(island);
                        if (def != null && shot.name().startsWith(def.id() + "-")) {
                           ResourceLocation keyx = BuiltInRegistries.ENTITY_TYPE.getKey(mob.getType());
                           List<ResourceLocation> pool = SmpEcology.species(source, p);
                           String layer = mob.isInWater() ? "water" : (level.canSeeSky(p) ? "open" : "covered");
                           String zone = SmpEcology.caveHabitat(source.layout().cellAt(p.getX(), p.getZ()), p) ? "cave" : "surface";
                           layers.merge(zone + "/" + layer + "/" + keyx, 1, Integer::sum);
                           if (!pool.contains(keyx)) {
                              NaturalClientQa.SpawnSample origin = origins.get(mob);
                              List<ResourceLocation> initial = origin == null ? null : SmpEcology.species(source, origin.position());
                              LogUtils.getLogger()
                                 .warn(
                                    "SMP outside pool {} {} {} {} origin={} allowedAtOrigin={}",
                                    new Object[]{def.id(), keyx, p, zone, origin, initial == null ? "unknown" : initial.contains(keyx)}
                                 );
                           }
                        }
                     }

                     LogUtils.getLogger().warn("SMP habitats {} {}", shot.name(), layers);
                  }
               }
            }
         );
      }
   }

   private static List<NaturalClientQa.Shot> coastShots(IntegratedServer server) {
      ArrayList<NaturalClientQa.Shot> views = new ArrayList<>();
      String requested = System.getProperty("tpirateswg.islandsQa", "");
      if (!requested.isEmpty()) {
         ServerLevel level = server.overworld();
         NaturalChunkGenerator generator = (NaturalChunkGenerator)level.getChunkSource().getGenerator();
         NaturalBiomeSource source = generator.naturalBiomes();
         RandomState random = level.getChunkSource().randomState();

         for (String id : requested.split(",")) {
            Island island = source.chart()
               .sites()
               .filter(
                  site -> site.definition().id().equals(id)
                        && (site.definition().sea().equals("salmoura")
                            || SmpOuterSeas.isOuterSurface(site.definition())
                            || site.definition().regionalKingdom()
                            || source.chart().atlas.realm(site.island().x()) != SmpAtlas.SURFACE)
               )
               .findFirst()
               .orElseThrow()
               .island();
            int x = island.x();
            int z = island.z();
            double r = island.radius();
            LogUtils.getLogger().warn("SMP layout_version={}", source.chart().atlas.version());
            LogUtils.getLogger().warn("SMP island {} x={} z={} radius={}", new Object[]{id, x, z, r});
            if (island.biomeIndex() == -16) {
               r = Math.min(92.0, r * 0.53);
            }

            if (SmpRemakeQa.ON) {
               for (var v : SmpRemakeQa.views(level, generator, id, island))
                  views.add(new Shot(id + "-" + v.name(), new Vec3(v.v()[0], v.v()[1], v.v()[2]), new Vec3(v.v()[3], v.v()[4], v.v()[5]), false));
               continue;
            }
            boolean tiny = r == 1.0;
            ResourceLocation actual = ((ResourceKey)source.islandBiome(island).unwrapKey().orElseThrow()).location();
            ResourceLocation expected = source.chart().definition(island).preferred();
            int qaRealm = source.chart().atlas.realm(x);
            if (qaRealm == SmpAtlas.SURFACE && !actual.equals(expected)) {
               throw new IllegalStateException(id + " biome " + actual + " expected " + expected);
            }

            LogUtils.getLogger().warn("SMP native biome {} {} (expected {})", id, actual, expected);
            SmpPorts district = SmpPorts.get(island.biomeIndex());
            var outerDef = source.chart().definition(island);
            if (id.equals("ilha_do_vulcao")) {
               var volcano = source.chart();
               views.add(new Shot(id + "-fumaca-longe", new Vec3(volcano.volcanoX + 300.0, 96.0, volcano.volcanoZ + 1100.0), new Vec3(volcano.volcanoX + 40.0, 210.0, volcano.volcanoZ), false));
               views.add(new Shot(id + "-fumaca-perto", new Vec3(volcano.volcanoX + 30.0, 92.0, volcano.volcanoZ + 420.0), new Vec3(volcano.volcanoX + 10.0, 170.0, volcano.volcanoZ), false));
            }
            if (qaRealm != SmpAtlas.SURFACE) {
               var chart = source.chart();
               LogUtils.getLogger().warn("SMP SkyHell {} realm={} volcano=({},{}) hellEntry=({},{}) hellCore=({},{})",
                       id, qaRealm, chart.volcanoX, chart.volcanoZ, chart.hellEntryX, chart.hellEntryZ, chart.hellCoreX, chart.hellCoreZ);
               if (qaRealm == SmpAtlas.HELL) {
                  if (id.equals("trono_do_nucleo")) {
                     views.add(new Shot(id + "-destino", new Vec3(chart.hellCoreX + 14.0, 124.0, chart.hellCoreZ + 34.0), new Vec3(chart.hellCoreX + 0.5, 109.0, chart.hellCoreZ + 4.0), false));
                     views.add(new Shot(id + "-panorama", new Vec3(chart.hellCoreX - 56.0, 148.0, chart.hellCoreZ + 60.0), new Vec3(chart.hellCoreX + 0.5, 76.0, chart.hellCoreZ + 0.5), false));
                     views.add(new Shot(id + "-rio", new Vec3(chart.hellCoreX + 0.5, 100.0, chart.hellCoreZ + 150.0), new Vec3(chart.hellCoreX + 0.5, 98.0, chart.hellCoreZ + 20.0), false));
                     views.add(new Shot(id + "-chao", new Vec3(chart.hellCoreX - 9.0, 111.0, chart.hellCoreZ + 26.0), new Vec3(chart.hellCoreX + 0.5, 111.0, chart.hellCoreZ + 8.0), false));
                  } else {
                     // Inferno com teto: cameras no vao da caverna, achadas no relevo real.
                     if (id.equals("anel_luxuria")) {
                        int ex = chart.hellEntryX, ez = chart.hellEntryZ;
                        views.add(new Shot(id + "-calha", new Vec3(ex + 0.5, 128.0, ez - 640.0), new Vec3(ex + 0.5, 190.0, ez - 240.0), false));
                        SmpHellStructures.census(level, generator);
                     }
                     int rx = chart.hellCoreX, ring = (int) Math.hypot(x - rx, z - chart.hellCoreZ);
                     int k = Math.clamp(Math.round(ring / 1000f - .5f), 1, 4), mid = k * 1000 + 500;
                     views.add(new Shot(id + "-rio", new Vec3(rx + 0.5, 98.0, chart.hellCoreZ + (k == 4 ? 4250 : mid + 60.0)), new Vec3(rx + 0.5, 78.0, chart.hellCoreZ + (k == 4 ? 4100 : mid - 90.0)), false));
                     int[][] spots = {{-1, mid}, {1, mid - 150}, {-1, mid + 190}};
                     String[] names = {"-destino", "-panorama", "-chao"};
                     for (int i = 0; i < 3; i++) {
                        double[] v = SmpHell.vista(source, chart.hellCoreX + spots[i][0] * spots[i][1], chart.hellCoreZ + 60 + i * 140, i == 2 ? 3 : 14);
                        views.add(new Shot(id + names[i], new Vec3(v[0], v[1], v[2]), new Vec3(v[3], v[4], v[5]), false));
                     }
                     String[] wanted = switch (id) {
                        case "anel_luxuria" -> new String[]{"minecraft:fortress", "minecraft:bastion_remnant", "nova_structures:hamlet", "irons_spellbooks:citadel", "mvs:crimson_enchanting_table"};
                        case "anel_flegetonte" -> new String[]{"cataclysm:soul_black_smith", "nova_structures:piglin_outstation", "nova_structures:nether_port", "irons_spellbooks:ancient_battleground"};
                        case "anel_cemiterio" -> new String[]{"nova_structures:nether_keep", "nova_structures:nether_skeleton_tower_soul", "mvs:nether_devil"};
                        default -> new String[]{"nova_structures:piglin_donjon", "minecraft:ruined_portal_nether"};
                     };
                     for (String name : wanted) {
                        var box = SmpHellStructures.example(level, generator, name, chart.hellCoreX - mid, chart.hellCoreZ);
                        LogUtils.getLogger().warn("SMP Hell example {} {}", name, box);
                        if (box == null) continue;
                        double[] v = SmpHell.facing(source, box);
                        views.add(new Shot(id + "-est-" + name.substring(name.indexOf(':') + 1), new Vec3(v[0], v[1], v[2]), new Vec3(v[3], v[4], v[5]), false));
                     }
                     int wallZ = chart.hellCoreZ + 40;
                     views.add(new Shot(id + "-fosso", new Vec3(chart.hellCoreX - k * 1000 - 34.0, 88.0, wallZ), new Vec3(chart.hellCoreX - k * 1000 + 14.0, 74.0, wallZ + 90.0), false));
                  }
               } else {
                  var skyPlaced = generator.skyHell.skyPlan(source, island, outerDef);
                  int lx = x, ly = 144, lz = z, span = 34, mh = 24;
                  if (!skyPlaced.isEmpty()) {
                     var first = skyPlaced.getFirst().site();
                     lx = first.x(); ly = first.y(); lz = first.z();
                     span = Math.max(first.model().width(), first.model().length());
                     mh = 10;
                     for (var c : first.model().cells()) if (c.y() > mh) mh = c.y();
                  }
                  double dDist = Math.min(64.0, Math.max(30.0, span * 0.65 + 16.0));
                  views.add(new Shot(id + "-destino",
                          new Vec3(lx + dDist * 0.62, Math.min(306.0, ly + Math.max(18.0, mh * 0.62 + 10.0)), lz + dDist),
                          new Vec3(lx + 0.5, Math.min(300.0, ly + Math.max(6.0, mh * 0.35)), lz + 0.5), false));
                  views.add(new Shot(id + "-panorama",
                          new Vec3(lx + 60.0, Math.min(308.0, ly + Math.max(58.0, mh + 36.0)), lz + 60.0),
                          new Vec3(lx + 0.5, ly + 4.0, lz + 0.5), false));
                  views.add(new Shot(id + "-baixo",
                          new Vec3(lx - 58.0, Math.max(76.0, ly - 24.0), lz + 58.0),
                          new Vec3(lx + 0.5, ly + 8.0, lz + 0.5), false));
                  views.add(new Shot(id + "-noite",
                          new Vec3(lx + dDist * 0.58, Math.min(306.0, ly + Math.max(20.0, mh * 0.55 + 10.0)), lz + dDist * 0.88),
                          new Vec3(lx + 0.5, Math.min(300.0, ly + Math.max(6.0, mh * 0.35)), lz + 0.5), false));
                  if (id.equals("ilha_da_lua")) {
                     // Esfera 3D (SmpMoon): todas as vistas de fora, enquadrando a esfera inteira e a boca sul.
                     double rr = SmpMoon.radius(island), mx = island.x() + 0.5, mz = island.z() + 0.5, my = SmpMoon.CENTER_Y;
                     views.removeIf(v -> v.name().startsWith(id + "-"));
                     views.add(new Shot(id + "-destino", new Vec3(mx + rr * 0.35, my + 8, mz + rr * 1.75), new Vec3(mx, my - 2, mz), false));
                     views.add(new Shot(id + "-panorama", new Vec3(mx + rr * 1.35, my + rr * 0.95, mz + rr * 1.35), new Vec3(mx, my, mz), false));
                     views.add(new Shot(id + "-baixo", new Vec3(mx - rr * 1.3, my - rr * 0.85, mz + rr * 1.3), new Vec3(mx, my, mz), false));
                     views.add(new Shot(id + "-interior", new Vec3(mx, SmpMoon.FLOOR_Y + 9, mz + rr * 0.78), new Vec3(mx, SmpMoon.FLOOR_Y + 3, mz - rr * 0.3), false));
                     views.add(new Shot(id + "-noite", new Vec3(mx - rr * 0.6, my + 14, mz + rr * 1.7), new Vec3(mx, my - 2, mz), false));
                  }
               }
               continue;
            }
            if (SmpOuterSeas.isOuterSurface(outerDef)) {
               java.util.List<SmpOuterSeas.Placed> outerPlaced = generator.outerSeas.plan(generator, island, outerDef, level, random);
               int lx = x, lz = z;
               int ly = Math.max(64, generator.getBaseHeight(lx, lz, Types.WORLD_SURFACE_WG, level, random));
               int span = 24, mh = 18;
               if (!outerPlaced.isEmpty()) {
                  for (var op : outerPlaced) {
                     var os = op.site();
                     LogUtils.getLogger().warn("SMP outer {} {} x={} y={} z={} turn={}", id, os.name(), os.x(), os.y(), os.z(), os.turn());
                  }
                  var first = outerPlaced.getFirst().site();
                  lx = first.x();
                  ly = first.y();
                  lz = first.z();
                  span = Math.max(first.model().width(), first.model().length());
                  mh = 8;
                  for (var c : first.model().cells()) if (c.y() > mh) mh = c.y();
                  double dDist = Math.min(64.0, Math.max(28.0, span * 0.68 + 16.0));
                  double dEyeY = Math.min(308.0, ly + Math.max(18.0, mh * 0.65 + 10.0));
                  double dLookY = Math.min(306.0, ly + Math.max(5.0, mh * 0.38));
                  views.add(new Shot(id + "-destino",
                          new Vec3(lx + dDist * 0.62, dEyeY, lz + dDist),
                          new Vec3(lx + 0.5, dLookY, lz + 0.5), false));
                  int extraShots = 0;
                  int step = Math.max(1, (outerPlaced.size() - 1) / 4);
                  for (int oi = 1; oi < outerPlaced.size() && extraShots < 4; oi += step) {
                     var os = outerPlaced.get(oi).site();
                     int oSpan = Math.max(os.model().width(), os.model().length());
                     int oH = 6;
                     for (var c : os.model().cells()) if (c.y() > oH) oH = c.y();
                     double oDist = Math.min(58.0, Math.max(18.0, oSpan * 0.72 + 10.0));
                     views.add(new Shot(id + "-posto-" + os.name(),
                             new Vec3(os.x() + oDist * 0.58, Math.min(308.0, os.y() + Math.max(12.0, oH * 0.65 + 7.0)), os.z() + oDist),
                             new Vec3(os.x() + 0.5, os.y() + Math.max(3.0, oH * 0.35), os.z() + 0.5), false));
                     extraShots++;
                  }
               }
               double pDist = Math.min(62.0, Math.max(42.0, span * 0.72 + 20.0));
               views.add(new Shot(id + "-panorama",
                       new Vec3(lx + pDist * 0.55, Math.min(306.0, ly + Math.max(52.0, mh + 34.0)), lz + pDist),
                       new Vec3(lx + 0.5, Math.min(295.0, ly + Math.max(8.0, mh * 0.3)), lz + 0.5), false));
               int gOff = Math.min(54, span / 2 + 16);
               int gy = Math.max(65, generator.getBaseHeight(lx, lz + gOff, Types.WORLD_SURFACE_WG, level, random) + 2);
               views.add(new Shot(id + "-chao",
                       new Vec3(lx + 0.5, Math.min(308.0, gy), lz + gOff + 0.5),
                       new Vec3(lx + 0.5, Math.min(304.0, ly + Math.max(6.0, mh * 0.36)), lz + 0.5), false));
               int coastOff = (int) r + 150 + Math.abs(lz - island.z());
               while (coastOff > 0 && island.interior(lx, lz + coastOff) < 0.0) coastOff--;
               int seaOff = coastOff + 38;
               int seaZ = lz + seaOff;
               double seaLookZ = seaOff > 82 ? (seaZ - 76.0) : (lz + 0.5);
               int shoreY = Math.max(70, generator.getBaseHeight(lx, (int) seaLookZ, Types.WORLD_SURFACE_WG, level, random) + 12);
               views.add(new Shot(id + "-mar",
                       new Vec3(lx + 0.5, 72.0, seaZ + 0.5),
                       new Vec3(lx + 0.5, seaOff > 82 ? shoreY : Math.min(298.0, Math.max(72.0, ly + mh * 0.38)), seaLookZ), false));
               double nDist = Math.min(64.0, Math.max(30.0, span * 0.72 + 16.0));
               views.add(new Shot(id + "-noite",
                       new Vec3(lx + nDist * 0.65, Math.min(308.0, ly + Math.max(20.0, mh * 0.58 + 10.0)), lz + nDist * 0.90),
                       new Vec3(lx + 0.5, Math.min(304.0, ly + Math.max(6.0, mh * 0.38)), lz + 0.5), false));
               continue;
            }
            if(SmpClownPlacement.active(source,island)) {
               var arena=generator.clownPlacement.plan(generator,island,level,random);
               if(arena.isEmpty()) {
                  if(!requested.contains(","))throw new IllegalStateException("No natural Palhaços arena site");
                  LogUtils.getLogger().error("No natural Palhaços arena site {}",id);
                  continue;
               }
               var plan=arena.get();
               var pose=plan.pose();
               views.add(new Shot(id+"-mar",Vec3.atCenterOf(plan.seaView()),Vec3.atCenterOf(pose.at(0,13,35)),false));
               views.add(clownView(id+"-destino",pose,0,8,65,0,15,35));
               views.add(clownView(id+"-panorama",pose,57,48,52,0,12,0));
               views.add(clownView(id+"-chao",pose,0,2,22,0,5,-27));
               views.add(clownView(id+"-noite",pose,8,5,54,0,10,36));
               views.add(clownView(id+"-pista",pose,-8,3,17,0,3,-27));
               views.add(clownView(id+"-bastidores",pose,27,1,-10,28,1,-6));
               views.add(clownView(id+"-saida",pose,0,3,-45,0,6,-33));
               continue;
            }
            if (district != null) {
               x = district.centerX(island);
               z = district.centerZ(island);
               if (district.theme().equals("mangrove")) {
                  var mouth=generator.mangrove.mouth(generator,island,district,level,random);
                  if (mouth!=null) {
                     x=mouth.x();
                     z=mouth.z();
                  }
               }
            }

            if(district!=null && district.routes()) {
               var sites=generator.routes.plan(generator,island,level,random);
               int expectedSites=district.outposts().size()+1+(SmpLavenderDuet.HALL.equals(district.landmark())?1:0);
               if(sites.size()<expectedSites) {
                  String failure="Incomplete route "+id+" "+sites.size();
                  if(!requested.contains(","))throw new IllegalStateException(failure);
                  // Missing required photos still fail this ID in smp_qa.py.
                  LogUtils.getLogger().error(failure);
                  continue;
               }
               x=sites.getFirst().x();
               z=sites.getFirst().z();
            }
            if("1".equals(System.getenv("PIRATES_QA_ACTIVITY_ONLY"))) {
               int y=district==null?63:district.floor();
               if(district!=null && district.routes()) {
                  for(var site:generator.routes.plan(generator,island,level,random)) {
                     LogUtils.getLogger().warn("SMP route {} {} x={} y={} z={} turn={}",id,site.name(),site.x(),site.y(),site.z(),site.turn());
                     if(site.name().equals("mail_tower") || site.name().equals("grain_workshop")) {
                        x=site.x(); y=site.y(); z=site.z();
                     }
                  }
               }
               LogUtils.getLogger().warn("SMP activity site {} x={} y={} z={}",id,x,y,z);
               if("1".equals(System.getenv("PIRATES_QA_PATHS"))) {
                  var lot=generator.routes.plan(generator,island,level,random).getFirst();
                  var street=generator.routes.streetView(island,lot);
                  int ground=generator.getBaseHeight(street.getX(),street.getZ(),Types.WORLD_SURFACE_WG,level,random);
                  views.add(new Shot(id+"-tracado",new Vec3(lot.x()-18,lot.y()+81,lot.z()+36),
                          new Vec3(lot.x(),lot.y(),lot.z()),false));
                  views.add(new Shot(id+"-acesso",new Vec3(street.getX()+.5,ground+.2,street.getZ()+.5),
                          new Vec3(lot.x(),lot.y()+5,lot.z()),false));
                  continue;
               }
               if("1".equals(System.getenv("PIRATES_QA_VOYAGE"))) {
                  Vec3 view=id.equals("ilha_das_mares")?new Vec3(x-77,97,z+72):new Vec3(x-22,y+18,z+32);
                  Vec3 aim=id.equals("ilha_das_mares")?new Vec3(x-26,91,z+13):new Vec3(x,y+3,z);
                  views.add(new Shot(id+"-visita-atividade",view,aim,false));
                  continue;
               }
               if("1".equals(System.getenv("PIRATES_QA_ENTRANCES"))) {
                  var lot=generator.routes.plan(generator,island,level,random).getFirst();
                  var cell=java.util.Arrays.stream(lot.model().cells()).filter(c->c.y()==1
                          && c.state().getBlock() instanceof net.minecraft.world.level.block.DoorBlock)
                          .max(java.util.Comparator.comparingInt(c->Math.max(Math.abs(c.x()-lot.model().width()/2),
                                  Math.abs(c.z()-lot.model().length()/2)))).orElseThrow();
                  var door=lot.at(cell);
                  var normal=cell.state().getValue(net.minecraft.world.level.block.DoorBlock.FACING);
                  var target=Vec3.atCenterOf(door).add(0,.6,0);
                  views.add(new Shot(id+"-entrada-atividade",Vec3.atCenterOf(door.relative(normal,id.equals("ilha_dos_moinhos")?3:-3)).add(0,1,0),target,false));
                  continue;
               }
               if(id.equals("ilha_das_mares")) {
                  int dock=x+SmpTideCoast.harbor(island);
                  views.add(new Shot(id+"-canal-atividade",new Vec3(x-86,69,z+83),new Vec3(x-113,75,z+34),false));
                  views.add(new Shot(id+"-saida-atividade",new Vec3(x-133,66,z+5),new Vec3(x-112,73,z+38),false));
                  views.add(new Shot(id+"-luzes-atividade",new Vec3(dock+12,79,z+42),new Vec3(dock,68,z+14),false));
                  continue;
               }
               Vec3 target=switch(id) {
                  case "ilha_dos_correios" -> new Vec3(x,y+4,z);
                  case "ilha_dos_moinhos" -> new Vec3(x,y+2,z);
                  case "ilha_dos_estaleiros_abandonados" -> new Vec3(x,y+2,z+21);
                  case "ilha_dos_peixes" -> new Vec3(x,63,z+54);
                  case "ilha_do_guarda_chuva" -> new Vec3(x,y+8,z);
                  case "ilha_do_parque" -> new Vec3(x,y+4,z-3);
                  case "ilha_da_preguica" -> new Vec3(x+.5,61,z+.5);
                  default -> throw new IllegalArgumentException(id);
               };
               Vec3 eye=tiny?target.add(3,-1,3):target.add(12,8,15);
               views.add(new Shot(id+"-atividade",eye,target,tiny));
               continue;
            }
            if (district != null && district.coastSetback() > 0) {
               LogUtils.getLogger().warn("SMP coastal terrace {} x={} z={} inland={}", new Object[]{id, x, z, island.interior(x, z)});
            }

            int top = generator.getBaseHeight(x, z, Types.WORLD_SURFACE_WG, level, random) - 1;
            if (tiny) {
               top = 63;
            }

            boolean venue = district != null && district.amphitheatre();
            boolean hill = district != null && district.layout().equals("hillside");
            if (!hill) {
               if (id.equals("ilha_das_mares")) {
                  // Keep the full 80-block survey margin inside the 11-chunk view.
                  views.add(new Shot(id+"-panorama",new Vec3(x+10,135,z+80),new Vec3(x,89,z+12),false));
               } else if (id.equals("ilha_do_parque")) {
                  int floor=district.floor();
                  views.add(new Shot(id+"-panorama",new Vec3(x+37,floor+40,z+41),new Vec3(x,floor+12,z-6),false));
                  LogUtils.getLogger().warn("SMP park rides x={} y={} z={}",x,floor,z);
                  views.add(new Shot(id+"-roda",new Vec3(x+.5,floor+13,z+27),new Vec3(x+.5,floor+14,z-4),false));
                  views.add(new Shot(id+"-estacao",new Vec3(x+12.5,floor+2.7,z-3),new Vec3(x+12.5,floor+1,z-9),false));
                  views.add(new Shot(id+"-trilhos",new Vec3(x-26,floor+27,z-35),new Vec3(x,floor+14,z-12),false));
                  views.add(new Shot(id+"-embarque",new Vec3(x+.5,floor+2.8,z+5),new Vec3(x+.5,floor+3,z-3),false));
               } else if (venue) {
                  views.add(
                     new NaturalClientQa.Shot(id + "-panorama", new Vec3((double)(x + 8), 202.0, (double)z), new Vec3((double)x, 102.0, (double)z), false)
                  );
               } else {
                  views.add(
                     new NaturalClientQa.Shot(
                        id + "-panorama",
                        new Vec3((double)(x + (tiny ? 1 : 36)), tiny ? 68.0 : (double)(top + 56), (double)(z + (tiny ? 3 : 54))),
                        new Vec3((double)x + 0.5, (double)top, (double)z + 0.5),
                        false
                     )
                  );
               }
            } else {
               int base = district.floor() - district.depth();
               views.add(
                  new NaturalClientQa.Shot(
                     id + "-panorama",
                     new Vec3((double)(x + 6), (double)(base + 88), (double)(z + 36)),
                     new Vec3((double)x, (double)(base + 24), (double)(z + 4)),
                     false
                  )
               );
               views.add(
                  new NaturalClientQa.Shot(
                     id + "-vila",
                     new Vec3((double)(x + 10), (double)(base + 54), (double)(z + 62)),
                     new Vec3((double)(x + 6), (double)(base + 21), (double)(z + 7)),
                     false
                  )
               );
               views.add(
                  new NaturalClientQa.Shot(
                     id + "-rua",
                     new Vec3((double)x - 23.5, (double)(base + 10), (double)z + 39.5),
                     new Vec3((double)x - 23.5, (double)(base + 12), (double)z + 33.5),
                     false
                  )
               );
               views.add(
                  new NaturalClientQa.Shot(
                     id + "-destino",
                     new Vec3((double)x + 28.5, (double)(base + 20), (double)z - 23.5),
                     new Vec3((double)x + 28.5, (double)(base + 22), (double)z - 29.5),
                     false
                  )
               );
               Companion[] grove = SmpModels.coastal(district.landmark(), 0).companions(island.salt());

               for (Direction edge : Plane.HORIZONTAL) {
                  int u = edge.getStepX();
                  int v = edge.getStepZ();
                  int distance = u == 0 ? district.halfLength() : district.footprint();
                  int bank = base + SmpModels.coastal(district.landmark(), 0).heightAt(u * distance, v * distance);
                  views.add(
                     new NaturalClientQa.Shot(
                        id + "-borda-" + edge.getName(),
                        new Vec3((double)(x + u * (distance + 24) - v * 35), (double)(bank + 39), (double)(z + v * (distance + 24) + u * 35)),
                        new Vec3((double)(x + u * distance), (double)bank, (double)(z + v * distance)),
                        false
                     )
                  );
               }

               Companion oak = grove[0];
               views.add(
                  new NaturalClientQa.Shot(
                     id + "-crista",
                     new Vec3((double)(x + oak.x() + 23), (double)(base + oak.y() + 19), (double)(z + oak.z() + 41)),
                     new Vec3((double)(x + oak.x()), (double)(base + oak.y() + 10), (double)(z + oak.z())),
                     false
                  )
               );
               views.add(
                  new NaturalClientQa.Shot(
                     id + "-cozinha",
                     new Vec3((double)x + 46.5, (double)(base + 9), (double)z + 21.5),
                     new Vec3((double)x + 46.5, (double)base + 9.6, (double)z + 24.5),
                     false
                  )
               );
               views.add(
                  new NaturalClientQa.Shot(
                     id + "-colina",
                     new Vec3((double)x - 21.5, (double)(base + 37), (double)z - 58.5),
                     new Vec3((double)(x - 21), (double)(base + 40), (double)(z - 64)),
                     false
                  )
               );
               views.add(
                  new NaturalClientQa.Shot(
                     id + "-trilha",
                     new Vec3((double)x + 1.5, (double)(base + 21), (double)z - 25.5),
                     new Vec3((double)(x + 16), (double)(base + 29), (double)(z - 37)),
                     false
                  )
               );
            }

            if (id.equals("ilha_real_dominada")) {
               views.add(
                  new NaturalClientQa.Shot(
                     id + "-fundeio", new Vec3((double)x + 0.5, 71.0, (double)z + 184.5), new Vec3((double)x + 0.5, 81.0, (double)z + 0.5), false
                  )
               );
            }

            for (Mooring ship : generator.fleet.plan(generator, island, level, random)) {
               String key = ship.vessel().model();
               LogUtils.getLogger().warn("SMP mooring {} {} x={} y={} z={} turn={}", new Object[]{id, key, ship.x(), ship.y(), ship.z(), ship.turn()});
               views.add(
                  new NaturalClientQa.Shot(
                     id + "-frota-" + key,
                     new Vec3((double)(ship.x() + 20), (double)(ship.y() + 17), (double)(ship.z() + 24)),
                     new Vec3((double)ship.x(), (double)(ship.y() + 7), (double)ship.z()),
                     false
                  )
               );
            }

            for (com.com.toin.tpirateswg.tpirateswg.SmpClearings.Site spot : generator.clearings.plan(generator, island, level, random)) {
               int u = spot.chunk().getMiddleBlockX();
               int v = spot.chunk().getMiddleBlockZ();
               boolean hive = id.equals("ilha_real_dominada") && spot.model().equals("apiary");
               boolean shepherd = spot.model().equals("rt_shepherd_1");
               Vec3 eye = hive
                  ? new Vec3((double)(u + 4), (double)(spot.y() + 4), (double)(v + 6))
                  : new Vec3((double)(u + 10), (double)(spot.y() + 10), (double)(v + 15));
               boolean range = id.equals("ilha_real_dominada") && spot.model().equals("archery");
               if (shepherd || range) {
                  // Align the camera with the imported doors or targets, inside the clearing.
                  int dx = -7;
                  int dz = range ? 1 : 5;

                  for (int turn = 0; turn < spot.turn(); turn++) {
                     int old = dx;
                     dx = -dz;
                     dz = old;
                  }

                  eye = new Vec3((double)(u + dx), spot.y() + (range ? 4.0 : 3.0), (double)(v + dz));
               }

               views.add(
                  new NaturalClientQa.Shot(
                     id + "-posto-" + spot.model(), eye, new Vec3((double)u, (double)(spot.y() + (hive ? 1 : (shepherd ? 2 : 3))), (double)v), false
                  )
               );
            }

            for (Spot spot : generator.encounters.plan(generator, island, level, random)) {
               ChunkPos pos = spot.chunk();
               int u = pos.getMiddleBlockX();
               int v = pos.getMiddleBlockZ();
               views.add(
                  new NaturalClientQa.Shot(
                     id + "-achado-" + spot.key().getPath().replace('/', '_'),
                     new Vec3((double)(u + 18), (double)(spot.y() + 19), (double)(v + 23)),
                     new Vec3((double)u, (double)spot.y(), (double)v),
                     false
                  )
               );
            }

            boolean village = district != null && district.town() || island.biomeIndex() == -21 || island.biomeIndex() == -17 || island.biomeIndex() == -11;
            if (village) {
               int street = SmpSalmoura.street(island.biomeIndex(), 0);
               int y = SmpSalmoura.floor(island.biomeIndex(), 0, 0);
               views.add(
                  new NaturalClientQa.Shot(
                     id + "-vila",
                     new Vec3((double)(x + 27), (double)(y + 39), (double)(z + street + 48)),
                     new Vec3((double)x + 0.5, (double)(y + 4), (double)(z + street)),
                     false
                  )
               );
               if (district != null && district.quarter() != null) {
                  views.add(
                     new NaturalClientQa.Shot(
                        id + "-rua",
                        new Vec3((double)x + 0.5, y + 2.6, (double)z - 15.5),
                        new Vec3((double)x + 0.5, (double)(y + 5), (double)(z - 42)),
                        false
                     )
                  );
                  views.add(
                     new NaturalClientQa.Shot(
                        id + "-bancas",
                        new Vec3((double)x - 5.5, (double)(y + 3), (double)(z + 1)),
                        new Vec3((double)(x - 6), (double)(y + 2), (double)(z - 10)),
                        false
                     )
                  );

                  for (Plot plot : district.quarter()) {
                     if ((plot.model().endsWith("_1") || plot.model().endsWith("_2") || plot.model().endsWith("_4")) && !plot.model().equals("rt_market_1")) {
                        Model model = SmpModels.coastal(plot.model(), plot.turn());
                        int u = x + plot.x();
                        int v = z + plot.z();
                        Direction front = Direction.WEST;

                        for (int n = 0; n < plot.turn(); n++) {
                           front = front.getClockWise();
                        }

                        double radius = (double)(front.getStepX() == 0 ? model.length() : model.width()) * 0.5 + 5.0;
                        views.add(
                           new NaturalClientQa.Shot(
                              id + "-fachada-" + plot.model(),
                              new Vec3(
                                 (double)u + 0.5 + (double)front.getStepX() * radius, (double)(y + 4), (double)v + 0.5 + (double)front.getStepZ() * radius
                              ),
                              new Vec3((double)u + 0.5, (double)(y + 5), (double)v + 0.5),
                              false
                           )
                        );
                     }
                  }
               } else {
                  views.add(
                     new NaturalClientQa.Shot(
                        id + "-rua",
                        new Vec3((double)x + 22.5, (double)(y + 1), (double)(z + street) + 1.5),
                        new Vec3((double)x + 0.5, (double)(y + 3), (double)(z + street)),
                        false
                     )
                  );
               }
            }

            if (venue) {
               views.add(
                  new NaturalClientQa.Shot(
                     id + "-destino", new Vec3((double)(x + 45), 88.0, (double)(z + 122)), new Vec3((double)(x + 12), 90.0, (double)(z + 84)), false
                  )
               );
               views.add(
                  new NaturalClientQa.Shot(id + "-pista", new Vec3((double)(x + 3), 68.0, (double)(z + 17)), new Vec3((double)x, 72.0, (double)(z - 12)), false)
               );
               views.add(
                  new NaturalClientQa.Shot(
                     id + "-entrada", new Vec3((double)(x + 5), 66.0, (double)(z + 99)), new Vec3((double)x, 70.0, (double)(z + 94)), false
                  )
               );
               views.add(
                  new NaturalClientQa.Shot(
                     id + "-tunel", new Vec3(x + 0.5, 66.0, z + 56.5), new Vec3(x + 0.5, 66.0, z + 40), false
                  )
               );
               views.add(new Shot(id + "-arquibancada", new Vec3(x + 48.5, 87.6, z + 0.5),
                  new Vec3(x + 0.5, 66.5, z + 0.5), false));
               // Teleport places the player's feet. Eye level must stay below the lintel at 69.
               views.add(new Shot(id + "-galeria-sul", new Vec3(x + 4.5, 66.0, z + 91.5),
                  new Vec3(x + 4.5, 66.6, z + 62.5), false));
               views.add(new Shot(id + "-galeria-norte", new Vec3(x - 3.5, 66.0, z - 65.5),
                  new Vec3(x - 3.5, 66.6, z - 90.5), false));
            } else if (id.equals("ilha_das_mares")) {
               int dock=x+SmpTideCoast.harbor(island);
               // The shot origin is at the player's feet. Look along the lantern gallery.
               double galleryZ=z+SmpTideCoast.grottoZ()+13.5;
               views.add(new Shot(id+"-destino",new Vec3(x+9.5,67,galleryZ),new Vec3(x-5.5,67,galleryZ),false));
               views.add(new Shot(id+"-enseada",new Vec3(x+72,103,z+115),new Vec3(x-19,94,z+4),false));
               views.add(new Shot(id+"-ancoradouro",new Vec3(x-54,95,z+124),new Vec3(x+20,86,z+12),false));
               int vaultX=x-44+SmpTideCoast.vaultDrift(island.salt());
               views.add(new Shot(id+"-posto-tide_vault",new Vec3(vaultX+4,89,z-2),new Vec3(vaultX,91,z-15),false));
               views.add(new Shot(id+"-caveira",new Vec3(x-45,104,z+58),new Vec3(x-44,118,z-14),false));
               views.add(new Shot(id+"-arco",new Vec3(x-86,69,z+83),new Vec3(x-113,75,z+34),false));
               views.add(new Shot(id+"-galeria-cascata",new Vec3(x-82,63,z+12),new Vec3(x-99,65,z+8),false));
               views.add(new Shot(id+"-porto",new Vec3(dock+27,88,z+68),new Vec3(dock,67,z+21),false));
               views.add(new Shot(id+"-recife",new Vec3(x+101,65,z+68),new Vec3(x+108,63,z+27),false));
            } else if (district != null && !hill && !district.repeat() && !district.routes()) {
               int dest = !district.port() && !district.layout().equals("water") ? (district.town() ? -49 : 0) : 51;
               int y = district.floor();
               views.add(
                  new NaturalClientQa.Shot(
                     id + "-destino",
                     new Vec3((double)(x + 22), (double)(y + 27), (double)(z + dest + 38)),
                     new Vec3((double)x + 0.5, (double)(y + 7), (double)(z + dest)),
                     false
                  )
               );
            }

            if (id.equals("ilha_real_dominada")) {
               int base = district.floor();
               int keep = z - 49;
               views.add(
                  new NaturalClientQa.Shot(
                     id + "-despensa",
                     new Vec3((double)x + 1.5, (double)base + 2.55, (double)keep - 3.5),
                     new Vec3((double)x - 2.5, (double)base + 1.5, (double)keep - 2.5),
                     false
                  )
               );
               views.add(
                  new NaturalClientQa.Shot(
                     id + "-tesouro",
                     new Vec3((double)x - 9.5, (double)base + 28.55, (double)keep + 9.5),
                     new Vec3((double)x - 12.5, (double)(base + 28), (double)(keep + 9)),
                     false
                  )
               );
            }

            if (district != null && district.layout().equals("show")) {
               int y = district.floor();
               views.add(
                  new NaturalClientQa.Shot(
                     id + "-pista", new Vec3((double)(x + 3), (double)(y + 5), (double)(z + 12)), new Vec3((double)x, (double)(y + 3), (double)(z - 5)), false
                  )
               );
            }

            if (district != null && district.theme().equals("seasons")) {
               for (int u : new int[]{-1, 1}) {
                  for (int v : new int[]{-1, 1}) {
                     int sx = x + u * 82;
                     int sz = z + v * 82;
                     int sy = generator.getBaseHeight(sx, sz, Types.WORLD_SURFACE_WG, level, random);
                     String season = v > 0 ? (u > 0 ? "verao" : "outono") : (u > 0 ? "primavera" : "inverno");
                     views.add(
                        new NaturalClientQa.Shot(
                           id + "-" + season,
                           new Vec3((double)(sx + 17), (double)(sy + 26), (double)(sz + 27)),
                           new Vec3((double)sx, (double)(sy + 3), (double)sz),
                           false
                        )
                     );
                  }
               }
            }

            if (island.biomeIndex() == -21) {
               int y = SmpSalmoura.floor(-21, 0, 0);
               views.add(
                  new NaturalClientQa.Shot(
                     id + "-alvos",
                     new Vec3((double)x + 0.5, (double)y + 2.65, (double)z + 15.5),
                     new Vec3((double)x + 0.5, (double)(y + 2), (double)z + 38.5),
                     false
                  )
               );
            }

            int coast = (int)r + 150 + Math.abs(z - island.z());

            while (coast > 0 && island.interior(x, z + coast) < 0.0) {
               coast--;
            }

            int seaView = coast + (tiny ? 4 : 26);
            if (!tiny) {
               int clear = 0;

               for (int offset = coast; offset <= coast + 208; offset += 4) {
                  int bed = generator.getBaseHeight(x, z + offset, Types.OCEAN_FLOOR_WG, level, random);
                  clear = bed <= 61 ? clear + 4 : 0;
                  seaView = offset;
                  if (clear >= 44) {
                     break;
                  }
               }
            }

            boolean lighthouse=district!=null && district.theme().equals("light");
            int shoreZ = tiny ? 0 : Math.max(0, seaView - 42);
            int shoreY = tiny ? 63 : Math.max(67, Math.min(89, generator.getBaseHeight(x, z + shoreZ, Types.OCEAN_FLOOR_WG, level, random) + 2));
            if(id.equals("ilha_das_mares")) {
               int dock=x+SmpTideCoast.harbor(island);
               views.add(new Shot(id+"-mar",new Vec3(x+22,68,z+100),new Vec3(x+6,91,z+16),false));
               views.add(new Shot(id+"-chao",new Vec3(dock+.5,65,z+29),new Vec3(dock,69,z+9),false));
               views.add(new Shot(id+"-noite",new Vec3(dock-12,77,z+60),new Vec3(dock,72,z+18),false));
               continue;
            }
            if(id.equals(SmpWoodlandCamp.ID)) {
               var camp=SmpWoodlandCamp.plan(generator,island,level,random);
               if(camp!=null) {
                  views.removeIf(shot -> shot.name().equals(id+"-panorama"));
                  views.add(new Shot(id+"-panorama",camp.panoramaEye(),camp.focus(),false));
                  views.add(new Shot(id+"-mar",camp.seaEye(),camp.focus(),false));
                  views.add(new Shot(id+"-chao",camp.groundEye(),camp.focus(),false));
                  views.add(new Shot(id+"-noite",camp.nightEye(),camp.focus(),false));
                  continue;
               }
            }
            views.add(
               new NaturalClientQa.Shot(
                  id + "-mar",
                  new Vec3((double)x + 0.5, 67.0, (double)(z + seaView)),
                  lighthouse ? new Vec3(x-2.5,96,z+2.5) : new Vec3((double)x + 0.5, venue ? 85.0 : (double)shoreY, (double)(z + (venue ? 94 : shoreZ))),
                  false
               )
            );
            if (island.biomeIndex() == -18) {
               int floor = SmpSalmoura.floor(-18, 0, -32);
               int wz = z + SmpGuitarCamp.workshopOffset(island);
               views.add(
                  new NaturalClientQa.Shot(
                     id + "-cordas",
                     new Vec3((double)x + 0.5, (double)(floor + 5), (double)wz - 24.5),
                     new Vec3((double)x + 0.5, (double)(floor + 1), (double)wz - 31.5),
                     false
                  )
               );
            }

            if (id.equals("ilha_do_circo") && district != null && district.routes()) {
               var lots=generator.routes.plan(generator,island,level,random);
               var boat=generator.routes.circusView(island);
               if (boat!=null && !lots.isEmpty()) {
                  var pavilion=lots.getFirst();
                  views.removeIf(shot -> shot.name().equals(id+"-mar"));
                  views.add(new Shot(id+"-mar",new Vec3(boat.x()+.5,66,boat.z()+.5),
                          new Vec3(pavilion.x()+.5,pavilion.y()+16,pavilion.z()+.5),false));
               }
            }

            if (id.equals(SmpWomenOrchard.ID) && district != null && district.routes()) {
               var lots=generator.routes.plan(generator,island,level,random);
               if (lots.isEmpty()) continue;
               var tower=lots.getFirst();
               var range=lots.stream().filter(lot->lot.name().equals(SmpWomenOrchard.RANGE)).findFirst().orElse(null);
               if (range!=null) views.add(new Shot(id+"-alvos",
                       new Vec3(range.x()-4,range.y()+2.6,range.z()-19),
                       new Vec3(range.x(),range.y()+2,range.z()+15),false));
               var approach=generator.routes.orchardLanding(island);
               if (approach!=null) {
                  views.removeIf(shot -> shot.name().equals(id+"-mar"));
                  views.add(new Shot(id+"-mar",new Vec3(approach.x(),66.5,approach.z()+24),
                          new Vec3(tower.x(),tower.y()+12,tower.z()),false));
               }
            }
            if(district!=null && district.routes()) {
               var sites=generator.routes.plan(generator,island,level,random);
               for(var site:sites) {
                  LogUtils.getLogger().warn("SMP route {} {} x={} y={} z={} turn={}",id,site.name(),site.x(),site.y(),site.z(),site.turn());
                  boolean main=site.name().equals(district.landmark());
                  if(main && SmpGreekExchange.NAME.equals(site.name())) {
                     var blueprint=new java.util.ArrayList<String>();
                     for(var c:site.model().cells()) {
                        var p=site.at(c);
                        blueprint.add(p.getX()+" "+p.getY()+" "+p.getZ()+" "+
                              net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(c.state().getBlock()));
                     }
                     try {
                        java.nio.file.Files.write(net.neoforged.fml.loading.FMLPaths.GAMEDIR.get().resolve("greek-temple.txt"),blueprint);
                     } catch(java.io.IOException ex) {
                        throw new java.io.UncheckedIOException(ex);
                     }
                  }
                  if(main && district.stilts()) {
                     for(var c:site.model().cells())if(c.state().is(net.minecraft.world.level.block.Blocks.SMOKER)) {
                        var target=Vec3.atCenterOf(site.at(c));
                        for(var direction:net.minecraft.core.Direction.Plane.HORIZONTAL) {
                           var camera=site.at(c).relative(direction,3).above();
                           if(java.util.Arrays.stream(site.model().cells()).anyMatch(cell->site.at(cell).equals(camera)))continue;
                           views.add(new Shot(id+"-interior-defumador",Vec3.atCenterOf(camera),target,false));
                           break;
                        }
                        break;
                     }
                  }
                  if(main && SmpGreekExchange.NAME.equals(site.name()))
                     views.add(new Shot(id+"-interior-salao",new Vec3(site.x()+.5,site.y()+4.65,site.z()+11.5),
                        new Vec3(site.x()+.5,site.y()+4.5,site.z()-4.5),false));
                  int high=main?(district.theme().equals("mail")?24:13):4;
                  int range=main?54:Math.max(14,site.model().length()+6);
                  views.add(new Shot(id+(main?"-destino":"-posto-"+site.name()),
                     new Vec3(site.x()+range*.55,site.y()+high+6,site.z()+range),
                     new Vec3(site.x(),site.y()+high,site.z()),false));
               }
               int y=sites.getFirst().y();
               views.add(new Shot(id+"-vila",new Vec3(x-36,y+66,z+49),new Vec3(x,y+5,z),false));
               var street=generator.routes.streetView(island,sites.getFirst());
               int ground=generator.getBaseHeight(street.getX(),street.getZ(),Types.WORLD_SURFACE_WG,level,random);
               double eye=id.equals(SmpWomenOrchard.ID)?ground+2.1:ground+.2;
               views.add(new Shot(id+"-rua",new Vec3(street.getX()+.5,eye,street.getZ()+.5),new Vec3(x,y+5,z),false));
               views.add(new Shot(id+"-noite",new Vec3(x+28,top+18,z+47),new Vec3(x,top+8,z),false));
               continue;
            }
            if (district != null && district.offshoreVessel()) {
               views.removeIf(shot -> shot.name().equals(id+"-destino") || shot.name().equals(id+"-mar")
                   || shot.name().equals(id+"-panorama") || shot.name().equals(id+"-chao")
                   || shot.name().equals(id+"-noite"));
               views.add(new Shot(id+"-mar", SmpBaratie.point(island, 0, 3, -116),
                   SmpBaratie.point(island, 0, 17, -36), false));
               views.add(new Shot(id+"-proa34", SmpBaratie.point(island, -52, 17, -103),
                   SmpBaratie.point(island, 0, 16, -31), false));
               views.add(new Shot(id+"-panorama", SmpBaratie.point(island, 56, 35, -55),
                   SmpBaratie.point(island, 0, 9, 0), false));
               views.add(new Shot(id+"-destino", SmpBaratie.point(island, 100, 68, -7),
                   SmpBaratie.point(island, 0, 8, 0), false));
               views.add(new Shot(id+"-popa", SmpBaratie.point(island, -84, 5, 76),
                   SmpBaratie.point(island, 0, 16, 23), false));
               views.add(new Shot(id+"-chao", SmpBaratie.point(island, .5, 6.6, -22),
                   SmpBaratie.point(island, .5, 10, 15), false));
               views.add(new Shot(id+"-cozinha", SmpBaratie.point(island, 11, 6.6, 22),
                   SmpBaratie.point(island, 0, 6.4, 25), false));
               views.add(new Shot(id+"-interiores", SmpBaratie.point(island, .5, 1.1, -23),
                   SmpBaratie.point(island, .5, 2.1, 15), false));
               views.add(new Shot(id+"-noite", SmpBaratie.point(island, 88, 22, 19),
                   SmpBaratie.point(island, 0, 11, 0), false));
            } else if (hill) {
               int base = district.floor() - district.depth();
               views.add(
                  new NaturalClientQa.Shot(
                     id + "-noite",
                     new Vec3((double)x + 52.5, (double)(base + 9), (double)z + 46.5),
                     new Vec3((double)x + 52.5, (double)(base + 11), (double)z + 39.5),
                     false
                  )
               );
            } else {
               int approach = tiny ? 1 : (district != null && district.theme().equals("mangrove") ? 9 : (island.biomeIndex() == -11 ? 40 : 26));
               int ground = tiny ? 63 : Math.max(63, generator.getBaseHeight(x, z + approach, Types.WORLD_SURFACE_WG, level, random) - 1);
               if (!village) {
                  if (id.equals(SmpShipyardSite.ID) && district != null) {
                     int dockFloor = district.floor();
                     views.add(
                        new NaturalClientQa.Shot(
                           id + "-chao",
                           new Vec3((double)x + 9.5, (double)(dockFloor + 2.6), (double)(z + 38)),
                           new Vec3((double)x + 2.5, (double)(dockFloor + 4.2), (double)(z + 18)),
                           false
                        )
                     );
                  } else if (id.equals(SmpSeasonCamp.ID)) {
                     var focus = SmpSeasonCamp.campFocus(generator, island, level, random);
                     var groundEye = SmpSeasonCamp.groundEye(generator, island, level, random);
                     views.add(
                        new NaturalClientQa.Shot(
                           id + "-chao",
                           groundEye != null ? groundEye : new Vec3((double)x + 0.5, (double)(ground + 1), (double)(z + approach)),
                           focus != null ? focus : new Vec3((double)x + 0.5, (double)(top + 2), (double)z),
                           false
                        )
                     );
                  } else {
                     views.add(
                        new NaturalClientQa.Shot(
                           id + "-chao",
                           new Vec3((double)x + 0.5, (double)(ground + 1), (double)(z + approach)),
                           new Vec3((double)x + 0.5, (double)(top + 2), (double)z),
                           false
                        )
                     );
                  }
               }

               if (id.equals(SmpSeasonCamp.ID)) {
                  var focus = SmpSeasonCamp.campFocus(generator, island, level, random);
                  var nightEye = SmpSeasonCamp.nightEye(generator, island, level, random);
                  views.add(
                     new NaturalClientQa.Shot(
                        id + "-noite",
                        nightEye != null ? nightEye : new Vec3((double)(x + 18), (double)(top + 17), (double)(z + 16)),
                        focus != null ? focus : new Vec3((double)x + 0.5, (double)top, (double)z + 0.5),
                        false
                     )
                  );
               } else if(lighthouse) {
                  views.add(new NaturalClientQa.Shot(id+"-noite",
                          new Vec3(x+25,94,z+45),new Vec3(x-2.5,96,z+2.5),false));
               } else if (source.chart().definition(island).regionalKingdom()) {
                  // At +17 the camera was inside the snowy spruce canopy in Larimar.
                  // Repeat the panorama framing for a direct daylight comparison.
                  views.add(new NaturalClientQa.Shot(id + "-noite",
                     new Vec3(x + 36, top + 56, z + 54), new Vec3(x + 0.5, top, z + 0.5), false));
               } else if (island.biomeIndex() == -18) {
                  int floor = SmpSalmoura.floor(-18, 0, -32);
                  int wz = z + SmpGuitarCamp.workshopOffset(island);
                  views.add(
                     new NaturalClientQa.Shot(
                        id + "-noite",
                        new Vec3((double)(x + 7), (double)(floor + 7), (double)(wz - 24)),
                        new Vec3((double)x + 0.5, (double)(floor + 1), (double)wz - 31.5),
                        false
                     )
                  );
               } else {
                  int plaza = village ? SmpSalmoura.street(island.biomeIndex(), 0) : 0;
                  views.add(
                     new NaturalClientQa.Shot(
                        id + "-noite",
                        new Vec3((double)(x + (tiny ? 2 : 18)), (double)(top + (tiny ? 3 : 17)), (double)(z + plaza + (tiny ? 2 : 16))),
                        new Vec3((double)x + 0.5, (double)top, (double)(z + plaza) + 0.5),
                        false
                     )
                  );
               }
            }
         }

         return views;
      } else if (DISTRICTS) {
         for (int zx : new int[]{-130, 130}) {
            for (int xx : new int[]{-120, 120}) {
               String sector = zx < 0 ? (xx < 0 ? "noroeste" : "nordeste") : (xx < 0 ? "sudoeste" : "sudeste");
               views.add(
                  new NaturalClientQa.Shot("reino-" + sector, new Vec3((double)xx, 318.0, (double)zx), new Vec3((double)xx, 85.0, (double)(zx - 1)), false)
               );
            }
         }

         views.add(new NaturalClientQa.Shot("reino-enseada", new Vec3(-277.0, 65.0, 16.0), new Vec3(-194.0, 74.0, 12.0), false));
         views.add(new NaturalClientQa.Shot("reino-portao", new Vec3(54.5, 112.0, -39.5), new Vec3(39.0, 115.0, -39.5), false));
         views.add(new NaturalClientQa.Shot("reino-bairro-noite", new Vec3(77.0, 143.0, 135.0), new Vec3(51.0, 98.0, 61.0), false));
         return views;
      } else {
         String[] sides = new String[]{"leste", "sul", "oeste", "norte"};
         if (APPROACHES) {
            NaturalBiomeSource source = ((NaturalChunkGenerator)server.overworld().getChunkSource().getGenerator()).naturalBiomes();
            SmpTown town = source.chart().town();
            List<BlockPos> gates = town.entrances();
            String[] docks = new String[]{"market", "center", "port", "cartographer_tower"};

            for (int i = 0; i < 4; i++) {
               String dock = docks[i];
               com.com.toin.tpirateswg.tpirateswg.SmpTown.Site site = town.sites().stream().filter(s -> s.name().equals(dock)).findFirst().orElseThrow();
               BlockPos gate = gates.get(site.entrance());
               Vec3 radial = Vec3.atBottomCenterOf(SmpArrival.beach(i)).multiply(1.0, 0.0, 1.0).normalize();
               Vec3 target = Vec3.atCenterOf(gate).add(0.0, 8.0, 0.0);
               Vec3 pos = radial.scale(380.0).add(0.0, 64.0, 0.0);
               String name = "reino-" + sides[i];
               if (Boolean.getBoolean("tpirateswg.stillWaterQa")) {
                  views.add(new NaturalClientQa.Shot(name + "-chegada", pos, target, false));
                  return views;
               }

               views.add(new NaturalClientQa.Shot(name + "-areia", Vec3.atBottomCenterOf(SmpArrival.beach(i)), radial.scale(543.0).add(0.0, 70.0, 0.0), false));
               views.add(new NaturalClientQa.Shot(name + "-partida", radial.scale(605.0).add(0.0, 64.0, 0.0), radial.scale(498.0).add(0.0, 63.0, 0.0), false));
               views.add(new NaturalClientQa.Shot(name + "-chegada", pos, target, false));
               views.add(new NaturalClientQa.Shot(name + "-noite", pos, target, false));
            }

            views.add(new NaturalClientQa.Shot("reino-guindaste-noite", new Vec3(-202.5, 64.0, 28.5), new Vec3(-180.0, 67.0, 30.0), false));
            return views;
         } else {
            for (int i = 0; i < 4; i++) {
               BlockPos shore = SmpArrival.beach(i);
               Vec3 at = Vec3.atCenterOf(shore);
               Vec3 toward = new Vec3((double)(-Integer.signum(shore.getX())), 0.0, (double)(-Integer.signum(shore.getZ())));
               Vec3 side = new Vec3(toward.z, 0.0, -toward.x);
               String name = "costa-" + sides[i];
               views.add(new NaturalClientQa.Shot(name + "-aerea", at.add(toward.scale(23.0)).add(0.0, 58.0, 0.0), at, false));
               views.add(new NaturalClientQa.Shot(name + "-mar", at.add(toward.scale(52.0)).add(0.0, -3.0, 0.0), at.add(0.0, 3.0, 0.0), false));
               views.add(new NaturalClientQa.Shot(name + "-interior", at.add(0.0, 1.0, 0.0), at.add(toward.scale(11.0)).add(0.0, 1.0, 0.0), false));
               views.add(new NaturalClientQa.Shot(name + "-noite", at.add(side.scale(29.0)).add(toward.scale(22.0)).add(0.0, 9.0, 0.0), at, false));
            }

            if (BEACHES) {
               return views;
            } else {
               views.add(new NaturalClientQa.Shot("reino-cais", new Vec3(-254.0, 67.0, 5.0), new Vec3(-193.0, 73.0, -10.0), false));
               views.add(new NaturalClientQa.Shot("reino-porto", new Vec3(-283.0, 101.0, 31.0), new Vec3(-210.0, 67.0, 0.0), false));
               views.add(new NaturalClientQa.Shot("reino-castelo", new Vec3(-140.0, 123.0, 36.0), new Vec3(-107.0, 99.0, -38.0), false));
               views.add(new NaturalClientQa.Shot("reino-subsolo", new Vec3(-119.5, 84.0, -41.5), new Vec3(-105.0, 85.4, -43.0), true));
               views.add(new NaturalClientQa.Shot("reino-ponte", new Vec3(-111.5, 89.0, -1.5), new Vec3(-111.5, 90.0, -14.0), false));
               views.add(new NaturalClientQa.Shot("reino-subida", new Vec3(-64.0, 130.0, 58.0), new Vec3(-52.0, 104.0, 14.0), false));
               views.add(new NaturalClientQa.Shot("reino-colina", new Vec3(-92.0, 171.0, 106.0), new Vec3(-9.0, 118.0, -22.0), false));
               views.add(new NaturalClientQa.Shot("reino-praca", new Vec3(27.0, 119.0, 102.0), new Vec3(6.0, 92.0, 50.0), false));
               views.add(new NaturalClientQa.Shot("reino-entrada", new Vec3(55.0, 112.0, -40.0), new Vec3(10.0, 120.0, -40.0), false));
               views.add(new NaturalClientQa.Shot("reino-leste", new Vec3(153.0, 147.0, 55.0), new Vec3(65.0, 103.0, -24.0), false));
               views.add(new NaturalClientQa.Shot("reino-norte", new Vec3(47.0, 169.0, -166.0), new Vec3(0.0, 131.0, -40.0), false));
               views.add(new NaturalClientQa.Shot("reino-sul", new Vec3(-25.0, 174.0, 200.0), new Vec3(0.0, 112.0, 57.0), false));
               views.add(new NaturalClientQa.Shot("reino-panorama", new Vec3(-96.0, 268.0, 117.0), new Vec3(-8.0, 105.0, -10.0), false));
               views.add(new NaturalClientQa.Shot("reino-noite", new Vec3(-57.0, 143.0, 90.0), new Vec3(-8.0, 122.0, -16.0), false));
               NaturalChunkGenerator generator = (NaturalChunkGenerator)server.overworld().getChunkSource().getGenerator();
               SmpTown town = generator.naturalBiomes().chart().town();
               HashSet<String> residences = new HashSet<>();

               for (Placement p : town.placements()) {
                  for (String style : List.of("ctov_beach", "ctov_plains")) {
                     for (int turn = 0; turn < 4; turn++) {
                        if (p.model == SmpModels.get(style, turn) && residences.add(style)) {
                           Vec3 front = new Vec3(0.0, 0.0, style.equals("ctov_beach") ? -1.0 : 1.0);

                           for (int n = 0; n < turn; n++) {
                              front = new Vec3(-front.z, 0.0, front.x);
                           }

                           Vec3 center = new Vec3((double)p.x + (double)p.model.width() * 0.5, (double)(p.y + 3), (double)p.z + (double)p.model.length() * 0.5);
                           double depth = front.x == 0.0 ? (double)p.model.length() : (double)p.model.width();
                           views.add(new NaturalClientQa.Shot("reino-" + style, center.add(front.scale(depth / 2.0 + 3.5)), center, false));
                        }
                     }
                  }

                  String name = p.model == SmpModels.get("market", 1)
                     ? "mercado"
                     : (p.model == SmpModels.get("center", 0) ? "plataforma" : (p.model == SmpModels.get("cartographer_tower", 1) ? "cartografo" : null));
                  if (name != null) {
                     Vec3 at = new Vec3((double)(p.x + p.model.width() / 2), 65.0, (double)(p.z + p.model.length() / 2));
                     Vec3 radial = new Vec3(at.x, 0.0, at.z).normalize();
                     views.add(
                        new NaturalClientQa.Shot(
                           "reino-" + name, at.add(radial.scale(21.0)).add(-24.0 * radial.z, 19.0, 24.0 * radial.x), at.subtract(radial.scale(6.0)), false
                        )
                     );
                  }
               }

               if (Boolean.getBoolean("tpirateswg.housingQa")) {
                  views.removeIf(s -> !s.name().equals("reino-ponte") && !s.name().startsWith("reino-ctov_"));
               }

               return views;
            }
         }
      }
   }

   private static void position(IntegratedServer server, UUID id, NaturalClientQa.Shot shot) {
      ServerPlayer player = server.getPlayerList().getPlayer(id);
      if (player != null) {
         ServerLevel level = server.overworld();
         boolean gallery = shot.name().startsWith("ilha_do_coliseu-galeria-");
         boolean sunset=shot.name().equals("ilha_das_mares-enseada");
         boolean sunrise=shot.name().equals("ilha_das_mares-ancoradouro");
         level.setDayTime(sunset ? 11800L : sunrise ? 23200L :
                 COAST_QA && (gallery || shot.name().endsWith("-noite") || shot.name().endsWith("-luzes-atividade")) ? 16000L : 6000L);
         level.setWeatherParameters(6000, 0, false, false);
         boolean fauna = !System.getProperty("tpirateswg.islandsQa", "").isEmpty() && shot.name().endsWith("-noite");
         if (shot.name().startsWith("trono_do_nucleo-") || shot.name().equals("ilha_do_vulcao-mar")) SmpSkyHell.auditCore(level);
         player.setGameMode(fauna ? GameType.CREATIVE : GameType.SPECTATOR);
         if (fauna) {
            player.getAbilities().flying = true;
            player.onUpdateAbilities();
         }

         if (shot.nightVision()) {
            player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 600, 0, false, false));
         } else {
            player.removeEffect(MobEffects.NIGHT_VISION);
         }

         Vec3 offset = shot.subject().subtract(shot.camera());
         float yaw = (float)Math.toDegrees(Math.atan2(-offset.x, offset.z));
         float pitch = (float)(-Math.toDegrees(Math.atan2(offset.y, offset.horizontalDistance())));
         player.teleportTo(level, shot.camera().x, shot.camera().y, shot.camera().z, yaw, pitch);
         LogUtils.getLogger().warn("[PiratesWG QA] Câmera posicionada para {}", shot.name());
      }
   }

   private static Shot clownView(String name,SmpClownPlacement.Pose pose,
                                 int x,int y,int z,int tx,int ty,int tz) {
      return new Shot(name,Vec3.atCenterOf(pose.at(x,y,z)),Vec3.atCenterOf(pose.at(tx,ty,tz)),false);
   }

   private static record Shot(String name, Vec3 camera, Vec3 subject, boolean nightVision) {
   }

   private static record SpawnSample(BlockPos position, MobSpawnType reason) {
   }
}
