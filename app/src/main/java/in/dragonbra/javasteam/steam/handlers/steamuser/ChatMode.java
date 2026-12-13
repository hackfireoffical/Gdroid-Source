package in.dragonbra.javasteam.steam.handlers.steamuser;

import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;

/* JADX INFO: compiled from: ChatMode.kt */
/* JADX INFO: loaded from: classes2.dex */
public enum ChatMode {
    DEFAULT(0),
    NEW_STEAM_CHAT(2);

    private static final /* synthetic */ EnumEntries $ENTRIES = EnumEntriesKt.enumEntries(values());
    private final int mode;

    public static EnumEntries<ChatMode> getEntries() {
        return $ENTRIES;
    }

    ChatMode(int i) {
        this.mode = i;
    }

    public final int getMode() {
        return this.mode;
    }
}
