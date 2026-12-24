package com.com.toin.tpirateswg.tpirateswg;

import java.lang.annotation.ElementType;
import java.lang.invoke.LambdaMetafactory;
import java.lang.invoke.MethodType;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent.Stage;
import org.objectweb.asm.Type;

/**
 * Os golpes das frutas repassam seis momentos do quadro para uns oitenta desenhistas, e quase todos so querem um deles. Aqui cada momento
 * chama so quem o usa, na mesma ordem de sempre. Quem nao diz qual momento quer continua chamado em todos.
 */
public final class FbFruitStage {
    private record Call(EventPriority order, String owner, List<String> stages, Consumer<Object> run) {}
    private static final String[] NAMES = {"AFTER_SKY", "AFTER_ENTITIES", "AFTER_BLOCK_ENTITIES", "AFTER_TRANSLUCENT_BLOCKS", "AFTER_PARTICLES", "AFTER_LEVEL"};
    private static final Stage[] KEYS = {Stage.AFTER_SKY, Stage.AFTER_ENTITIES, Stage.AFTER_BLOCK_ENTITIES, Stage.AFTER_TRANSLUCENT_BLOCKS, Stage.AFTER_PARTICLES, Stage.AFTER_LEVEL};
    private static Map<Stage, Consumer<Object>[]> table;
    private static boolean dead;

    private FbFruitStage() {}

    /** Verdadeiro quando ja chamou quem precisava; falso manda seguir pelo caminho normal. */
    public static boolean post(Stage stage, Event event) {
        if (dead || !FbTune.fruits) return false;
        if (table == null) try { table = build(event.getClass()); } catch (Throwable t) { dead = true; com.mojang.logging.LogUtils.getLogger().warn("Momentos das frutas pelo caminho normal: {}", t.toString()); return false; }
        var calls = table.get(stage);
        if (calls == null) return false;
        for (var c : calls) c.accept(event);
        return true;
    }

    @SuppressWarnings("unchecked") private static Map<Stage, Consumer<Object>[]> build(Class<?> kind) throws Throwable {
        var loader = kind.getClassLoader();
        var calls = new ArrayList<Call>();
        String desc = "(" + Type.getDescriptor(kind) + ")V";
        for (var a : ModList.get().getModFileById("spmovesets").getFile().getScanResult().getAnnotations()) {
            if (a.targetType() != ElementType.METHOD || !a.annotationType().equals(Type.getType(SubscribeEvent.class)) || !a.memberName().endsWith(desc)) continue;
            String owner = a.clazz().getClassName();
            byte[] code; try (var in = loader.getResourceAsStream(owner.replace('.', '/') + ".class")) { code = in.readAllBytes(); }
            String text = new String(code, StandardCharsets.ISO_8859_1);
            var stages = new ArrayList<String>();
            // Nome inteiro no arquivo da classe: antes dele vem o tamanho, que nunca e letra maiuscula nem sublinhado.
            for (var n : NAMES) for (int i = text.indexOf(n); i >= 0; i = text.indexOf(n, i + 1)) { int len = i >= 2 ? text.charAt(i - 2) << 8 | text.charAt(i - 1) : -1; if (len == n.length()) { stages.add(n); break; } }
            var type = Class.forName(owner, true, loader);
            var name = a.memberName().substring(0, a.memberName().indexOf('('));
            var look = FbTrim.inside(type);
            var target = look.findStatic(type, name, MethodType.methodType(void.class, kind));
            var run = (Consumer<Object>) LambdaMetafactory.metafactory(look, "accept", MethodType.methodType(Consumer.class), MethodType.methodType(void.class, Object.class), target, MethodType.methodType(void.class, kind)).getTarget().invoke();
            var order = type.getDeclaredMethod(name, kind).getAnnotation(SubscribeEvent.class).priority();
            calls.add(new Call(order, owner, stages, run));
        }
        if (calls.size() < 20) throw new IllegalStateException("so " + calls.size() + " desenhistas");
        calls.sort(Comparator.comparing(Call::order));
        var out = new HashMap<Stage, Consumer<Object>[]>();
        var count = new StringBuilder();
        for (int i = 0; i < NAMES.length; i++) {
            String n = NAMES[i];
            out.put(KEYS[i], calls.stream().filter(c -> c.stages.isEmpty() || c.stages.contains(n)).map(Call::run).toArray(Consumer[]::new));
            count.append(' ').append(n).append('=').append(out.get(KEYS[i]).length);
        }
        com.mojang.logging.LogUtils.getLogger().info("Desenhistas das frutas {} por momento{}", calls.size(), count);
        return out;
    }
}
