package com.gmodvr.flat;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

/* JADX INFO: loaded from: classes.dex */
final class WorkshopDependencies {
    private WorkshopDependencies() {
    }

    public static String warning(WorkshopQueue workshopQueue, File file, File file2) throws IOException {
        String string;
        if (workshopQueue.collection || (workshopQueue.entries.size() < 2 && !workshopQueue.truncated)) {
            return "";
        }
        HashMap map = new HashMap();
        for (GmodAddons.Addon addon : GmodAddons.listAll(file)) {
            Iterator<String> it = GmodAddons.mountKeys(addon).iterator();
            while (it.hasNext()) {
                map.putIfAbsent(it.next(), addon);
            }
        }
        Map<String, Boolean> mapMountChoices = mountChoices(file, file2);
        ArrayList arrayList = new ArrayList();
        ArrayList arrayList2 = new ArrayList();
        for (WorkshopQueue.Entry entry : workshopQueue.entries) {
            if (entry.id != workshopQueue.rootId && workshopQueue.inScope(entry)) {
                String unsignedString = Long.toUnsignedString(entry.id);
                String str = entry.name() + " (" + unsignedString + ")";
                GmodAddons.Addon addon2 = (GmodAddons.Addon) map.get(unsignedString);
                if (addon2 == null && workshopQueue.leftOut(entry)) {
                    arrayList2.add(str);
                } else if (addon2 == null) {
                    String str2 = entry.downloadable() ? entry.status == WorkshopQueue.Status.FAILED ? entry.error : "" : entry.note;
                    StringBuilder sb = new StringBuilder();
                    sb.append(str);
                    sb.append(" is not installed");
                    sb.append(str2.isEmpty() ? "" : ": " + str2);
                    sb.append(". Download or retry this required addon in Workshop.");
                    arrayList.add(sb.toString());
                } else if (addon2.conflict) {
                    arrayList.add(str + " has conflicting enabled and disabled copies. Resolve the duplicate in Mods.");
                } else {
                    boolean z = addon2.enabled;
                    if (!z && addon2.kind == GmodAddons.Kind.LOCAL_GMA) {
                        arrayList.add(str + " is disabled. Enable it in Mods.");
                    } else if (!mapMountChoices.getOrDefault(unsignedString, Boolean.valueOf(z)).booleanValue()) {
                        StringBuilder sb2 = new StringBuilder();
                        sb2.append(str);
                        sb2.append(mapMountChoices.containsKey(unsignedString) ? " is disabled in the game's Addons menu. Enable it there." : " is disabled. Enable it in Mods.");
                        arrayList.add(sb2.toString());
                    }
                }
            }
        }
        if (workshopQueue.truncated) {
            arrayList.add("Some required addons could not be checked. Review this item's required addons in Workshop.");
        }
        if (arrayList2.isEmpty()) {
            string = "";
        } else {
            StringBuilder sb3 = new StringBuilder();
            sb3.append("Required addons you left out: ");
            sb3.append(String.join(", ", arrayList2));
            sb3.append(". ");
            sb3.append(workshopQueue.name());
            sb3.append(" may not work fully without ");
            sb3.append(arrayList2.size() == 1 ? "it." : "them.");
            string = sb3.toString();
        }
        if (arrayList.isEmpty()) {
            return string;
        }
        StringBuilder sb4 = new StringBuilder();
        sb4.append("Required addons need attention before using ");
        sb4.append(workshopQueue.name());
        sb4.append(":\n");
        sb4.append(String.join("\n", arrayList));
        sb4.append(string.isEmpty() ? "" : "\n" + string);
        return sb4.toString();
    }

    private static Map<String, Boolean> mountChoices(File file, File file2) throws IOException {
        int i;
        File file3 = file2 == null ? null : new File(file2, "data/gmodvr_addon_mount.txt");
        if (file3 == null || !file3.isFile()) {
            file3 = new File(new File(file, "garrysmod"), "data/gmodvr_addon_mount.txt");
        }
        HashMap map = new HashMap();
        if (!file3.isFile()) {
            return map;
        }
        if (file3.length() > 8388608) {
            throw new IOException("Required addon mount choices could not be checked: the saved choices file is too large.");
        }
        for (String str : new String(Files.readAllBytes(file3.toPath()), StandardCharsets.UTF_8).split("[\\r\\n]")) {
            int iMax = Math.max(str.lastIndexOf(32), str.lastIndexOf(9));
            if (iMax >= 0 && (i = iMax + 1) < str.length()) {
                String strReplaceAll = str.substring(0, iMax).replaceAll("\\s+$", "");
                if (strReplaceAll.matches("[0-9]{1,20}")) {
                    map.put(strReplaceAll, Boolean.valueOf(str.charAt(i) != '0'));
                }
            }
        }
        return map;
    }
}
