package com.com.toin.tpirateswg.tpirateswg;

import java.util.List;
import java.util.function.Supplier;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Equipable;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/** Os itens do FLOODBORN que nao tem regra propria em outra classe. */
final class FbItems {
    /** Dente da chave ou do cadeado: chave e cadeado iguais se abrem. 0 = ainda sem corte. */
    static final Supplier<DataComponentType<Integer>> TEETH = FbMoney.COMPONENTS.register("dentes",
            () -> DataComponentType.<Integer>builder().persistent(com.mojang.serialization.Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT).build());
    /** Quem cozinhou: conta uma vez so. */
    static final Supplier<DataComponentType<Integer>> SEASON = FbMoney.COMPONENTS.register("tempero",
            () -> DataComponentType.<Integer>builder().persistent(com.mojang.serialization.Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT).build());

    static final Supplier<Item> KIT = plain("kit_medico", 4, Rarity.UNCOMMON, "Segure perto de quem caiu para levantar a pessoa.");
    static final Supplier<Item> SECOND = plain("segundo_folego", 1, Rarity.RARE, "Feito por um médico. Levanta você mesmo, uma vez.", "Só cabe um por pessoa.");
    static final Supplier<Item> SHELL = plain("concha_da_vida", 1, Rarity.EPIC, "O mar devolve uma vida a quem a levar ao ouvido.");
    static final Supplier<Item> SEED = plain("semente_da_vida", 1, Rarity.EPIC, "Carregue com você: na hora de cair, ela brota no seu lugar.", "Leva um dia para brotar outra vez.");
    static final Supplier<Item> TEAR = ModRegistries.ITEMS.register("lagrima_da_divindade", () -> new Tear(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC).fireResistant(), "A última coisa que ela deixou cair.", "Na mochila, você respira e enxerga debaixo d'água."));
    static final Supplier<Item> ANCHOR = plain("ancora_da_alma", 1, Rarity.EPIC, "Use no corpo de quem virou fantasma.", "A maré traz a pessoa de volta.");
    static final Supplier<Item> PICK = plain("gazua", 16, Rarity.COMMON, "Agachado, use num baú trancado.", "Se errar, quebra.");
    static final Supplier<Item> KEY = plain("chave", 1, Rarity.COMMON, "Use num cadeado aberto para copiar o corte.");
    static final Supplier<Item> CELL_KEY = plain("chave_da_cela", 1, Rarity.UNCOMMON, "Abre a cela desta ilha.");
    static final Supplier<Item> LOCK_COPPER = plain("cadeado_de_cobre", 16, Rarity.COMMON, "4 pinos");
    static final Supplier<Item> LOCK_IRON = plain("cadeado_de_ferro", 16, Rarity.COMMON, "5 pinos");
    static final Supplier<Item> LOCK_DIAMOND = plain("cadeado_de_diamante", 16, Rarity.UNCOMMON, "7 pinos");
    static final Supplier<Item> MASK_FOX = mask("mascara_de_raposa"), MASK_SKULL = mask("mascara_de_caveira"), MASK_SCARF = mask("lenco_de_marujo");
    /** Lasca do campo de cada mar: caminho para a agulha do proximo. */
    static final Supplier<Item> MAGNET = plain("ima_de_salmoura", 64, Rarity.UNCOMMON, "Lasca do campo magnético de Salmoura.", "Guardiões e tesouros deste mar a guardam.", "Faz agulhas que apontam para fora dele.");
    static final Supplier<Item> MAGNET_LARIMAR = plain("ima_de_larimar", 64, Rarity.UNCOMMON, "Lasca do campo magnético de Larimar.", "Guardiões e tesouros deste mar a guardam.", "Faz agulhas que apontam para fora dele.");
    static Item magnet(String sea) { return sea.equals("salmoura") ? MAGNET.get() : sea.equals("larimar") ? MAGNET_LARIMAR.get() : null; }
    static final Supplier<Item> GUITAR = ModRegistries.ITEMS.register("violao", () -> new FbGuitar(new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON)));
    static final Supplier<Item> DELICACY = ModRegistries.ITEMS.register("iguaria", () -> new FbCook.Delicacy(new Item.Properties().stacksTo(16).rarity(Rarity.UNCOMMON)));

    private FbItems() {}

    static void init() { FbMoney.init(); FbBlocks.init(); FbRelics.all(); }

    private static Supplier<Item> plain(String id, int stack, Rarity rarity, String... lines) {
        return ModRegistries.ITEMS.register(id, () -> new Told(new Item.Properties().stacksTo(stack).rarity(rarity), lines));
    }

    private static Supplier<Item> mask(String id) { return ModRegistries.ITEMS.register(id, () -> new Mask(new Item.Properties().stacksTo(1))); }

    static List<Supplier<Item>> all() {
        return List.of(FbMoney.BAG, FbMoney.COFFER, KIT, SECOND, MAGNET, MAGNET_LARIMAR, SHELL, SEED, TEAR, ANCHOR, PICK, KEY, CELL_KEY, LOCK_COPPER, LOCK_IRON, LOCK_DIAMOND, MASK_FOX, MASK_SKULL, MASK_SCARF, GUITAR);
    }

    /** Trofeu da Divindade: quem a leva respira e enxerga debaixo d'agua. */
    static final class Tear extends Told {
        Tear(Properties p, String... lines) { super(p, lines); }
        @Override public boolean isFoil(ItemStack s) { return true; }
        @Override public void inventoryTick(ItemStack s, net.minecraft.world.level.Level level, net.minecraft.world.entity.Entity e, int slot, boolean held) {
            if (level.isClientSide || e.tickCount % 40 != 0 || !(e instanceof net.minecraft.world.entity.LivingEntity l) || !l.isInWater()) return;
            l.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.CONDUIT_POWER, 100, 0, true, false, true));
        }
    }

    /** Item com duas linhas de explicacao. */
    static class Told extends Item {
        private final String[] lines;
        Told(Properties p, String... lines) { super(p); this.lines = lines; }
        @Override public void appendHoverText(ItemStack s, TooltipContext c, List<Component> out, TooltipFlag f) {
            for (var l : lines) out.add(Component.literal(l).withStyle(ChatFormatting.GRAY));
            if (s.has(TEETH.get())) out.add(Component.literal("Corte nº " + Integer.toHexString(s.get(TEETH.get())).toUpperCase(java.util.Locale.ROOT)).withStyle(ChatFormatting.DARK_AQUA));
        }

        @Override public InteractionResultHolder<ItemStack> use(Level level, Player p, InteractionHand hand) {
            var s = p.getItemInHand(hand);
            if (s.is(SHELL.get())) return FbFall.shell(level, p, s);
            return super.use(level, p, hand);
        }
    }

    /** Tapa o rosto: quem viu o crime nao sabe quem foi. */
    static final class Mask extends Item implements Equipable {
        Mask(Properties p) { super(p); }
        @Override public EquipmentSlot getEquipmentSlot() { return EquipmentSlot.HEAD; }
        @Override public EquipmentSlot getEquipmentSlot(ItemStack s) { return EquipmentSlot.HEAD; }
        @Override public InteractionResultHolder<ItemStack> use(Level level, Player p, InteractionHand hand) { return swapWithEquipmentSlot(this, level, p, hand); }
        @Override public void appendHoverText(ItemStack s, TooltipContext c, List<Component> out, TooltipFlag f) {
            out.add(Component.literal("Esconde o rosto. Ninguém reconhece quem a usa,").withStyle(ChatFormatting.GRAY));
            out.add(Component.literal("a não ser que veja você colocá-la.").withStyle(ChatFormatting.GRAY));
        }
    }

    static boolean masked(Player p) { return p.getItemBySlot(EquipmentSlot.HEAD).getItem() instanceof Mask; }
}
