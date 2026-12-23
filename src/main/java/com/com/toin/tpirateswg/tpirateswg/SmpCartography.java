package com.com.toin.tpirateswg.tpirateswg;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.storage.DimensionDataStorage;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.NetworkRegistry;

/** Personal log of landfalls. The server only sends public landmarks and visited cells. */
@EventBusSubscriber(modid=tpirateswg.MODID)
final class SmpCartography extends SavedData {
    private static final Factory<SmpCartography> FACTORY=new Factory<>(SmpCartography::new,SmpCartography::load);
    private final Map<UUID,Set<Long>> explored=new HashMap<>();
    private final Map<UUID,Set<Long>> structures=new HashMap<>();

    static SmpCartography data(DimensionDataStorage storage) {
        return storage.computeIfAbsent(FACTORY,"tpirateswg_smp_cartography");
    }

    private static SmpCartography load(CompoundTag tag, HolderLookup.Provider registries) {
        var result=new SmpCartography();
        // Keep the original top-level UUID arrays readable in existing SMP worlds.
        loadEntries(tag, result.explored);
        loadEntries(tag.getCompound("structures"), result.structures);
        return result;
    }

    private static void loadEntries(CompoundTag tag, Map<UUID,Set<Long>> entries) {
        for (String key:tag.getAllKeys()) {
            if (!tag.contains(key,net.minecraft.nbt.Tag.TAG_LONG_ARRAY)) continue;
            var cells=new LinkedHashSet<Long>();
            for (long cell:tag.getLongArray(key)) cells.add(cell);
            entries.put(UUID.fromString(key),cells);
        }
    }

    @Override public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        explored.forEach((id,cells)->tag.putLongArray(id.toString(),cells.stream().mapToLong(Long::longValue).toArray()));
        var buildings=new CompoundTag();
        structures.forEach((id,sites)->buildings.putLongArray(id.toString(),sites.stream().mapToLong(Long::longValue).toArray()));
        tag.put("structures",buildings);
        return tag;
    }

    boolean discover(UUID player,long key) {
        if (!explored.computeIfAbsent(player,id->new LinkedHashSet<>()).add(key)) return false;
        setDirty();
        return true;
    }

    Set<Long> islands(UUID player) { return Set.copyOf(explored.getOrDefault(player, Set.of())); }

    boolean discoverStructure(UUID player,BlockPos origin) {
        if (!structures.computeIfAbsent(player,id->new LinkedHashSet<>()).add(origin.asLong())) return false;
        setDirty();
        return true;
    }

    private static BlockPos origin(SmpTown.Site site) {
        var p=site.building();
        return new BlockPos(p.x,p.y,p.z);
    }

    boolean visited(UUID player,SmpTown.Site site) {
        return structures.getOrDefault(player,Set.of()).contains(origin(site).asLong());
    }

    private static long key(NaturalIslands.Island island) {
        return NaturalIslands.key(island.cellX(),island.cellZ());
    }

    private static SmpAtlas.Site resolve(SmpAtlas.Chart chart, long cell) {
        return chart.site((int)(cell >> 32), (int)cell);
    }

    enum Visit { REPEAT, ISLAND, REGION }

    // Old saves already contain all the information needed for first-in-region credit.
    Visit recordVisit(UUID player, SmpAtlas.Chart chart, NaturalIslands.Island island) {
        long cell = key(island);
        if (!discover(player, cell)) return Visit.REPEAT;
        String sea = chart.definition(island).sea();
        for (long other : explored.get(player)) {
            if (other == cell) continue;
            var previous = resolve(chart, other);
            if (previous != null && previous.definition().sea().equals(sea)) return Visit.ISLAND;
        }
        return Visit.REGION;
    }

    @SubscribeEvent
    static void landfall(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.tickCount%20!=0
                || !player.onGround() || player.isSpectator() || player.isPassenger() || !player.isAlive()
                || !(player.serverLevel().getChunkSource().getGenerator() instanceof NaturalChunkGenerator g)) return;
        var source=g.naturalBiomes();
        var chart=source.chart();
        if (chart==null) return;
        var pos=player.getOnPos();
        var island=source.layout().cellAt(pos.getX(),pos.getZ());
        if (!island.occupied() || player.isInWaterOrBubble() || player.isInLava()
                || player.serverLevel().getBlockState(pos).isAir()
                || ModList.get().isLoaded("sable") && SmpRaft.aboard(player)) return;
        var state=data(player.serverLevel().getDataStorage());
        boolean hub=island.biomeIndex()==SmpTerrain.HUB;
        if (!hub && state.explored.getOrDefault(player.getUUID(),Set.of()).contains(key(island))) return;
        var site=hub ? chart.town().supportingSite(pos) : null;
        if (site==null && island.interior(pos.getX(),pos.getZ())<0) return;
        var visit=state.recordVisit(player.getUUID(),chart,island);
        if (visit!=Visit.REPEAT) {
            var def=chart.definition(island);
            player.displayClientMessage(Component.translatable("message.tpirateswg.chart.landfall",def.name()),true);
            if (def.hub())
                player.sendSystemMessage(Component.translatable("message.tpirateswg.chart.tip"));
            NeoForge.EVENT_BUS.post(new SmpIslandDiscoveredEvent(player,def.id(),def.sea(),island.x(),island.z(),
                    visit==Visit.REGION));
        }
        if (site!=null && state.discoverStructure(player.getUUID(),origin(site))) {
            var counter = SmpMarket.counter(site);
            if (counter != null)
                player.sendSystemMessage(Component.translatable("market.tpirateswg.tip",
                        counter.getX(), counter.getY(), counter.getZ()));
            NeoForge.EVENT_BUS.post(new SmpStructureDiscoveredEvent(player,chart.definition(island).id(),
                    site.name(),origin(site)));
        }
    }

    record Guide(List<Component> pages) implements CustomPacketPayload {
        static final Type<Guide> TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath(tpirateswg.MODID,"island_guide"));
        static final StreamCodec<RegistryFriendlyByteBuf,Guide> CODEC=StreamCodec.composite(
                ComponentSerialization.STREAM_CODEC.apply(ByteBufCodecs.list(1024)),Guide::pages,Guide::new);
        @Override public Type<Guide> type() { return TYPE; }
    }

    static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").optional().playToClient(Guide.TYPE,Guide.CODEC,(guide,ctx)->SmpGuideClient.open(guide));
    }

    @SubscribeEvent
    static void read(PlayerInteractEvent.RightClickBlock event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || event.getHand()!=InteractionHand.MAIN_HAND
                || !player.isShiftKeyDown() || !event.getItemStack().isEmpty() || !player.getOffhandItem().isEmpty()
                || player.isSpectator()
                || !(event.getLevel().getBlockState(event.getPos()).is(Blocks.CARTOGRAPHY_TABLE)
                        || event.getLevel().getBlockState(event.getPos()).is(Blocks.GRASS_BLOCK))
                || !(player.serverLevel().getChunkSource().getGenerator() instanceof NaturalChunkGenerator g)
                || !NetworkRegistry.hasChannel(player.connection,Guide.TYPE.id())) return;
        var source=g.naturalBiomes();
        var chart=source.chart();
        if (chart==null) return;
        var pos=event.getPos();
        var island=source.layout().cellAt(pos.getX(),pos.getZ());
        boolean hiddenChart=island.biomeIndex()==SmpTerrain.TINY && pos.getY()==63
                && pos.getX()==island.x() && pos.getZ()==island.z();
        if(!hiddenChart && !event.getLevel().getBlockState(pos).is(Blocks.CARTOGRAPHY_TABLE)) return;
        if (!island.occupied() || island.interior(pos.getX(),pos.getZ())<0 && !SmpKingdom.contains(source,pos)) return;
        var state=data(player.serverLevel().getDataStorage());
        openDiary(player,g,island);
        event.setCancellationResult(InteractionResult.SUCCESS);
        event.setCanceled(true);
    }

    static boolean openDiary(ServerPlayer player,NaturalChunkGenerator g,NaturalIslands.Island island) {
        if(!island.occupied() || !NetworkRegistry.hasChannel(player.connection,Guide.TYPE.id())) return false;
        var pages=new ArrayList<>(data(player.serverLevel().getDataStorage()).pages(player.getUUID(),g.naturalBiomes().chart(),island));
        // Uma pagina a mais desloca os saltos do indice, por isso o motivo entra no fim.
        pages.addAll(SmpPurpose.pages(player,g,island));
        PacketDistributor.sendToPlayer(player,new Guide(List.copyOf(pages)));
        return true;
    }

    List<Component> pages(UUID player,SmpAtlas.Chart chart,NaturalIslands.Island here) {
        var pages=new ArrayList<Component>();
        var local=chart.definition(here);
        var heading=Component.literal(local.name()).withStyle(ChatFormatting.DARK_RED,ChatFormatting.BOLD);
        boolean capital=local.hub();
        String extent=capital ? chart.town().landWidth+" × "+chart.town().landLength : "≈ "+Math.round(here.radius()*2);
        pages.add(Component.empty().append(heading).append("\n\n")
                .append(Component.translatable("message.tpirateswg.chart.local",SmpAtlas.SEA_NAMES.get(SmpAtlas.SEAS.indexOf(local.sea())),extent,
                        Component.translatable("message.tpirateswg.chart."+(capital?"crown":"unknown")))));
        if (capital) {
            var town=chart.town();
            var gates=town.entrances();
            var directory=Component.empty().append(Component.translatable("message.tpirateswg.chart.districts")
                    .withStyle(ChatFormatting.DARK_RED,ChatFormatting.BOLD));
            for (var site:town.sites()) {
                String name=site.name();
                if (!List.of("port","castle","fort","market","center","cartographer_tower").contains(name)) continue;
                BlockPos gate=gates.get(site.entrance());
                boolean seen=visited(player,site);
                directory.append("\n").append(seen ? Component.literal("✓ ").withStyle(ChatFormatting.DARK_GREEN) : Component.empty())
                        .append(Component.translatable("message.tpirateswg.chart."+name))
                        .append("\nX "+gate.getX()+"   Z "+gate.getZ());
            }
            pages.add(directory);
        }
        // LinkedHashSet preserves landfall order across restarts. Only resolve the reader's cells.
        var regions = new LinkedHashMap<String,List<SmpAtlas.Site>>();
        for (long cell : new ArrayList<>(explored.getOrDefault(player,Set.of())).reversed()) {
            var site = resolve(chart, cell);
            if (site != null) regions.computeIfAbsent(site.definition().sea(), k -> new ArrayList<>()).add(site);
        }
        int indexPage = pages.size()+1;
        var index = Component.translatable("message.tpirateswg.chart.index")
                .withStyle(ChatFormatting.DARK_RED, ChatFormatting.BOLD);
        if (regions.size()>1) pages.add(index);
        regions.forEach((sea,visits) -> {
            String name = SmpAtlas.SEA_NAMES.get(SmpAtlas.SEAS.indexOf(sea));
            index.append("\n").append(link(name, pages.size()+1));
            for (int start=0;start<visits.size();start+=2) {
                var page=Component.empty().append(Component.translatable("message.tpirateswg.chart.log")
                        .withStyle(ChatFormatting.DARK_RED,ChatFormatting.BOLD)).append("\n");
                page.append(regions.size()>1 ? link(name,indexPage) : Component.literal(name));
                for (int i=start;i<Math.min(visits.size(),start+2);i++) {
                    var site=visits.get(i);
                    page.append("\n\n").append(site.definition().name()).append("\nX "+site.island().x()+"  Z "+site.island().z());
                }
                pages.add(page);
            }
        });
        return List.copyOf(pages);
    }

    private static Component link(String text,int page) {
        return Component.literal(text).withStyle(ChatFormatting.DARK_BLUE,ChatFormatting.UNDERLINE)
                .withStyle(style -> style.withClickEvent(new ClickEvent(ClickEvent.Action.CHANGE_PAGE,Integer.toString(page))));
    }
}
