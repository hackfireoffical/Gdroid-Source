package okhttp3.internal.connection;

import java.io.IOException;
import kotlin.ExceptionsKt__ExceptionsKt;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: SequentialExchangeFinder.kt */
/* JADX INFO: loaded from: classes3.dex */
public final class SequentialExchangeFinder implements ExchangeFinder {
    public final RoutePlanner routePlanner;

    public SequentialExchangeFinder(RoutePlanner routePlanner) {
        Intrinsics.checkNotNullParameter(routePlanner, "routePlanner");
        this.routePlanner = routePlanner;
    }

    @Override // okhttp3.internal.connection.ExchangeFinder
    public RoutePlanner getRoutePlanner() {
        return this.routePlanner;
    }

    @Override // okhttp3.internal.connection.ExchangeFinder
    public RealConnection find() throws Throwable {
        IOException iOException = null;
        while (!getRoutePlanner().isCanceled()) {
            try {
                RoutePlanner.Plan plan = getRoutePlanner().plan();
                if (!plan.isReady()) {
                    RoutePlanner.ConnectResult connectResultMo8478connectTcp = plan.mo8478connectTcp();
                    if (connectResultMo8478connectTcp.isSuccess()) {
                        connectResultMo8478connectTcp = plan.mo8479connectTlsEtc();
                    }
                    RoutePlanner.Plan planComponent2 = connectResultMo8478connectTcp.component2();
                    Throwable thComponent3 = connectResultMo8478connectTcp.component3();
                    if (thComponent3 != null) {
                        throw thComponent3;
                    }
                    if (planComponent2 != null) {
                        getRoutePlanner().getDeferredPlans().addFirst(planComponent2);
                    }
                }
                return plan.mo8475handleSuccess();
            } catch (IOException e) {
                if (iOException == null) {
                    iOException = e;
                } else {
                    ExceptionsKt__ExceptionsKt.addSuppressed(iOException, e);
                }
                if (!RoutePlanner.hasNext$default(getRoutePlanner(), null, 1, null)) {
                    throw iOException;
                }
            }
        }
        throw new IOException("Canceled");
    }
}
