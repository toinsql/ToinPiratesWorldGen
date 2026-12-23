package com.com.toin.tpirateswg.tpirateswg;

import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import io.redspace.ironsspellbooks.api.spells.ISpellContainer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

/** Melodias do Tunes 'n Tomes no violao. So e carregada com os dois mods presentes. */
final class FbMelody {
    private static final String[] SONGS = {"rhapsody", "chord_blast", "hymn_of_hope", "sonata"};

    private FbMelody() {}

    static void tune(ServerPlayer p, ItemStack s) {
        if (!FbPerson.is(p, FbPerson.Role.BARDO)) { if (ISpellContainer.isSpellContainer(s)) ISpellContainer.remove(s); return; }
        int title = FbPerson.of(p).title().ordinal(), count = Math.min(SONGS.length, 2 + title / 2), level = 1 + title;
        if (ISpellContainer.isSpellContainer(s)) {
            var now = ISpellContainer.get(s);
            if (now.getActiveSpellCount() == count && now.getSpellAtIndex(0).getLevel() == Math.min(level, now.getSpellAtIndex(0).getSpell().getMaxLevel())) return;
        }
        var box = ISpellContainer.create(count, true, false).mutableCopy();
        for (int i = 0; i < count; i++) {
            var spell = SpellRegistry.getSpell(ResourceLocation.fromNamespaceAndPath("tunes_n_tomes", SONGS[i]));
            if (spell != null && spell != SpellRegistry.none()) box.addSpell(spell, Math.min(level, spell.getMaxLevel()), true);
        }
        ISpellContainer.set(s, box.toImmutable());
    }
}
