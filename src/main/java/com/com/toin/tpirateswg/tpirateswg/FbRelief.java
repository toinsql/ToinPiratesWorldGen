package com.com.toin.tpirateswg.tpirateswg;

import com.com.toin.tpirateswg.tpirateswg.FbGraphics.Opt;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import net.minecraft.client.Minecraft;

/**
 * Minimo de 30 quadros: se nem a Guarda nem a resolucao do mundo bastam, tira por um tempo o que mais pesa e menos se nota, um degrau de cada vez.
 * Nada e gravado e a escolha da pessoa nao muda; com folga os degraus voltam sozinhos.
 */
public final class FbRelief {
    static final int TOP = 4;
    /** Quadro tipico, em ms, acima do qual falta ajuda e abaixo do qual sobra para devolver um degrau. */
    private static final float SLOW = 32, FREE = 19.5f;
    /** So para medir: degrau preso; -1 automatico. */
    static int fixed = -1;
    private static int step, slow, calm, pause, entered, backs;
    private static long returned;
    private static MethodHandle sea;
    private static boolean lost;

    private FbRelief() {}

    static int step() { return step; }
    /** Hora de tirar tudo que e enfeite: o conjunto mais leve, ou qualquer um que ja desceu quase todos os degraus. */
    public static boolean bare() { return FbProfile.bare() || step > 2; }
    static String state() { return step == 0 ? "" : ", alívio " + step + " de " + TOP; }

    /** Duas vezes por segundo, com o quadro tipico de agora. */
    static void judge(float mean, float period) {
        if (entered < 1000) entered++;
        if (fixed >= 0) { go(fixed); return; }
        if (!FbPace.on || !FbGraphics.on(Opt.MINIMO)) { go(0); return; }
        if (pause > 0) { pause--; return; }
        // A distancia refaz o terreno inteiro. Nos primeiros dois minutos o jogo ainda esta esquentando e isso so atrapalharia.
        int most = entered > 240 ? TOP : TOP - 1;
        // Quem prende o jogo em 30 tem todo quadro com 33 ms: ali so ha atraso de verdade bem acima disso.
        if (mean > Math.max(SLOW, period * 1.15f) && FbPace.level() >= FbPace.TOP) {
            calm = 0;
            if (++slow >= 4 && step < most) {
                slow = 0; pause = 6;
                // Devolveu e faltou de novo: este PC precisa dele, entao cada volta espera mais.
                if (System.nanoTime() - returned < 90_000_000_000L) backs++;
                go(step + 1);
            }
        } else {
            slow = 0;
            if (step == 0 || mean > Math.max(FREE, period * 1.05f)) calm = 0;
            else if (++calm > 40 << Math.min(backs, 4)) { calm = 0; pause = 10; returned = System.nanoTime(); go(step - 1); }
        }
    }

    static void rest() { step = slow = calm = pause = entered = backs = 0; FbGraphics.uncap(); sea(0); }

    private static void go(int to) {
        if (to == step) return;
        boolean down = to < step;
        step = to;
        FbGraphics.uncap();
        if (step > 0) { cap(Opt.VOLUME, 1); cap(Opt.CHUVA, 0); cap(Opt.MAR, 1); cap(Opt.FUMACA, 0); cap(Opt.CADENTES, 1); cap(Opt.AURORA, 1); cap(Opt.PEDACOS, 1); cap(Opt.PEGADAS, 0); }
        if (step > 1) { cap(Opt.NUVENS, 1); cap(Opt.VISTA, 2); }
        if (step > 2) { cap(Opt.VISTA, 1); cap(Opt.VOLUME, 0); cap(Opt.PAINEL, 0); }
        sea(Math.min(step, 3));
        com.mojang.logging.LogUtils.getLogger().info("Minimo de 30 quadros: {} degrau {} de {}", down ? "volta ao" : "desce ao", step, TOP);
    }
    private static void cap(Opt o, int most) { FbGraphics.cap(o, most); }

    /** O mar mora no Sable Seas: se a versao dele sabe aliviar sozinha, recebe o degrau; senao fica como esta. */
    private static void sea(int n) {
        if (lost) return;
        try {
            if (sea == null) sea = MethodHandles.publicLookup().findStatic(Class.forName("com.toin.piratesableseas.client.Quality"), "relief", MethodType.methodType(void.class, int.class));
            sea.invoke(n);
        } catch (Throwable t) { lost = true; }
    }

    /** Distancia de visao que o desenho pode usar agora. */
    public static int far(int asked) { return step >= TOP && Minecraft.getInstance().level != null ? Math.min(asked, 6) : asked; }
}
