package io.ktor.network.selector;

import java.util.ArrayList;
import java.util.Iterator;
import kotlin.collections.CollectionsKt__IterablesKt;
import kotlin.collections.CollectionsKt___CollectionsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.internal.DefaultConstructorMarker;

/* JADX INFO: compiled from: SelectorManager.kt */
/* JADX INFO: loaded from: classes2.dex */
public enum SelectInterest {
    READ(1),
    WRITE(4),
    ACCEPT(16),
    CONNECT(8);

    private static final int[] flags;
    private static final int size;
    private final int flag;
    private static final /* synthetic */ EnumEntries $ENTRIES = EnumEntriesKt.enumEntries(values());
    public static final Companion Companion = new Companion(null);
    private static final SelectInterest[] AllInterests = (SelectInterest[]) getEntries().toArray(new SelectInterest[0]);

    public static EnumEntries<SelectInterest> getEntries() {
        return $ENTRIES;
    }

    SelectInterest(int i) {
        this.flag = i;
    }

    public final int getFlag() {
        return this.flag;
    }

    static {
        EnumEntries<SelectInterest> entries = getEntries();
        ArrayList arrayList = new ArrayList(CollectionsKt__IterablesKt.collectionSizeOrDefault(entries, 10));
        Iterator<SelectInterest> it = entries.iterator();
        while (it.hasNext()) {
            arrayList.add(Integer.valueOf(it.next().flag));
        }
        flags = CollectionsKt___CollectionsKt.toIntArray(arrayList);
        size = getEntries().size();
    }

    /* JADX INFO: compiled from: SelectorManager.kt */
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        public Companion() {
        }

        public final SelectInterest[] getAllInterests() {
            return SelectInterest.AllInterests;
        }

        public final int[] getFlags() {
            return SelectInterest.flags;
        }
    }
}
