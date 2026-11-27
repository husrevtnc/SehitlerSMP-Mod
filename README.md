# SehitlerSMP Mod

Fabric client mod for the **Sehitler SMP** server. It sends the installed mod and
resource pack list to the server so administrators can see what every player is
running.

## Downloads

Download the jar matching your Minecraft version from
[GitHub Releases](https://github.com/husrevtnc/SehitlerSMP-Mod/releases).
Put it in your `mods` folder together with Fabric API. **Delete any older
SehitlerSMP mod jar first** — two jars with the same mod id make Fabric refuse
to start. Fabric API is optional for launching the game, but without it the mod
cannot report the mod list to the server.

## Supported Minecraft versions

1.20, 1.20.1, 1.20.2, 1.20.3, 1.20.4, 1.20.5, 1.20.6, 1.21, 1.21.1, 1.21.2,
1.21.3, 1.21.4, 1.21.5, 1.21.6, 1.21.7, 1.21.8, 1.21.9, 1.21.10, 1.21.11,
26.1, 26.1.1, 26.1.2, 26.2

## Building

Requirements:

* Java 25 (Temurin is used automatically by `build-all.sh` if installed;
  Java 17 is enough for 1.20–1.20.4 and Java 21 for 1.20.5–1.21.11)
* Internet access the first time (Gradle/Loom downloads Minecraft and mappings)

Build every version:

```bash
./build-all.sh
# or, if you do not want to use the wrapper:
GRADLE_CMD=gradle ./build-all.sh
```

The finished jars are written to `dist/`:

```
dist/SehitlerSMPMod-1.0.0-1.20.jar
dist/SehitlerSMPMod-1.0.0-1.20.1.jar
...
dist/SehitlerSMPMod-1.0.0-26.2.jar
```

Every build log is written to `dist/build-<minecraft-version>.log`.

## Build layout

`build-all.sh` reads `versions.tsv` and copies the right source variant into
`src/main/java/.../ModPayloadSender.java` before each build. There are two
independent Gradle builds because the Loom plugin id and the Minecraft jar
format changed:

| Directory | Minecraft versions | Loom | Jar format |
| --- | --- | --- | --- |
| `build-legacy/` | 1.20 – 1.21.11 | `fabric-loom` 1.13.6 | obfuscated, official Mojang mappings |
| `build-26/` | 26.1 – 26.2 | `net.fabricmc.fabric-loom` 1.17.21 | deobfuscated, no mappings |

## Building a single version

For example, 1.21.11 (legacy build):

```bash
cp src/variants/modern/ModPayloadSender.java \
   src/main/java/net/watchandsee/sehitlersmpmod/client/ModPayloadSender.java

./gradlew -p build-legacy clean build \
  -Pminecraft_version=1.21.11 \
  -Pfabric_api_version=0.141.6+1.21.11 \
  -Ploader_version=0.20.1 \
  -Pjava_release=21 \
  -Pjava_requirement=21 \
  -Pmod_version=1.0.0-1.21.11 \
  -Pminecraft_range=1.21.11
```

And 26.2 (deobfuscated build):

```bash
cp src/variants/modern26/ModPayloadSender.java \
   src/main/java/net/watchandsee/sehitlersmpmod/client/ModPayloadSender.java

./gradlew -p build-26 clean build \
  -Pminecraft_version=26.2 \
  -Pfabric_api_version=0.161.0+26.2 \
  -Ploader_version=0.20.1 \
  -Pjava_release=25 \
  -Pjava_requirement=25 \
  -Pmod_version=1.0.0-26.2 \
  -Pminecraft_range=26.2
```

## Source variants

The networking API changed several times, so there are three tiny client
implementations:

| Variant | Minecraft versions | Networking API |
| --- | --- | --- |
| `src/variants/legacy` | 1.20 – 1.20.4 | `ClientPlayNetworking.send(ResourceLocation, FriendlyByteBuf)` |
| `src/variants/modern` | 1.20.5 – 1.21.11 | `CustomPacketPayload` + `PayloadTypeRegistry.playC2S()` |
| `src/variants/modern26` | 26.1 – 26.2 | `CustomPacketPayload` + `PayloadTypeRegistry.serverboundPlay()` |

`PayloadBuilder.java` is shared by all variants. It only reads file names; it
never reads or uploads file contents.

## Payload format

The mod sends a UTF-8 string on the `sehitlersmp:mods` channel:

```
MODS:mod1.jar\nmod2.jar|PACKS:pack1.zip\npack2.zip
```

The server plugin (`SehitlerSMP`) parses both this format and the older
comma-separated / length-prefixed formats.
