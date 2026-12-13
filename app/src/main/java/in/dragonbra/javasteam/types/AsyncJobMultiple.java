package in.dragonbra.javasteam.types;

import in.dragonbra.javasteam.protobufs.steamclient.Enums;
import in.dragonbra.javasteam.steam.steamclient.AsyncJobFailedException;
import in.dragonbra.javasteam.steam.steamclient.SteamClient;
import in.dragonbra.javasteam.steam.steamclient.callbackmgr.CallbackMsg;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CancellationException;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import kotlin.ResultKt;
import kotlin.collections.CollectionsKt__CollectionsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt__IntrinsicsKt;
import kotlin.coroutines.jvm.internal.ContinuationImpl;
import kotlin.coroutines.jvm.internal.DebugMetadata;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlinx.coroutines.future.FutureKt;

/* JADX INFO: compiled from: AsyncJobMultiple.kt */
/* JADX INFO: loaded from: classes2.dex */
public final class AsyncJobMultiple<T extends CallbackMsg> extends AsyncJob {
    private final Function1<T, Boolean> finishCondition;
    private final CompletableFuture<ResultSet<T>> future;
    private final List<T> results;

    /* JADX INFO: renamed from: in.dragonbra.javasteam.types.AsyncJobMultiple$await$1, reason: invalid class name */
    /* JADX INFO: compiled from: AsyncJobMultiple.kt */
    @DebugMetadata(c = "in.dragonbra.javasteam.types.AsyncJobMultiple", f = "AsyncJobMultiple.kt", l = {40}, m = "await", v = 1)
    public static final class AnonymousClass1 extends ContinuationImpl {
        int label;
        /* synthetic */ Object result;
        final /* synthetic */ AsyncJobMultiple<T> this$0;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public AnonymousClass1(AsyncJobMultiple<T> asyncJobMultiple, Continuation<? super AnonymousClass1> continuation) {
            super(continuation);
            this.this$0 = asyncJobMultiple;
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Object invokeSuspend(Object obj) {
            this.result = obj;
            this.label |= Enums.EProtoAppType.k_EAppTypeDepotOnly_VALUE;
            return this.this$0.await(this);
        }
    }

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    /* JADX WARN: Multi-variable type inference failed */
    public AsyncJobMultiple(SteamClient client, JobID jobId, Function1<? super T, Boolean> finishCondition) {
        super(client, jobId);
        Intrinsics.checkNotNullParameter(client, "client");
        Intrinsics.checkNotNullParameter(jobId, "jobId");
        Intrinsics.checkNotNullParameter(finishCondition, "finishCondition");
        this.finishCondition = finishCondition;
        this.future = new CompletableFuture<>();
        this.results = new ArrayList();
        registerJob(client);
    }

    /* JADX INFO: compiled from: AsyncJobMultiple.kt */
    public static final class ResultSet<T extends CallbackMsg> {
        private boolean complete;
        private boolean failed;
        private List<? extends T> results;

        public ResultSet() {
            this(false, false, null, 7, null);
        }

        public ResultSet(boolean z, boolean z2, List<? extends T> results) {
            Intrinsics.checkNotNullParameter(results, "results");
            this.complete = z;
            this.failed = z2;
            this.results = results;
        }

        public final boolean getComplete() {
            return this.complete;
        }

        public final void setComplete(boolean z) {
            this.complete = z;
        }

        public final boolean getFailed() {
            return this.failed;
        }

        public final void setFailed(boolean z) {
            this.failed = z;
        }

        public /* synthetic */ ResultSet(boolean z, boolean z2, List list, int i, DefaultConstructorMarker defaultConstructorMarker) {
            this((i & 1) != 0 ? false : z, (i & 2) != 0 ? false : z2, (i & 4) != 0 ? CollectionsKt__CollectionsKt.emptyList() : list);
        }

        public final List<T> getResults() {
            return this.results;
        }

        public final void setResults(List<? extends T> list) {
            Intrinsics.checkNotNullParameter(list, "<set-?>");
            this.results = list;
        }
    }

    public final CompletableFuture<ResultSet<T>> toDeferred() {
        return toFuture();
    }

    public final CompletableFuture<ResultSet<T>> toFuture() {
        return this.future;
    }

    /* JADX WARN: Code duplicated, block: B:7:0x0013  */
    public final Object await(Continuation<? super ResultSet<T>> continuation) throws Throwable {
        AnonymousClass1 anonymousClass1;
        if (continuation instanceof AnonymousClass1) {
            anonymousClass1 = (AnonymousClass1) continuation;
            int i = anonymousClass1.label;
            if ((i & Enums.EProtoAppType.k_EAppTypeDepotOnly_VALUE) != 0) {
                anonymousClass1.label = i - Enums.EProtoAppType.k_EAppTypeDepotOnly_VALUE;
            } else {
                anonymousClass1 = new AnonymousClass1(this, continuation);
            }
        } else {
            anonymousClass1 = new AnonymousClass1(this, continuation);
        }
        Object objAwait = anonymousClass1.result;
        Object coroutine_suspended = IntrinsicsKt__IntrinsicsKt.getCOROUTINE_SUSPENDED();
        int i2 = anonymousClass1.label;
        if (i2 == 0) {
            ResultKt.throwOnFailure(objAwait);
            CompletableFuture<ResultSet<T>> completableFuture = this.future;
            anonymousClass1.label = 1;
            objAwait = FutureKt.await(completableFuture, anonymousClass1);
            if (objAwait == coroutine_suspended) {
                return coroutine_suspended;
            }
        } else {
            if (i2 != 1) {
                throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            ResultKt.throwOnFailure(objAwait);
        }
        Intrinsics.checkNotNullExpressionValue(objAwait, "await(...)");
        return objAwait;
    }

    public final ResultSet<T> runBlock() throws ExecutionException, InterruptedException, CancellationException {
        ResultSet<T> resultSet = toFuture().get();
        Intrinsics.checkNotNullExpressionValue(resultSet, "get(...)");
        return resultSet;
    }

    @Override // in.dragonbra.javasteam.types.AsyncJob
    public boolean addResult(CallbackMsg callback) {
        Intrinsics.checkNotNullParameter(callback, "callback");
        this.results.add(callback);
        if (Intrinsics.areEqual(this.finishCondition.invoke(callback), Boolean.TRUE)) {
            CompletableFuture<ResultSet<T>> completableFuture = this.future;
            List listUnmodifiableList = Collections.unmodifiableList(this.results);
            Intrinsics.checkNotNullExpressionValue(listUnmodifiableList, "unmodifiableList(...)");
            completableFuture.complete(new ResultSet<>(true, false, listUnmodifiableList));
            return true;
        }
        heartbeat();
        return false;
    }

    @Override // in.dragonbra.javasteam.types.AsyncJob
    public void setFailed(boolean z) {
        if (this.results.isEmpty()) {
            if (z) {
                this.future.completeExceptionally(new AsyncJobFailedException());
                return;
            } else {
                this.future.cancel(true);
                return;
            }
        }
        List listUnmodifiableList = Collections.unmodifiableList(this.results);
        Intrinsics.checkNotNullExpressionValue(listUnmodifiableList, "unmodifiableList(...)");
        this.future.complete(new ResultSet<>(false, z, listUnmodifiableList));
    }
}
