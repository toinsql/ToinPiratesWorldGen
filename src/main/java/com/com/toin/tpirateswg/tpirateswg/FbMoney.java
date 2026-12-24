package com.com.toin.tpirateswg.tpirateswg;

import com.mojang.serialization.Codec;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;
import net.minecraft.core.component.DataComponentPredicate;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.ItemEntityPickupEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

/** O Reri. Um item por slot, com o valor guardado nele: o jogo nao aceita pilhas de 10.000. */
@EventBusSubscriber(modid = tpirateswg.MODID)
public final class FbMoney {
    /** Quanto vale uma esmeralda nas trocas antigas. */
    static final int EMERALD = 100;
    /** Uma barra de ouro no balcao. */
    static final int GOLD = 2000;
    /** Cada ponto de desconto do jogo vale isto. */
    static final int STEP = 10;
    static final int WAD = 10_000, POUCH = 1_000_000, CHEST = 10_000_000;

    static final DeferredRegister<DataComponentType<?>> COMPONENTS = DeferredRegister.create(Registries.DATA_COMPONENT_TYPE, tpirateswg.MODID);
    public static final Supplier<DataComponentType<Integer>> VALUE = COMPONENTS.register("valor",
            () -> DataComponentType.<Integer>builder().persistent(Codec.intRange(0, CHEST)).networkSynchronized(ByteBufCodecs.VAR_INT).build());

    public static final Supplier<Item> RERI = ModRegistries.ITEMS.register("reri", () -> new Cash(WAD, false));
    public static final Supplier<Item> BAG = ModRegistries.ITEMS.register("bolsa_de_reri", () -> new Cash(POUCH, true));
    public static final Supplier<Item> COFFER = ModRegistries.ITEMS.register("cofre_de_reri", () -> new Cash(CHEST, true));

    private FbMoney() {}

    static void init() {}

    static ItemStack of(int value) { var s = new ItemStack(RERI.get()); s.set(VALUE.get(), Math.max(0, value)); return s; }
    static int value(ItemStack s) { return s.getItem() instanceof Cash ? s.getOrDefault(VALUE.get(), 0) * s.getCount() : 0; }
    static boolean loose(ItemStack s) { return s.is(RERI.get()); }
    static int cap(ItemStack s) { return s.getItem() instanceof Cash c ? c.cap : 0; }

    /** 1.250.000 com o simbolo da moeda. */
    static String text(long n) { return "\uE900" + String.format(java.util.Locale.GERMANY, "%,d", n); }
    static Component show(long n) { return Component.literal(text(n)).withStyle(net.minecraft.ChatFormatting.GOLD); }
    static String brief(long n) {
        if (n < 10_000) return n < 1000 ? "" + n : String.format(java.util.Locale.GERMANY, n % 1000 < 100 ? "%.0fk" : "%.1fk", Math.floor(n / 100.0) / 10);
        return n < 1_000_000 ? n / 1000 + "k" : String.format(java.util.Locale.GERMANY, "%.1fM", Math.floor(n / 100_000.0) / 10);
    }

    static long count(Player p) {
        long n = 0;
        for (var s : p.getInventory().items) n += value(s);
        return n + value(p.getOffhandItem());
    }

    /** Tira o valor exato, primeiro do dinheiro solto. Falso e nada mexido se nao houver. */
    static boolean take(Player p, long amount) {
        if (amount <= 0) return true;
        if (count(p) < amount) return false;
        for (boolean bags : new boolean[]{false, true}) for (int i = 0; i < p.getInventory().getContainerSize() && amount > 0; i++) {
            var s = p.getInventory().getItem(i);
            if (!(s.getItem() instanceof Cash c) || c.bag != bags) continue;
            int cut = (int) Math.min(amount, value(s));
            if (cut == 0) continue;
            amount -= cut;
            if (value(s) == cut && !c.bag) p.getInventory().setItem(i, ItemStack.EMPTY); else s.set(VALUE.get(), value(s) - cut);
        }
        p.getInventory().setChanged();
        return true;
    }

    /** Guarda na bolsa, completa os macos e so entao abre slot novo. O que nao couber cai no chao. */
    static void give(Player p, long amount) {
        amount = fill(p, amount);
        while (amount > 0) {
            int n = (int) Math.min(WAD, amount);
            amount -= n;
            var s = of(n);
            if (!p.getInventory().add(s)) p.drop(s, false);
        }
    }

    private static long fill(Player p, long amount) {
        for (boolean bags : new boolean[]{true, false}) for (var s : p.getInventory().items) {
            if (amount <= 0) return 0;
            if (!(s.getItem() instanceof Cash c) || c.bag != bags) continue;
            int n = (int) Math.min(amount, c.cap - value(s));
            if (n > 0) { s.set(VALUE.get(), value(s) + n); amount -= n; }
        }
        return amount;
    }

    static void pay(ServerPlayer p, long amount, String why) {
        int trade = FbHorizon.stars(p, FbPerson.Path.COMERCIANTE);
        amount = trade >= 10 ? amount * 3 / 2 : trade >= 5 ? amount * 5 / 4 : amount;
        give(p, amount);
        p.serverLevel().playSound(null, p.blockPosition(), SoundEvents.EXPERIENCE_ORB_PICKUP, net.minecraft.sounds.SoundSource.PLAYERS, .4f, .7f);
        FbNet.send(p, "dinheiro", FbNet.tag("n", amount, "s", why));
    }

    @SubscribeEvent static void pickup(ItemEntityPickupEvent.Pre event) {
        var s = event.getItemEntity().getItem();
        if (!loose(s) || event.getItemEntity().hasPickUpDelay() || !(event.getPlayer() instanceof ServerPlayer p) || !FbPerson.of(p).state().isEmpty()) return;
        long rest = fill(p, value(s));
        if (rest == value(s)) return;
        p.serverLevel().playSound(null, p.blockPosition(), SoundEvents.ITEM_PICKUP, net.minecraft.sounds.SoundSource.PLAYERS, .25f, 1.6f);
        if (rest == 0) { p.take(event.getItemEntity(), 1); event.getItemEntity().discard(); event.setCanPickup(net.neoforged.neoforge.common.util.TriState.FALSE); }
        else s.set(VALUE.get(), (int) rest);
    }

    /** Junta macos pela metade de vez em quando, sem mexer com inventario aberto. */
    @SubscribeEvent static void tidy(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer p) || p.tickCount % 40 != 7 || p.containerMenu != p.inventoryMenu || !p.inventoryMenu.getCarried().isEmpty()) return;
        ItemStack part = null;
        var items = p.getInventory().items;
        for (int i = 0; i < items.size(); i++) {
            var s = items.get(i);
            if (!loose(s) || value(s) >= WAD) continue;
            if (value(s) == 0) { items.set(i, ItemStack.EMPTY); continue; }
            if (part == null) { part = s; continue; }
            int n = Math.min(WAD - value(part), value(s));
            part.set(VALUE.get(), value(part) + n);
            if (n == value(s)) items.set(i, ItemStack.EMPTY); else { s.set(VALUE.get(), value(s) - n); part = s; }
        }
    }

    static final class Cash extends Item {
        final int cap; final boolean bag;
        Cash(int cap, boolean bag) { super(new Item.Properties().stacksTo(1).rarity(cap == CHEST ? net.minecraft.world.item.Rarity.RARE : net.minecraft.world.item.Rarity.COMMON)); this.cap = cap; this.bag = bag; }

        @Override public Component getName(ItemStack s) { return bag ? super.getName(s) : Component.literal(text(value(s))).withStyle(net.minecraft.ChatFormatting.GOLD); }

        @Override public void appendHoverText(ItemStack s, TooltipContext c, List<Component> out, TooltipFlag f) {
            if (!bag) return;
            out.add(show(value(s)));
            out.add(Component.literal("Cabe até " + text(cap)).withStyle(net.minecraft.ChatFormatting.GRAY));
            out.add(Component.literal("Botão direito: guarda o dinheiro solto").withStyle(net.minecraft.ChatFormatting.DARK_GRAY));
            out.add(Component.literal("Agachado: tira um maço").withStyle(net.minecraft.ChatFormatting.DARK_GRAY));
        }

        @Override public InteractionResultHolder<ItemStack> use(Level level, Player p, InteractionHand hand) {
            var s = p.getItemInHand(hand);
            if (!bag) return InteractionResultHolder.pass(s);
            if (!level.isClientSide) {
                if (p.isSecondaryUseActive()) {
                    int n = Math.min(WAD, value(s));
                    if (n > 0) { s.set(VALUE.get(), value(s) - n); var out = of(n); if (!p.getInventory().add(out)) p.drop(out, false); }
                } else for (int i = 0; i < p.getInventory().getContainerSize(); i++) {
                    var o = p.getInventory().getItem(i);
                    if (loose(o)) { pour(o, s, value(o)); if (value(o) == 0) p.getInventory().setItem(i, ItemStack.EMPTY); }
                }
                level.playSound(null, p.blockPosition(), SoundEvents.BUNDLE_INSERT, net.minecraft.sounds.SoundSource.PLAYERS, .7f, .8f);
            }
            return InteractionResultHolder.sidedSuccess(s, level.isClientSide);
        }

        private static void pour(ItemStack from, ItemStack to, int want) {
            int n = Math.min(want, Math.min(value(from), cap(to) - value(to)));
            if (n <= 0) return;
            to.set(VALUE.get(), value(to) + n);
            from.set(VALUE.get(), value(from) - n);
        }

        /** No inventario: soltar um maco sobre outro junta; com o botao direito, passa metade. */
        @Override public boolean overrideOtherStackedOnMe(ItemStack mine, ItemStack carried, Slot slot, ClickAction action, Player p, SlotAccess access) {
            if (!slot.allowModification(p)) return false;
            if (carried.isEmpty() && action == ClickAction.SECONDARY) {
                int n = bag ? Math.min(WAD, value(mine)) : value(mine) / 2;
                if (n <= 0) return bag;
                mine.set(VALUE.get(), value(mine) - n);
                access.set(of(n));
                return true;
            }
            if (!loose(carried)) return false;
            pour(carried, mine, action == ClickAction.SECONDARY ? Math.max(1, value(carried) / 2) : value(carried));
            if (value(carried) == 0) access.set(ItemStack.EMPTY);
            p.playSound(SoundEvents.BUNDLE_INSERT, .5f, 1);
            return true;
        }
    }

    // ---- Trocas -----------------------------------------------------------

    static ItemCost cost(int value) { return new ItemCost(RERI.get().builtInRegistryHolder(), 1, DataComponentPredicate.builder().expect(VALUE.get(), Math.max(1, value)).build()); }
    public static boolean priced(ItemCost c) { return c.item().value() == RERI.get(); }
    public static int price(ItemCost c) { return value(c.itemStack()); }

    private static int worth(ItemStack s) { return s.is(Items.EMERALD) ? EMERALD * s.getCount() : s.is(Items.EMERALD_BLOCK) ? 9 * EMERALD * s.getCount() : 0; }

    /** Esmeralda deixa de ser moeda: toda troca de morador passa a cobrar e pagar em Reri. Chamado sempre que a lista e lida. */
    public static void convert(MerchantOffers offers) {
        for (int i = 0; i < offers.size(); i++) {
            var o = offers.get(i);
            int a = worth(o.getBaseCostA()), b = o.getItemCostB().map(c -> worth(c.itemStack())).orElse(0), r = worth(o.getResult());
            // Moradores antigos ainda guardavam o preco velho do ouro.
            if (r == 0 && loose(o.getResult()) && o.getBaseCostA().is(Items.GOLD_INGOT) && value(o.getResult()) < GOLD * o.getBaseCostA().getCount()) r = 1;
            if (a == 0 && b == 0 && r == 0) continue;
            // Ouro vale por barra, em qualquer balcao.
            if (r > 0 && o.getBaseCostA().is(Items.GOLD_INGOT)) r = Math.max(r, GOLD * o.getBaseCostA().getCount());
            var first = o.getItemCostA();
            var second = o.getItemCostB();
            if (b > 0) { second = a > 0 ? Optional.empty() : Optional.of(first); first = cost(a + b); } else if (a > 0) first = cost(a);
            var out = new MerchantOffer(first, second, r > 0 ? of(r) : o.getResult(), o.getUses(), o.getMaxUses(), o.getXp(), o.getPriceMultiplier(), o.getDemand());
            out.setSpecialPriceDiff(o.getSpecialPriceDiff());
            offers.set(i, out);
        }
    }

    /** Preco final de uma troca em Reri: procura encarece, fama barateia, nunca abaixo de um terco. */
    public static ItemStack asking(MerchantOffer o) {
        int base = price(o.getItemCostA());
        double k = 1 + Math.max(0, o.getDemand() * o.getPriceMultiplier());
        return of(Math.max(Math.max(1, base * 35 / 100), (int) Math.round(base * k) + o.getSpecialPriceDiff() * STEP));
    }

    public static boolean worth(ItemStack paid, ItemStack price) { return loose(paid) && value(paid) >= value(price); }
    public static void spend(ItemStack paid, ItemStack price) {
        int rest = value(paid) - value(price);
        if (rest <= 0) paid.shrink(1); else paid.set(VALUE.get(), rest);
    }

    public static void giveBack(Player p, net.minecraft.world.Container pay) {
        if (p == null) return;
        for (int i = 0; i < 2; i++) if (loose(pay.getItem(i))) { int n = value(pay.getItem(i)); pay.setItem(i, ItemStack.EMPTY); give(p, n); }
    }

    /** Leva do bolso para o balcao o valor exato. */
    public static void counter(Player p, net.minecraft.world.Container pay, int slot, ItemStack price) {
        if (pay.getItem(slot).isEmpty() && take(p, value(price))) pay.setItem(slot, price);
    }

    /** Depois de comprar, separa o dinheiro da proxima. No tick seguinte, para o Shift nao levar a loja inteira. */
    @SubscribeEvent static void again(net.neoforged.neoforge.event.entity.player.TradeWithVillagerEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer p) || !priced(event.getMerchantOffer().getItemCostA())) return;
        p.server.tell(new net.minecraft.server.TickTask(p.server.getTickCount() + 1, () -> {
            if (p.containerMenu instanceof net.minecraft.world.inventory.MerchantMenu m && m.getSlot(0).getItem().isEmpty()) m.tryMoveItems(m.getOffers().indexOf(event.getMerchantOffer()));
        }));
    }
}
