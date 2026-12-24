package com.com.toin.tpirateswg.tpirateswg;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MerchantMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.Merchant;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/** One server-side trading session per visitor. No villagers or inventories in the template. */
@EventBusSubscriber(modid=tpirateswg.MODID)
final class SmpMarket implements Merchant {
    private final ServerLevel level;
    private final BlockPos counter;
    private final net.minecraft.world.level.block.Block standBlock;
    private final MerchantOffers offers;
    private Player visitor;

    private SmpMarket(ServerPlayer player, BlockPos counter, int kind) {
        offers=localOffers(kind);
        this.level = player.serverLevel();
        this.counter = counter.immutable();
        this.standBlock = standFor(kind);
        visitor = player;
    }

    // No currency, raw ores, or trades accepting the output of another offer.
    static MerchantOffers provisions() {
        var list = new MerchantOffers();
        list.add(new MerchantOffer(new ItemCost(Items.COD, 4), new ItemStack(Items.BREAD, 3), Integer.MAX_VALUE, 0, 0));
        list.add(new MerchantOffer(new ItemCost(Items.SALMON, 3), new ItemStack(Items.BAKED_POTATO, 5), Integer.MAX_VALUE, 0, 0));
        list.add(new MerchantOffer(new ItemCost(Items.WHEAT, 9), new ItemStack(Items.COOKED_COD, 4), Integer.MAX_VALUE, 0, 0));
        list.add(new MerchantOffer(new ItemCost(Items.SUGAR_CANE, 8), new ItemStack(Items.TORCH, 4), Integer.MAX_VALUE, 0, 0));
        list.add(new MerchantOffer(new ItemCost(Items.OAK_LOG, 4), new ItemStack(Items.STRING, 3), Integer.MAX_VALUE, 0, 0));
        return list;
    }

    // E A D G B E folded into the two octaves of a note block.
    static int pitch(int string) {
        return switch (string) {
            case 0, 5 -> 10;
            case 1 -> 15;
            case 2 -> 20;
            case 3 -> 1;
            case 4 -> 5;
            default -> throw new IllegalArgumentException("Unknown string");
        };
    }

    static int firstUntuned(java.util.function.Function<BlockPos,net.minecraft.world.level.block.state.BlockState> block, BlockPos counter) {
        for(int n=0;n<6;n++) {
            var pos=counter.offset(2*n-5,0,-4);
            var state=block.apply(pos);
            if(!state.is(Blocks.NOTE_BLOCK) || !block.apply(pos.above()).isAir()
                    || !block.apply(pos.below()).is(net.minecraft.tags.BlockTags.WOOL)
                    || state.getValue(net.minecraft.world.level.block.NoteBlock.NOTE)!=pitch(n)) return n;
        }
        return -1;
    }

    static MerchantOffers localOffers(int kind) {
        var region=SmpPorts.get(kind);
        if(region!=null)return region.offers();
        var list=new MerchantOffers();
        switch(kind) {
            case SmpTerrain.ARCHERY -> {
                list.add(new MerchantOffer(new ItemCost(Items.FEATHER,4),new ItemStack(Items.ARROW,16),Integer.MAX_VALUE,0,0));
                list.add(new MerchantOffer(new ItemCost(Items.STRING,3),new ItemStack(Items.BOW),Integer.MAX_VALUE,0,0));
            }
            case SmpTerrain.GUITAR -> {
                list.add(new MerchantOffer(new ItemCost(Items.STRING,6),new ItemStack(Items.MUSIC_DISC_MALL),Integer.MAX_VALUE,0,0));
                list.add(new MerchantOffer(new ItemCost(Items.LAPIS_LAZULI,12),new ItemStack(Items.MUSIC_DISC_CHIRP),Integer.MAX_VALUE,0,0));
            }
            case SmpTerrain.MUSIC -> {
                list.add(new MerchantOffer(new ItemCost(Items.LAPIS_LAZULI,12),new ItemStack(Items.MUSIC_DISC_CAT),Integer.MAX_VALUE,0,0));
                list.add(new MerchantOffer(new ItemCost(Items.NOTE_BLOCK,6),new ItemStack(Items.MUSIC_DISC_BLOCKS),Integer.MAX_VALUE,0,0));
            }
            case SmpTerrain.RESORT -> {
                list.add(new MerchantOffer(new ItemCost(Items.COD,6),new ItemStack(Items.JUNGLE_BOAT),Integer.MAX_VALUE,0,0));
                list.add(new MerchantOffer(new ItemCost(Items.SALMON,3),new ItemStack(Items.FISHING_ROD),Integer.MAX_VALUE,0,0));
            }
            case SmpTerrain.FIELDS -> {
                list.add(new MerchantOffer(new ItemCost(Items.WHEAT,24),new ItemStack(Items.PUMPKIN_PIE,6),Integer.MAX_VALUE,0,0));
                list.add(new MerchantOffer(new ItemCost(Items.POTATO,16),new ItemStack(Items.BEETROOT_SEEDS,4),Integer.MAX_VALUE,0,0));
            }
            default -> { return provisions(); }
        }
        return list;
    }

    private static net.minecraft.world.level.block.Block standFor(int kind) {
        var region=SmpPorts.get(kind);
        return region==null ? Blocks.FLETCHING_TABLE : region.counterBlock();
    }

    static BlockPos localCounter(NaturalIslands.Island i) {
        var region=SmpPorts.get(i.biomeIndex());
        if(region!=null) {
            if (region.offshoreVessel()) return SmpBaratie.counter(i);
            if(region.repeat() || region.routes()) return null;
            var market=region.market();
            if(market!=null) return new BlockPos(region.centerX(i)+market.get(0),
                    region.floor()-region.depth()+market.get(1),region.centerZ(i)+market.get(2)+(region.theme().equals("tide")?SmpTideCoast.grottoZ():0));
            if(region.theme().equals("pirate"))return new BlockPos(i.x()-17,region.floor()+1,i.z()+40);
            if(region.theme().equals("galley"))return new BlockPos(i.x()+3,region.floor()+1,i.z()+44);
            return new BlockPos(region.centerX(i)+(region.town()?9:0),region.floor()+1,region.centerZ(i)+
                    (region.town()?5:region.theme().equals("seasons")?7:region.theme().equals("light")?26:
                            region.theme().equals("mangrove")?10:12));
        }
        return switch(i.biomeIndex()) {
            case SmpTerrain.GUITAR -> new BlockPos(i.x(),SmpSalmoura.floor(i.biomeIndex(),0,-32)+1,
                    i.z()+SmpGuitarCamp.workshopOffset(i)-28);
            case SmpTerrain.FIELDS -> new BlockPos(i.x()+4,SmpFields.floor(4,-5)+1,i.z()-5);
            case SmpTerrain.ARCHERY -> SmpArcheryVillage.counter(i);
            case SmpTerrain.MUSIC, SmpTerrain.RESORT -> new BlockPos(i.x()+9,
                    SmpSalmoura.floor(i.biomeIndex(),0,0)+1,i.z()+SmpSalmoura.street(i.biomeIndex(),0)+3);
            default -> null;
        };
    }

    static BlockPos counter(SmpTown.Site site) {
        if (!site.name().equals("market")) return null;
        var deck = site.building();
        for (var cell : deck.model.cells()) {
            if (cell.state().is(Blocks.FLETCHING_TABLE))
                return new BlockPos(deck.x + cell.x(), deck.y + cell.y(), deck.z + cell.z());
        }
        return null;
    }

    private static BlockPos districtCounter(net.minecraft.server.level.ServerLevel level,
                                           NaturalIslands.Island island,SmpPorts district) {
        if(level.getChunkSource().getGenerator() instanceof NaturalChunkGenerator gen
                && SmpClownPlacement.active(gen.naturalBiomes(),island))
            return SmpClownRun.counter(level,gen,island);
        if(district!=null && district.theme().equals("seasons")
                && level.getChunkSource().getGenerator() instanceof NaturalChunkGenerator gen
                && gen.naturalBiomes().chart().atlas.version()==2)
            return SmpSeasonCamp.counter(gen,island,level);
        if(district!=null && district.theme().equals("light")) {
            var counter=SmpLighthouseTower.part(level,island,Blocks.CRAFTING_TABLE);
            if(counter!=null && level.hasChunkAt(counter) && level.getBlockState(counter).is(Blocks.CRAFTING_TABLE))
                return counter;
        }
        if (district!=null && district.theme().equals("mangrove")
                && level.getChunkSource().getGenerator() instanceof NaturalChunkGenerator gen
                && gen.naturalBiomes().chart()!=null && gen.naturalBiomes().chart().atlas.version()==2) {
            var mouth=gen.mangrove.mouth(gen,island,district,level,level.getChunkSource().randomState());
            if (mouth==null) return null;
            var stock=district.market();
            return new BlockPos(mouth.x()+stock.get(0),district.floor()+stock.get(1),mouth.z());
        }
        return district!=null && district.routes()?SmpRoutes.counter(level,island):localCounter(island);
    }

    private static final java.util.Map<Object,java.util.Map<NaturalIslands.Island,Boolean>> WARM=java.util.Collections.synchronizedMap(new java.util.WeakHashMap<>());

    /** A primeira conta das rotas de uma ilha leva segundos. Ela nasce fora do tique; o brilho do balcao espera. */
    private static boolean warm(net.minecraft.server.level.ServerLevel level,NaturalIslands.Island island,SmpPorts region) {
        if(region.theme().equals("light"))return true;
        var known=WARM.computeIfAbsent(level.getChunkSource().getGenerator(),g->new java.util.concurrent.ConcurrentHashMap<>());
        var state=known.putIfAbsent(island,false);
        if(state==null)net.minecraft.Util.backgroundExecutor().execute(()->{
            try { districtCounter(level,island,region); }
            catch(RuntimeException ex) { com.mojang.logging.LogUtils.getLogger().warn("Balcao da ilha {}: {}",island.biomeIndex(),ex.toString()); }
            finally { known.put(island,true); }
        });
        return Boolean.TRUE.equals(state);
    }

    /** Existing counters embedded in the scenery have no merchant entity to identify them. */
    static void showCounter(ServerPlayer player, NaturalIslands.Island island, SmpPorts region) {
        if(region==null || (!region.routes() && region.market()==null && island.biomeIndex()!=SmpClownPlacement.KIND)
                || player.containerMenu!=player.inventoryMenu)return;
        if(!warm(player.serverLevel(),island,region))return;
        var pos=districtCounter(player.serverLevel(),island,region);
        if(pos==null || !pos.closerToCenterThan(player.position(),8))return;
        var level=player.serverLevel();
        if(!level.hasChunkAt(pos) || !level.getBlockState(pos).is(region.counterBlock()))return;
        // The stadium pillar is capped. Highlight the exposed seaward face.
        double z=pos.getZ()+(region.amphitheatre()?1.12:.5);
        level.sendParticles(player,net.minecraft.core.particles.ParticleTypes.HAPPY_VILLAGER,true,
                pos.getX()+.5,pos.getY()+(region.amphitheatre()?.55:1.2),z,3,.14,.1,.06,0);
        if(player.tickCount%60==0 && player.canInteractWithBlock(pos,0)
                && player.pick(player.blockInteractionRange(),1,false) instanceof net.minecraft.world.phys.BlockHitResult hit
                && hit.getType()==net.minecraft.world.phys.HitResult.Type.BLOCK && hit.getBlockPos().equals(pos))
            player.displayClientMessage(island.biomeIndex()==SmpClownPlacement.KIND
                    ? Component.translatableWithFallback("market.tpirateswg.hint_clown",
                            "Bastidores · troque olhos de aranha ou ossos com a mão vazia.")
                    : region.stilts() ? Component.translatableWithFallback("market.tpirateswg.hint_fish",
                            "Troque salmão ou bacalhau com a mão vazia. Agache para fabricar.")
                    : Component.translatable(region.routes() || region.layout().equals("wild") || region.layout().equals("grotto")?
                    "market.tpirateswg.hint_"+region.theme():region.quarter()!=null?"market.tpirateswg.royal_hint":region.amphitheatre()
                    ?"market.tpirateswg.equipment_hint":"market.tpirateswg.kitchen_hint"),true);
    }

    @SubscribeEvent
    static void use(PlayerInteractEvent.RightClickBlock event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || event.getHand() != InteractionHand.MAIN_HAND
                || !event.getItemStack().isEmpty() || player.isSpectator() || player.containerMenu != player.inventoryMenu
                || !(player.serverLevel().getChunkSource().getGenerator() instanceof NaturalChunkGenerator generator)) return;
        var source = generator.naturalBiomes();
        var pos = event.getPos();
        if (source.chart()==null || !player.canInteractWithBlock(pos, 0)) return;
        var island=source.layout().cellAt(pos.getX(),pos.getZ());
        int kind=island.biomeIndex();
        var state=event.getLevel().getBlockState(pos);
        if (!state.is(standFor(kind)) || state.is(Blocks.CRAFTING_TABLE) && player.isShiftKeyDown()) return;
        if (SmpKingdom.contains(source,pos)) {
            var site=source.chart().town().supportingSite(pos);
            if(site==null || !pos.equals(counter(site))) return;
            kind=SmpTerrain.HUB;
        } else {
            var district=SmpPorts.get(kind);
            BlockPos counter;
            if(kind==SmpTerrain.FIELDS && source.chart().atlas.version()==2) {
                var farm=SmpFieldsCoast.plan(generator,island,player.serverLevel(),player.serverLevel().getChunkSource().randomState());
                counter=farm==null?null:farm.counter();
            } else counter=districtCounter(player.serverLevel(),island,district);
            if(!pos.equals(counter)) {
                // Previously generated stages keep their original notes and counter.
                if(kind!=SmpTerrain.GUITAR || !pos.equals(new BlockPos(island.x(),
                        SmpSalmoura.floor(kind,0,-32)+1,island.z()-28)))return;
            }
        }
        if (kind==SmpTerrain.GUITAR) {
            var room=player.serverLevel();
            for(int string=0;string<6;string++)
                if(!room.hasChunkAt(pos.offset(2*string-5,0,-4)))return;
            int n=firstUntuned(room::getBlockState,pos);
            // Sound the missing pitch at its own string. Once tuned, play the full open chord.
            for(int string=0;string<6;string++) {
                if(n>=0 && n!=string)continue;
                var key=pos.offset(2*string-5,0,-4);
                float pitchScale=(float)Math.pow(2,(pitch(string)-12)/12.);
                room.playSound(null,key,SoundEvents.NOTE_BLOCK_GUITAR.value(),SoundSource.RECORDS,
                        n<0?.23f:.65f,pitchScale);
                room.sendParticles(player,net.minecraft.core.particles.ParticleTypes.NOTE,true,
                        key.getX()+.5,key.getY()+1.2,key.getZ()+.5,0,pitch(string)/24.,0,0,1);
            }
            if(n>=0) {
                player.displayClientMessage(Component.translatable("market.tpirateswg.tune",n+1,pitch(n)),true);
                event.setCancellationResult(InteractionResult.SUCCESS);
                event.setCanceled(true);
                return;
            }
        }
        if(kind==SmpPorts.kind("ilha_das_estacoes"))SmpTrials.redeemSamples(player);
        var stall=new SmpMarket(player,pos,kind);
        var title=Component.translatable(switch(kind) {
            case SmpTerrain.ARCHERY -> "market.tpirateswg.archery";
            case SmpTerrain.GUITAR -> "market.tpirateswg.guitar";
            case SmpTerrain.MUSIC, -117 -> "market.tpirateswg.music";
            case SmpTerrain.RESORT -> "market.tpirateswg.fishing";
            case SmpTerrain.FIELDS -> "market.tpirateswg.harvest";
            default -> "market.tpirateswg.title";
        });
        player.openMenu(new SimpleMenuProvider((id, inventory, owner) -> new MerchantMenu(id, inventory, stall) {
            @Override public ItemStack quickMoveStack(Player buyer, int index) {
                // Vanilla casts the merchant to Entity to play a sound on shift-click.
                if (index != 2) return super.quickMoveStack(buyer, index);
                var result = getSlot(index);
                var stack = result.getItem();
                if (stack.isEmpty() || !stillValid(buyer)) return ItemStack.EMPTY;
                int space = 0;
                for (int i = 3; i < slots.size(); i++) {
                    var slot = getSlot(i);
                    var current = slot.getItem();
                    if (slot.mayPlace(stack) && (current.isEmpty() || ItemStack.isSameItemSameComponents(current, stack)))
                        space += slot.getMaxStackSize(stack) - current.getCount();
                }
                if (space < stack.getCount()) return ItemStack.EMPTY;
                var sold = stack.copy();
                if (!moveItemStackTo(stack, 3, slots.size(), true)) return ItemStack.EMPTY;
                result.onQuickCraft(stack, sold);
                result.set(ItemStack.EMPTY);
                result.onTake(buyer, stack);
                return sold;
            }
        }, title)).ifPresent(id -> player.sendMerchantOffers(id, stall.offers, 0, 0, false, false));
        event.setCancellationResult(InteractionResult.SUCCESS);
        event.setCanceled(true);
    }

    @Override public Player getTradingPlayer() {
        return visitor != null && visitor.level() == level && visitor.isAlive() && !visitor.isSpectator()
                && visitor.canInteractWithBlock(counter, 0) && level.getBlockState(counter).is(standBlock)
                ? visitor : null;
    }

    @Override public void notifyTrade(MerchantOffer offer) {
        offer.increaseUses();
        level.playSound(null, counter, getNotifyTradeSound(), SoundSource.BLOCKS, .6F, 1.2F);
    }

    @Override public void setTradingPlayer(Player player) { visitor = player; }
    @Override public MerchantOffers getOffers() { return offers; }
    @Override public SoundEvent getNotifyTradeSound() { return SoundEvents.ITEM_PICKUP; }
    @Override public boolean isClientSide() { return false; }
    @Override public boolean showProgressBar() { return false; }
    @Override public int getVillagerXp() { return 0; }
    @Override public void overrideXp(int xp) {}
    @Override public void overrideOffers(MerchantOffers ignored) {}
    @Override public void notifyTradeUpdated(ItemStack stack) {}
}
