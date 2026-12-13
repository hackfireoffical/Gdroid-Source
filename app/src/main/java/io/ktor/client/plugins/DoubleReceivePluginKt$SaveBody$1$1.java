package io.ktor.client.plugins;

import io.ktor.client.call.HttpClientCall;
import io.ktor.client.call.SavedCallKt;
import io.ktor.client.statement.HttpResponse;
import io.ktor.util.Attributes;
import io.ktor.util.logging.LoggerJvmKt;
import io.ktor.util.pipeline.PipelineContext;
import io.ktor.utils.io.ByteReadChannelKt;
import kotlin.Result;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt__IntrinsicsKt;
import kotlin.coroutines.jvm.internal.DebugMetadata;
import kotlin.coroutines.jvm.internal.SpillingKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function3;
import org.slf4j.Logger;

/* JADX INFO: compiled from: SaveBody.kt */
/* JADX INFO: loaded from: classes2.dex */
@DebugMetadata(c = "io.ktor.client.plugins.DoubleReceivePluginKt$SaveBody$1$1", f = "SaveBody.kt", l = {45, 52}, m = "invokeSuspend", v = 1)
public final class DoubleReceivePluginKt$SaveBody$1$1 extends SuspendLambda implements Function3<PipelineContext<HttpResponse, Unit>, HttpResponse, Continuation<? super Unit>, Object> {
    public /* synthetic */ Object L$0;
    public /* synthetic */ Object L$1;
    public Object L$2;
    public Object L$3;
    public Object L$4;
    public int label;

    public DoubleReceivePluginKt$SaveBody$1$1(Continuation<? super DoubleReceivePluginKt$SaveBody$1$1> continuation) {
        super(3, continuation);
    }

    @Override // kotlin.jvm.functions.Function3
    public final Object invoke(PipelineContext<HttpResponse, Unit> pipelineContext, HttpResponse httpResponse, Continuation<? super Unit> continuation) {
        DoubleReceivePluginKt$SaveBody$1$1 doubleReceivePluginKt$SaveBody$1$1 = new DoubleReceivePluginKt$SaveBody$1$1(continuation);
        doubleReceivePluginKt$SaveBody$1$1.L$0 = pipelineContext;
        doubleReceivePluginKt$SaveBody$1$1.L$1 = httpResponse;
        return doubleReceivePluginKt$SaveBody$1$1.invokeSuspend(Unit.INSTANCE);
    }

    @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
    public final Object invokeSuspend(Object obj) throws Throwable {
        Object objM8326constructorimpl;
        Attributes attributes;
        HttpClientCall httpClientCall;
        Object objM8326constructorimpl2;
        PipelineContext pipelineContext = (PipelineContext) this.L$0;
        HttpResponse httpResponse = (HttpResponse) this.L$1;
        Object coroutine_suspended = IntrinsicsKt__IntrinsicsKt.getCOROUTINE_SUSPENDED();
        int i = this.label;
        try {
            try {
                if (i != 0) {
                    if (i == 1) {
                        attributes = (Attributes) this.L$3;
                        httpClientCall = (HttpClientCall) this.L$2;
                        ResultKt.throwOnFailure(obj);
                    } else {
                        if (i != 2) {
                            throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                        }
                        ResultKt.throwOnFailure(obj);
                    }
                    return Unit.INSTANCE;
                }
                ResultKt.throwOnFailure(obj);
                HttpClientCall call = httpResponse.getCall();
                attributes = call.getAttributes();
                if (attributes.contains(DoubleReceivePluginKt.SKIP_SAVE_BODY)) {
                    Logger logger = DoubleReceivePluginKt.getLOGGER();
                    if (LoggerJvmKt.isTraceEnabled(logger)) {
                        logger.trace("Skipping body saving for " + call.getRequest().getUrl());
                    }
                    return Unit.INSTANCE;
                }
                Logger logger2 = DoubleReceivePluginKt.getLOGGER();
                if (LoggerJvmKt.isTraceEnabled(logger2)) {
                    logger2.trace("Saving body for " + call.getRequest().getUrl());
                }
                this.L$0 = pipelineContext;
                this.L$1 = httpResponse;
                this.L$2 = SpillingKt.nullOutSpilledVariable(call);
                this.L$3 = attributes;
                this.label = 1;
                Object objSave = SavedCallKt.save(call, this);
                if (objSave == coroutine_suspended) {
                    return coroutine_suspended;
                }
                httpClientCall = call;
                obj = objSave;
                Result.Companion companion = Result.Companion;
                ByteReadChannelKt.cancel(httpResponse.getRawContent());
                objM8326constructorimpl2 = Result.m8326constructorimpl(Unit.INSTANCE);
            } catch (Throwable th) {
                Result.Companion companion2 = Result.Companion;
                objM8326constructorimpl2 = Result.m8326constructorimpl(ResultKt.createFailure(th));
            }
            HttpResponse response = ((HttpClientCall) obj).getResponse();
            Throwable thM8327exceptionOrNullimpl = Result.m8327exceptionOrNullimpl(objM8326constructorimpl2);
            if (thM8327exceptionOrNullimpl != null) {
                DoubleReceivePluginKt.getLOGGER().debug("Failed to cancel response body", thM8327exceptionOrNullimpl);
            }
            attributes.put(DoubleReceivePluginKt.RESPONSE_BODY_SAVED, Unit.INSTANCE);
            this.L$0 = SpillingKt.nullOutSpilledVariable(pipelineContext);
            this.L$1 = SpillingKt.nullOutSpilledVariable(httpResponse);
            this.L$2 = SpillingKt.nullOutSpilledVariable(httpClientCall);
            this.L$3 = SpillingKt.nullOutSpilledVariable(attributes);
            this.L$4 = SpillingKt.nullOutSpilledVariable(response);
            this.label = 2;
            if (pipelineContext.proceedWith(response, this) == coroutine_suspended) {
                return coroutine_suspended;
            }
            return Unit.INSTANCE;
        } catch (Throwable th2) {
            try {
                Result.Companion companion3 = Result.Companion;
                ByteReadChannelKt.cancel(httpResponse.getRawContent());
                objM8326constructorimpl = Result.m8326constructorimpl(Unit.INSTANCE);
            } catch (Throwable th3) {
                Result.Companion companion4 = Result.Companion;
                objM8326constructorimpl = Result.m8326constructorimpl(ResultKt.createFailure(th3));
            }
            Throwable thM8327exceptionOrNullimpl2 = Result.m8327exceptionOrNullimpl(objM8326constructorimpl);
            if (thM8327exceptionOrNullimpl2 == null) {
                throw th2;
            }
            DoubleReceivePluginKt.getLOGGER().debug("Failed to cancel response body", thM8327exceptionOrNullimpl2);
            throw th2;
        }
    }
}
