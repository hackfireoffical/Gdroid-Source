package in.dragonbra.javasteam.types;

import in.dragonbra.javasteam.protobufs.steamclient.Enums;
import in.dragonbra.javasteam.steam.steamclient.AsyncJobFailedException;
import in.dragonbra.javasteam.steam.steamclient.SteamClient;
import in.dragonbra.javasteam.steam.steamclient.callbackmgr.CallbackMsg;
import java.util.concurrent.CancellationException;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import kotlin.ResultKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt__IntrinsicsKt;
import kotlin.coroutines.jvm.internal.ContinuationImpl;
import kotlin.coroutines.jvm.internal.DebugMetadata;
import kotlin.jvm.internal.Intrinsics;
import kotlinx.coroutines.future.FutureKt;

/* JADX INFO: compiled from: AsyncJobSingle.kt */
/* JADX INFO: loaded from: classes2.dex */
public final class AsyncJobSingle<T extends CallbackMsg> extends AsyncJob {
    private final CompletableFuture<T> future;

    /* JADX INFO: renamed from: in.dragonbra.javasteam.types.AsyncJobSingle$await$1, reason: invalid class name */
    /* JADX INFO: compiled from: AsyncJobSingle.kt */
    @DebugMetadata(c = "in.dragonbra.javasteam.types.AsyncJobSingle", f = "AsyncJobSingle.kt", l = {27}, m = "await", v = 1)
    public static final class AnonymousClass1 extends ContinuationImpl {
        int label;
        /* synthetic */ Object result;
        final /* synthetic */ AsyncJobSingle<T> this$0;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public AnonymousClass1(AsyncJobSingle<T> asyncJobSingle, Continuation<? super AnonymousClass1> continuation) {
            super(continuation);
            this.this$0 = asyncJobSingle;
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Object invokeSuspend(Object obj) {
            this.result = obj;
            this.label |= Enums.EProtoAppType.k_EAppTypeDepotOnly_VALUE;
            return this.this$0.await(this);
        }
    }

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public AsyncJobSingle(SteamClient client, JobID jobId) {
        super(client, jobId);
        Intrinsics.checkNotNullParameter(client, "client");
        Intrinsics.checkNotNullParameter(jobId, "jobId");
        this.future = new CompletableFuture<>();
        registerJob(client);
    }

    public final CompletableFuture<T> toDeferred() {
        return toFuture();
    }

    public final CompletableFuture<T> toFuture() {
        return this.future;
    }

    /* JADX WARN: Code duplicated, block: B:7:0x0013  */
    public final Object await(Continuation<? super T> continuation) {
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
            CompletableFuture<T> completableFuture = this.future;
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

    public final T runBlock() throws ExecutionException, InterruptedException, CancellationException {
        T t = toFuture().get();
        Intrinsics.checkNotNullExpressionValue(t, "get(...)");
        return t;
    }

    @Override // in.dragonbra.javasteam.types.AsyncJob
    public boolean addResult(CallbackMsg callback) {
        Intrinsics.checkNotNullParameter(callback, "callback");
        this.future.complete(callback);
        return true;
    }

    @Override // in.dragonbra.javasteam.types.AsyncJob
    public void setFailed(boolean z) {
        if (z) {
            this.future.completeExceptionally(new AsyncJobFailedException());
        } else {
            this.future.cancel(true);
        }
    }
}
