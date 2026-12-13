# GDroid 0.1.31 — static APK analysis report

## Scope

Target: GDroid 0.1.31 release APK supplied for analysis. Work was performed in a Box Linux environment using APK archive inspection, Android manifest/resource decoding, JADX DEX decompilation, native ELF metadata inspection, runtime archive hash checks, and APK signature verification.

The APK was **not installed or executed**. This was static analysis only, not a dynamic malware analysis or a guarantee of safety.

## Artifact identity

- Package: `com.gmodvr.flat`
- Version: `0.1.31`
- Version code: `107`
- Native ABI: `arm64-v8a`
- Compile SDK: 35
- APK SHA-256: `c98c7128102bbd7c3ec8e1cd9b7103d1da3a3ff506c50ea0bae5111549a5d71d`
- Signature schemes: APK Signature Scheme v2 and v3 verified.
- Signer subject: `CN=Source Android Local Build`
- Signer certificate SHA-256: `4ea5579e427cd59fb16305c35f25fbbd32ce119c34d061759b94ff2c8fe03166`

The certificate subject is a build-style label, not independent proof of publisher identity.

## Package inventory

- Three DEX files.
- 35 ARM64 native libraries, including Source engine components such as `libengine.so`, `libclient.so`, `libserver.so`, `libmaterialsystem.so`, `libshaderapivulkan.so`, `libshaderapidx9.so`, `liblua_shared.so`, `libsteam_api.so`, `libSDL2.so`, and `libopenxr_loader.so`.
- Embedded `assets/runtime.zip` with 286 entries.
- Touch-control layouts and VTF preview textures.

The APK is a launcher/runtime port for Garry's Mod / Source. It does not contain the full retail Garry's Mod game data.

## Manifest and platform observations

The manifest identifies a launcher activity, a separate game activity/process, and activities/services related to downloads, Workshop browsing, mod management, touch layout editing, profiles, and updates.

Permissions include broad storage access, Internet/network state, package installation requests, microphone access, wake lock, vibration, notifications, and foreground data-sync service permissions. The manifest enables cleartext traffic at the Android policy level. The inspected updater separately restricts requests to HTTPS and an explicit host allowlist.

## Security-relevant implementation observations

- Steam session tokens are encrypted with AES/GCM using an Android Keystore key; account name is used as authenticated additional data.
- The Steam identity provider checks the caller UID and is non-exported.
- The updater checks release asset SHA-256, package identity, version/ABI metadata, and signing-certificate continuity.
- The diagnostics provider is non-exported, read-only, and validates requested paths.
- The inspected Workshop WebView SSL-error handler cancels navigation rather than proceeding through certificate errors.

## Runtime archive integrity

- Runtime ZIP SHA-256: `37dc5b501a6e849018806d0508ea3ad4b4c26c8090b91e08c5ccd4c0433c25cc`.
- 286 entries checked against the packaged manifest.
- Missing entries: 0.
- Hash mismatches: 0.

This confirms consistency with the packaged manifest; it does not prove that the files are benign.

## Limitations and conclusion

JADX reported 84 decompilation errors, so some decompiled classes/methods may be incomplete or inaccurate. Native code was inventoried but not dynamically analyzed. No obvious credential-exfiltration behavior or suspicious exported component was identified in the inspected Java layer. The defensible conclusion is **no obvious red flag found in this static pass**, not “guaranteed safe.”

The original native C/C++ source cannot be recovered exactly from compiled machine code. Decompiled source, runtime assets, original APKs, and native binaries are intentionally not included in this public reconstruction repository until redistribution permissions and licenses are confirmed.

## Analysis environment outputs

The private analysis workspace contains the original APK, APKTool decode, JADX output, native-library inventory, runtime integrity results, and a preliminary Gradle reconstruction. This public repository contains only the clean project scaffold and analysis documentation.
