package com.gmodvr.flat;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import org.json.JSONArray;

/* JADX INFO: loaded from: classes.dex */
final class ModFilter {
    static final ModFilter ALL = new ModFilter("");
    private final String query;
    private final String[] terms;

    public ModFilter(String str) {
        String strTrim = str == null ? "" : str.trim();
        this.query = strTrim;
        String strItemId = WorkshopLinks.itemId(strTrim);
        String strNormalize = normalize(strItemId != null ? strItemId : strTrim);
        this.terms = strNormalize.isEmpty() ? new String[0] : strNormalize.split(" ");
    }

    public String query() {
        return this.query;
    }

    public boolean active() {
        return this.terms.length > 0;
    }

    public static String normalize(String str) {
        if (str == null) {
            return "";
        }
        return Normalizer.normalize(str, Normalizer.Form.NFD).replaceAll("\\p{M}+", "").toLowerCase(Locale.ROOT).replaceAll("\\s+", " ").trim();
    }

    public boolean matches(List<String> list) {
        if (!active()) {
            return true;
        }
        ArrayList arrayList = new ArrayList(list.size());
        for (String str : list) {
            if (str != null && !str.isEmpty()) {
                arrayList.add(normalize(str));
            }
        }
        for (String str2 : this.terms) {
            Iterator it = arrayList.iterator();
            while (it.hasNext()) {
                if (((String) it.next()).contains(str2)) {
                }
            }
            return false;
        }
        return true;
    }

    public boolean matches(GmodAddons.Addon addon) {
        if (!active()) {
            return true;
        }
        ArrayList arrayList = new ArrayList();
        arrayList.add(addon.title());
        arrayList.add(addon.id);
        arrayList.add(AddonIconSource.workshopId(addon));
        arrayList.add(addon.author());
        arrayList.add(AddonIconSource.typeName(addon.meta));
        JSONArray jSONArrayOptJSONArray = addon.meta.optJSONArray("tags");
        if (jSONArrayOptJSONArray != null) {
            for (int i = 0; i < jSONArrayOptJSONArray.length(); i++) {
                arrayList.add(jSONArrayOptJSONArray.optString(i, ""));
            }
        }
        return matches(arrayList);
    }

    public boolean matches(GmodAddons.Group group) {
        return !active() || matches(Arrays.asList(group.name(), group.id));
    }

    public boolean matches(ModManager.ModEntry modEntry) {
        String str;
        if (!active()) {
            return true;
        }
        ModManager.Kind kind = modEntry.kind;
        if (kind == ModManager.Kind.FOLDER) {
            str = "Folder";
        } else {
            str = kind == ModManager.Kind.VPK ? "VPK" : "Mixed";
        }
        return matches(Arrays.asList(modEntry.name, str));
    }

    public List<GmodAddons.Addon> addons(List<GmodAddons.Addon> list) {
        if (!active()) {
            return list;
        }
        ArrayList arrayList = new ArrayList();
        for (GmodAddons.Addon addon : list) {
            if (matches(addon)) {
                arrayList.add(addon);
            }
        }
        return arrayList;
    }

    public List<ModManager.ModEntry> mods(List<ModManager.ModEntry> list) {
        if (!active()) {
            return list;
        }
        ArrayList arrayList = new ArrayList();
        for (ModManager.ModEntry modEntry : list) {
            if (matches(modEntry)) {
                arrayList.add(modEntry);
            }
        }
        return arrayList;
    }

    public List<GmodAddons.Addon> members(GmodAddons.Group group) {
        if (!active() || matches(group)) {
            return group.addons;
        }
        List<GmodAddons.Addon> listAddons = addons(group.addons);
        return listAddons.isEmpty() ? Collections.emptyList() : listAddons;
    }

    public boolean opensForMembers(GmodAddons.Group group) {
        return (!active() || matches(group) || members(group).isEmpty()) ? false : true;
    }

    public static String addonKey(GmodAddons.Addon addon) {
        StringBuilder sb = new StringBuilder();
        sb.append(addon.local() ? "local/" : "addon/");
        sb.append(addon.id);
        return sb.toString();
    }

    public static String modKey(ModManager.GameSection gameSection, ModManager.ModEntry modEntry) {
        return "mod/" + gameSection.profile.id + "/" + modEntry.name;
    }

    public Shown shown(List<GmodAddons.Addon> list, List<GmodAddons.Addon> list2, List<ModManager.GameSection> list3) {
        return new Shown(list, list2, list3);
    }

    public static final class Shown {
        final int count;
        private final ModFilter filter;
        final List<GmodAddons.Group> groups;
        final Set<String> keys;
        final List<GmodAddons.Addon> local;
        final List<ModManager.GameSection> sections;
        final ModToggleAll toggleAll;
        final int total;
        final List<GmodAddons.Addon> ungrouped;

        private Shown(ModFilter modFilter, List<GmodAddons.Addon> list, List<GmodAddons.Addon> list2, List<ModManager.GameSection> list3) {
            this.groups = new ArrayList();
            this.sections = new ArrayList();
            this.keys = new LinkedHashSet();
            this.filter = modFilter;
            LinkedHashSet linkedHashSet = new LinkedHashSet();
            for (GmodAddons.Group group : GmodAddons.groups(list)) {
                List<GmodAddons.Addon> listMembers = modFilter.members(group);
                if (!listMembers.isEmpty()) {
                    this.groups.add(group);
                    linkedHashSet.addAll(listMembers);
                }
            }
            List<GmodAddons.Addon> listAddons = modFilter.addons(GmodAddons.ungrouped(list));
            this.ungrouped = listAddons;
            linkedHashSet.addAll(listAddons);
            List<GmodAddons.Addon> listAddons2 = modFilter.addons(list2);
            this.local = listAddons2;
            int size = linkedHashSet.size() + listAddons2.size();
            int size2 = list.size() + list2.size();
            for (ModManager.GameSection gameSection : list3) {
                List<ModManager.ModEntry> listMods = modFilter.mods(gameSection.mods);
                size2 += gameSection.mods.size();
                size += listMods.size();
                if (!listMods.isEmpty()) {
                    this.sections.add(listMods != gameSection.mods ? new ModManager.GameSection(gameSection.profile, gameSection.mountedRoots, listMods) : gameSection);
                }
            }
            this.count = size;
            this.total = size2;
            Collection collection = modFilter.active() ? linkedHashSet : list;
            list3 = modFilter.active() ? this.sections : list3;
            Iterator it = collection.iterator();
            while (it.hasNext()) {
                this.keys.add(ModFilter.addonKey((GmodAddons.Addon) it.next()));
            }
            for (GmodAddons.Addon addon : modFilter.active() ? this.local : list2) {
                if (!addon.builtin) {
                    this.keys.add(ModFilter.addonKey(addon));
                }
            }
            for (ModManager.GameSection gameSection2 : list3) {
                Iterator<ModManager.ModEntry> it2 = gameSection2.mods.iterator();
                while (it2.hasNext()) {
                    this.keys.add(ModFilter.modKey(gameSection2, it2.next()));
                }
            }
            this.toggleAll = new ModToggleAll(list3, new ArrayList(collection), modFilter.active() ? this.local : list2);
        }

        public List<GmodAddons.Addon> members(GmodAddons.Group group) {
            return this.filter.members(group);
        }
    }
}
