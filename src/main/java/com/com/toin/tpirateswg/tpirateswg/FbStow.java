package com.com.toin.tpirateswg.tpirateswg;

import dev.ryanhcode.sable.sublevel.ServerSubLevel;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;

/**
 * Ancora em viagem longa: a corrente do Sable Seas nao atravessa um salto entre mares. Antes dele a ancora e recolhida e, na chegada,
 * volta para o mesmo cabrestante, recolhida. Se nao houver espaco para prende-la, ancora e cabo ficam no conves como item: nada se perde.
 */
final class FbStow {
    private static final class Kept { ServerSubLevel ship; BlockPos at; String head; long due; int tries; }
    private static final List<Kept> KEPT = new ArrayList<>();

    private FbStow() {}

    /** Recolhe as ancoras do conjunto. Devolve quantas estavam presas. */
    static int stow(ServerSubLevel ship) {
        int n = 0;
        for (var part : FbShips.Hull.parts(ship)) {
            var found = new ArrayList<BlockEntity>();
            FbYard.each(part, (at, be) -> { if (FbYard.id(be).equals("sableseas:anchor")) found.add(be); });
            for (var be : found) {
                var head = unhook(part.getLevel(), be);
                if (head == null) continue;
                var k = new Kept();
                k.ship = part; k.at = be.getBlockPos(); k.head = head; k.due = part.getLevel().getGameTime() + 60;
                KEPT.add(k);
                n++;
            }
        }
        return n;
    }

    private static Object call(Object on, String name, Object... with) throws ReflectiveOperationException {
        for (Method m : on.getClass().getMethods()) if (m.getName().equals(name) && m.getParameterCount() == with.length) { m.setAccessible(true); return m.invoke(on, with); }
        throw new NoSuchMethodException(name);
    }

    private static String unhook(ServerLevel level, BlockEntity be) {
        try {
            var holder = call(be, "getBehavior");
            var strand = call(holder, "getOwnedStrand");
            if (strand == null) return null;
            Object end = null;
            for (Method m : strand.getClass().getMethods()) if (m.getName().equals("getAttachment")) for (var c : m.getParameterTypes()[0].getEnumConstants()) if (c.toString().equalsIgnoreCase("END") || ((Enum<?>) c).name().equals("END")) end = m.invoke(strand, c);
            if (end == null) return null;
            var pos = (BlockPos) call(end, "blockAttachment");
            var head = BuiltInRegistries.BLOCK.getKey(level.getBlockState(pos).getBlock()).toString();
            if (!head.startsWith("sableseas:anchor_head")) return null;
            var free = be.getClass().getDeclaredMethod("releaseGroundConstraint");
            free.setAccessible(true);
            free.invoke(be);
            call(holder, "destroyRope", null, null, false);
            level.removeBlock(pos, false);
            var tag = be.saveWithoutMetadata(level.registryAccess());
            tag.putString("State", "RAISED");
            tag.putBoolean("HeadGroundLocked", false);
            be.loadWithComponents(tag, level.registryAccess());
            be.setChanged();
            return head;
        } catch (ReflectiveOperationException | RuntimeException e) {
            tpirateswg.LOGGER.warn("[floodborn] ancora nao recolhida: {}", e.toString());
            return null;
        }
    }

    static void tick(ServerLevel level, boolean last) {
        if (KEPT.isEmpty()) return;
        long now = level.getGameTime();
        for (var it = KEPT.iterator(); it.hasNext(); ) {
            var k = it.next();
            if (k.ship.getLevel() != level) continue;
            if (k.ship.isRemoved()) { it.remove(); continue; }
            if (!last && (now < k.due || FbJets.flying(k.ship))) continue;
            k.due = now + 40;
            var be = level.getBlockEntity(k.at);
            if (be == null || !FbYard.id(be).equals("sableseas:anchor")) { it.remove(); drop(level, k); continue; }
            FbYard.use(level, k.at, FbYard.item(k.head));
            boolean done;
            try { done = (Boolean) call(be, "hasRope"); } catch (ReflectiveOperationException e) { done = false; }
            if (done) { it.remove(); tpirateswg.LOGGER.info("[floodborn] ancora de volta ao cabrestante"); }
            else if (last || ++k.tries > 45) { it.remove(); drop(level, k); }
        }
    }

    private static void drop(ServerLevel level, Kept k) {
        var at = dev.ryanhcode.sable.Sable.HELPER.projectOutOfSubLevel(level, k.at.above().getCenter());
        for (var id : new String[]{k.head, "sableseas:steel_rope"}) level.addFreshEntity(new ItemEntity(level, at.x, at.y + .5, at.z, new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.parse(id)))));
        tpirateswg.LOGGER.info("[floodborn] ancora entregue como item em {}", at);
    }
}
