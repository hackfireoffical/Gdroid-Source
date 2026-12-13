package com.gmodvr.flat;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
final class ModBatch {
    private final List<GmodAddons.Addon> addons;
    private final List<ModManager.ModEntry> mods;

    public interface Step<T> {
        void run(T t) throws Exception;
    }

    public ModBatch(Collection<ModManager.ModEntry> collection, Collection<GmodAddons.Addon> collection2) {
        ArrayList arrayList = new ArrayList();
        this.mods = arrayList;
        this.addons = new ArrayList();
        arrayList.addAll(collection);
        for (GmodAddons.Addon addon : collection2) {
            if (!addon.builtin && !addon.serverCache) {
                this.addons.add(addon);
            }
        }
    }

    public int count() {
        return this.mods.size() + this.addons.size();
    }

    public long addonBytes() {
        Iterator<GmodAddons.Addon> it = this.addons.iterator();
        long jMax = 0;
        while (it.hasNext()) {
            jMax += Math.max(0L, it.next().size);
        }
        return jMax;
    }

    public int permanent() {
        int size = this.mods.size();
        Iterator<GmodAddons.Addon> it = this.addons.iterator();
        while (it.hasNext()) {
            if (it.next().local()) {
                size++;
            }
        }
        return size;
    }

    public int shared() {
        int i = 0;
        for (GmodAddons.Addon addon : this.addons) {
            if (!addon.local() && GmodAddons.mergeCollections(addon.meta.optJSONArray("collections"), null).length() > 1) {
                i++;
            }
        }
        return i;
    }

    public void setEnabled(final File file, final File file2, final boolean z) throws IOException {
        run("updated", new Step() { // from class: com.gmodvr.flat.ModBatch$$ExternalSyntheticLambda2
            @Override // com.gmodvr.flat.ModBatch.Step
            public final void run(Object obj) throws Throwable {
                ModManager.setEnabled((ModManager.ModEntry) obj, z);
            }
        }, new Step() { // from class: com.gmodvr.flat.ModBatch$$ExternalSyntheticLambda3
            @Override // com.gmodvr.flat.ModBatch.Step
            public final void run(Object obj) throws IOException {
                GmodAddons.setEnabled(file, file2, (GmodAddons.Addon) obj, z);
            }
        });
    }

    public void delete(final File file, final File file2) throws IOException {
        run("deleted", new Step() { // from class: com.gmodvr.flat.ModBatch$$ExternalSyntheticLambda0
            @Override // com.gmodvr.flat.ModBatch.Step
            public final void run(Object obj) throws IOException {
                ModManager.remove((ModManager.ModEntry) obj);
            }
        }, new Step() { // from class: com.gmodvr.flat.ModBatch$$ExternalSyntheticLambda1
            @Override // com.gmodvr.flat.ModBatch.Step
            public final void run(Object obj) throws Exception {
                GmodAddons.remove(file, file2, (GmodAddons.Addon) obj);
            }
        });
    }

    private void run(String str, Step<ModManager.ModEntry> step, Step<GmodAddons.Addon> step2) throws IOException {
        ArrayList arrayList = new ArrayList();
        for (ModManager.ModEntry modEntry : this.mods) {
            try {
                step.run(modEntry);
            } catch (Exception e) {
                arrayList.add(modEntry.name + ": " + e.getMessage());
            }
        }
        for (GmodAddons.Addon addon : this.addons) {
            try {
                step2.run(addon);
            } catch (Exception e2) {
                arrayList.add(addon.title() + ": " + e2.getMessage());
            }
        }
        if (arrayList.isEmpty()) {
            return;
        }
        StringBuilder sb = new StringBuilder();
        sb.append(count() - arrayList.size());
        sb.append(" of ");
        sb.append(count());
        sb.append(" mods ");
        sb.append(str);
        sb.append("; ");
        sb.append(arrayList.size());
        sb.append(" failed (");
        sb.append(String.join("; ", arrayList.subList(0, Math.min(3, arrayList.size()))));
        sb.append(arrayList.size() > 3 ? "; …" : "");
        sb.append(")");
        throw new IOException(sb.toString());
    }
}
