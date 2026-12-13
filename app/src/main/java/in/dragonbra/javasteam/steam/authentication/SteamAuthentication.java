package in.dragonbra.javasteam.steam.authentication;

import in.dragonbra.javasteam.enums.EResult;
import in.dragonbra.javasteam.protobufs.steamclient.Enums;
import in.dragonbra.javasteam.protobufs.steamclient.SteammessagesAuthSteamclient;
import in.dragonbra.javasteam.protobufs.steamclient.SteammessagesClientserverLogin;
import in.dragonbra.javasteam.rpc.service.Authentication;
import in.dragonbra.javasteam.steam.handlers.steamunifiedmessages.SteamUnifiedMessages;
import in.dragonbra.javasteam.steam.handlers.steamunifiedmessages.callback.ServiceMethodResponse;
import in.dragonbra.javasteam.steam.steamclient.SteamClient;
import in.dragonbra.javasteam.types.AsyncJobSingle;
import in.dragonbra.javasteam.types.SteamID;
import in.dragonbra.javasteam.util.crypto.CryptoHelper;
import java.math.BigInteger;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.PublicKey;
import java.security.spec.RSAPublicKeySpec;
import java.util.Base64;
import java.util.concurrent.CancellationException;
import java.util.concurrent.CompletableFuture;
import javax.crypto.Cipher;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt__IntrinsicsKt;
import kotlin.coroutines.jvm.internal.ContinuationImpl;
import kotlin.coroutines.jvm.internal.DebugMetadata;
import kotlin.coroutines.jvm.internal.SpillingKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt___StringsKt;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.coroutines.future.FutureKt;

/* JADX INFO: compiled from: SteamAuthentication.kt */
/* JADX INFO: loaded from: classes2.dex */
public final class SteamAuthentication {
    private final Authentication authenticationService;
    private final SteamClient steamClient;

    /* JADX INFO: renamed from: in.dragonbra.javasteam.steam.authentication.SteamAuthentication$getPasswordRSAPublicKey$1, reason: invalid class name and case insensitive filesystem */
    /* JADX INFO: compiled from: SteamAuthentication.kt */
    @DebugMetadata(c = "in.dragonbra.javasteam.steam.authentication.SteamAuthentication", f = "SteamAuthentication.kt", l = {57}, m = "getPasswordRSAPublicKey", v = 1)
    public static final class C00101 extends ContinuationImpl {
        Object L$0;
        Object L$1;
        int label;
        /* synthetic */ Object result;

        public C00101(Continuation<? super C00101> continuation) {
            super(continuation);
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Object invokeSuspend(Object obj) {
            this.result = obj;
            this.label |= Enums.EProtoAppType.k_EAppTypeDepotOnly_VALUE;
            return SteamAuthentication.this.getPasswordRSAPublicKey(null, this);
        }
    }

    public final CompletableFuture<CredentialsAuthSession> beginAuthSessionViaCredentials(AuthSessionDetails authSessionDetails) throws AuthenticationException {
        Intrinsics.checkNotNullParameter(authSessionDetails, "authSessionDetails");
        return beginAuthSessionViaCredentials$default(this, authSessionDetails, null, 2, null);
    }

    public final CompletableFuture<QrAuthSession> beginAuthSessionViaQR(AuthSessionDetails authSessionDetails) throws AuthenticationException, CancellationException {
        Intrinsics.checkNotNullParameter(authSessionDetails, "authSessionDetails");
        return beginAuthSessionViaQR$default(this, authSessionDetails, null, 2, null);
    }

    public final CompletableFuture<AccessTokenGenerateResult> generateAccessTokenForApp(SteamID steamID, String refreshToken) throws IllegalArgumentException {
        Intrinsics.checkNotNullParameter(steamID, "steamID");
        Intrinsics.checkNotNullParameter(refreshToken, "refreshToken");
        return generateAccessTokenForApp$default(this, steamID, refreshToken, false, null, 12, null);
    }

    public final CompletableFuture<AccessTokenGenerateResult> generateAccessTokenForApp(SteamID steamID, String refreshToken, boolean z) throws IllegalArgumentException {
        Intrinsics.checkNotNullParameter(steamID, "steamID");
        Intrinsics.checkNotNullParameter(refreshToken, "refreshToken");
        return generateAccessTokenForApp$default(this, steamID, refreshToken, z, null, 8, null);
    }

    public SteamAuthentication(SteamClient steamClient) {
        Intrinsics.checkNotNullParameter(steamClient, "steamClient");
        this.steamClient = steamClient;
        SteamUnifiedMessages steamUnifiedMessages = (SteamUnifiedMessages) steamClient.getHandler(SteamUnifiedMessages.class);
        if (steamUnifiedMessages == null) {
            throw new NullPointerException("Unable to get SteamUnifiedMessages handler");
        }
        this.authenticationService = (Authentication) steamUnifiedMessages.createService(Authentication.class);
    }

    public final Authentication getAuthenticationService$javasteam() {
        return this.authenticationService;
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Code duplicated, block: B:7:0x0013  */
    public final Object getPasswordRSAPublicKey(String str, Continuation<? super SteammessagesAuthSteamclient.CAuthentication_GetPasswordRSAPublicKey_Response.Builder> continuation) throws Throwable {
        C00101 c00101;
        if (continuation instanceof C00101) {
            c00101 = (C00101) continuation;
            int i = c00101.label;
            if ((i & Enums.EProtoAppType.k_EAppTypeDepotOnly_VALUE) != 0) {
                c00101.label = i - Enums.EProtoAppType.k_EAppTypeDepotOnly_VALUE;
            } else {
                c00101 = new C00101(continuation);
            }
        } else {
            c00101 = new C00101(continuation);
        }
        Object objAwait = c00101.result;
        Object coroutine_suspended = IntrinsicsKt__IntrinsicsKt.getCOROUTINE_SUSPENDED();
        int i2 = c00101.label;
        if (i2 == 0) {
            ResultKt.throwOnFailure(objAwait);
            SteammessagesAuthSteamclient.CAuthentication_GetPasswordRSAPublicKey_Request.Builder builderNewBuilder = SteammessagesAuthSteamclient.CAuthentication_GetPasswordRSAPublicKey_Request.newBuilder();
            builderNewBuilder.setAccountName(str);
            Authentication authentication = this.authenticationService;
            SteammessagesAuthSteamclient.CAuthentication_GetPasswordRSAPublicKey_Request cAuthentication_GetPasswordRSAPublicKey_RequestBuild = builderNewBuilder.build();
            Intrinsics.checkNotNullExpressionValue(cAuthentication_GetPasswordRSAPublicKey_RequestBuild, "build(...)");
            AsyncJobSingle<ServiceMethodResponse<SteammessagesAuthSteamclient.CAuthentication_GetPasswordRSAPublicKey_Response.Builder>> passwordRSAPublicKey = authentication.getPasswordRSAPublicKey(cAuthentication_GetPasswordRSAPublicKey_RequestBuild);
            c00101.L$0 = SpillingKt.nullOutSpilledVariable(str);
            c00101.L$1 = SpillingKt.nullOutSpilledVariable(builderNewBuilder);
            c00101.label = 1;
            objAwait = passwordRSAPublicKey.await(c00101);
            if (objAwait == coroutine_suspended) {
                return coroutine_suspended;
            }
        } else {
            if (i2 != 1) {
                throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            ResultKt.throwOnFailure(objAwait);
        }
        ServiceMethodResponse serviceMethodResponse = (ServiceMethodResponse) objAwait;
        if (serviceMethodResponse.getResult() != EResult.OK) {
            throw new AuthenticationException("Failed to get password public key", serviceMethodResponse.getResult());
        }
        return serviceMethodResponse.getBody();
    }

    /* JADX INFO: renamed from: in.dragonbra.javasteam.steam.authentication.SteamAuthentication$generateAccessTokenForApp$1, reason: invalid class name and case insensitive filesystem */
    /* JADX INFO: compiled from: SteamAuthentication.kt */
    @DebugMetadata(c = "in.dragonbra.javasteam.steam.authentication.SteamAuthentication$generateAccessTokenForApp$1", f = "SteamAuthentication.kt", l = {SteammessagesClientserverLogin.CMsgClientLogon.SONY_PSN_TICKET_FIELD_NUMBER}, m = "invokeSuspend", v = 1)
    public static final class C00091 extends SuspendLambda implements Function2<CoroutineScope, Continuation<? super AccessTokenGenerateResult>, Object> {
        final /* synthetic */ boolean $allowRenewal;
        final /* synthetic */ String $refreshToken;
        final /* synthetic */ SteamID $steamID;
        Object L$0;
        int label;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public C00091(String str, SteamID steamID, boolean z, Continuation<? super C00091> continuation) {
            super(2, continuation);
            this.$refreshToken = str;
            this.$steamID = steamID;
            this.$allowRenewal = z;
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Continuation<Unit> create(Object obj, Continuation<?> continuation) {
            return SteamAuthentication.this.new C00091(this.$refreshToken, this.$steamID, this.$allowRenewal, continuation);
        }

        @Override // kotlin.jvm.functions.Function2
        public final Object invoke(CoroutineScope coroutineScope, Continuation<? super AccessTokenGenerateResult> continuation) {
            return ((C00091) create(coroutineScope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Object invokeSuspend(Object obj) throws Throwable {
            Object coroutine_suspended = IntrinsicsKt__IntrinsicsKt.getCOROUTINE_SUSPENDED();
            int i = this.label;
            if (i == 0) {
                ResultKt.throwOnFailure(obj);
                SteammessagesAuthSteamclient.CAuthentication_AccessToken_GenerateForApp_Request.Builder builderNewBuilder = SteammessagesAuthSteamclient.CAuthentication_AccessToken_GenerateForApp_Request.newBuilder();
                String str = this.$refreshToken;
                SteamID steamID = this.$steamID;
                boolean z = this.$allowRenewal;
                builderNewBuilder.setRefreshToken(str);
                builderNewBuilder.setSteamid(steamID.convertToUInt64());
                if (z) {
                    builderNewBuilder.setRenewalType(SteammessagesAuthSteamclient.ETokenRenewalType.k_ETokenRenewalType_Allow);
                }
                Authentication authenticationService$javasteam = SteamAuthentication.this.getAuthenticationService$javasteam();
                SteammessagesAuthSteamclient.CAuthentication_AccessToken_GenerateForApp_Request cAuthentication_AccessToken_GenerateForApp_RequestBuild = builderNewBuilder.build();
                Intrinsics.checkNotNullExpressionValue(cAuthentication_AccessToken_GenerateForApp_RequestBuild, "build(...)");
                AsyncJobSingle<ServiceMethodResponse<SteammessagesAuthSteamclient.CAuthentication_AccessToken_GenerateForApp_Response.Builder>> asyncJobSingleGenerateAccessTokenForApp = authenticationService$javasteam.generateAccessTokenForApp(cAuthentication_AccessToken_GenerateForApp_RequestBuild);
                this.L$0 = SpillingKt.nullOutSpilledVariable(builderNewBuilder);
                this.label = 1;
                obj = asyncJobSingleGenerateAccessTokenForApp.await(this);
                if (obj == coroutine_suspended) {
                    return coroutine_suspended;
                }
            } else {
                if (i != 1) {
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                }
                ResultKt.throwOnFailure(obj);
            }
            ServiceMethodResponse serviceMethodResponse = (ServiceMethodResponse) obj;
            if (serviceMethodResponse.getResult() != EResult.OK) {
                throw new IllegalArgumentException("Failed to generate token " + serviceMethodResponse.getResult());
            }
            return new AccessTokenGenerateResult((SteammessagesAuthSteamclient.CAuthentication_AccessToken_GenerateForApp_Response.Builder) serviceMethodResponse.getBody());
        }
    }

    public static /* synthetic */ CompletableFuture generateAccessTokenForApp$default(SteamAuthentication steamAuthentication, SteamID steamID, String str, boolean z, CoroutineScope coroutineScope, int i, Object obj) throws IllegalArgumentException {
        if ((i & 4) != 0) {
            z = false;
        }
        if ((i & 8) != 0) {
            coroutineScope = steamAuthentication.steamClient.getDefaultScope$javasteam();
        }
        return steamAuthentication.generateAccessTokenForApp(steamID, str, z, coroutineScope);
    }

    public final CompletableFuture<AccessTokenGenerateResult> generateAccessTokenForApp(SteamID steamID, String refreshToken, boolean z, CoroutineScope parentScope) throws IllegalArgumentException {
        Intrinsics.checkNotNullParameter(steamID, "steamID");
        Intrinsics.checkNotNullParameter(refreshToken, "refreshToken");
        Intrinsics.checkNotNullParameter(parentScope, "parentScope");
        return FutureKt.future$default(parentScope, null, null, new C00091(refreshToken, steamID, z, null), 3, null);
    }

    /* JADX INFO: renamed from: in.dragonbra.javasteam.steam.authentication.SteamAuthentication$beginAuthSessionViaQR$1, reason: invalid class name and case insensitive filesystem */
    /* JADX INFO: compiled from: SteamAuthentication.kt */
    @DebugMetadata(c = "in.dragonbra.javasteam.steam.authentication.SteamAuthentication$beginAuthSessionViaQR$1", f = "SteamAuthentication.kt", l = {126}, m = "invokeSuspend", v = 1)
    public static final class C00081 extends SuspendLambda implements Function2<CoroutineScope, Continuation<? super QrAuthSession>, Object> {
        final /* synthetic */ AuthSessionDetails $authSessionDetails;
        final /* synthetic */ CoroutineScope $parentScope;
        Object L$0;
        Object L$1;
        int label;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public C00081(AuthSessionDetails authSessionDetails, CoroutineScope coroutineScope, Continuation<? super C00081> continuation) {
            super(2, continuation);
            this.$authSessionDetails = authSessionDetails;
            this.$parentScope = coroutineScope;
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Continuation<Unit> create(Object obj, Continuation<?> continuation) {
            return SteamAuthentication.this.new C00081(this.$authSessionDetails, this.$parentScope, continuation);
        }

        @Override // kotlin.jvm.functions.Function2
        public final Object invoke(CoroutineScope coroutineScope, Continuation<? super QrAuthSession> continuation) {
            return ((C00081) create(coroutineScope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Object invokeSuspend(Object obj) throws Throwable {
            Object coroutine_suspended = IntrinsicsKt__IntrinsicsKt.getCOROUTINE_SUSPENDED();
            int i = this.label;
            if (i == 0) {
                ResultKt.throwOnFailure(obj);
                if (!SteamAuthentication.this.steamClient.isConnected()) {
                    throw new IllegalArgumentException("The SteamClient instance must be connected.");
                }
                SteammessagesAuthSteamclient.CAuthentication_DeviceDetails.Builder builderNewBuilder = SteammessagesAuthSteamclient.CAuthentication_DeviceDetails.newBuilder();
                AuthSessionDetails authSessionDetails = this.$authSessionDetails;
                builderNewBuilder.setDeviceFriendlyName(authSessionDetails.deviceFriendlyName);
                builderNewBuilder.setPlatformType(authSessionDetails.platformType);
                builderNewBuilder.setOsType(authSessionDetails.clientOSType.code());
                SteammessagesAuthSteamclient.CAuthentication_BeginAuthSessionViaQR_Request.Builder builderNewBuilder2 = SteammessagesAuthSteamclient.CAuthentication_BeginAuthSessionViaQR_Request.newBuilder();
                builderNewBuilder2.setWebsiteId(this.$authSessionDetails.websiteID);
                builderNewBuilder2.setDeviceDetails(builderNewBuilder.build());
                Authentication authenticationService$javasteam = SteamAuthentication.this.getAuthenticationService$javasteam();
                SteammessagesAuthSteamclient.CAuthentication_BeginAuthSessionViaQR_Request cAuthentication_BeginAuthSessionViaQR_RequestBuild = builderNewBuilder2.build();
                Intrinsics.checkNotNullExpressionValue(cAuthentication_BeginAuthSessionViaQR_RequestBuild, "build(...)");
                AsyncJobSingle<ServiceMethodResponse<SteammessagesAuthSteamclient.CAuthentication_BeginAuthSessionViaQR_Response.Builder>> asyncJobSingleBeginAuthSessionViaQR = authenticationService$javasteam.beginAuthSessionViaQR(cAuthentication_BeginAuthSessionViaQR_RequestBuild);
                this.L$0 = SpillingKt.nullOutSpilledVariable(builderNewBuilder);
                this.L$1 = SpillingKt.nullOutSpilledVariable(builderNewBuilder2);
                this.label = 1;
                obj = asyncJobSingleBeginAuthSessionViaQR.await(this);
                if (obj == coroutine_suspended) {
                    return coroutine_suspended;
                }
            } else {
                if (i != 1) {
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                }
                ResultKt.throwOnFailure(obj);
            }
            ServiceMethodResponse serviceMethodResponse = (ServiceMethodResponse) obj;
            if (serviceMethodResponse.getResult() != EResult.OK) {
                throw new AuthenticationException("Failed to begin QR auth session", serviceMethodResponse.getResult());
            }
            return new QrAuthSession(SteamAuthentication.this, this.$authSessionDetails.authenticator, (SteammessagesAuthSteamclient.CAuthentication_BeginAuthSessionViaQR_Response.Builder) serviceMethodResponse.getBody(), this.$parentScope);
        }
    }

    public static /* synthetic */ CompletableFuture beginAuthSessionViaQR$default(SteamAuthentication steamAuthentication, AuthSessionDetails authSessionDetails, CoroutineScope coroutineScope, int i, Object obj) throws AuthenticationException, CancellationException {
        if ((i & 2) != 0) {
            coroutineScope = steamAuthentication.steamClient.getDefaultScope$javasteam();
        }
        return steamAuthentication.beginAuthSessionViaQR(authSessionDetails, coroutineScope);
    }

    public final CompletableFuture<QrAuthSession> beginAuthSessionViaQR(AuthSessionDetails authSessionDetails, CoroutineScope parentScope) throws AuthenticationException, CancellationException {
        Intrinsics.checkNotNullParameter(authSessionDetails, "authSessionDetails");
        Intrinsics.checkNotNullParameter(parentScope, "parentScope");
        return FutureKt.future$default(parentScope, null, null, new C00081(authSessionDetails, parentScope, null), 3, null);
    }

    /* JADX INFO: renamed from: in.dragonbra.javasteam.steam.authentication.SteamAuthentication$beginAuthSessionViaCredentials$1, reason: invalid class name */
    /* JADX INFO: compiled from: SteamAuthentication.kt */
    @DebugMetadata(c = "in.dragonbra.javasteam.steam.authentication.SteamAuthentication$beginAuthSessionViaCredentials$1", f = "SteamAuthentication.kt", l = {162, 204}, m = "invokeSuspend", v = 1)
    public static final class AnonymousClass1 extends SuspendLambda implements Function2<CoroutineScope, Continuation<? super CredentialsAuthSession>, Object> {
        final /* synthetic */ AuthSessionDetails $authSessionDetails;
        final /* synthetic */ CoroutineScope $parentScope;
        Object L$0;
        Object L$1;
        Object L$2;
        Object L$3;
        Object L$4;
        Object L$5;
        Object L$6;
        Object L$7;
        Object L$8;
        Object L$9;
        int label;
        final /* synthetic */ SteamAuthentication this$0;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public AnonymousClass1(AuthSessionDetails authSessionDetails, SteamAuthentication steamAuthentication, CoroutineScope coroutineScope, Continuation<? super AnonymousClass1> continuation) {
            super(2, continuation);
            this.$authSessionDetails = authSessionDetails;
            this.this$0 = steamAuthentication;
            this.$parentScope = coroutineScope;
        }

        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Continuation<Unit> create(Object obj, Continuation<?> continuation) {
            return new AnonymousClass1(this.$authSessionDetails, this.this$0, this.$parentScope, continuation);
        }

        @Override // kotlin.jvm.functions.Function2
        public final Object invoke(CoroutineScope coroutineScope, Continuation<? super CredentialsAuthSession> continuation) {
            return ((AnonymousClass1) create(coroutineScope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        /* JADX WARN: Code duplicated, block: B:42:0x019b  */
        /* JADX WARN: Code duplicated, block: B:44:0x01af  */
        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Object invokeSuspend(Object obj) throws Throwable {
            String str;
            byte[] bytes;
            Enums.ESessionPersistence eSessionPersistence;
            ServiceMethodResponse serviceMethodResponse;
            Object coroutine_suspended = IntrinsicsKt__IntrinsicsKt.getCOROUTINE_SUSPENDED();
            int i = this.label;
            if (i != 0) {
                if (i == 1) {
                    ResultKt.throwOnFailure(obj);
                } else {
                    if (i != 2) {
                        throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                    }
                    ResultKt.throwOnFailure(obj);
                }
                serviceMethodResponse = (ServiceMethodResponse) obj;
                if (serviceMethodResponse.getResult() == EResult.OK) {
                    throw new AuthenticationException("Authentication failed via credentials", serviceMethodResponse.getResult());
                }
                return new CredentialsAuthSession(this.this$0, this.$authSessionDetails.authenticator, (SteammessagesAuthSteamclient.CAuthentication_BeginAuthSessionViaCredentials_Response.Builder) serviceMethodResponse.getBody(), this.$parentScope);
            }
            ResultKt.throwOnFailure(obj);
            String str2 = this.$authSessionDetails.username;
            if (str2 != null && str2.length() != 0 && (str = this.$authSessionDetails.password) != null && str.length() != 0) {
                if (!this.this$0.steamClient.isConnected()) {
                    throw new IllegalArgumentException("The SteamClient instance must be connected.");
                }
                SteamAuthentication steamAuthentication = this.this$0;
                String str3 = this.$authSessionDetails.username;
                Intrinsics.checkNotNull(str3);
                this.label = 1;
                obj = steamAuthentication.getPasswordRSAPublicKey(str3, this);
                if (obj == coroutine_suspended) {
                    return coroutine_suspended;
                }
            } else {
                throw new IllegalArgumentException("BeginAuthSessionViaCredentials requires a username and password to be set in authSessionDetails.");
            }
            SteammessagesAuthSteamclient.CAuthentication_GetPasswordRSAPublicKey_Response.Builder builder = (SteammessagesAuthSteamclient.CAuthentication_GetPasswordRSAPublicKey_Response.Builder) obj;
            BigInteger bigInteger = new BigInteger(builder.getPublickeyMod(), 16);
            BigInteger bigInteger2 = new BigInteger(builder.getPublickeyExp(), 16);
            RSAPublicKeySpec rSAPublicKeySpec = new RSAPublicKeySpec(bigInteger, bigInteger2);
            PublicKey publicKeyGeneratePublic = KeyFactory.getInstance("RSA").generatePublic(rSAPublicKeySpec);
            Cipher cipher = Cipher.getInstance("RSA/None/PKCS1Padding", CryptoHelper.SEC_PROV);
            cipher.init(1, publicKeyGeneratePublic);
            Base64.Encoder encoder = Base64.getEncoder();
            String str4 = this.$authSessionDetails.password;
            if (str4 != null) {
                Charset UTF_8 = StandardCharsets.UTF_8;
                Intrinsics.checkNotNullExpressionValue(UTF_8, "UTF_8");
                bytes = str4.getBytes(UTF_8);
                Intrinsics.checkNotNullExpressionValue(bytes, "getBytes(...)");
            } else {
                bytes = null;
            }
            String strEncodeToString = encoder.encodeToString(cipher.doFinal(bytes));
            Intrinsics.checkNotNullExpressionValue(strEncodeToString, "encodeToString(...)");
            String strDropLast = StringsKt___StringsKt.dropLast(strEncodeToString, 1);
            if (this.$authSessionDetails.persistentSession) {
                eSessionPersistence = Enums.ESessionPersistence.k_ESessionPersistence_Persistent;
            } else {
                eSessionPersistence = Enums.ESessionPersistence.k_ESessionPersistence_Ephemeral;
            }
            SteammessagesAuthSteamclient.CAuthentication_DeviceDetails.Builder builderNewBuilder = SteammessagesAuthSteamclient.CAuthentication_DeviceDetails.newBuilder();
            AuthSessionDetails authSessionDetails = this.$authSessionDetails;
            builderNewBuilder.setDeviceFriendlyName(authSessionDetails.deviceFriendlyName);
            builderNewBuilder.setOsType(authSessionDetails.clientOSType.code());
            builderNewBuilder.setPlatformType(authSessionDetails.platformType);
            SteammessagesAuthSteamclient.CAuthentication_BeginAuthSessionViaCredentials_Request.Builder builderNewBuilder2 = SteammessagesAuthSteamclient.CAuthentication_BeginAuthSessionViaCredentials_Request.newBuilder();
            AuthSessionDetails authSessionDetails2 = this.$authSessionDetails;
            builderNewBuilder2.setAccountName(authSessionDetails2.username);
            builderNewBuilder2.setDeviceDetails(builderNewBuilder.build());
            builderNewBuilder2.setEncryptedPassword(strDropLast);
            builderNewBuilder2.setEncryptionTimestamp(builder.getTimestamp());
            builderNewBuilder2.setPersistence(eSessionPersistence);
            builderNewBuilder2.setWebsiteId(authSessionDetails2.websiteID);
            String str5 = this.$authSessionDetails.guardData;
            if (str5 != null && str5.length() != 0) {
                builderNewBuilder2.setGuardData(this.$authSessionDetails.guardData);
            }
            Authentication authenticationService$javasteam = this.this$0.getAuthenticationService$javasteam();
            SteammessagesAuthSteamclient.CAuthentication_BeginAuthSessionViaCredentials_Request cAuthentication_BeginAuthSessionViaCredentials_RequestBuild = builderNewBuilder2.build();
            Intrinsics.checkNotNullExpressionValue(cAuthentication_BeginAuthSessionViaCredentials_RequestBuild, "build(...)");
            AsyncJobSingle<ServiceMethodResponse<SteammessagesAuthSteamclient.CAuthentication_BeginAuthSessionViaCredentials_Response.Builder>> asyncJobSingleBeginAuthSessionViaCredentials = authenticationService$javasteam.beginAuthSessionViaCredentials(cAuthentication_BeginAuthSessionViaCredentials_RequestBuild);
            this.L$0 = SpillingKt.nullOutSpilledVariable(builder);
            this.L$1 = SpillingKt.nullOutSpilledVariable(bigInteger);
            this.L$2 = SpillingKt.nullOutSpilledVariable(bigInteger2);
            this.L$3 = SpillingKt.nullOutSpilledVariable(rSAPublicKeySpec);
            this.L$4 = SpillingKt.nullOutSpilledVariable(publicKeyGeneratePublic);
            this.L$5 = SpillingKt.nullOutSpilledVariable(cipher);
            this.L$6 = SpillingKt.nullOutSpilledVariable(strDropLast);
            this.L$7 = SpillingKt.nullOutSpilledVariable(eSessionPersistence);
            this.L$8 = SpillingKt.nullOutSpilledVariable(builderNewBuilder);
            this.L$9 = SpillingKt.nullOutSpilledVariable(builderNewBuilder2);
            this.label = 2;
            obj = asyncJobSingleBeginAuthSessionViaCredentials.await(this);
            if (obj == coroutine_suspended) {
                return coroutine_suspended;
            }
            serviceMethodResponse = (ServiceMethodResponse) obj;
            if (serviceMethodResponse.getResult() == EResult.OK) {
                throw new AuthenticationException("Authentication failed via credentials", serviceMethodResponse.getResult());
            }
            return new CredentialsAuthSession(this.this$0, this.$authSessionDetails.authenticator, (SteammessagesAuthSteamclient.CAuthentication_BeginAuthSessionViaCredentials_Response.Builder) serviceMethodResponse.getBody(), this.$parentScope);
        }
    }

    public static /* synthetic */ CompletableFuture beginAuthSessionViaCredentials$default(SteamAuthentication steamAuthentication, AuthSessionDetails authSessionDetails, CoroutineScope coroutineScope, int i, Object obj) throws AuthenticationException {
        if ((i & 2) != 0) {
            coroutineScope = steamAuthentication.steamClient.getDefaultScope$javasteam();
        }
        return steamAuthentication.beginAuthSessionViaCredentials(authSessionDetails, coroutineScope);
    }

    public final CompletableFuture<CredentialsAuthSession> beginAuthSessionViaCredentials(AuthSessionDetails authSessionDetails, CoroutineScope parentScope) throws AuthenticationException {
        Intrinsics.checkNotNullParameter(authSessionDetails, "authSessionDetails");
        Intrinsics.checkNotNullParameter(parentScope, "parentScope");
        return FutureKt.future$default(parentScope, null, null, new AnonymousClass1(authSessionDetails, this, parentScope, null), 3, null);
    }
}
