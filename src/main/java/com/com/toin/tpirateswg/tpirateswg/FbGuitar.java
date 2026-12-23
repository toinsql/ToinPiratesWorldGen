package com.com.toin.tpirateswg.tpirateswg;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.neoforged.fml.ModList;

/** O violao do bardo. Segurar o botao direito toca; com Tunes 'n Tomes, tambem conjura as melodias dele. */
final class FbGuitar extends Item {
    /** Tres levadas curtas compostas para o jogo. Cada passo: baixo e duas vozes, em semitons a partir do fa sustenido; -1 = pausa. */
    private static final int[][][] SONGS = {
            // Roda de marujo, em re menor
            {{8, 15, 20}, {-1, 15, -1}, {-1, 20, 23}, {-1, 15, -1}, {4, 16, 20}, {-1, 11, -1}, {-1, 20, 16}, {-1, 11, -1},
             {6, 18, 21}, {-1, 13, -1}, {-1, 21, 18}, {-1, 13, -1}, {3, 15, 19}, {-1, 10, -1}, {-1, 19, 22}, {-1, 15, -1}},
            // Porto a noite, lenta
            {{1, 13, 17}, {-1, 8, -1}, {-1, 17, 20}, {-1, 13, -1}, {-1, 24, -1}, {-1, 20, -1}, {10, 17, 22}, {-1, 13, -1},
             {-1, 22, 17}, {-1, 13, -1}, {6, 13, 18}, {-1, 10, -1}, {8, 15, 20}, {-1, 12, -1}, {-1, 20, 15}, {-1, 12, -1}},
            // Cancao de guerra
            {{3, 15, 22}, {3, -1, -1}, {-1, 15, 22}, {3, 18, -1}, {1, 13, 20}, {1, -1, -1}, {-1, 13, 20}, {1, 17, -1},
             {11, 18, 23}, {11, -1, -1}, {-1, 18, 23}, {11, 15, -1}, {10, 17, 22}, {10, -1, -1}, {-1, 17, 22}, {10, 20, 24}}};

    FbGuitar(Properties p) { super(p); }

    private static float pitch(int n) { return (float) Math.pow(2, (n - 12) / 12.0); }

    private static void play(ServerLevel level, Entity at, int song, int step, float loud) {
        var s = SONGS[song][Math.floorMod(step, 16)];
        for (int i = 0; i < 3; i++) if (s[i] >= 0)
            level.playSound(null, at.getX(), at.getY() + 1, at.getZ(), i == 0 ? SoundEvents.NOTE_BLOCK_BASS.value() : SoundEvents.NOTE_BLOCK_GUITAR.value(), SoundSource.RECORDS, loud * (i == 0 ? 1.1f : i == 1 ? .85f : .7f), pitch(s[i]));
    }

    static void strum(ServerPlayer p) { for (int n : new int[]{3, 10, 15, 18, 22}) p.serverLevel().playSound(null, p.blockPosition(), SoundEvents.NOTE_BLOCK_GUITAR.value(), SoundSource.RECORDS, 1.2f, pitch(n)); }

    /** Musica da habilidade, que toca sozinha enquanto ela dura. */
    static void note(ServerPlayer p, int step) { play(p.serverLevel(), p, 2, step, 1.3f); }

    @Override public InteractionResultHolder<ItemStack> use(Level level, Player p, InteractionHand hand) {
        p.startUsingItem(hand);
        return InteractionResultHolder.consume(p.getItemInHand(hand));
    }

    @Override public int getUseDuration(ItemStack s, LivingEntity e) { return 72000; }
    @Override public UseAnim getUseAnimation(ItemStack s) { return UseAnim.CUSTOM; }

    @Override public void onUseTick(Level level, LivingEntity e, ItemStack s, int left) {
        int t = 72000 - left, every = level.isNight() ? 6 : 4;
        if (!(level instanceof ServerLevel server) || t % every != 0) return;
        play(server, e, level.isNight() ? 1 : 0, t / every, .9f);
        if (t % (every * 4) == 0) server.sendParticles(ParticleTypes.NOTE, e.getX(), e.getY() + 2.1, e.getZ(), 1, .3, .1, .3, 1);
        if (e instanceof ServerPlayer p && t == 200) FbHorizon.deed(p, FbPerson.Path.EXPLORADOR, "musica", 4, "Toquei até alguém parar para ouvir.");
    }

    /** As melodias acompanham o titulo de quem toca. */
    @Override public void inventoryTick(ItemStack s, Level level, Entity e, int slot, boolean held) {
        if (level.isClientSide || !held || e.tickCount % 40 != 0 || !(e instanceof ServerPlayer p) || !ModList.get().isLoaded("irons_spellbooks") || !ModList.get().isLoaded("tunes_n_tomes")) return;
        FbMelody.tune(p, s);
    }

    @Override public void appendHoverText(ItemStack s, TooltipContext c, List<Component> out, TooltipFlag f) {
        out.add(Component.literal("Segure para tocar.").withStyle(ChatFormatting.GRAY));
        out.add(Component.literal("Nas mãos de um bardo, conjura melodias.").withStyle(ChatFormatting.GRAY));
        super.appendHoverText(s, c, out, f);
    }
}
