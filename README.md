
## Bytecode-level recovery and APK rebuild

The complete DEX disassembly is archived in [`recovery/GDroid-0.1.31-smali-source.tar.gz`](recovery/GDroid-0.1.31-smali-source.tar.gz). The JADX Java output is incomplete and contains decompiler placeholders, so it is not currently a clean Gradle-compilable source tree. See [`recovery/README.md`](recovery/README.md) and [`tools/rebuild-apk.sh`](tools/rebuild-apk.sh) for the reliable Apktool rebuild route.


Additional REA static-analysis findings and targeted Java-source repairs: [`recovery/REA_ANALYSIS.md`](recovery/REA_ANALYSIS.md).

## Working Gradle build

See [recovery/GRADLE_BUILD.md](recovery/GRADLE_BUILD.md) for the verified Gradle build path. The app packages recovered DEX-derived bytecode while the incomplete JADX Java listing remains for reference.
