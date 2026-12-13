package com.gmodvr.flat;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
final class ModToggleAll {
    final boolean enable;
    private final List<ModManager.ModEntry> mods = new ArrayList();
    private final List<GmodAddons.Addon> addons = new ArrayList();

    public ModToggleAll(List<ModManager.GameSection> list, List<GmodAddons.Addon> list2, List<GmodAddons.Addon> list3) {
        Iterator<ModManager.GameSection> it = list.iterator();
        boolean z = false;
        while (it.hasNext()) {
            for (ModManager.ModEntry modEntry : it.next().mods) {
                if (!modEntry.conflict) {
                    this.mods.add(modEntry);
                    if (!modEntry.enabled || modEntry.mixed) {
                        z = true;
                    }
                }
            }
        }
        Iterator it2 = Arrays.asList(list2, list3).iterator();
        while (it2.hasNext()) {
            for (GmodAddons.Addon addon : (List) it2.next()) {
                if (!addon.builtin && !addon.conflict && !addon.serverCache) {
                    this.addons.add(addon);
                    if (!addon.enabled) {
                        z = true;
                    }
                }
            }
        }
        this.enable = z;
    }

    public int count() {
        return this.mods.size() + this.addons.size();
    }

    public void apply(File file, File file2) throws IOException {
        new ModBatch(this.mods, this.addons).setEnabled(file, file2, this.enable);
    }
}
