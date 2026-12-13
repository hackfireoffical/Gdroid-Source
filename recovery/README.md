# GDroid 0.1.31 bytecode recovery

`GDroid-0.1.31-smali-source.tar.gz` contains the three smali trees decoded from the APK's three DEX files. This is a readable assembly-level representation of the recovered bytecode, not the original Kotlin/Java source.

The JADX output under `app/src/main/java` is best-effort decompilation. Some methods contain invalid placeholder syntax (`??`) where JADX could not reconstruct valid Java. Therefore the conventional Gradle Java compilation currently fails. The smali representation is the reliable route for reproducing the APK's DEX behavior.

## Rebuild

Use Apktool 2.x and pass the original APK to `tools/rebuild-apk.sh`. Apktool rebuilds the decoded manifest, resources, DEX/smali, assets and native libraries into an unsigned APK. Sign the result with `apksigner` before installing. The reconstructed APK has a different signing certificate from the original, so it cannot update an installation signed by the original developer key; install it as a separate replacement only after backing up any needed app data.

Native `.so` files are preserved as binaries; their original C/C++ source is not recovered.

## Rebuild verification performed in the recovery environment

- Apktool: 2.7.0-dirty
- Android package: `com.gmodvr.flat`
- Version: `0.1.31` (versionCode `107`)
- DEX files decoded: 3
- Smali files recovered: 13,120
- Apktool rebuild: successful
- Rebuilt APK signing: APK Signature Scheme v2 and v3 verified
- Rebuilt APK SHA-256: `1ba4f9d1d6bb52b77b9ff2aa5e82a619fefefad26c21d9b652fac53db4e945f4`

The rebuilt APK was not launched on a device or emulator. APK signature verification confirms package integrity, not runtime correctness or safety.
