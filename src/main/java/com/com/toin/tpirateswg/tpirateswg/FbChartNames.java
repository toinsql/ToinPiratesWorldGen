package com.com.toin.tpirateswg.tpirateswg;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.util.Mth;

/** Letreiro de cada ilha visitada por cima da folha aberta. */
public final class FbChartNames {
    static ListTag islands = new ListTag();
    private static Field paper, zoom, world;
    private static Method screenX, screenY;
    private static boolean broken;

    private FbChartNames() {}

    static void fill(CompoundTag t) { islands = t.getList("l", Tag.TAG_COMPOUND); }

    private static int edge(Object bounds, String side) throws ReflectiveOperationException { var m = bounds.getClass().getDeclaredMethod(side); m.setAccessible(true); return (int) m.invoke(bounds) * 16; }

    public static void draw(Screen screen, GuiGraphics g) {
        if (broken || islands.isEmpty()) return;
        try {
            if (paper == null) {
                var c = screen.getClass();
                (zoom = c.getDeclaredField("zoom")).setAccessible(true);
                (world = c.getDeclaredField("dimension")).setAccessible(true);
                (screenX = c.getDeclaredMethod("screenX", double.class)).setAccessible(true);
                (screenY = c.getDeclaredMethod("screenY", double.class)).setAccessible(true);
                (paper = c.getDeclaredField("paper")).setAccessible(true);
            }
            if (!String.valueOf(world.get(screen)).equals("minecraft:overworld")) return;
            var b = paper.get(screen);
            int x0 = edge(b, "minX"), z0 = edge(b, "minZ"), x1 = edge(b, "maxX"), z1 = edge(b, "maxZ");
            double k = zoom.getDouble(screen) / 16;
            for (var e : islands) {
                var t = (CompoundTag) e;
                int x = t.getInt("x"), z = t.getInt("z"), r = t.getInt("r");
                double wide = 2 * r * k;
                if (x + r < x0 || x - r > x1 || z + r < z0 || z - r > z1 || wide < 26) continue;
                // O nome fica no alto da ilha e nunca sai do pedaco de papel que existe.
                double nx = Mth.clamp(x, x0, x1), nz = Mth.clamp(z - r * .55, z0 + 12 / k, Math.max(z0 + 12 / k, z1 - 12 / k));
                float px = (int) screenX.invoke(screen, nx / 16), py = (int) screenY.invoke(screen, nz / 16);
                String name = t.getString("n");
                float s = (float) Mth.clamp(wide * .8 / Math.max(20, FbDraw.width(name, FbDraw.PIRATE)), .75, 2.1);
                py = Mth.clamp(py, 40, screen.height - 60);
                for (int i = 0; i < 8; i++) FbDraw.center(g, name, FbDraw.PIRATE, px + Mth.cos(i * Mth.PI / 4) * .9f * s, py + Mth.sin(i * Mth.PI / 4) * .9f * s, s, 0xEFD19F, .55f, false);
                FbDraw.center(g, name, FbDraw.PIRATE, px, py, s, 0x5A2A22, 1, false);
            }
        } catch (ReflectiveOperationException | RuntimeException e) {
            broken = true;
            com.mojang.logging.LogUtils.getLogger().warn("Nomes das ilhas fora do mapa: {}", e.toString());
        }
    }
}
