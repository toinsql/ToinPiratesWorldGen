package com.com.toin.tpirateswg.tpirateswg;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/** So pras gravacoes: os canhoes de verdade dos navios de NPC disparam no navio mais perto, um de cada vez. */
final class FbSalva {
    private static int turn;

    private static Object get(Object o, String name) throws Exception { for (Class<?> c = o.getClass(); c != null; c = c.getSuperclass()) try { Field f = c.getDeclaredField(name); f.setAccessible(true); return f.get(o); } catch (NoSuchFieldException x) { } throw new NoSuchFieldException(name); }
    private static Object call(Object o, String name, Object... a) throws Exception {
        for (Class<?> c = o.getClass(); c != null; c = c.getSuperclass()) for (Method m : c.getDeclaredMethods()) if (m.getName().equals(name) && m.getParameterCount() == a.length) { m.setAccessible(true); return m.invoke(o, a); }
        throw new NoSuchMethodException(name);
    }

    /** Cada navio com canhao virado pro vizinho mais perto dispara ate n tiros. */
    static String fire(ServerLevel level, int n) throws Exception {
        String at = "com.toin.piratesableseas.crew.";
        Method of = Class.forName(at + "CrewFleet").getDeclaredMethod("of", ServerLevel.class); of.setAccessible(true);
        var ships = new ArrayList<Object>((Collection<?>) call(of.invoke(null, level), "ships"));
        Method shoot = null; for (Method m : Class.forName(at + "CannonBridge").getDeclaredMethods()) if (m.getName().equals("fire")) shoot = m; shoot.setAccessible(true);
        int shots = 0, guns = 0;
        for (Object ship : ships) {
            Vec3 me = (Vec3) call(ship, "position"); Vec3 foe = null; double near = 120;
            for (Object other : ships) { if (other == ship) continue; Vec3 p = (Vec3) call(other, "position"); double d = p.distanceTo(me); if (d < near) { near = d; foe = p; } }
            if (foe == null) continue;
            var ready = new ArrayList<Object[]>();
            for (Object s : (List<?>) get(ship, "stations")) {
                if (!s.getClass().getSimpleName().equals("Gun")) continue; guns++;
                Vec3 beam = (Vec3) call(s, "beam"); Vec3 pivot = (Vec3) call(s, "world", call(s, "pivot")); Vec3 to = foe.add(0, 3, 0).subtract(pivot).normalize();
                if (beam.dot(to) > .55) ready.add(new Object[]{s, pivot, beam, to});
            }
            Object rules = call(ship, "gunnery"); var sailors = (List<?>) get(ship, "sailors"); LivingEntity mob = sailors.isEmpty() ? null : (LivingEntity) get(sailors.getFirst(), "mob");
            for (int i = 0; i < Math.min(n, ready.size()); i++) {
                Object[] g = ready.get(Math.floorMod(turn * 3 + i * 5, ready.size())); Vec3 out = ((Vec3) g[2]).scale(.35).add(((Vec3) g[3]).scale(.65)).normalize().add(0, .03, 0);
                Vec3 mouth = ((Vec3) g[1]).add(((Vec3) g[2]).scale((double) call(g[0], "reach")));
                shoot.invoke(null, level, (ResourceLocation) call(ship, "round"), mouth, out, ((Number) call(rules, "charge")).doubleValue(), ((Number) call(rules, "spread")).doubleValue(), (Vec3) call(ship, "velocityAt", mouth), mob); shots++;
            }
        }
        turn++;
        return shots + " tiros, " + guns + " canhoes, " + ships.size() + " navios";
    }
    private FbSalva() {}
}
