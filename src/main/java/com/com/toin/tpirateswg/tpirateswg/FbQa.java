package com.com.toin.tpirateswg.tpirateswg;

import static com.com.toin.tpirateswg.tpirateswg.SmpCinemaQa.*;

import com.com.toin.tpirateswg.tpirateswg.FbPerson.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.client.CameraType;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

/** Cenas do FLOODBORN para fotografar: telas, gestos, vila, queda, prisao e chegada. */
final class FbQa {
    private FbQa() {}

    static void scene(String g) {
        switch (g) {
            case "telas" -> screens();
            case "opcoes" -> {
                beach(0);
                step(100, () -> {});
                step(1, () -> show(new FbPauseScreen())); step(40, () -> shot("fb_pausa"));
                step(1, () -> show(new FbGraphics.Page(null))); step(30, () -> shot("fb_graficos"));
                step(5, () -> mc.setScreen(null));
            }
            case "gestos" -> gestures();
            case "pegadas" -> {
                boolean shaders = System.getenv("PIRATES_SHADER_QA") != null;
                if (shaders) step(1, () -> at(p -> p.setInvulnerable(true)));
                beach(0);
                step(1, () -> at(p -> seed(p, "bardo", "guerreiro", 1)));
                step(150, () -> { mc.setScreen(null); mc.options.hideGui = true; });
                step(40, () -> log("INICIO_VIDEO"));
                step(20, () -> {});
                if (shaders) shaderTrack();
                else {
                    prepareTrack();
                    step(1, () -> {
                        mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
                        mc.player.setXRot(32);
                    });
                    step(54, () -> mc.options.keyUp.setDown(false));
                }
                step(12, () -> mc.options.setCameraType(CameraType.FIRST_PERSON));
                pan(0, 32, 180, 39, shaders ? 14 : 40);
                step(10, () -> { log("trilha {}", FbFx.steps()); shot("fb_pegadas"); });
                // No llvmpipe, um quadro pode levar varios ticks. Registrar a aproximacao antes dos 180 ticks de vida.
                pan(180, 39, 157, 41, shaders ? 7 : 18);
                step(4, () -> shot("fb_giro"));
                pan(157, 41, 204, 49, shaders ? 9 : 32);
                pan(204, 49, 178, 74, shaders ? 9 : 28);
                step(8, () -> { log("{}", FbFx.steps()); shot("fb_perto"); });
                pan(178, 74, 180, 42, 24);
                step(14, () -> log("FIM_VIDEO"));
                if (shaders) {
                    step(5, () -> { mc.player.setYRot(180); mc.player.setXRot(-18); });
                    step(50, () -> {
                        log("shader ativo {} nuvens {} malhas {}", SmpLodClient.shaderpack(), FbPackClouds.active(), FbClouds.drawn);
                        shot("fb_ceu");
                    });
                    step(5, () -> mc.player.setYRot(90));
                    // A primeira direcao pode estar limpa. Procurar uma malha real antes da segunda foto.
                    step(40, () -> {});
                    int[] search = {0};
                    until(960, () -> {
                        if (FbClouds.drawn > 0) return true;
                        if (++search[0] % 120 == 0) mc.player.setYRot(mc.player.getYRot() + 45);
                        return false;
                    }, () -> {
                        log("shader ativo {} nuvens {} malhas {}", SmpLodClient.shaderpack(), FbPackClouds.active(), FbClouds.drawn);
                        shot("fb_nuvens");
                    });
                    itemMarkers();
                    step(1, () -> at(p -> p.setInvulnerable(false)));
                }
                step(15, () -> {});
            }
            case "vila" -> town();
            case "queda" -> fall();
            case "divindade" -> divine();
            case "cela" -> cell();
            case "porto" -> port();
            case "chegada" -> arrival();
            case "nuvens" -> clouds();
            case "menu" -> menu();
            case "mapas" -> maps();
            case "dois" -> two();
            case "frutas" -> fruits();
            case "navios" -> hulls();
            default -> { }
        }
    }

    private static void seed(ServerPlayer p, String a, String b, double k) {
        var me = FbPerson.of(p);
        me.d.putBoolean("escolheu", true);
        me.d.putString("funcao0", a);
        me.d.putString("funcao1", b);
        me.touch(true);
        double[] v = {240, 130, 300, 60, 25, 90, 8};
        for (var path : Path.values()) FbHorizon.add(p, path, v[path.ordinal()] * k);
        FbHorizon.note(p, Path.EXPLORADOR, "Pisei na Ilha dos Campos. Vento forte, gente simpática e uma ovelha azul.");
        FbHorizon.note(p, Path.CACADOR, "Abri um baú que estava três palmos abaixo da areia.");
        FbHorizon.strengthen(p);
        FbBounty.set(p, 48_500);
        FbCrew.names(p.server);
    }

    /** Vai para a praia de uma ilha, no chao, sobrevivencia. */
    private static void beach(float look) { beach(look, 30); }
    private static void beach(float look, int off) {
        var i = island("ilha_dos_campos");
        go(i.x() + off, i.z() + off, 80, look, 10);
        time(5000);
        sky(SmpClimate.Kind.LIMPO, 9000);
        step(1, () -> { stay = null; hold = false; at(p -> { p.setGameMode(GameType.SURVIVAL); var l = p.serverLevel(); p.teleportTo(l, p.getX(), l.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, p.getBlockX(), p.getBlockZ()) + .1, p.getZ(), look, 10); }); });
        step(60, () -> {});
    }

    private static void show(Screen s) { mc.setScreen(s); }

    private static final class Shelf extends Screen {
        private final List<ItemStack> list;
        Shelf(List<ItemStack> list) { super(Component.empty()); this.list = list; }
        @Override protected void renderBlurredBackground(float p) {}
        @Override public void render(GuiGraphics g, int mx, int my, float p) {
            g.fill(0, 0, width, height, 0xFF8B8B8B);
            for (int i = 0; i < list.size(); i++) { g.pose().pushPose(); g.pose().translate(12 + i % 9 * 44, 12 + i / 9 * 50, 0); g.pose().scale(2.4f, 2.4f, 1); g.renderItem(list.get(i), 0, 0); g.renderItemDecorations(font, list.get(i), 0, 0); g.pose().popPose(); }
            g.renderTooltip(font, list.get(0), 20, height - 40);
            FbDraw.text(g, "\uE900 12.500 ação coração 50%", FbDraw.PIRATE, 200, height - 60, 1.5f, 0, 1, false);
            g.drawString(font, "\uE900 12.500 normal", 200, height - 30, 0xFFFFFFFF);
        }
    }

    private static void screens() {
        beach(0);
        step(1, () -> at(p -> seed(p, "ladrao", "navegador", 1)));
        step(30, () -> shot("fb_titulo")); step(110, () -> shot("fb_estrela"));
        step(400, () -> {});
        step(1, () -> { var l = new ArrayList<ItemStack>(); for (int v : new int[]{10, 100, 500, 2500, 10_000}) l.add(FbMoney.of(v)); FbItems.all().forEach(i -> l.add(new ItemStack(i.get()))); l.add(new ItemStack(FbBlocks.MURAL_ITEM.get())); show(new Shelf(l)); });
        step(12, () -> shot("fb_itens"));
        step(1, () -> show(new FbRoleScreen()));
        step(40, () -> { mc.screen.mouseClicked(mc.screen.width / 2f, mc.screen.height * .5f - 70, 0); mc.screen.mouseClicked(mc.screen.width / 2f + 60, mc.screen.height * .5f - 20, 0); });
        step(15, () -> { shot("fb_funcoes"); mc.screen.mouseClicked(mc.screen.width / 2f, mc.screen.height - 24, 0); });
        step(15, () -> shot("fb_funcoes_certeza"));
        step(1, () -> { FbNet.up("livro"); show(new FbBookScreen()); });
        step(60, () -> shot("fb_livro_0"));
        for (int i = 1; i < 5; i++) { int n = i; step(4, () -> { mc.screen.mouseClicked((mc.screen.width - 300) / 2f + 45 + n * 50, (mc.screen.height - 190) / 2f - 6, 0); }); step(20, () -> shot("fb_livro_" + n)); }
        step(1, () -> FbNet.up("bando", FbNet.tag("a", "criar", "n", "Filhos da Maré", "c", 0x2F8A8A, "s", 0)));
        step(10, () -> { mc.setScreen(null); FbNet.up("livro"); show(new FbBookScreen()); mc.screen.mouseClicked((mc.screen.width - 300) / 2f + 45 + 150, (mc.screen.height - 190) / 2f - 6, 0); });
        step(30, () -> shot("fb_bando"));
        step(1, () -> at(p -> posters(p)));
        step(5, () -> at(FbBounty::open)); step(40, () -> shot("fb_mural"));
        step(1, () -> mc.screen.mouseClicked(mc.screen.width / 2f - 120, 80, 0)); step(20, () -> shot("fb_cartaz"));
        step(1, () -> show(new FbPickScreen(4, .2f))); step(30, () -> shot("fb_cadeado_4"));
        step(1, () -> { var s = new FbPickScreen(5, .2f); show(s); }); step(20, () -> { ((FbPickScreen) mc.screen).answer(FbNet.tag("ok", true, "n", 1, "a", 1)); ((FbPickScreen) mc.screen).answer(FbNet.tag("ok", true, "n", 3, "a", 2)); }); step(14, () -> shot("fb_cadeado_5"));
        step(1, () -> { var s = new FbPickScreen(7, .2f); show(s); }); step(20, () -> { ((FbPickScreen) mc.screen).answer(FbNet.tag("ok", true, "n", 6, "a", 7, "fim", true)); ((FbPickScreen) mc.screen).finish(); }); step(9, () -> shot("fb_cadeado_aberto"));
        step(20, () -> show(new FbTheftScreen(mc.player.getId(), .2f, 34))); step(22, () -> shot("fb_furto")); step(40, () -> mc.setScreen(null));
        step(1, () -> show(new FbDeathScreen(FbNet.tag("v", 3, "c", "Toin foi ao fundo com um canhão no pé", "d", 12, "f", false))));
        step(40, () -> shot("fb_morte_1")); step(45, () -> shot("fb_morte_2")); step(40, () -> shot("fb_morte_3"));
        step(1, () -> { FbClient.death = null; mc.setScreen(null); at(p -> { FbMoney.pay(p, 1250, "Furto"); FbBounty.add(p, 900, "roubo"); FbRoles.tell(p, "Alguém enfiou a mão no seu bolso!"); }); });
        step(22, () -> shot("fb_avisos"));
        step(1, () -> FbNet.up("habilidade", FbNet.tag("n", 1))); step(30, () -> { mc.options.keyShift.setDown(false); shot("fb_carta_viva"); });
    }

    private static void posters(ServerPlayer p) {
        String[] n = {"Barba de Coral", "Mirna", "Zé das Ondas", "Capitã Faro", "Nico", "Jota Quilha", "Olho de Peixe"};
        long[] v = {3_200_000, 910_000, 450_000, 120_000, 77_000, 9_900, 1_500};
        for (int i = 0; i < n.length; i++) FbBounty.fake(p, new UUID(i * 7919L + 3, i * 104729L + 11), n[i], v[i], 5 - i * 5 / 7);
    }

    private static void gestures() {
        beach(0);
        step(1, () -> at(p -> seed(p, "bardo", "guerreiro", 1)));
        step(560, () -> at(p -> { var c = p.blockPosition(); for (var q : BlockPos.betweenClosed(c.offset(-6, -1, -6), c.offset(6, 5, 6))) p.serverLevel().setBlock(q, q.getY() < c.getY() ? Blocks.SAND.defaultBlockState() : Blocks.AIR.defaultBlockState(), 2 | 16); }));
        step(40, () -> mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT));
        for (var what : new String[]{"roubo", "gazua", "deitado"}) {
            step(1, () -> { mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT); FbPose.act(mc.player.getUUID(), what, 200); });
            step(30, () -> shot("fb_gesto_" + what)); step(1, () -> { mc.options.setCameraType(CameraType.FIRST_PERSON); mc.player.setXRot(0); }); step(12, () -> shot("fb_gesto_" + what + "_1p"));
        }
        step(200, () -> at(p -> p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(FbItems.GUITAR.get()))));
        step(20, () -> shot("fb_violao_mao_1p")); step(1, () -> mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT)); step(5, () -> shot("fb_violao_mao"));
        step(1, () -> mc.options.keyUse.setDown(true)); step(30, () -> shot("fb_violao")); step(1, () -> mc.options.setCameraType(CameraType.FIRST_PERSON)); step(14, () -> { shot("fb_violao_1p"); mc.options.keyUse.setDown(false); });
        for (int i = 0; i < 3; i++) { int k = i; step(5, () -> { at(p -> p.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD, new ItemStack((k == 0 ? FbItems.MASK_FOX : k == 1 ? FbItems.MASK_SKULL : FbItems.MASK_SCARF).get()))); mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT); }); step(12, () -> shot("fb_mascara_" + k)); }
        footprints();
        step(1, () -> { FbNet.up("habilidade", FbNet.tag("n", 0)); }); step(12, () -> shot("fb_habilidade"));
    }

    private static void pan(float from, float tilt, float to, float end, int ticks) {
        for (int i = 1; i <= ticks; i++) {
            float t = (float) (.5 - .5 * Math.cos(Math.PI * i / ticks));
            step(1, () -> {
                mc.player.setYRot(from + (to - from) * t);
                mc.player.setXRot(tilt + (end - tilt) * t);
            });
        }
    }

    /** O servidor monta a pista antes do primeiro passo. A tecla pode ser solta por uma tela de inicio. */
    private static void shaderTrack() {
        var start = new BlockPos[1];
        step(1, () -> at(p -> {
            p.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD, ItemStack.EMPTY);
            p.setItemSlot(net.minecraft.world.entity.EquipmentSlot.FEET, new ItemStack(net.minecraft.world.item.Items.IRON_BOOTS));
            var c = p.blockPosition();
            start[0] = c;
            for (var q : BlockPos.betweenClosed(c.offset(-3, -2, -2), c.offset(3, 3, 16))) {
                var block = q.getY() < c.getY() ? Blocks.SAND : Blocks.AIR;
                p.serverLevel().setBlockAndUpdate(q, block.defaultBlockState());
            }
            p.teleportTo(p.serverLevel(), c.getX()+.5, c.getY()+.01, c.getZ()+.5, 0, 32);
        }));
        until(150, () -> mc.player.onGround() && mc.level.getBlockState(mc.player.getOnPos()).is(Blocks.SAND), () -> {
            mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
            mc.setScreen(null);
        });
        until(140, () -> {
            mc.player.setYRot(0);
            mc.player.setXRot(32);
            mc.options.keyUp.setDown(true);
            return mc.player.getZ() - start[0].getZ() >= 10;
        }, () -> {
            mc.options.keyUp.setDown(false);
            log("pista {} blocos, {}", mc.player.getZ() - start[0].getZ(), FbFx.steps());
        });
    }

    /** A mesma pedra em quatro raridades, em piso claro, escuro e atrás de uma parede. */
    private static void itemMarkers() {
        step(1, () -> {
            mc.player.setYRot(180);
            mc.player.setXRot(12);
            at(p -> {
                var l = p.serverLevel();
                var c = p.blockPosition();
                for (var drop : l.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, p.getBoundingBox().inflate(12))) drop.discard();
                for (int i = 0; i < 4; i++) {
                    var stack = new ItemStack(net.minecraft.world.item.Items.STONE);
                    stack.set(net.minecraft.core.component.DataComponents.RARITY, net.minecraft.world.item.Rarity.values()[i]);
                    var item = new net.minecraft.world.entity.item.ItemEntity(l, p.getX() + (i - 1.5) * 1.5, c.getY() + .1, p.getZ() - 5, stack);
                    item.setDeltaMovement(Vec3.ZERO);
                    item.setNeverPickUp();
                    l.addFreshEntity(item);
                }
            });
        });
        step(50, () -> shot("fb_itens"));
        step(1, () -> at(p -> {
            var c = p.blockPosition();
            for (var pos : BlockPos.betweenClosed(c.offset(-3, -1, -7), c.offset(3, -1, -3)))
                p.serverLevel().setBlockAndUpdate(pos, Blocks.BLACK_CONCRETE.defaultBlockState());
        }));
        step(45, () -> shot("fb_contraste"));
        step(1, () -> at(p -> {
            var c = p.blockPosition();
            for (var pos : BlockPos.betweenClosed(c.offset(-3, 0, -2), c.offset(3, 4, -2)))
                p.serverLevel().setBlockAndUpdate(pos, Blocks.STONE.defaultBlockState());
        }));
        step(45, () -> shot("fb_parede"));
    }

    private static void prepareTrack() {
        // Pegadas: anda dez blocos de bota e olha para tras.
        step(1, () -> { at(p -> { p.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD, ItemStack.EMPTY); p.setItemSlot(net.minecraft.world.entity.EquipmentSlot.FEET, new ItemStack(net.minecraft.world.item.Items.IRON_BOOTS)); var c = p.blockPosition(); for (var q : BlockPos.betweenClosed(c.offset(-3, -1, -1), c.offset(3, -1, 16))) p.serverLevel().setBlockAndUpdate(q, Blocks.SAND.defaultBlockState()); for (var q : BlockPos.betweenClosed(c.offset(-3, 0, -1), c.offset(3, 3, 16))) p.serverLevel().setBlockAndUpdate(q, Blocks.AIR.defaultBlockState()); }); mc.options.setCameraType(CameraType.FIRST_PERSON); mc.player.setYRot(0); mc.options.keyUp.setDown(true); });
    }

    private static void footprints() {
        prepareTrack();
        step(56, () -> { mc.options.keyUp.setDown(false); mc.player.setYRot(180); mc.player.setXRot(35); }); step(8, () -> shot("fb_pegadas"));
    }

    private static void town() {
        var hub = gen.naturalBiomes().chart().sites().filter(s -> s.definition().hub()).findFirst().orElseThrow().island();
        go(hub.x(), hub.z(), 90, 0, 30);
        time(3000);
        sky(SmpClimate.Kind.LIMPO, 9000);
        step(300, () -> at(p -> { seed(p, "ladrao", "mergulhador", 1); posters(p); }));
        step(700, () -> { hold = false; stay = null; at(p -> {
            var l = p.serverLevel();
            var v = l.getEntitiesOfClass(Villager.class, p.getBoundingBox().inflate(120, 60, 120), x -> !x.isBaby() && x.onGround());
            var boards = new ArrayList<BlockPos>();
            for (var c : BlockPos.betweenClosed(p.blockPosition().offset(-90, -40, -90), p.blockPosition().offset(90, 20, 90))) if (l.getBlockState(c).is(FbBlocks.MURAL.get())) boards.add(c.immutable());
            log("RESULTADO vila | moradores {} | guardas {} | murais {}", v.size(), l.getEntitiesOfClass(FbGuard.class, p.getBoundingBox().inflate(120)).size(), boards);
            if (!boards.isEmpty()) { var b = boards.getFirst(); var f = l.getBlockState(b).getValue(HorizontalDirectionalBlock.FACING); var at = Vec3.atBottomCenterOf(b).add(f.getStepX() * 3.4, .1, f.getStepZ() * 3.4); p.teleportTo(l, at.x, at.y, at.z, f.getOpposite().toYRot(), 2); }
        }); });
        step(40, () -> shot("fb_mural_mundo"));
        step(1, () -> at(p -> {
            var l = p.serverLevel();
            var g = l.getEntitiesOfClass(FbGuard.class, p.getBoundingBox().inflate(120));
            var x = g.isEmpty() ? FbGuard.place(l, p.blockPosition().offset(2, 0, 2), new java.util.SplittableRandom(3)) : g.getFirst();
            if (x == null) { log("RESULTADO guarda | nenhum"); return; }
            var d = x.getLookAngle().multiply(1, 0, 1).normalize();
            p.teleportTo(l, x.getX() + d.x * 2.6, x.getY() + .1, x.getZ() + d.z * 2.6, (float) Math.toDegrees(Math.atan2(-d.z, -d.x)) - 90, 4);
        }));
        step(14, () -> shot("fb_guarda")); step(30, () -> shot("fb_guarda_2"));
        // Atras de um morador, agachado: olhos e costas.
        step(1, () -> { mc.options.keyShift.setDown(true); at(p -> {
            p.setGameMode(GameType.SURVIVAL);
            var l = p.serverLevel();
            var v = l.getEntitiesOfClass(Villager.class, p.getBoundingBox().inflate(120, 60, 120), x -> !x.isBaby() && x.onGround());
            // So serve quem tem chao livre atras e nenhuma parede no meio.
            v.removeIf(x -> { var c = x.position().subtract(Vec3.directionFromRotation(0, x.yBodyRot).scale(1.8)); return !l.noCollision(p.getType().getDimensions().makeBoundingBox(c.x, c.y + .1, c.z)) || l.getBlockState(BlockPos.containing(c).below()).isAir(); });
            log("RESULTADO roubo | moradores com espaco atras {}", v.size());
            if (v.isEmpty()) return;
            var x = v.getFirst(); x.setNoAi(true);
            var d = Vec3.directionFromRotation(0, x.yBodyRot);
            p.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            p.teleportTo(l, x.getX() - d.x * 1.8, x.getY() + .1, x.getZ() - d.z * 1.8, x.yBodyRot, 10);
        }); });
        step(30, () -> { shot("fb_olhos"); FbNet.up("habilidade", FbNet.tag("n", 0)); }); step(20, () -> { shot("fb_sombra"); mc.options.keyUse.setDown(true); }); step(3, () -> mc.options.keyUse.setDown(false)); step(12, () -> { shot("fb_furto_mundo"); if (mc.screen != null) mc.screen.mouseClicked(0, 0, 0); });
        step(20, () -> { mc.options.keyShift.setDown(false); shot("fb_furto_depois"); });
        // Bau de vila: cadeado e gazua de verdade.
        step(1, () -> at(p -> {
            var l = p.serverLevel();
            p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(FbItems.PICK.get(), 8));
            var face = Direction.fromYRot(p.getYRot());
            var c = p.blockPosition().relative(face, 2);
            for (int y = 0; y < 3; y++) { l.setBlockAndUpdate(c.above(y), Blocks.AIR.defaultBlockState()); l.setBlockAndUpdate(p.blockPosition().relative(face).above(y), Blocks.AIR.defaultBlockState()); }
            l.setBlockAndUpdate(c, Blocks.CHEST.defaultBlockState().setValue(net.minecraft.world.level.block.ChestBlock.FACING, face.getOpposite()));
            p.teleportTo(l, p.getX(), p.getY(), p.getZ(), face.toYRot(), 38);
        }));
        step(10, () -> mc.options.keyUse.setDown(true)); step(2, () -> mc.options.keyUse.setDown(false)); step(25, () -> shot("fb_gazua_mundo"));
        for (int i = 0; i < 40; i++) { int k = i; step(9, () -> { if (mc.screen instanceof FbPickScreen s) s.keyPressed(k % 7 == 6 ? 263 : 262, 0, 0); if (mc.screen instanceof FbPickScreen s) s.keyPressed(32, 0, 0); }); }
        step(20, () -> { shot("fb_gazua_fim"); at(p -> log("RESULTADO gazua | restam {}", p.getMainHandItem())); });
    }

    private static void fall() {
        beach(0);
        step(1, () -> at(p -> seed(p, "guerreiro", "cozinheiro", .3)));
        step(420, () -> at(p -> { var z = EntityType.ZOMBIE.create(p.serverLevel()); z.setPos(p.getX() + 6, p.getY() + .1, p.getZ() + 3); z.setNoAi(true); p.serverLevel().addFreshEntity(z); p.hurt(p.damageSources().magic(), 1000); }));
        step(30, () -> shot("fb_caido")); step(1, () -> mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT)); step(10, () -> shot("fb_caido_3p")); step(1, () -> { mc.options.setCameraType(CameraType.FIRST_PERSON); mc.options.keyShift.setDown(true); });
        step(60, () -> shot("fb_desistindo"));
        until(400, () -> mc.screen instanceof FbDeathScreen, () -> { mc.options.keyShift.setDown(false); log("RESULTADO morte | tela {}", mc.screen); });
        step(120, () -> { shot("fb_morte"); mc.screen.keyPressed(257, 0, 0); });
        step(60, () -> { shot("fb_voltou"); at(p -> log("RESULTADO vidas | {} estado '{}' vida {}", FbPerson.of(p).lives(), FbPerson.of(p).state(), p.getHealth())); });
        // Ate acabar: quatro mortes seguidas viram fantasma.
        step(1, () -> at(p -> FbPerson.of(p).lives(1)));
        step(20, () -> at(p -> p.kill()));
        until(200, () -> mc.screen instanceof FbDeathScreen, () -> {});
        step(120, () -> { shot("fb_morte_final"); mc.screen.keyPressed(257, 0, 0); });
        step(80, () -> { shot("fb_fantasma"); at(p -> { log("RESULTADO fantasma | estado '{}' modo {} corpos {}", FbPerson.of(p).state(), p.gameMode.getGameModeForPlayer(), p.serverLevel().getEntitiesOfClass(FbBody.class, p.getBoundingBox().inflate(60)).size()); var b = p.serverLevel().getEntitiesOfClass(FbBody.class, p.getBoundingBox().inflate(60)); if (!b.isEmpty()) { var c = b.getFirst(); p.teleportTo(p.serverLevel(), c.getX() + 3, c.getY() + 2.2, c.getZ() + 1, 108, 35); } }); });
        step(20, () -> shot("fb_corpo"));
        step(1, () -> at(p -> FbFall.alive(p, FbPerson.LIVES))); step(50, () -> { shot("fb_reviveu"); at(p -> log("RESULTADO reviver | vidas {} estado '{}' modo {} corpos {}", FbPerson.of(p).lives(), FbPerson.of(p).state(), p.gameMode.getGameModeForPlayer(), p.serverLevel().getEntitiesOfClass(FbBody.class, p.getBoundingBox().inflate(60)).size())); });
        step(60, () -> FbDraw.sound(net.minecraft.sounds.SoundEvents.UI_BUTTON_CLICK.value(), 1, 1));
    }

    /** A Divindade, ato por ato. */
    private static boolean sky;
    private static void divine() {
        var i = island("prisao_da_divindade");
        go(i.x(), i.z() - 34, 150, 0, 0);
        time(4500); sky(SmpClimate.Kind.LIMPO, 9000);
        for (int k = 0; k < 20; k++) until(250, () -> sky || (sky = loaded()), () -> { if (!sky) at(p -> {
            var c = p.serverLevel().getChunkSource(); var at = p.chunkPosition(); var got = c.getChunkNow(at.x, at.z);
            log("RESULTADO ceu | prontos {} fila {} aqui {} em {}", c.getLoadedChunksCount(), c.getPendingTasksCount(), got == null ? null : got.getPersistedStatus(), p.blockPosition());
        }); });
        step(300, () -> at(p -> { seed(p, "guerreiro", "medico", 1); p.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.REGENERATION, 99999, 9)); p.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.DAMAGE_RESISTANCE, 99999, 3)); }));
        step(560, () -> { stay = null; hold = false; at(p -> {
            var l = p.serverLevel(); BlockPos ped = null;
            for (int y = 100; y < 260 && ped == null; y++) if (l.getBlockState(new BlockPos(i.x() - 16, y, i.z() - 16)).is(Blocks.BLUE_ICE)) ped = new BlockPos(i.x() - 16, y, i.z() - 16);
            log("RESULTADO pedestal | {}", ped);
            if (ped == null) return;
            site = ped.offset(16, -2, 16);
            p.teleportTo(l, site.getX() + .5, site.getY() + .1, site.getZ() - 20, 0, -12);
            log("RESULTADO acorda | {}", FbDivinity.wake(l, ped, i.x(), i.z()));
        }); });
        for (int k = 0; k < 8; k++) { int n = k; step(k == 0 ? 24 : 29, () -> shot("fb_deus_acorda_" + n)); }
        step(60, () -> shot("fb_deus_corpo"));
        for (var m : new FbDivinity.Move[]{FbDivinity.Move.LANCAS, FbDivinity.Move.MARE, FbDivinity.Move.MAO, FbDivinity.Move.OLHAR, FbDivinity.Move.SUBIR}) {
            step(20, () -> god(b -> b.qa(m == FbDivinity.Move.LANCAS || m == FbDivinity.Move.MARE || m == FbDivinity.Move.MAO ? FbDivinity.Act.CORPO : FbDivinity.Act.DILUVIO, m)));
            step(m == FbDivinity.Move.SUBIR ? 110 : m == FbDivinity.Move.OLHAR ? 60 : 30, () -> shot("fb_deus_" + m)); step(14, () -> shot("fb_deus_" + m + "_2")); step(12, () -> shot("fb_deus_" + m + "_3"));
        }
        step(140, () -> god(b -> { b.qa(FbDivinity.Act.ASAS, null); }));
        step(90, () -> { shot("fb_deus_asas"); god(b -> log("RESULTADO asas | {} ecos {}", b.wings(), b.level().getEntitiesOfClass(net.minecraft.world.entity.LivingEntity.class, b.getBoundingBox().inflate(60), e -> e.getTags().contains("tpirateswg_eco")).stream().map(e -> e.getType().toShortString() + " " + e.getHealth()).toList())); });
        step(20, () -> god(FbDivinity::qaBreak)); step(40, () -> { shot("fb_deus_caida"); god(b -> log("RESULTADO caida | {} vida {}", b.phase(), b.getHealth())); });
        step(150, () -> { shot("fb_deus_diluvio"); god(b -> log("RESULTADO diluvio | {}", b.phase())); });
        step(30, () -> god(b -> b.setHealth(0))); step(90, () -> shot("fb_deus_fim")); step(110, () -> shot("fb_nova_era_0")); step(80, () -> shot("fb_nova_era_1")); step(80, () -> { shot("fb_nova_era_2"); at(p -> log("RESULTADO vitoria | lagrima {} concha {} historia {}", p.getInventory().countItem(FbItems.TEAR.get()), p.getInventory().countItem(FbItems.SHELL.get()), FbPerson.of(p).bounty())); });
        step(120, () -> {});
    }

    private static void god(java.util.function.Consumer<FbDivinity> run) { at(p -> { var l = p.serverLevel().getEntitiesOfClass(FbDivinity.class, p.getBoundingBox().inflate(120)); if (l.isEmpty()) log("RESULTADO sem divindade"); else run.accept(l.getFirst()); }); }

    private static volatile BlockPos site;

    /** Menu de debug dos navios: salva os do cais como um bloco de estrutura faria e manda pelo mesmo caminho de quem arrasta o arquivo. */
    private static void hulls() {
        var dir = mc.gameDirectory.toPath().resolve("schematics");
        go(0, SmpKingdom.PIER_END - 40, 92, 0, 28);
        time(4000); sky(SmpClimate.Kind.LIMPO, 9000);
        step(700, () -> { stay = null; hold = false; at(p -> {
            var level = p.serverLevel();
            for (String slot : new String[]{"pequeno", "grande"}) try {
                int[] lo = {9999, 9999, 9999}, hi = {-9999, -9999, -9999};
                for (long c : FbPort.Quay.get(level).data.getCompound(slot).getLongArray("c")) { var b = BlockPos.of(c); int[] v = {b.getX(), b.getY(), b.getZ()}; for (int i = 0; i < 3; i++) { lo[i] = Math.min(lo[i], v[i]); hi[i] = Math.max(hi[i], v[i]); } }
                var a = new BlockPos(lo[0], lo[1], lo[2]);
                var glue = net.minecraft.world.entity.EntityType.create(net.minecraft.nbt.TagParser.parseTag("{id:\"create:super_glue\",From:[0d,0d,0d],To:[3d,2d,1d]}"), level).orElse(null);
                if (glue != null) { glue.setPos(a.getX() + 2, a.getY() + 2, a.getZ() + 2); level.addFreshEntity(glue); }
                var t = new net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate();
                t.fillFromWorld(level, a, new net.minecraft.core.Vec3i(hi[0] - lo[0] + 1, hi[1] - lo[1] + 1, hi[2] - lo[2] + 1), true, null);
                if (glue != null) glue.discard();
                java.nio.file.Files.createDirectories(dir);
                var f = dir.resolve(slot.equals("pequeno") ? "Minha Canção (v2).nbt" : "Gigante do Cais.nbt");
                net.minecraft.nbt.NbtIo.writeCompressed(t.save(new CompoundTag()), f);
                java.nio.file.Files.writeString(dir.resolve("quebrado.nbt"), "isto nao e um navio");
                log("RESULTADO salvo | {} {} bytes, cola {}", f.getFileName(), java.nio.file.Files.size(f), glue != null);
            } catch (Exception e) { log("cena erro salvar {}", e.toString()); }
            p.setGameMode(GameType.CREATIVE);
            FbOwnShips.open(p, "", "");
        }); });
        step(40, () -> shot("fb_navios_vazio"));
        String[] files = {"quebrado.nbt", "Minha Canção (v2).nbt", "Gigante do Cais.nbt", "fast_chick_working.nbt"};
        for (int k = 0; k < files.length; k++) {
            int n = k;
            step(1, () -> { if (mc.screen instanceof FbOwnScreen s) s.onFilesDrop(List.of(n == 3 ? java.nio.file.Path.of(java.util.Objects.requireNonNullElse(System.getenv("PIRATES_NAVIO"), "nada.nbt")) : dir.resolve(files[n]))); });
            step(60, () -> { shot("fb_navios_" + n); at(p -> FbPort.OWN.values().forEach(o -> log("RESULTADO menu {} | {} vaga {} erro '{}' blocos {} proa {} agua {} velas {} extras {} faltam {}", n, o.id(), o.slot(), o.error(), o.hull() == null ? 0 : o.hull().blocks().size(), o.hull() == null ? "" : o.hull().bow(), o.hull() == null ? 0 : o.hull().draft(), o.hull() == null ? 0 : o.hull().sails(), o.hull() == null ? 0 : o.hull().extras().size(), o.missing()))); });
        }
        // Coloca a venda, confere a vitrine e o balcao.
        step(1, () -> at(p -> FbOwnShips.open(p, "minha_cancao_v2", "")));
        step(20, () -> { if (mc.screen instanceof FbOwnScreen s) { s.sell("pequeno"); s.store(); } });
        step(30, () -> { shot("fb_navios_vaga"); mc.setScreen(null); at(p -> log("RESULTADO vaga | pequeno agora {}", FbPort.offer(0).id())); });
        step(260, () -> { at(p -> log("RESULTADO vitrine | {}", FbPort.Quay.get(p.serverLevel()).data.getCompound("pequeno").getString("id"))); mc.player.setYRot(-60); });
        step(20, () -> shot("fb_navios_vitrine"));
        // Testa duas vezes o mesmo e uma vez o navio de verdade.
        go(0, SmpKingdom.PIER_END + 260, 80, 0, 20);
        String[] ids = {"minha_cancao_v2", "minha_cancao_v2", "gigante_do_cais", "fast_chick_working"};
        for (int k = 0; k < ids.length; k++) {
            int n = k;
            step(k == 0 ? 260 : 20, () -> { stay = null; hold = false; at(p -> { p.setGameMode(GameType.CREATIVE); p.getAbilities().flying = true; p.onUpdateAbilities(); FbOwnShips.open(p, ids[n], ""); }); });
            step(25, () -> { if (mc.screen instanceof FbOwnScreen s) s.test(); });
            step(60, () -> { log("RESULTADO teste {} | tela {}", n, mc.screen); at(p -> { var ship = FbYard.ship(p); if (ship != null) { var c = ship.logicalPose().position(); log("RESULTADO na agua {} | {}", n, FbYard.report(p)); p.teleportTo(p.serverLevel(), c.x + 16, 78, c.z + 26, 148, 22); } }); });
            step(210, () -> { mc.gui.getChat(); shot("fb_navios_teste_" + n); at(p -> log("RESULTADO assentou {} | agua {} | {}", n, FbPort.OWN.get(ids[n]).hull().draft(), FbYard.report(p))); });
        }
        step(1, () -> at(p -> FbOwnShips.open(p, "minha_cancao_v2", "")));
        step(20, () -> FbNet.up("navio_apaga", FbNet.tag("id", "minha_cancao_v2")));
        step(30, () -> { shot("fb_navios_tirado"); at(p -> log("RESULTADO tirado | pequeno {} lista {}", FbPort.offer(0).id(), FbPort.OWN.keySet())); mc.setScreen(null); });
    }

    private static List<SmpNpcEntity> staff(ServerPlayer p, SmpNpcEntity.Role role) { return p.serverLevel().getEntitiesOfClass(SmpNpcEntity.class, p.getBoundingBox().inflate(80), e -> e.role() == role); }

    private static void port() {
        go(0, SmpKingdom.PIER_END - 40, 92, 0, 28);
        time(4000); sky(SmpClimate.Kind.LIMPO, 9000);
        step(700, () -> shot("fb_porto_alto"));
        step(1, () -> { stay = null; hold = false; at(p -> {
            p.setGameMode(GameType.SURVIVAL); p.setInvulnerable(true); p.getInventory().clearContent(); p.getInventory().add(new ItemStack(FbMoney.COFFER.get())); FbMoney.pay(p, 9_000_000, "Teste");
            var n = staff(p, SmpNpcEntity.Role.ARMADOR);
            log("RESULTADO vendedor | {} vitrine {}", n.isEmpty() ? null : n.getFirst().blockPosition(), FbPort.Quay.get(p.serverLevel()).data.getAllKeys());
            if (!n.isEmpty()) { var at = n.getFirst().blockPosition(); p.teleportTo(p.serverLevel(), at.getX() + .5, at.getY(), at.getZ() - 2.5, 0, 5); }
        }); });
        step(40, () -> shot("fb_porto_vendedor"));
        float[] look = {-60, -120, 60, 120};
        for (int k = 0; k < 4; k++) { int a = k; step(20, () -> { mc.player.setYRot(look[a]); mc.player.setXRot(-8); }); step(8, () -> shot("fb_porto_vitrine_" + a)); }
        step(5, () -> at(FbPort::open));
        for (int k = 0; k < 4; k++) { int a = k; step(20, () -> { if (mc.screen instanceof FbPortScreen s) s.look(a); }); step(50, () -> shot("fb_porto_tela_" + a)); }
        for (int k = 0; k < 4; k++) {
            int a = k;
            step(10, () -> { if (mc.screen == null) at(FbPort::open); });
            step(20, () -> { if (mc.screen instanceof FbPortScreen s) s.look(a); });
            step(10, () -> { if (mc.screen instanceof FbPortScreen s) { s.deal(); s.deal(); } });
            step(40, () -> { log("RESULTADO compra {} | tela {}", a, mc.screen); mc.setScreen(null); shot("fb_porto_compra_" + a); });
            if (a == 0) for (int t = 0; t < 8; t++) { int n = t; step(10, () -> at(p -> log("RESULTADO chalupa {} | {}", n * 10, FbYard.report(p)))); }
            step(140, () -> at(p -> log("RESULTADO navio {} | {} saldo {}", a, FbYard.report(p), FbMoney.count(p))));
        }
        for (int t = 0; t < 6; t++) { int n = t; step(100, () -> at(p -> log("RESULTADO boia {} | {}", n, FbYard.report(p)))); }
        step(20, () -> at(p -> { log("RESULTADO depois | {}", FbYard.report(p)); p.getAbilities().mayfly = true; p.getAbilities().flying = true; p.onUpdateAbilities(); p.teleportTo(p.serverLevel(), p.getX(), 110, p.getZ() - 20, 0, 50); }));
        step(30, () -> shot("fb_porto_comprados"));
        step(1, () -> at(p -> log("RESULTADO doca | preco {} sobe {}", FbPort.quote(p), FbPort.work(p, "doca_sobe"))));
        step(160, () -> { shot("fb_porto_erguido"); at(p -> log("RESULTADO erguido | {} conserto {} desce {}", FbYard.report(p), FbPort.work(p, "doca_conserto"), FbPort.work(p, "doca_desce"))); });
        step(200, () -> {});
        // Timao: solta um navio sem ancora no mar aberto, abre as velas e segura D, depois A.
        go(0, SmpKingdom.PIER_END + 260, 80, 0, 20);
        step(260, () -> { stay = null; hold = false; at(p -> { FbYard.anchored = false; log("RESULTADO solto | {}", FbPort.launch(p, FbPort.offer(1), new BlockPos(p.getBlockX(), 0, p.getBlockZ()))); }); });
        step(120, () -> at(p -> { p.setGameMode(GameType.SURVIVAL); p.setInvulnerable(true); FbYard.crew(p); }));
        step(60, () -> { shot("fb_timao"); at(p -> log("RESULTADO leme | reto {}", FbYard.heading(p))); mc.options.keyRight.setDown(true); });
        for (int t = 0; t < 5; t++) step(60, () -> at(p -> log("RESULTADO leme | D {}", FbYard.heading(p))));
        step(1, () -> { mc.options.keyRight.setDown(false); mc.options.keyLeft.setDown(true); });
        for (int t = 0; t < 7; t++) step(60, () -> at(p -> log("RESULTADO leme | A {}", FbYard.heading(p))));
        step(1, () -> { mc.options.keyLeft.setDown(false); shot("fb_timao_2"); FbYard.anchored = true; at(p -> { p.setInvulnerable(false); p.setGameMode(GameType.CREATIVE); }); });
        go(SmpKingdom.PIER_END - 50, 0, 98, -90, 35);
        step(500, () -> shot("fb_porto_doca"));
        step(1, () -> at(p -> log("RESULTADO carpinteiro | {}", staff(p, SmpNpcEntity.Role.CARPINTEIRO).stream().map(e -> e.blockPosition() + " pecas " + e.getOffers().size()).toList())));
    }
    /** Tempo bom, frente chegando, tempestade vista de fora e de dentro, por do sol, noite e eclipse. */
    /** Abertura, aparencia, pausa e senha, desenhadas por cima do mundo do teste. */
    private static void menu() {
        beach(0);
        step(1, () -> at(p -> seed(p, "ladrao", "navegador", 1)));
        step(60, () -> { FbNet.up("livro"); });
        step(20, () -> show(new FbMenuScreen()));
        step(110, () -> shot("fb_menu_0"));
        step(1, () -> mc.screen.keyPressed(org.lwjgl.glfw.GLFW.GLFW_KEY_DOWN, 0, 0)); step(14, () -> shot("fb_menu_1"));
        step(200, () -> shot("fb_menu_2"));
        step(1, () -> show(new FbSkinScreen(null))); step(50, () -> shot("fb_pele_0"));
        step(1, () -> { try (var in = mc.getResourceManager().open(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(tpirateswg.MODID, "textures/entity/npc/" + SmpGrades.read("npc_skins").getAsJsonObject("skins").keySet().iterator().next() + ".png"))) { log("RESULTADO pele | trocou {}", FbSkinsClient.choose(in.readAllBytes(), false)); } catch (java.io.IOException e) { log("RESULTADO pele | {}", e.toString()); } });
        step(50, () -> { shot("fb_pele_1"); log("RESULTADO pele | servidor devolveu {} em uso {}", FbSkinsClient.of(mc.player.getUUID()), mc.player.getSkin().texture()); });
        step(1, () -> { mc.setScreen(null); mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT); }); step(30, () -> { shot("fb_pele_mundo"); mc.options.setCameraType(CameraType.FIRST_PERSON); FbSkinsClient.choose(null, false); });
        step(20, () -> { log("RESULTADO pele | de volta {}", FbSkinsClient.of(mc.player.getUUID())); show(new FbPauseScreen()); }); step(30, () -> shot("fb_pausa"));
        step(1, () -> { var t = FbNet.tag("novo", true, "errou", false); t.putByteArray("s", new byte[16]); t.putByteArray("n", new byte[24]); FbLoginScreen.ask(t); }); step(30, () -> { for (char c : "teste".toCharArray()) mc.screen.charTyped(c, 0); shot("fb_senha"); });
        step(10, () -> mc.setScreen(null));
    }

    private static void clouds() {
        var i = island("ilha_dos_campos");
        go(i.x() + 30, i.z() + 30, 95, 0, -14);
        time(6000); sky(SmpClimate.Kind.LIMPO, 40);
        step(420, () -> {});
        step(1, () -> log("RESULTADO nuvens | pedacos {} desenhos {} montagem {} ms", FbClouds.drawn, FbClouds.quads, FbClouds.worked / 1_000_000));
        for (int k = 0; k < 4; k++) { int a = k; step(6, () -> { stay = null; hold = false; mc.player.getAbilities().flying = true; mc.player.setYRot(a * 90); mc.player.setXRot(-16); }); step(40, () -> shot("fb_nuvem_dia_" + a)); }
        go(i.x() + 30, i.z() + 30, 296, 40, 16);
        step(160, () -> shot("fb_nuvem_cima"));
        go(i.x() + 30, i.z() + 30, 228, 40, 0);
        step(100, () -> shot("fb_nuvem_dentro"));
        go(i.x() + 30, i.z() + 30, 95, 90, -10);
        time(12700); step(160, () -> shot("fb_nuvem_poente"));
        time(18000); step(160, () -> shot("fb_nuvem_noite"));
        time(6000);
        step(1, () -> at(p -> SmpClimate.force(p.serverLevel(), SmpClimate.Kind.TEMPESTADE, p.getBlockX() - 1300, p.getBlockZ(), 700, 6000)));
        for (int k = 0; k < 4; k++) { int a = k; step(k == 0 ? 900 : 30, () -> shot("fb_nuvem_longe_" + a)); }
        step(1, () -> mc.player.setYRot(60)); step(20, () -> shot("fb_nuvem_longe_4"));
        step(1, () -> at(p -> SmpClimate.force(p.serverLevel(), SmpClimate.Kind.TEMPESTADE, p.getBlockX(), p.getBlockZ(), 900, 1400)));
        for (int k = 0; k < 3; k++) { int a = k; step(k == 0 ? 800 : 40, () -> shot("fb_nuvem_tempestade_" + a)); }
        step(1, () -> log("RESULTADO chuva | {} trovao {} quadros {}", SmpClimateClient.rain, SmpClimateClient.thunder, mc.getFps()));
    }

    /** Folha do Pirate Maps com nome de ilha, marcos com desenho proprio, navegador sem tinta e minimapa. */
    private static void maps() {
        var i = island("ilha_dos_campos");
        go(i.x() + 30, i.z() + 30, 120, 0, 30);
        time(5000); sky(SmpClimate.Kind.LIMPO, 9000);
        step(200, () -> at(p -> {
            seed(p, "navegador", "bardo", .3);
            p.setGameMode(GameType.SURVIVAL); p.setInvulnerable(true); p.getAbilities().invulnerable = true; p.getAbilities().mayfly = true; p.getAbilities().flying = true; p.onUpdateAbilities();
            p.getInventory().clearContent();
            p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(net.minecraft.resources.ResourceLocation.parse("pirate_maps:chart"))));
        }));
        // Uma volta pela ilha riscando o papel sem nenhuma bolsa de tinta.
        for (int k = 0; k < 132; k++) {
            int row = k / 12, col = row % 2 == 0 ? k % 12 : 11 - k % 12;
            double a = row % 2 == 0 ? Math.PI * 1.5 : Math.PI / 2;
            int x = i.x() - 88 + col * 16, z = i.z() - 88 + row * 16;
            step(k == 0 ? 120 : 11, () -> { stay = null; hold = false; at(p -> { p.setDeltaMovement(0, 0, 0); p.teleportTo(p.serverLevel(), x, 112, z, (float) Math.toDegrees(a), 30); p.getAbilities().flying = true; p.onUpdateAbilities(); FbChart.tell(p); }); });
        }
        step(60, () -> shot("fb_minimapa"));
        step(5, () -> { mc.options.keyUse.setDown(true); net.minecraft.client.KeyMapping.click(mc.options.keyUse.getKey()); });
        step(5, () -> mc.options.keyUse.setDown(false));
        until(200, () -> mc.screen != null, () -> {});
        step(70, () -> { log("RESULTADO mapa | tela {} ilhas {}", mc.screen, FbChartNames.islands.size()); shot("fb_mapa_1"); });
        step(5, () -> { if (mc.screen != null) for (int n = 0; n < 4; n++) mc.screen.mouseScrolled(mc.screen.width / 2., mc.screen.height / 2., 0, 1); }); step(30, () -> shot("fb_mapa_2"));
        step(5, () -> { if (mc.screen != null) for (int n = 0; n < 9; n++) mc.screen.mouseScrolled(mc.screen.width / 2., mc.screen.height / 2., 0, -1); }); step(30, () -> { shot("fb_mapa_3"); mc.setScreen(null); });
    }

    /** Fruta de tesouro: sorteio, mordida de verdade, dono unico, magia barrada, morte final e volta. */
    private static void fruits() {
        beach(0);
        step(1, () -> at(p -> {
            seed(p, "guerreiro", "medico", .5);
            for (double g : new double[]{0, 4}) {
                var n = new java.util.TreeMap<String, Integer>();
                for (int k = 0; k < 2000; k++) n.merge(net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(FbPowers.loose(p, g).getItem()).getPath(), 1, Integer::sum);
                log("RESULTADO sorteio {} | {}", g, n);
            }
            p.getInventory().clearContent(); p.getInventory().selected = 0;
            p.getInventory().setItem(0, FbPowers.loose(p, 1));
            log("RESULTADO na mao | {}", p.getMainHandItem());
        }));
        step(20, () -> { mc.player.getInventory().selected = 0; mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT); shot("fb_fruta_mao"); mc.options.keyUse.setDown(true); });
        step(44, () -> mc.options.keyUse.setDown(false)); step(6, () -> shot("fb_fruta_mordida")); step(60, () -> shot("fb_fruta_aura"));
        step(300, () -> at(p -> { log("RESULTADO comeu | '{}' donos {} mao {} fogo '{}'", FbPowers.fruit(p), FbPowers.owned(p.server), p.getMainHandItem(), FbPowers.cast(p, "irons_spellbooks:fire")); }));
        step(20, () -> { mc.options.setCameraType(CameraType.FIRST_PERSON); at(p -> { FbPowers.lose(p); log("RESULTADO morreu | '{}' donos {}", FbPowers.fruit(p), FbPowers.owned(p.server)); }); });
        step(60, () -> at(p -> { FbPowers.regain(p); log("RESULTADO voltou | '{}' donos {}", FbPowers.fruit(p), FbPowers.owned(p.server)); }));
        // Outra pessoa come a mesma fruta enquanto o dono esta morto.
        step(60, () -> at(p -> { String k = FbPowers.fruit(p); FbPowers.lose(p); FbPowers.qaOwner(p.server, k, java.util.UUID.randomUUID()); FbPowers.regain(p); log("RESULTADO tomada | '{}' donos {}", FbPowers.fruit(p), FbPowers.owned(p.server)); p.getInventory().setItem(0, FbPowers.qaStack(k)); }));
        step(20, () -> mc.options.keyUse.setDown(true)); step(44, () -> { mc.options.keyUse.setDown(false); shot("fb_fruta_negada"); });
        step(60, () -> at(p -> log("RESULTADO negada | '{}' mao {}", FbPowers.fruit(p), p.getMainHandItem())));
    }

    private static void cell() {
        // Longe da vila: perto de morador nao se faz cativeiro.
        beach(0, 230);
        step(1, () -> at(p -> { seed(p, "medico", "timoneiro", .2); site = FbPrison.qa(p); log("RESULTADO cela | lugar {}", site); p.setGameMode(GameType.CREATIVE); p.getAbilities().flying = true; p.onUpdateAbilities(); if (site != null) p.teleportTo(p.serverLevel(), site.getX() + 4, site.getY() + 30, site.getZ() + 4, 0, 80); }));
        step(200, () -> at(p -> { p.setGameMode(GameType.CREATIVE); if (site != null) { p.getAbilities().flying = true; p.onUpdateAbilities(); p.teleportTo(p.serverLevel(), site.getX() - 13, site.getY() + 14, site.getZ() - 13, -45, 38); } }));
        step(80, () -> shot("fb_prisao"));
        step(1, () -> at(p -> { p.setGameMode(GameType.SURVIVAL); if (site != null) { var l = p.serverLevel(); p.teleportTo(l, site.getX() - 6, l.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, site.getX() - 6, site.getZ() + 4), site.getZ() + 4, 0, 0); } p.getInventory().add(new ItemStack(net.minecraft.world.item.Items.DIAMOND, 7)); }));
        step(40, () -> at(p -> { var m = EntityType.PILLAGER.create(p.serverLevel()); m.setPos(p.getX() + 3, p.getY() + .2, p.getZ()); m.setPersistenceRequired(); p.serverLevel().addFreshEntity(m); p.hurt(p.damageSources().mobAttack(m), 1000); }));
        step(50, () -> { shot("fb_captura"); mc.options.setCameraType(CameraType.THIRD_PERSON_BACK); }); step(40, () -> shot("fb_carregado")); step(60, () -> shot("fb_carregado_2"));
        until(1600, () -> FbPerson.mine.state().equals("preso"), () -> { mc.options.setCameraType(CameraType.FIRST_PERSON); log("RESULTADO preso | {}", FbPerson.mine.state()); });
        step(70, () -> shot("fb_preso")); step(80, () -> { shot("fb_preso_2"); at(p -> log("RESULTADO cela | vida {} itens {} guardas {} mobs {}", p.getHealth(), p.getInventory().countItem(net.minecraft.world.item.Items.DIAMOND), p.serverLevel().getEntitiesOfClass(Mob.class, p.getBoundingBox().inflate(20), FbFall::guard).size(), p.serverLevel().getEntitiesOfClass(Mob.class, p.getBoundingBox().inflate(20)).size())); });
        step(1, () -> at(p -> { var g = p.serverLevel().getEntitiesOfClass(Mob.class, p.getBoundingBox().inflate(20), FbFall::guard); if (!g.isEmpty()) { var m = g.getFirst(); mc.execute(() -> { var d = m.position().subtract(mc.player.position()); mc.player.setYRot((float) Math.toDegrees(Math.atan2(d.z, d.x)) - 90); mc.player.setXRot(0); }); } }));
        step(20, () -> shot("fb_carcereiro"));
        step(1, () -> at(p -> { var k = p.serverLevel().getEntitiesOfClass(Mob.class, p.getBoundingBox().inflate(20), FbFall::guard); if (!k.isEmpty()) FbTheft.give(p, FbPrison.keyFor(k.getFirst().getPersistentData().getInt("fb_dente"))); }));
        step(10, () -> at(p -> { var d = FbPrison.qaOpen(p); log("RESULTADO fuga | {}", d); })); step(40, () -> { shot("fb_fuga"); log("RESULTADO livre | '{}'", FbPerson.mine.state()); });
    }

    /** Uma segunda pessoa de verdade para o servidor, sem outra janela do jogo. */
    private static ServerPlayer mate;
    private static boolean helping;
    private static ServerPlayer join(ServerPlayer p, String name) {
        var server = p.server;
        var cookie = net.minecraft.server.network.CommonListenerCookie.createInitial(new com.mojang.authlib.GameProfile(net.minecraft.core.UUIDUtil.createOfflinePlayerUUID(name), name), false);
        var q = new ServerPlayer(server, p.serverLevel(), cookie.gameProfile(), cookie.clientInformation());
        var line = new net.minecraft.network.Connection(net.minecraft.network.protocol.PacketFlow.SERVERBOUND);
        new io.netty.channel.embedded.EmbeddedChannel(line);
        net.neoforged.neoforge.network.registration.NetworkRegistry.configureMockConnection(line);
        server.getPlayerList().placeNewPlayer(line, q, cookie);
        q.setGameMode(GameType.SURVIVAL);
        q.teleportTo(p.serverLevel(), p.getX() + 3, p.getY() + .1, p.getZ() + 1, 90, 0);
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.tick.ServerTickEvent.Post e) -> {
            if (mate == null || mate.hasDisconnected() || mate.isRemoved()) return;
            mate.doTick();
            if (helping) for (var o : server.getPlayerList().getPlayers()) if (o != mate && o.tickCount % 4 == 0 && FbFall.down(o)) mate.interactOn(o, InteractionHand.MAIN_HAND);
        });
        return q;
    }

    private static String pair(ServerPlayer p) { return String.format(java.util.Locale.ROOT, "eu '%s' %.1f | ela '%s' %.1f resta %.0f em cima de %s", FbPerson.of(p).state(), p.getHealth(), FbPerson.of(mate).state(), mate.getHealth(), FbPerson.of(mate).d.getFloat("caido_resta"), mate.getVehicle() == null ? "ninguem" : mate.getVehicle().getName().getString()); }
    private static void hit(ServerPlayer from, ServerPlayer to, String when) {
        to.invulnerableTime = 0; float a = to.getHealth();
        to.hurt(from.damageSources().playerAttack(from), 3);
        log("RESULTADO golpe {} | {} -> {}", when, a, to.getHealth());
        to.setHealth(to.getMaxHealth());
    }

    private static void two() {
        beach(0);
        step(1, () -> at(p -> { seed(p, "guerreiro", "cozinheiro", .3); mate = join(p, "Imediata"); seed(mate, "medico", "navegador", .2); mate.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, new ItemStack(net.minecraft.world.item.Items.LEATHER_CHESTPLATE)); }));
        step(70, () -> at(p -> { log("RESULTADO entrou | jogadores {} {}", p.server.getPlayerList().getPlayerCount(), pair(p)); hit(p, mate, "sem bando"); mc.execute(() -> look(mate)); }));
        step(15, () -> shot("fb_dois"));
        step(1, () -> { FbNet.up("bando", FbNet.tag("a", "criar", "n", "Corvos do Mar", "c", 0xC0392B, "s", 2)); });
        step(20, () -> at(p -> hit(p, mate, "bandos diferentes")));
        step(1, () -> FbNet.up("bando", FbNet.tag("a", "convidar", "n", "Imediata")));
        step(20, () -> at(p -> { FbCrew.accept(mate); hit(p, mate, "mesmo bando"); log("RESULTADO bando | {} {}", FbCrew.crew(p), FbCrew.crew(mate)); }));
        step(1, () -> at(p -> mate.hurt(mate.damageSources().magic(), 1000)));
        step(30, () -> { mc.execute(() -> look(mate)); at(p -> log("RESULTADO caiu | {}", pair(p))); });
        step(100, () -> { shot("fb_dois_caida"); at(p -> { log("RESULTADO relogio com aliado perto | {}", pair(p)); FbCrew.quit(mate); }); });
        step(100, () -> at(p -> { log("RESULTADO relogio sem aliado | {}", pair(p)); p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(FbItems.KIT.get(), 3)); p.teleportTo(p.serverLevel(), mate.getX() - 1.6, mate.getY(), mate.getZ(), -90, 40); }));
        for (int k = 0; k < 28; k++) { int n = k; step(4, () -> { if (n == 14) shot("fb_dois_socorro"); at(p -> { if (FbFall.down(mate)) p.interactOn(mate, InteractionHand.MAIN_HAND); }); }); }
        step(5, () -> at(p -> { log("RESULTADO socorro com kit | {} kits {} distancia {}", pair(p), p.getMainHandItem().getCount(), p.distanceTo(mate)); mate.invulnerableTime = 0; mate.removeAllEffects(); mate.hurt(mate.damageSources().magic(), 1000); }));
        step(30, () -> at(p -> { p.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY); FbFall.carry(p, mate); }));
        step(10, () -> mc.options.setCameraType(CameraType.THIRD_PERSON_BACK));
        step(30, () -> { shot("fb_dois_colo"); mc.options.keyUp.setDown(true); at(p -> log("RESULTADO colo | {}", pair(p))); });
        step(40, () -> { mc.options.keyUp.setDown(false); mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT); });
        step(15, () -> { shot("fb_dois_colo_frente"); mc.options.setCameraType(CameraType.FIRST_PERSON); FbNet.up("largar", new CompoundTag()); });
        step(20, () -> at(p -> { log("RESULTADO largou | {}", pair(p)); FbFall.rise(mate, 20, false); helping = true; mate.teleportTo(p.serverLevel(), p.getX() + 1.5, p.getY(), p.getZ(), 90, 0); p.invulnerableTime = 0; p.hurt(p.damageSources().magic(), 1000); }));
        step(50, () -> { shot("fb_dois_ela_socorre"); at(p -> log("RESULTADO ela socorre | {}", pair(p))); });
        until(300, () -> FbPerson.mine.state().isEmpty(), () -> log("RESULTADO levantado pela medica | '{}'", FbPerson.mine.state()));
        // Ela perde a ultima vida: o corpo fica, eu levo no colo, e o comando devolve.
        step(20, () -> at(p -> { helping = false; FbPerson.of(mate).lives(1); log("RESULTADO levava | {}", mate.getInventory().items.stream().filter(i -> !i.isEmpty()).toList()); mate.kill(); }));
        step(40, () -> at(p -> { mate.connection.handleClientCommand(new net.minecraft.network.protocol.game.ServerboundClientCommandPacket(net.minecraft.network.protocol.game.ServerboundClientCommandPacket.Action.PERFORM_RESPAWN)); mate = p.server.getPlayerList().getPlayer(mate.getUUID()); }));
        step(40, () -> at(p -> {
            var b = p.serverLevel().getEntitiesOfClass(FbBody.class, p.getBoundingBox().inflate(40));
            log("RESULTADO no chao | {}", p.serverLevel().getEntitiesOfClass(net.minecraft.world.entity.Entity.class, p.getBoundingBox().inflate(16), e -> !(e instanceof Mob) && e != p).stream().map(e -> e instanceof net.minecraft.world.entity.item.ItemEntity i ? i.getItem().toString() : EntityType.getKey(e.getType()).toString()).toList());
            log("RESULTADO fantasma | {} modo {} corpos {}", pair(p), mate.gameMode.getGameModeForPlayer(), b.size());
            if (!b.isEmpty()) { p.teleportTo(b.getFirst().getX() + 1, b.getFirst().getY(), b.getFirst().getZ()); FbFall.carry(p, b.getFirst()); }
        }));
        step(20, () -> mc.options.setCameraType(CameraType.THIRD_PERSON_BACK));
        step(20, () -> { shot("fb_dois_corpo"); mc.options.setCameraType(CameraType.FIRST_PERSON); at(p -> { log("RESULTADO corpo no colo | {}", p.getPassengers()); FbFall.letGo(p); FbFall.alive(mate, FbPerson.LIVES); }); });
        step(40, () -> at(p -> { log("RESULTADO devolvida | {} vidas {}", pair(p), FbPerson.of(mate).lives()); p.server.getPlayerList().remove(mate); mate = null; }));
    }

    private static void look(net.minecraft.world.entity.Entity to) {
        var d = to.position().add(0, 1, 0).subtract(mc.player.getEyePosition());
        mc.player.setYRot((float) Math.toDegrees(Math.atan2(-d.x, d.z))); mc.player.setXRot((float) Math.toDegrees(-Math.atan2(d.y, Math.hypot(d.x, d.z))));
    }

    private static void arrival() {
        step(1, () -> { stay = null; hold = false; at(p -> { var me = FbPerson.of(p); for (var k : new ArrayList<>(me.d.getAllKeys())) me.d.remove(k); me.touch(false); p.setGameMode(GameType.SURVIVAL); var b = SmpArrival.beach(0); p.teleportTo(p.serverLevel(), b.getX() + .5, b.getY() + 1, b.getZ() + .5, 0, 0); }); });
        time(1500); sky(SmpClimate.Kind.LIMPO, 9000);
        step(260, () -> at(p -> { var b = FbArrival.free(p.serverLevel(), SmpArrival.beach(0), 0); p.teleportTo(p.serverLevel(), b.getX() + .5, b.getY(), b.getZ() + .5, 0, 0); log("RESULTADO praia | {}", b); }));
        step(120, () -> mc.setScreen(new FbRoleScreen()));
        step(30, () -> { mc.screen.mouseClicked(mc.screen.width / 2f, mc.screen.height * .5f - 70, 0); mc.screen.mouseClicked(mc.screen.width / 2f, mc.screen.height - 24, 0); });
        step(12, () -> mc.screen.mouseClicked(mc.screen.width / 2f - 46, mc.screen.height / 2f + 18, 0));
        until(60, FbScene::active, () -> {});
        for (int i = 0; i < 14; i++) { int k = i; step(i == 0 ? 12 : 30, () -> shot("fb_chegada_" + (k < 10 ? "0" : "") + k)); }
        step(60, () -> { shot("fb_chegada_fim"); log("RESULTADO chegada | cena {} camera {}", FbScene.active(), mc.options.getCameraType()); });
    }
}
