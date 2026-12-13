# GDroid 0.1.31 — reconstructed Android project

This is a **best-effort source reconstruction** from the official 0.1.31 APK, not the original upstream source tree. The upstream public repository did not contain the Android app implementation.

## Included
- JADX-decompiled Java sources from all three DEX files (application and bundled Java/Kotlin libraries).
- APKTool-decoded Android manifest and resources.
- Packaged assets, including the embedded Source runtime archive and its manifests.
- Original prebuilt ARM64 native libraries (`.so`). These are binaries, not reconstructed C/C++ source.
- A starter Android Gradle project configured for namespace `com.gmodvr.flat`, compile/target SDK 35, min SDK 26, and version 0.1.31.

## Important limitations
1. Decompiled Java is approximate. JADX reported 84 decompilation errors; some methods may be incomplete or not compile.
2. The Source engine and other native libraries are preserved as prebuilt ARM64 binaries. Their original C/C++ source is not present and cannot be recovered from machine code in its original form.
3. Generated Android resource identifiers and framework/library details may need manual repair before the project compiles.
4. The Box image used for this analysis does not have a full Android SDK platform/NDK installation, so an Android build has **not** been verified here.
5. The included game/runtime assets and native libraries may be subject to separate copyright and license terms. Keep this reconstruction private unless redistribution is authorized. This project does not include the user's separately licensed Garry's Mod game data.

## Build attempt
Install Android Studio or Android SDK command-line tools with platform 35 and Build Tools 35.x, then run:

```bash
gradle assembleDebug
```

Expect compilation fixes may be needed because this is decompiled code, not a clean original source checkout.

## Provenance
- Original artifact: GDroid 0.1.31 release APK.
- Package: `com.gmodvr.flat`
- Version code: 107
- APK SHA-256: `c98c7128102bbd7c3ec8e1cd9b7103d1da3a3ff506c50ea0bae5111549a5d71d`
- Decompiled with JADX; manifest/resources decoded with APKTool.
- Static analysis notes: see `REVERSE_ENGINEERING_REPORT.md` in the parent analysis directory.
