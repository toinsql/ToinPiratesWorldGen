package com.com.toin.tpirateswg.tpirateswg;

import java.util.Arrays;

/** Leitor de video MPEG-1 em Java puro (ISO 11172-2, quadros I, P e B, 4:2:0). Le do vetor, entrega Y, Cb e Cr. Nao usa placa de video nem biblioteca de fora. */
final class FbReelCodec {
    /** Um quadro pronto. Largura e altura em multiplos de 16; so a parte util aparece na tela. */
    static final class Picture {
        final byte[] y, cb, cr;
        Picture(int stride, int rows) { y = new byte[stride * rows]; cb = new byte[stride * rows / 4]; cr = new byte[stride * rows / 4]; }
    }

    private final byte[] in;
    private int pos, end; // em bits
    int width, height, stride, rows;
    private int mbw, mbh;
    private final int[] intra = new int[64], inter = new int[64];
    private Picture past, next, now;
    private boolean pending;
    private int type, fullF, codeF, fullB, codeB, scale;
    private int hf, vf, hb, vb; // vetores previstos
    private final int[] dc = new int[3], block = new int[64];
    private int flags;
    private boolean over;

    private static final int[] ZIG = {0, 1, 8, 16, 9, 2, 3, 10, 17, 24, 32, 25, 18, 11, 4, 5, 12, 19, 26, 33, 40, 48, 41, 34, 27, 20, 13, 6, 7, 14, 21, 28, 35, 42, 49, 56, 57, 50, 43, 36, 29, 22, 15, 23, 30, 37, 44, 51, 58, 59, 52, 45, 38, 31, 39, 46, 53, 60, 61, 54, 47, 55, 62, 63};
    private static final int[] INTRA = {8, 16, 19, 22, 26, 27, 29, 34, 16, 16, 22, 24, 27, 29, 34, 37, 19, 22, 26, 27, 29, 34, 34, 38, 22, 22, 26, 27, 29, 34, 37, 40, 22, 26, 27, 29, 32, 35, 40, 48, 26, 27, 29, 32, 35, 40, 48, 58, 26, 27, 29, 34, 38, 46, 56, 69, 27, 29, 35, 38, 46, 56, 69, 83};

    // ---- Codigos de tamanho variavel ----------------------------------------------------------------------------------

    /** Tabela direta: valor nos bits altos, tamanho nos 5 baixos. */
    private static int[] table(int bits, Object... pairs) {
        var t = new int[1 << bits];
        for (int i = 0; i < pairs.length; i += 2) {
            var c = (String) pairs[i]; int from = Integer.parseInt(c, 2) << bits - c.length();
            Arrays.fill(t, from, from + (1 << bits - c.length()), (Integer) pairs[i + 1] << 5 | c.length());
        }
        return t;
    }
    private static int[] table(int bits, String s) {
        var p = s.trim().split("\\s+"); var o = new Object[p.length * 2];
        for (int i = 0; i < p.length; i++) { var q = p[i].split(":"); o[2 * i] = q[0]; o[2 * i + 1] = Integer.parseInt(q[1]); }
        return table(bits, o);
    }

    private static final int STUFF = 34, JUMP = 35;
    private static final int[] STEP = table(11, "1:1 011:2 010:3 0011:4 0010:5 00011:6 00010:7 0000111:8 0000110:9 00001011:10 00001010:11 00001001:12 00001000:13 00000111:14 00000110:15 "
            + "0000010111:16 0000010110:17 0000010101:18 0000010100:19 0000010011:20 0000010010:21 00000100011:22 00000100010:23 00000100001:24 00000100000:25 00000011111:26 00000011110:27 "
            + "00000011101:28 00000011100:29 00000011011:30 00000011010:31 00000011001:32 00000011000:33 00000001111:34 00000001000:35");
    private static final int QUANT = 16, FORE = 8, BACK = 4, CODED = 2, SELF = 1;
    private static final int[][] KIND = {null, table(6, "1:1 01:17"), table(6, "1:10 01:2 001:8 00011:1 00010:26 00001:18 000001:17"),
            table(6, "10:12 11:14 010:4 011:6 0010:8 0011:10 00011:1 00010:30 000011:26 000010:22 000001:17")};
    private static final int[] PATTERN = table(9, "111:60 1101:4 1100:8 1011:16 1010:32 10011:12 10010:48 10001:20 10000:40 01111:28 01110:44 01101:52 01100:56 01011:1 01010:61 01001:2 01000:62 "
            + "001111:24 001110:36 001101:3 001100:63 0010111:5 0010110:9 0010101:17 0010100:33 0010011:6 0010010:10 0010001:18 0010000:34 00011111:7 00011110:11 00011101:19 00011100:35 00011011:13 "
            + "00011010:49 00011001:21 00011000:41 00010111:14 00010110:50 00010101:22 00010100:42 00010011:15 00010010:51 00010001:23 00010000:43 00001111:25 00001110:37 00001101:26 00001100:38 "
            + "00001011:29 00001010:45 00001001:53 00001000:57 00000111:30 00000110:46 00000101:54 00000100:58 000000111:31 000000110:47 000000101:55 000000100:59 000000011:27 000000010:39");
    private static final int[] MOVE = table(10, "1:0 01:1 001:2 0001:3 000011:4 0000101:5 0000100:6 0000011:7 000001011:8 000001010:9 000001001:10 0000010001:11 0000010000:12 0000001111:13 0000001110:14 0000001101:15 0000001100:16");
    private static final int[] LUMA = table(7, "100:0 00:1 01:2 101:3 110:4 1110:5 11110:6 111110:7 1111110:8"), CHROMA = table(8, "00:0 01:1 10:2 110:3 1110:4 11110:5 111110:6 1111110:7 11111110:8");
    private static final int ESCAPE = 63 << 6, STOP = 62 << 6;
    /** Corrida * 64 + valor. */
    private static final int[] COEF = coefs();

    private static int[] coefs() {
        String s = "11:0/1 011:1/1 0100:0/2 0101:2/1 00101:0/3 00111:3/1 00110:4/1 000110:1/2 000111:5/1 000101:6/1 000100:7/1 0000110:0/4 0000100:2/2 0000111:8/1 0000101:9/1 "
                + "00100110:0/5 00100001:0/6 00100101:1/3 00100100:3/2 00100111:10/1 00100011:11/1 00100010:12/1 00100000:13/1 0000001010:0/7 0000001100:1/4 0000001011:2/3 0000001111:4/2 0000001001:5/2 "
                + "0000001110:14/1 0000001101:15/1 0000001000:16/1 000000011101:0/8 000000011000:0/9 000000010011:0/10 000000010000:0/11 000000011011:1/5 000000010100:2/4 000000011100:3/3 000000010010:4/3 "
                + "000000011110:6/2 000000010101:7/2 000000010001:8/2 000000011111:17/1 000000011010:18/1 000000011001:19/1 000000010111:20/1 000000010110:21/1 0000000011010:0/12 0000000011001:0/13 "
                + "0000000011000:0/14 0000000010111:0/15 0000000010110:1/6 0000000010101:1/7 0000000010100:2/5 0000000010011:3/4 0000000010010:5/3 0000000010001:9/2 0000000010000:10/2 0000000011111:22/1 "
                + "0000000011110:23/1 0000000011101:24/1 0000000011100:25/1 0000000011011:26/1 0000000000010011:1/15 0000000000010010:1/16 0000000000010001:1/17 0000000000010000:1/18 0000000000010100:6/3 "
                + "0000000000011010:11/2 0000000000011001:12/2 0000000000011000:13/2 0000000000010111:14/2 0000000000010110:15/2 0000000000010101:16/2 0000000000011111:27/1 0000000000011110:28/1 "
                + "0000000000011101:29/1 0000000000011100:30/1 0000000000011011:31/1";
        var l = new java.util.ArrayList<Object>();
        for (var e : s.split(" ")) { var c = e.split("[:/]"); l.add(c[0]); l.add(Integer.parseInt(c[1]) * 64 + Integer.parseInt(c[2])); }
        for (int i = 0; i < 16; i++) { l.add("000000000" + bin(31 - i, 5)); l.add(16 + i); }
        for (int i = 0; i < 9; i++) { l.add("0000000000" + bin(24 - i, 5)); l.add(32 + i); }
        for (int i = 0; i < 7; i++) { l.add("0000000000" + bin(31 - i, 5)); l.add(64 + 8 + i); }
        l.add("000001"); l.add(ESCAPE); l.add("10"); l.add(STOP);
        return table(16, l.toArray());
    }
    private static String bin(int v, int n) { var s = Integer.toBinaryString(v); return "0".repeat(n - s.length()) + s; }

    // ---- Leitura de bits ---------------------------------------------------------------------------------------------

    private int peek(int n) {
        int b = pos >> 3; long v = 0;
        for (int i = 0; i < 5; i++) v = v << 8 | (b + i < in.length ? in[b + i] & 255 : 0);
        return (int) (v >> 40 - (pos & 7) - n) & (1 << n) - 1;
    }
    private int bits(int n) { int v = peek(n); pos += n; return v; }
    private int code(int[] t, int bits) { int c = t[peek(bits)]; pos += c & 31; if (c == 0) { over = true; pos = end; } return c >> 5; }
    /** Vai ate depois do proximo marcador e devolve o numero dele, ou -1 no fim. */
    private int start() {
        for (int i = pos + 7 >> 3; i + 3 < in.length; i++) if (in[i] == 0 && in[i + 1] == 0 && in[i + 2] == 1) { pos = i + 4 << 3; return in[i + 3] & 255; }
        pos = end; return -1;
    }

    FbReelCodec(byte[] data) { in = data; end = data.length << 3; rewind(); }

    void rewind() { pos = 0; past = next = null; pending = false; }

    /** Proximo quadro na ordem de mostrar; nulo no fim. "make" empresta uma folha livre. */
    Picture read(java.util.function.Supplier<Picture> make, java.util.function.Consumer<Picture> free) {
        while (true) {
            int c = start();
            if (c < 0) { if (!pending) return null; pending = false; return next; }
            if (c == 0xB3) { sequence(); continue; }
            if (c != 0 || width == 0) continue;
            pos += 10; type = bits(3); pos += 16;
            if (type < 1 || type > 3) continue;
            if (type > 1) { fullF = bits(1); codeF = bits(3) - 1; }
            if (type == 3) { fullB = bits(1); codeB = bits(3) - 1; }
            var show = (Picture) null;
            if (type != 3) { // referencia nova: a anterior ja pode aparecer
                if (pending) show = next;
                if (past != null) free.accept(past);
                past = next; pending = true;
            } else if (past == null || next == null) continue;
            now = make.get();
            if (type != 3) next = now;
            var ref = type == 3 ? next : past;
            while (true) { int keep = pos, s = start(); if (s < 1 || s > 0xAF) { pos = s < 0 ? end : pos - 32; if (s < 0) pos = end; break; } slice(s, past, ref); if (pos < keep) break; }
            if (type == 3) return now;
            if (show != null) return show;
        }
    }

    private void sequence() {
        width = bits(12); height = bits(12); pos += 4 + 4 + 18 + 1 + 10 + 1;
        mbw = width + 15 >> 4; mbh = height + 15 >> 4; stride = mbw * 16; rows = mbh * 16;
        if (bits(1) == 1) for (int i = 0; i < 64; i++) intra[ZIG[i]] = bits(8); else System.arraycopy(INTRA, 0, intra, 0, 64);
        if (bits(1) == 1) for (int i = 0; i < 64; i++) inter[ZIG[i]] = bits(8); else Arrays.fill(inter, 16);
    }

    // ---- Fatias e macroblocos ------------------------------------------------------------------------------------------

    private void slice(int line, Picture fore, Picture back) {
        scale = bits(5); while (bits(1) == 1) pos += 8;
        int at = (line - 1) * mbw - 1; boolean first = true; over = false;
        still(); Arrays.fill(dc, 1024);
        while (!over && pos < end && peek(23) != 0) {
            int skip = 0, s;
            while ((s = code(STEP, 11)) == STUFF) { }
            while (s == JUMP) { skip += 33; s = code(STEP, 11); }
            if (over) return;
            skip += s;
            if (first) { at += skip; first = false; }
            else {
                if (skip > 1) { Arrays.fill(dc, 1024); if (type == 2) still(); }
                for (; skip > 1; skip--) { at++; if (at >= mbw * mbh) return; predict(at, type == 2 ? FORE : flags, fore, back); }
                at++;
            }
            if (at >= mbw * mbh || at < 0) return;
            int f = code(KIND[type], 6); if (over) return;
            if ((f & QUANT) != 0) scale = bits(5);
            if ((f & SELF) != 0) { still(); flags = 0; }
            else {
                Arrays.fill(dc, 1024);
                if ((f & FORE) != 0) { hf = move(hf, codeF); vf = move(vf, codeF); } else if (type == 2) hf = vf = 0;
                if ((f & BACK) != 0) { hb = move(hb, codeB); vb = move(vb, codeB); }
                flags = f & (FORE | BACK);
                predict(at, type == 2 ? FORE : flags, fore, back);
            }
            int cbp = (f & CODED) != 0 ? code(PATTERN, 9) : (f & SELF) != 0 ? 63 : 0;
            int mx = at % mbw, my = at / mbw;
            for (int i = 0; i < 6 && !over; i++) if ((cbp & 32 >> i) != 0) block(i, mx, my, (f & SELF) != 0);
        }
    }
    private void still() { hf = vf = hb = vb = 0; }

    private int move(int was, int size) {
        int m = code(MOVE, 10); if (m == 0) return was;
        boolean neg = bits(1) == 1; int d = m;
        if (size > 0) d = (m - 1 << size) + bits(size) + 1;
        if (neg) d = -d;
        int r = 16 << size; was += d; if (was >= r) was -= r << 1; else if (was < -r) was += r << 1;
        return was;
    }

    private void predict(int at, int f, Picture fore, Picture back) {
        int x = at % mbw * 16, y = at / mbw * 16; boolean both = (f & FORE) != 0 && (f & BACK) != 0;
        if ((f & FORE) != 0) mc(fore, x, y, fullF == 1 ? hf << 1 : hf, fullF == 1 ? vf << 1 : vf, false);
        if ((f & BACK) != 0) mc(back, x, y, fullB == 1 ? hb << 1 : hb, fullB == 1 ? vb << 1 : vb, both);
    }
    private void mc(Picture p, int x, int y, int h, int v, boolean mix) {
        if (p == null) return;
        copy(p.y, now.y, stride, rows, x, y, h, v, 16, mix);
        copy(p.cb, now.cb, stride / 2, rows / 2, x / 2, y / 2, h / 2, v / 2, 8, mix); copy(p.cr, now.cr, stride / 2, rows / 2, x / 2, y / 2, h / 2, v / 2, 8, mix);
    }
    private static void copy(byte[] s, byte[] d, int w, int rows, int x, int y, int h, int v, int n, boolean mix) {
        int sx = x + (h >> 1), sy = y + (v >> 1), a = sy * w + sx, o = y * w + x; boolean hh = (h & 1) == 1, vv = (v & 1) == 1;
        if (sx < 0 || sy < 0 || sx + n + (hh ? 1 : 0) > w || sy + n + (vv ? 1 : 0) > rows) return;
        if (!hh && !vv && !mix) { for (int j = 0; j < n; j++, a += w, o += w) System.arraycopy(s, a, d, o, n); return; }
        int r = hh ? 1 : 0, u = vv ? w : 0;
        for (int j = 0; j < n; j++, a += w, o += w) for (int i = 0; i < n; i++) {
            int k = a + i, q = hh && vv ? (s[k] & 255) + (s[k + 1] & 255) + (s[k + w] & 255) + (s[k + w + 1] & 255) + 2 >> 2 : hh || vv ? (s[k] & 255) + (s[k + r + u] & 255) + 1 >> 1 : s[k] & 255;
            d[o + i] = (byte) (mix ? (d[o + i] & 255) + q + 1 >> 1 : q);
        }
    }

    private void block(int i, int mx, int my, boolean self) {
        int n = 0; var b = block; var q = self ? intra : inter;
        if (self) {
            int k = i < 4 ? 0 : i - 3, size = i < 4 ? code(LUMA, 7) : code(CHROMA, 8);
            if (size > 0) { int d = bits(size); dc[k] += ((d & 1 << size - 1) != 0 ? d : d - (1 << size) + 1) << 3; }
            b[0] = dc[k]; n = 1;
        } else if (peek(1) == 1) { // primeiro valor 0/1 tem codigo curto
            pos++; int l = (3 * scale * q[0]) >> 4; l = (l & 1) == 0 && l > 0 ? l - 1 : l; b[0] = bits(1) == 1 ? -l : l; n = 1;
        }
        while (true) {
            int c = code(COEF, 16); if (over) { Arrays.fill(b, 0); return; }
            if (c == STOP) break;
            int run, l;
            if (c == ESCAPE) { run = bits(6); l = bits(8); if (l == 0) l = bits(8); else if (l == 128) l = bits(8) - 256; else if (l > 128) l -= 256; }
            else { run = c >> 6; l = c & 63; if (bits(1) == 1) l = -l; }
            n += run; if (n > 63) { over = true; Arrays.fill(b, 0); return; }
            int z = ZIG[n++], m = Math.abs(l), v = self ? m * scale * q[z] >> 3 : (2 * m + 1) * scale * q[z] >> 4;
            if ((v & 1) == 0 && v > 0) v--;
            if (v > 2047) v = 2047;
            b[z] = l < 0 ? -v : v;
        }
        byte[] d; int w, o;
        if (i < 4) { d = now.y; w = stride; o = (my * 16 + (i >> 1) * 8) * w + mx * 16 + (i & 1) * 8; } else { d = i == 4 ? now.cb : now.cr; w = stride / 2; o = my * 8 * w + mx * 8; }
        if (n == 1) { // so o nivel medio
            int v = b[0] + 4 >> 3; b[0] = 0;
            for (int y = 0; y < 8; y++, o += w) for (int x = 0; x < 8; x++) d[o + x] = clip(self ? v : (d[o + x] & 255) + v);
            return;
        }
        idct(b);
        for (int y = 0, k = 0; y < 8; y++, o += w) for (int x = 0; x < 8; x++, k++) { d[o + x] = clip(self ? b[k] : (d[o + x] & 255) + b[k]); b[k] = 0; }
    }
    private static byte clip(int v) { return (byte) (v < 0 ? 0 : Math.min(v, 255)); }

    private static final int W1 = 2841, W2 = 2676, W3 = 2408, W5 = 1609, W6 = 1108, W7 = 565;
    /** Transformada inversa inteira de Chen e Wang, a do decodificador de referencia. */
    private static void idct(int[] b) {
        for (int i = 0; i < 64; i += 8) {
            int x1 = b[i + 4] << 11, x2 = b[i + 6], x3 = b[i + 2], x4 = b[i + 1], x5 = b[i + 7], x6 = b[i + 5], x7 = b[i + 3];
            if ((x1 | x2 | x3 | x4 | x5 | x6 | x7) == 0) { Arrays.fill(b, i, i + 8, b[i] << 3); continue; }
            int x0 = (b[i] << 11) + 128, x8 = W7 * (x4 + x5);
            x4 = x8 + (W1 - W7) * x4; x5 = x8 - (W1 + W7) * x5; x8 = W3 * (x6 + x7); x6 = x8 - (W3 - W5) * x6; x7 = x8 - (W3 + W5) * x7;
            x8 = x0 + x1; x0 -= x1; x1 = W6 * (x3 + x2); x2 = x1 - (W2 + W6) * x2; x3 = x1 + (W2 - W6) * x3; x1 = x4 + x6; x4 -= x6; x6 = x5 + x7; x5 -= x7;
            x7 = x8 + x3; x8 -= x3; x3 = x0 + x2; x0 -= x2; x2 = 181 * (x4 + x5) + 128 >> 8; x4 = 181 * (x4 - x5) + 128 >> 8;
            b[i] = x7 + x1 >> 8; b[i + 1] = x3 + x2 >> 8; b[i + 2] = x0 + x4 >> 8; b[i + 3] = x8 + x6 >> 8; b[i + 4] = x8 - x6 >> 8; b[i + 5] = x0 - x4 >> 8; b[i + 6] = x3 - x2 >> 8; b[i + 7] = x7 - x1 >> 8;
        }
        for (int i = 0; i < 8; i++) {
            int x1 = b[i + 32] << 8, x2 = b[i + 48], x3 = b[i + 16], x4 = b[i + 8], x5 = b[i + 56], x6 = b[i + 40], x7 = b[i + 24], x0 = (b[i] << 8) + 8192, x8 = W7 * (x4 + x5) + 4;
            x4 = x8 + (W1 - W7) * x4 >> 3; x5 = x8 - (W1 + W7) * x5 >> 3; x8 = W3 * (x6 + x7) + 4; x6 = x8 - (W3 - W5) * x6 >> 3; x7 = x8 - (W3 + W5) * x7 >> 3;
            x8 = x0 + x1; x0 -= x1; x1 = W6 * (x3 + x2) + 4; x2 = x1 - (W2 + W6) * x2 >> 3; x3 = x1 + (W2 - W6) * x3 >> 3; x1 = x4 + x6; x4 -= x6; x6 = x5 + x7; x5 -= x7;
            x7 = x8 + x3; x8 -= x3; x3 = x0 + x2; x0 -= x2; x2 = 181 * (x4 + x5) + 128 >> 8; x4 = 181 * (x4 - x5) + 128 >> 8;
            b[i] = x7 + x1 >> 14; b[i + 8] = x3 + x2 >> 14; b[i + 16] = x0 + x4 >> 14; b[i + 24] = x8 + x6 >> 14; b[i + 32] = x8 - x6 >> 14; b[i + 40] = x0 - x4 >> 14; b[i + 48] = x3 - x2 >> 14; b[i + 56] = x7 - x1 >> 14;
        }
    }
}
