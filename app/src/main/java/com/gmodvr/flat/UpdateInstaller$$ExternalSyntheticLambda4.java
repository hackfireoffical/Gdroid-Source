package com.gmodvr.flat;

/* JADX INFO: compiled from: R8$$SyntheticClass */
/* JADX INFO: loaded from: classes.dex */
public final /* synthetic */ class UpdateInstaller$$ExternalSyntheticLambda4 implements UpdateDownload.Cancellation {
    public final /* synthetic */ UpdateManager f$0;

    public UpdateInstaller$$ExternalSyntheticLambda4(UpdateManager updateManager) {
        this.f$0 = updateManager;
    }

    @Override // com.gmodvr.flat.UpdateDownload.Cancellation
    public final boolean canceled() {
        return this.f$0.isCanceled();
    }
}
