package com.com.toin.tpirateswg.tpirateswg;

import java.io.DataInput;
import java.io.DataInputStream;
import java.io.DataOutput;
import java.io.IOException;
import java.io.InputStream;
import java.util.function.UnaryOperator;
import java.util.zip.GZIPInputStream;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.TagTypes;
import net.minecraft.util.FastBufferedInputStream;

/** Le os arquivos de estrutura sem criar uma ficha por bloco. Os castelos de um milhao de blocos dos mods gastavam 700 MB por alguns segundos so de o jogador chegar perto. */
public final class FbTemplates {
    private FbTemplates() {}

    /** O mesmo que NbtIo.readCompressed, com a lista de blocos compacta. */
    public static CompoundTag read(InputStream zipped, NbtAccounter all) throws IOException {
        try (var in = new DataInputStream(new FastBufferedInputStream(new GZIPInputStream(zipped)))) {
            if (in.readByte() != Tag.TAG_COMPOUND) throw new IOException("Root tag must be a named compound tag");
            in.skipBytes(in.readUnsignedShort());
            var root = new CompoundTag();
            for (byte type; (type = in.readByte()) != Tag.TAG_END; ) {
                var key = in.readUTF();
                if (type != Tag.TAG_LIST || !key.equals("blocks")) { root.put(key, TagTypes.getType(type).load(in, all)); continue; }
                byte of = in.readByte();
                int count = in.readInt();
                if (of == Tag.TAG_COMPOUND) root.put(key, Blocks.read(in, count, all));
                else {
                    if (of == Tag.TAG_END && count > 0) throw new IOException("Missing type on ListTag");
                    var list = new ListTag();
                    for (int i = 0; i < count; i++) list.add(TagTypes.getType(of).load(in, all));
                    root.put(key, list);
                }
            }
            return root;
        }
    }

    /** Uma versao antiga so muda a paleta, os moveis com dados e os bichos: os blocos simples passam por fora da conversao. */
    public static CompoundTag convert(CompoundTag tag, int version, UnaryOperator<CompoundTag> mojang) {
        boolean old = version < net.minecraft.SharedConstants.getCurrentVersion().getDataVersion().getVersion();
        UnaryOperator<CompoundTag> fixer = old ? t -> FbConverted.of(t, mojang) : mojang;
        if (!(tag.get("blocks") instanceof Blocks blocks)) return fixer.apply(tag);
        tag.put("blocks", blocks.special());
        var out = fixer.apply(tag);
        if (!blocks.restore(out.getList("blocks", Tag.TAG_COMPOUND))) throw new IllegalStateException("Conversao mudou a quantidade de blocos");
        out.put("blocks", blocks);
        return out;
    }

    /** Lista so de leitura: posicao e estado em numeros; ficha inteira apenas para quem tem dados proprios. */
    static final class Blocks extends ListTag {
        private static final int WIDE = 1 << 10;
        private final int[] pos, state;
        private final CompoundTag[] full;
        private final int specials;

        private Blocks(int[] pos, int[] state, CompoundTag[] full, int specials) { super(0); this.pos = pos; this.state = state; this.full = full; this.specials = specials; }

        static Blocks read(DataInput in, int count, NbtAccounter all) throws IOException {
            int size = Math.max(0, count), specials = 0;
            var pos = new int[size]; var state = new int[size];
            CompoundTag[] full = null;
            for (int i = 0; i < size; i++) {
                CompoundTag other = null;
                int at = -1, what = 0;
                boolean hasState = false;
                for (byte type; (type = in.readByte()) != Tag.TAG_END; ) {
                    var key = in.readUTF();
                    if (type == Tag.TAG_INT && key.equals("state")) { what = in.readInt(); hasState = true; continue; }
                    Tag value;
                    if (type == Tag.TAG_LIST && key.equals("pos")) {
                        byte of = in.readByte();
                        int n = in.readInt();
                        if (of == Tag.TAG_INT && n == 3) {
                            int x = in.readInt(), y = in.readInt(), z = in.readInt();
                            if (x >= 0 && y >= 0 && z >= 0 && x < WIDE && y < WIDE && z < WIDE) { at = x | y << 10 | z << 20; continue; }
                            value = place(x, y, z);
                        } else {
                            var list = new ListTag();
                            for (int j = 0; j < n; j++) list.add(TagTypes.getType(of).load(in, all));
                            value = list;
                        }
                    } else value = TagTypes.getType(type).load(in, all);
                    if (other == null) other = new CompoundTag();
                    other.put(key, value);
                }
                if (other == null && at >= 0 && hasState) { pos[i] = at; state[i] = what; continue; }
                if (other == null) other = new CompoundTag();
                if (at >= 0) other.put("pos", place(at & WIDE - 1, at >> 10 & WIDE - 1, at >> 20));
                if (hasState) other.putInt("state", what);
                if (full == null) full = new CompoundTag[size];
                full[i] = other; specials++;
            }
            return new Blocks(pos, state, full, specials);
        }

        private static ListTag place(int x, int y, int z) {
            var list = new ListTag(3);
            list.add(IntTag.valueOf(x)); list.add(IntTag.valueOf(y)); list.add(IntTag.valueOf(z));
            return list;
        }

        ListTag special() {
            var list = new ListTag(specials);
            if (full != null) for (var t : full) if (t != null) list.add(t);
            return list;
        }

        boolean restore(ListTag fixed) {
            if (fixed.size() != specials) return false;
            if (full != null) for (int i = 0, n = 0; i < full.length; i++) if (full[i] != null) full[i] = fixed.getCompound(n++);
            return true;
        }

        private ListTag plain() { var list = new ListTag(size()); for (int i = 0; i < size(); i++) list.add(getCompound(i)); return list; }

        @Override public CompoundTag getCompound(int i) {
            if (i < 0 || i >= state.length) return new CompoundTag();
            if (full != null && full[i] != null) return full[i];
            var t = new CompoundTag();
            t.put("pos", place(pos[i] & WIDE - 1, pos[i] >> 10 & WIDE - 1, pos[i] >> 20));
            t.putInt("state", state[i]);
            return t;
        }

        @Override public Tag get(int i) { java.util.Objects.checkIndex(i, state.length); return getCompound(i); }
        @Override public int size() { return state.length; }
        @Override public boolean isEmpty() { return state.length == 0; }
        @Override public byte getElementType() { return isEmpty() ? Tag.TAG_END : Tag.TAG_COMPOUND; }
        @Override public ListTag copy() { return plain().copy(); }
        @Override public void write(DataOutput out) throws IOException { plain().write(out); }
        @Override public int sizeInBytes() { return plain().sizeInBytes(); }
        @Override public boolean equals(Object o) { return o == this || plain().equals(o instanceof Blocks b ? b.plain() : o); }
        @Override public int hashCode() { return plain().hashCode(); }
        @Override public net.minecraft.nbt.StreamTagVisitor.ValueResult accept(net.minecraft.nbt.StreamTagVisitor v) { return plain().accept(v); }
        @Override public Tag set(int i, Tag t) { throw new UnsupportedOperationException(); }
        @Override public void add(int i, Tag t) { throw new UnsupportedOperationException(); }
        @Override public Tag remove(int i) { throw new UnsupportedOperationException(); }
        @Override public boolean setTag(int i, Tag t) { return false; }
        @Override public boolean addTag(int i, Tag t) { return false; }
        @Override public void clear() { throw new UnsupportedOperationException(); }
    }
}
