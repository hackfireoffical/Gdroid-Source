# GDroid 0.1.31 — Static APK Reverse-Engineering Report

## Scope and method
- Target: `GDroid-0.1.31.apk` from the supplied GitHub release URL.
- Analysis performed in the Box Linux desktop environment.
- Static inspection only: APK archive inventory, Android manifest decode, DEX decompilation with JADX, native ELF metadata, embedded runtime integrity checks, and APK signature verification.
- The APK was **not installed or executed**. This is not a dynamic malware analysis or a guarantee of safety.

## Artifact identity
- File size: approximately 82 MiB (82,? exact byte count available from `ls -l`).
- SHA-256: `c98c7128102bbd7c3ec8e1cd9b7103d1da3a3ff506c50ea0bae5111549a5d71d`
- Android package: `com.gmodvr.flat`
- Version: `0.1.31`, version code `107`
- Build type: release; `DEBUG=false`, `TEST_BUILD=false`
- Target native ABI: `arm64-v8a`
- Compile SDK: 35 (Android 15)
- APK signature: verified with APK Signature Scheme v2 and v3; one signer.
- Signer certificate subject: `CN=Source Android Local Build`
- Signer certificate SHA-256: `4ea5579e427cd59fb16305c35f25fbbd32ce119c34d061759b94ff2c8fe03166`

The APK signature proves the APK is internally signed and unmodified relative to that signature. The certificate subject is a build-style label, not independent proof of the publisher's identity. Do not compare it to a different GDroid build unless the expected signer fingerprint is independently confirmed.

## What the app is
GDroid is an Android launcher/runtime port for Garry's Mod (Source engine). The release notes describe native Android play with touch controls, workshop support, multiplayer improvements, and a requirement for the user's own retail Garry's Mod content. The APK does not contain the full retail game data.

The APK includes:
- Three DEX files (`classes.dex`, `classes2.dex`, `classes3.dex`).
- 35 ARM64 native libraries, including Source-engine components such as `libengine.so`, `libclient.so`, `libserver.so`, `libfilesystem_stdio.so`, `libmaterialsystem.so`, `libshaderapivulkan.so`, `libshaderapidx9.so`, `liblua_shared.so`, `libsteam_api.so`, `libSDL2.so`, and `libopenxr_loader.so`.
- An embedded `assets/runtime.zip` containing 286 runtime files and a matching SHA-256 manifest.
- Touch-control layouts and VTF preview textures.

## Android component map
The manifest declares:
- `LauncherActivity`: exported launcher entry point.
- `GameActivity`: non-exported, landscape game activity in a separate `:game` process.
- Other non-exported activities for intro, Steam downloads, Workshop browsing/queue, mod management, touch layout editing, profiles, and update settings.
- Non-exported foreground services for import, updates, and Steam downloads.
- Non-exported providers for Steam identity and diagnostic-log sharing.

## Permissions and platform behavior
Declared permissions include:
- `MANAGE_EXTERNAL_STORAGE` — broad file access for importing/using Source game folders and addons.
- `INTERNET` and `ACCESS_NETWORK_STATE` — Steam, Workshop, multiplayer-related and update operations.
- `REQUEST_INSTALL_PACKAGES` — install an app update after user confirmation.
- `RECORD_AUDIO` — consistent with in-game voice communication.
- `WAKE_LOCK`, `VIBRATE`, `POST_NOTIFICATIONS`, and foreground data-sync service permissions.
- Legacy read/write external storage permissions capped at Android 10 (API 29).

The application manifest sets `usesCleartextTraffic=true`, which permits cleartext networking at the Android app-policy level. The updater itself separately enforces HTTPS and an explicit host allowlist. I did not identify a hard-coded `http://` endpoint in the decompiled GDroid Java package, but static string searches cannot rule out dynamically supplied URLs or native-code behavior.

## Important implementation findings

### Steam credentials
- `SteamCredentialStore` stores the account name in app-private SharedPreferences.
- The saved session token is encrypted using AES/GCM/NoPadding with a key held by Android Keystore.
- The account name is also used as authenticated additional data (AAD).
- `SteamIdentityProvider` checks the caller UID against the app UID before returning session details, and the manifest marks it non-exported.

### Updates
- The updater queries the GitHub latest-release API for `tinsarfal/GDroid`.
- `UpdateHttp` restricts update traffic to HTTPS and an allowlist of GitHub asset/API hosts.
- `UpdateDownload` verifies the downloaded APK against the release asset's SHA-256 digest.
- `UpdateInstaller` checks package identity, ABI/version metadata, and that the update signing certificate matches the currently installed app before handing it to Android's package installer.

### Diagnostics
- Crash reports and diagnostic bundles are written locally.
- The share dialog text says nothing is sent until the user chooses a sharing app.
- `DiagnosticsProvider` is non-exported, serves read-only files, and validates the requested path segment against a conservative filename pattern.

### Workshop browser
- Uses Android WebView for Steam Community/Workshop browsing.
- The inspected SSL-error handler cancels navigation rather than proceeding through certificate errors.

## Embedded runtime integrity
- `assets/runtime.zip` SHA-256: `37dc5b501a6e849018806d0508ea3ad4b4c26c8090b91e08c5ccd4c0433c25cc`
- `assets/runtime.sha256` contains the same digest.
- All 286 entries in `runtime-manifest.json` were found in the ZIP and their individual SHA-256 values matched: 286 checked, 0 missing, 0 mismatches.

This confirms consistency between the embedded runtime ZIP and its packaged manifest; it does not prove that the contents are benign.

## Reverse-engineering output
- `decoded/` — APKTool-decoded manifest/resources/assets (native libraries are also in the original APK).
- `java-src/` — JADX decompilation of the DEX files; JADX reported 84 decompilation errors, so some methods/classes may be incomplete or inaccurate.
- `source/` — shallow clone of the public GitHub repository. The tracked repository currently contains only `.gitignore` and `README.md`; the Android implementation source is not published there.

## Assessment / limitations
No obvious credential exfiltration or suspicious exported component was identified in the inspected Java layer. Several sensible protections are present (Keystore-backed token encryption, same-UID identity provider, HTTPS allowlisting and update digest/signature checks). However, the app requests broad storage access and network access, and a substantial portion of its functionality is implemented in native libraries that were not dynamically analyzed. JADX also had decompilation errors. Therefore the correct conclusion is **no obvious red flag found in this static pass**, not “guaranteed safe.”

## Suggested next investigation
If deeper analysis is needed, focus on selected native library exports/strings and a controlled runtime trace on a spare test device, without entering real Steam credentials. Do not patch or redistribute the app's proprietary game/runtime components without checking the relevant licenses and permissions.
