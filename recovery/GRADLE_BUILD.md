# Gradle build path

The project now has a working Android Gradle packaging path that preserves the
recovered application bytecode instead of compiling incomplete decompiler output.

## Build

```bash
./gradlew :app:assembleDebug
```

The build uses `app/libs/gdroid-recovered-bytecode.jar`, a class archive produced
from the three original DEX files. It contains the recovered `com.gmodvr.flat`
application classes and bundled bytecode dependencies. The JADX Java listing in
`app/src/main/java` remains available for study and future source recovery, but
is deliberately excluded from compilation because JADX emitted invalid Java in
many methods and generic types.

The build also packages the recovered Android resources, runtime assets, and
35 ARM64 native libraries. The Gradle output is a debug-signed APK; its signing
certificate is not the original developer certificate, so it cannot update an
originally signed installation in place.

## Verification status

- `:app:assembleDebug`: successful with Android Gradle Plugin 8.7.3 / Gradle 8.9.
- APK zip alignment: verified.
- APK signature: verified (Android debug key).
- Package/version: `com.gmodvr.flat`, `0.1.31` / version code `107`.
- DEX files: 3.
- ARM64 native libraries: 35.
- `assets/runtime.zip`: present.
- Device/emulator launch and gameplay: not yet tested.

D8 reports warnings about missing stack-map tables in some classes converted from
the recovered archive. The build completes, but the APK still needs runtime
validation on a compatible Android device before it should be considered tested.

This is a bytecode-preserving reconstruction path, not a claim that the original
Java/Kotlin source has been recovered completely. Native C/C++ source is not
reconstructed; original native libraries are retained as binaries.

## ARM ABI builds

The workflow at `.github/workflows/android-arm.yml` defines separate ARM64
(`arm64-v8a`) and ARMv7 32-bit (`armeabi-v7a`) build jobs. The Gradle
configuration accepts the target ABI through `-PtargetAbi=<abi>`.

At present, the recovered APK contains the 35 native libraries only for
`arm64-v8a`. Therefore the ARM64 job can build, while the ARMv7 job is
intentionally skipped until a complete matching 32-bit native library set is
added under `app/src/main/jniLibs/armeabi-v7a/`. Producing an ARMv7 APK without
those libraries would create an APK that is not expected to run correctly.
