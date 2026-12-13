package com.gmodvr.flat;

import java.net.URI;

/* JADX INFO: loaded from: classes.dex */
final class WorkshopLinks {
    public static String home() {
        return "https://steamcommunity.com/workshop/browse/?appid=4000";
    }

    public static boolean communityPage(String str) {
        if (str == null) {
            return false;
        }
        try {
            URI uriCreate = URI.create(str);
            if ("https".equalsIgnoreCase(uriCreate.getScheme()) && "steamcommunity.com".equalsIgnoreCase(uriCreate.getHost()) && uriCreate.getUserInfo() == null) {
                return uriCreate.getPort() == -1 || uriCreate.getPort() == 443;
            }
            return false;
        } catch (IllegalArgumentException unused) {
            return false;
        }
    }

    public static String itemId(String str) {
        if (!communityPage(str)) {
            return null;
        }
        URI uriCreate = URI.create(str);
        String rawPath = uriCreate.getRawPath();
        if ((!"/sharedfiles/filedetails/".equals(rawPath) && !"/sharedfiles/filedetails".equals(rawPath) && !"/workshop/filedetails/".equals(rawPath) && !"/workshop/filedetails".equals(rawPath)) || uriCreate.getRawQuery() == null) {
            return null;
        }
        String strSubstring = null;
        for (String str2 : uriCreate.getRawQuery().split("&")) {
            if (str2.startsWith("id=")) {
                if (strSubstring != null) {
                    return null;
                }
                strSubstring = str2.substring(3);
            }
        }
        if (strSubstring != null && strSubstring.matches("[0-9]{1,20}")) {
            try {
                return Long.toUnsignedString(SteamFiles.workshopId(strSubstring));
            } catch (IllegalArgumentException unused) {
            }
        }
        return null;
    }

    public static String itemPage(String str) {
        String strItemId = itemId(str);
        if (strItemId != null) {
            return "https://steamcommunity.com/sharedfiles/filedetails/?id=" + strItemId;
        }
        if (str == null || !str.trim().matches("[0-9]{1,20}")) {
            return home();
        }
        try {
            return "https://steamcommunity.com/sharedfiles/filedetails/?id=" + Long.toUnsignedString(SteamFiles.workshopId(str));
        } catch (IllegalArgumentException unused) {
            return home();
        }
    }
}
