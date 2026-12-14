# REA follow-up analysis — GDroid 0.1.31

Date: 2026-12-14

This report records an additional static-analysis pass using REA (Reverse Engineer Anything) against the original APK. The APK was not installed or executed.

## Input identity and analysis toolchain

- Input: `GDroid-0.1.31.apk`
- SHA-256: `c98c7128102bbd7c3ec8e1cd9b7103d1da3a3ff506c50ea0bae5111549a5d71d`
- Package: `com.gmodvr.flat`
- Version: `0.1.31` (`versionCode` 107)
- Android: min SDK 26, target SDK 35, compile SDK 35
- REA CLI: 7.0.0
- Node.js: 24.22.1
- Java: OpenJDK 17.0.21.1
- Android analysis engine: `jadx-headless-mcp` 0.8.0
- Engine JAR SHA-256: `4b9a01c23845c123c217840182d2b5f2c26a7ca20dec3d08810b310fc80a2372`

The JADX engine JAR was checked against REA's pinned SHA-256 before use. REA's readiness check accepted the Node and JADX configuration.

## App class inventory

REA loaded the APK into its static JADX session and reported 4,982 classes. A class-name search for `com.gmodvr.flat.` returned 164 app-package classes, including compiler-generated synthetic classes. The original APK contains three DEX files; the separate Apktool recovery remains the bytecode-preserving source of 13,120 Smali files.

REA confirmed the manifest package/version/SDK declarations and the app's declared launcher, game, Workshop, mod-management, import, profile and update components. This is static manifest evidence only; it does not establish runtime behavior.

## JNI/native-library inventory

REA's JNI inventory examined all three root DEX entries and reported:

- 193 native method declarations
- 35 ARM64 native libraries in the APK
- 189 declarations with static JNI candidates
- 4 declarations unresolved by that static pass
- 0 unmatched and 0 ambiguous declarations in the reported summary

For `com.gmodvr.flat.GameActivity`, all four declared native methods had matching exported JNI-name candidates in `lib/arm64-v8a/liblauncher.so`:

| Method | DEX descriptor | ELF address | File offset |
|---|---|---:|---:|
| `nativeCheckAddons` | `()V` | `0x3ac20` | `224288` |
| `nativeSetForeground` | `(Z)V` | `0x3ac00` | `224256` |
| `nativeTouchControlsChanged` | `()V` | `0x3a9c0` | `223680` |
| `nativeTrimMemory` | `(I)V` | `0x3ac10` | `224272` |

These are static symbol/candidate matches, not proof that the library loads, registers those methods, or invokes them at runtime. Some native-library relocation analysis was partial, so the inventory must not be interpreted as complete native-code recovery.

REA's direct-invoke trace also identified the Java-side callers:

- `nativeCheckAddons` is called from `onResume` and after the add-on edit handler applies enable/disable/delete changes.
- `nativeSetForeground` is called through `setDiagnosticForeground(true)` on resume and `setDiagnosticForeground(false)` on pause.
- `nativeTouchControlsChanged` is called after custom touch controls are installed from the touch-controls activity result.
- `nativeTrimMemory` is called from `onTrimMemory(int)` after the Android superclass callback.

These call relationships are derived from DEX invoke instructions and decompiled method bodies; they do not establish native-side behavior.

## Java decompilation findings and repairs

REA's class/method inspection confirmed the exact DEX method descriptors and overload identities for the four app methods that had invalid `??` type placeholders in the earlier JADX export. REA did not automatically repair those bodies; it returned the same invalid Java fragments. An independent CFR pass supplied useful cross-checks, but CFR also failed to structure several exception-heavy methods, so it was not treated as authoritative source.

The following methods were rewritten in the repository's Java source using original Smali instructions, exact DEX signatures and available decompiler output as cross-checks:

- `GlProbe.report(long)` — separated the cached `String` from the reused executor register and retained timeout/error handling and executor shutdown.
- `WorkshopJoinSync.parse(String)` — restored a typed insertion-ordered requirement map and the original parsing, duplicate, limit and ordering rules.
- `WorkshopIntegrity.write(File, List<Entry>, Progress)` — separated the file-path list from the temporary `Path`, restored checksum-map validation, receipt writing and atomic replacement/cleanup.
- `UpdateInstaller.install(Context, UpdateManager, File, Candidate)` — separated the integer flag register from the `PackageInstaller.Session`, and expressed session/file/output cleanup with typed resources while retaining pre-install checks, cancellation checks, commit and failure cleanup.

The four repaired method bodies no longer contain the decompiler's `??` placeholders. The synthetic helper `UpdateInstaller$$ExternalSyntheticLambda4` also lacked its DEX constructor in the JADX source; its constructor was restored from Smali.

## Build verification and remaining limitations

Targeted `javac` checks against the DEX-derived dependency JARs and Android 35 SDK produced:

- `GlProbe.java`: compiled, 0 errors.
- `WorkshopIntegrity.java`: compiled, 0 errors.
- `UpdateInstaller.java` plus its repaired synthetic lambda helper: compiled, 0 errors.
- `WorkshopJoinSync.parse(String)`: extracted into a minimal type-compatible check, compiled and passed focused parsing/duplicate/order tests. The containing `WorkshopJoinSync.java` still has unrelated decompiler errors in its larger Workshop execution methods and synthetic helpers, so the complete class is not yet compile-clean.

The full Gradle Java compilation was also retried with the compiler error limit raised to 1,000. It still fails because the project compiles thousands of manually decompiled third-party dependency classes as source, and their JADX output contains invalid Java (including Kotlin coroutines, protobuf, OkHttp, Ktor, Steam and Bouncy Castle). Other app-package source files also need further repair. The current source tree is therefore **not yet a successful full build**.

Therefore:

- Three repaired app classes passed direct Java compilation; the parser method in the fourth passed an isolated compile and focused behavior check, but its containing class still needs more work.
- The complete project has **not** compiled successfully.
- The rebuilt APK from the previous recovery release is unchanged and has not been installed or runtime-tested.
- The rebuilt APK uses a new reconstruction signing certificate, not the original developer certificate.
- Native C/C++ source cannot be recovered from the `.so` files; the original native binaries remain preserved in the recovery archive.
- Static analysis does not prove that the APK is safe or behaves correctly at runtime.

## Next recovery work

1. Stop compiling bundled third-party dependency decompilations as app source. Identify their exact versions and replace them with appropriate Maven/Gradle dependencies where possible.
2. Continue checking the remaining app-package Java sources against their Smali methods and DEX descriptors.
3. Use the JNI address map above to guide a separate native-analysis pass on `liblauncher.so`; keep native conclusions separate from Java-source recovery.
