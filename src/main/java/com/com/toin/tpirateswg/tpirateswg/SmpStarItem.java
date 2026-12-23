package com.com.toin.tpirateswg.tpirateswg;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/** Um pedido por fragmento. */
final class SmpStarItem extends Item {
    SmpStarItem(Properties p) { super(p); }

    @Override public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        var stack = player.getItemInHand(hand);
        if (!level.canSeeSky(player.blockPosition())) return InteractionResultHolder.pass(stack);
        level.playSound(player, player.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1.4f, .7f);
        if (level instanceof ServerLevel server) {
            boolean night = SmpClimate.night(server.getDayTime()) > .3;
            if (SmpClimate.rules(server)) SmpClimate.force(server, night ? SmpClimate.Kind.AURORA : SmpClimate.Kind.ARCO_IRIS, player.getBlockX(), player.getBlockZ(), 420, 3600);
            player.addEffect(new MobEffectInstance(MobEffects.LUCK, 3600, 1, true, true));
            server.sendParticles(ParticleTypes.END_ROD, player.getX(), player.getY() + 1.6, player.getZ(), 40, .3, .6, .3, .12);
            stack.consume(1, player);
        }
        player.getCooldowns().addCooldown(this, 100);
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        lines.add(Component.translatable("item.tpirateswg.fragmento_estelar.dica").withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
    }
}
