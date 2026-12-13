# GDroid 0.1.31 — reconstruction workspace

This repository is a **best-effort reconstruction workspace**, not the original upstream source code.

The original public GDroid repository did not contain the Android app implementation. We analyzed the 0.1.31 APK and prepared this clean Android project scaffold so the missing pieces can be investigated and rebuilt collaboratively.

## Current state

- Package ID: `com.gmodvr.flat`
- Version: `0.1.31` (versionCode `107`)
- Minimum Android: API 26
- Compile/target SDK: 35
- Native ABI observed in the APK: `arm64-v8a`
- Android Gradle Plugin: 8.7.3
- Build status: **not yet verified**

## Repository contents

- Gradle project configuration.
- Minimal placeholder launcher activity and manifest.
- Reconstruction status and static analysis report.
- Notes explaining what was recovered and what still needs work.

## What is intentionally not committed

The original APK, JADX-decompiled application/library code, embedded runtime/game assets, and prebuilt native engine libraries are not included in this public repository. Those materials may be copyrighted or subject to third-party redistribution terms. They remain in the private analysis workspace; only publish them after confirming the relevant permissions and licenses.

## Important technical limitations

1. Decompiled Java is approximate and JADX reported 84 decompilation errors.
2. Native C/C++ source cannot be recovered exactly from compiled `.so` binaries.
3. The original app's runtime/game data is not the same thing as source code.
4. This clean scaffold is not yet a functional GDroid replacement. It is the starting point for rebuilding and validating components one at a time.

## Build

With JDK 17, Android SDK Platform 35, and Android Build Tools installed:

```bash
gradle assembleDebug
```

A successful build of this placeholder only verifies the scaffold, not GDroid functionality.

## Analysis provenance

Original APK SHA-256:

```
c98c7128102bbd7c3ec8e1cd9b7103d1da3a3ff506c50ea0bae5111549a5d71d
```

See [REVERSE_ENGINEERING_REPORT.md](REVERSE_ENGINEERING_REPORT.md) for the static analysis summary and limitations.
