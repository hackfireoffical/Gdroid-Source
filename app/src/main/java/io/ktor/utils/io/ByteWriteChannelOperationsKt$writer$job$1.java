package io.ktor.utils.io;

import kotlin.Result;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt__IntrinsicsKt;
import kotlin.coroutines.jvm.internal.DebugMetadata;
import kotlin.coroutines.jvm.internal.SpillingKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function2;
import kotlinx.coroutines.CompletableJob;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.coroutines.JobKt;

/* JADX INFO: compiled from: ByteWriteChannelOperations.kt */
/* JADX INFO: loaded from: classes2.dex */
@DebugMetadata(c = "io.ktor.utils.io.ByteWriteChannelOperationsKt$writer$job$1", f = "ByteWriteChannelOperations.kt", l = {185, 195, 196, 195, 196, 195, 196}, m = "invokeSuspend", v = 1)
public final class ByteWriteChannelOperationsKt$writer$job$1 extends SuspendLambda implements Function2<CoroutineScope, Continuation<? super Unit>, Object> {
    public final /* synthetic */ Function2<WriterScope, Continuation<? super Unit>, Object> $block;
    public final /* synthetic */ ByteChannel $channel;
    public int I$0;
    public /* synthetic */ Object L$0;
    public Object L$1;
    public Object L$2;
    public Object L$3;
    public int label;

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    /* JADX WARN: Multi-variable type inference failed */
    public ByteWriteChannelOperationsKt$writer$job$1(Function2<? super WriterScope, ? super Continuation<? super Unit>, ? extends Object> function2, ByteChannel byteChannel, Continuation<? super ByteWriteChannelOperationsKt$writer$job$1> continuation) {
        super(2, continuation);
        this.$block = function2;
        this.$channel = byteChannel;
    }

    @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
    public final Continuation<Unit> create(Object obj, Continuation<?> continuation) {
        ByteWriteChannelOperationsKt$writer$job$1 byteWriteChannelOperationsKt$writer$job$1 = new ByteWriteChannelOperationsKt$writer$job$1(this.$block, this.$channel, continuation);
        byteWriteChannelOperationsKt$writer$job$1.L$0 = obj;
        return byteWriteChannelOperationsKt$writer$job$1;
    }

    @Override // kotlin.jvm.functions.Function2
    public final Object invoke(CoroutineScope coroutineScope, Continuation<? super Unit> continuation) {
        return ((ByteWriteChannelOperationsKt$writer$job$1) create(coroutineScope, continuation)).invokeSuspend(Unit.INSTANCE);
    }

    /* JADX WARN: Code duplicated, block: B:34:0x00b2 A[Catch: all -> 0x006e, TRY_LEAVE, TryCatch #5 {all -> 0x006e, blocks: (B:23:0x006a, B:32:0x00a1, B:34:0x00b2), top: B:83:0x006a }] */
    /* JADX WARN: Code duplicated, block: B:37:0x00d4 A[RETURN] */
    /* JADX WARN: Code duplicated, block: B:41:0x00f6 A[RETURN] */
    /* JADX WARN: Code duplicated, block: B:50:0x0125 A[RETURN] */
    /* JADX WARN: Code duplicated, block: B:51:0x0126  */
    /* JADX WARN: Code duplicated, block: B:55:0x0148 A[RETURN] */
    @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
    public final Object invokeSuspend(Object obj) throws Throwable {
        CompletableJob completableJob;
        Throwable th;
        CompletableJob completableJob2;
        CompletableJob completableJob3;
        ByteChannel byteChannel;
        ByteChannel byteChannel2;
        Throwable th2;
        Throwable th3;
        CoroutineScope coroutineScope = (CoroutineScope) this.L$0;
        Object coroutine_suspended = IntrinsicsKt__IntrinsicsKt.getCOROUTINE_SUSPENDED();
        try {
            switch (this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    CompletableJob completableJobJob = JobKt.Job(JobKt.getJob(coroutineScope.getCoroutineContext()));
                    try {
                        Function2<WriterScope, Continuation<? super Unit>, Object> function2 = this.$block;
                        WriterScope writerScope = new WriterScope(this.$channel, coroutineScope.getCoroutineContext().plus(completableJobJob));
                        this.L$0 = coroutineScope;
                        this.L$1 = completableJobJob;
                        this.label = 1;
                        if (function2.invoke(writerScope, this) == coroutine_suspended) {
                            return coroutine_suspended;
                        }
                        completableJob2 = completableJobJob;
                        completableJob2.complete();
                        if (JobKt.getJob(coroutineScope.getCoroutineContext()).isCancelled()) {
                            this.$channel.cancel(JobKt.getJob(coroutineScope.getCoroutineContext()).getCancellationException());
                            break;
                        }
                        this.L$0 = coroutineScope;
                        this.L$1 = SpillingKt.nullOutSpilledVariable(completableJob2);
                        this.label = 2;
                        if (completableJob2.join(this) == coroutine_suspended) {
                            return coroutine_suspended;
                        }
                        byteChannel = this.$channel;
                        Result.Companion companion = Result.Companion;
                        this.L$0 = SpillingKt.nullOutSpilledVariable(coroutineScope);
                        this.L$1 = SpillingKt.nullOutSpilledVariable(completableJob2);
                        this.L$2 = SpillingKt.nullOutSpilledVariable(coroutineScope);
                        this.I$0 = 0;
                        this.label = 3;
                        if (byteChannel.flushAndClose(this) == coroutine_suspended) {
                            return coroutine_suspended;
                        }
                        Result.m8326constructorimpl(Unit.INSTANCE);
                        return Unit.INSTANCE;
                    } catch (Throwable th4) {
                        completableJob = completableJobJob;
                        th = th4;
                        try {
                            JobKt.cancel(completableJob, "Exception thrown while writing to channel", th);
                            this.$channel.cancel(th);
                            this.L$0 = coroutineScope;
                            this.L$1 = SpillingKt.nullOutSpilledVariable(completableJob);
                            this.label = 4;
                            if (completableJob.join(this) == coroutine_suspended) {
                                return coroutine_suspended;
                            }
                            completableJob3 = completableJob;
                            byteChannel2 = this.$channel;
                            Result.Companion companion2 = Result.Companion;
                            this.L$0 = SpillingKt.nullOutSpilledVariable(coroutineScope);
                            this.L$1 = SpillingKt.nullOutSpilledVariable(completableJob3);
                            this.L$2 = SpillingKt.nullOutSpilledVariable(coroutineScope);
                            this.I$0 = 0;
                            this.label = 5;
                            if (byteChannel2.flushAndClose(this) == coroutine_suspended) {
                                return coroutine_suspended;
                            }
                            Result.m8326constructorimpl(Unit.INSTANCE);
                        } catch (Throwable th5) {
                            th = th5;
                            this.L$0 = coroutineScope;
                            this.L$1 = SpillingKt.nullOutSpilledVariable(completableJob);
                            this.L$2 = th;
                            this.label = 6;
                            if (completableJob.join(this) == coroutine_suspended) {
                                return coroutine_suspended;
                            }
                        }
                    }
                    break;
                case 1:
                    completableJob2 = (CompletableJob) this.L$1;
                    try {
                        ResultKt.throwOnFailure(obj);
                        completableJob2.complete();
                        if (JobKt.getJob(coroutineScope.getCoroutineContext()).isCancelled()) {
                            this.$channel.cancel(JobKt.getJob(coroutineScope.getCoroutineContext()).getCancellationException());
                        }
                        this.L$0 = coroutineScope;
                        this.L$1 = SpillingKt.nullOutSpilledVariable(completableJob2);
                        this.label = 2;
                        if (completableJob2.join(this) == coroutine_suspended) {
                            return coroutine_suspended;
                        }
                        byteChannel = this.$channel;
                        Result.Companion companion3 = Result.Companion;
                        this.L$0 = SpillingKt.nullOutSpilledVariable(coroutineScope);
                        this.L$1 = SpillingKt.nullOutSpilledVariable(completableJob2);
                        this.L$2 = SpillingKt.nullOutSpilledVariable(coroutineScope);
                        this.I$0 = 0;
                        this.label = 3;
                        if (byteChannel.flushAndClose(this) == coroutine_suspended) {
                            return coroutine_suspended;
                        }
                        Result.m8326constructorimpl(Unit.INSTANCE);
                        break;
                    } catch (Throwable th6) {
                        th = th6;
                        completableJob = completableJob2;
                        JobKt.cancel(completableJob, "Exception thrown while writing to channel", th);
                        this.$channel.cancel(th);
                        this.L$0 = coroutineScope;
                        this.L$1 = SpillingKt.nullOutSpilledVariable(completableJob);
                        this.label = 4;
                        if (completableJob.join(this) == coroutine_suspended) {
                            return coroutine_suspended;
                        }
                        completableJob3 = completableJob;
                        byteChannel2 = this.$channel;
                        Result.Companion companion4 = Result.Companion;
                        this.L$0 = SpillingKt.nullOutSpilledVariable(coroutineScope);
                        this.L$1 = SpillingKt.nullOutSpilledVariable(completableJob3);
                        this.L$2 = SpillingKt.nullOutSpilledVariable(coroutineScope);
                        this.I$0 = 0;
                        this.label = 5;
                        if (byteChannel2.flushAndClose(this) == coroutine_suspended) {
                            return coroutine_suspended;
                        }
                        Result.m8326constructorimpl(Unit.INSTANCE);
                    }
                    return Unit.INSTANCE;
                case 2:
                    completableJob2 = (CompletableJob) this.L$1;
                    ResultKt.throwOnFailure(obj);
                    byteChannel = this.$channel;
                    Result.Companion companion5 = Result.Companion;
                    this.L$0 = SpillingKt.nullOutSpilledVariable(coroutineScope);
                    this.L$1 = SpillingKt.nullOutSpilledVariable(completableJob2);
                    this.L$2 = SpillingKt.nullOutSpilledVariable(coroutineScope);
                    this.I$0 = 0;
                    this.label = 3;
                    if (byteChannel.flushAndClose(this) == coroutine_suspended) {
                        return coroutine_suspended;
                    }
                    Result.m8326constructorimpl(Unit.INSTANCE);
                    return Unit.INSTANCE;
                case 3:
                    ResultKt.throwOnFailure(obj);
                    Result.m8326constructorimpl(Unit.INSTANCE);
                    return Unit.INSTANCE;
                case 4:
                    completableJob3 = (CompletableJob) this.L$1;
                    ResultKt.throwOnFailure(obj);
                    byteChannel2 = this.$channel;
                    Result.Companion companion6 = Result.Companion;
                    this.L$0 = SpillingKt.nullOutSpilledVariable(coroutineScope);
                    this.L$1 = SpillingKt.nullOutSpilledVariable(completableJob3);
                    this.L$2 = SpillingKt.nullOutSpilledVariable(coroutineScope);
                    this.I$0 = 0;
                    this.label = 5;
                    if (byteChannel2.flushAndClose(this) == coroutine_suspended) {
                        return coroutine_suspended;
                    }
                    Result.m8326constructorimpl(Unit.INSTANCE);
                    return Unit.INSTANCE;
                case 5:
                    ResultKt.throwOnFailure(obj);
                    Result.m8326constructorimpl(Unit.INSTANCE);
                    return Unit.INSTANCE;
                case 6:
                    Throwable th7 = (Throwable) this.L$2;
                    completableJob = (CompletableJob) this.L$1;
                    ResultKt.throwOnFailure(obj);
                    th = th7;
                    ByteChannel byteChannel3 = this.$channel;
                    try {
                        Result.Companion companion7 = Result.Companion;
                        this.L$0 = SpillingKt.nullOutSpilledVariable(coroutineScope);
                        this.L$1 = SpillingKt.nullOutSpilledVariable(completableJob);
                        this.L$2 = th;
                        this.L$3 = SpillingKt.nullOutSpilledVariable(coroutineScope);
                        this.I$0 = 0;
                        this.label = 7;
                        if (byteChannel3.flushAndClose(this) == coroutine_suspended) {
                            return coroutine_suspended;
                        }
                        th2 = th;
                        Result.m8326constructorimpl(Unit.INSTANCE);
                        throw th2;
                    } catch (Throwable th8) {
                        th2 = th;
                        th3 = th8;
                        Result.Companion companion8 = Result.Companion;
                        Result.m8326constructorimpl(ResultKt.createFailure(th3));
                        throw th2;
                    }
                case 7:
                    th2 = (Throwable) this.L$2;
                    try {
                        ResultKt.throwOnFailure(obj);
                        Result.m8326constructorimpl(Unit.INSTANCE);
                        throw th2;
                    } catch (Throwable th9) {
                        th3 = th9;
                        Result.Companion companion9 = Result.Companion;
                        Result.m8326constructorimpl(ResultKt.createFailure(th3));
                        throw th2;
                    }
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
        } catch (Throwable th10) {
            Result.Companion companion10 = Result.Companion;
            Result.m8326constructorimpl(ResultKt.createFailure(th10));
        }
    }
}
