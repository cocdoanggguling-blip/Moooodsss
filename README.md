# Astral RPG (Minecraft Forge 1.20.1)

Mod RPG untuk Minecraft Forge: level, stat, skill konstelasi, level mob, dan Astral Crater untuk meracik ramuan.

- Minecraft: 1.20.1
- Forge: 47.4.0
- Java: 17
- Mod ID: `astralrpg`

## Struktur Repositori

```
.github/workflows/build.yml     # build otomatis di GitHub Actions
build.gradle                    # ForgeGradle 6
settings.gradle
gradle.properties               # versi Minecraft/Forge dan info mod (ubah di sini)
gradlew, gradlew.bat, gradle/   # Gradle wrapper (Gradle 8.8)
src/main/java/com/astralrpg/    # kode mod
src/main/resources/
  META-INF/mods.toml            # metadata mod
  pack.mcmeta
  assets/astralrpg/lang/        # en_us, id_id
  data/astralrpg/advancements/
```

## Build di GitHub (GitHub Actions)

Workflow `build.yml` jalan otomatis setiap `push` atau pull request ke `main`, dan bisa dijalankan manual dari tab **Actions** > **Build Astral RPG** > **Run workflow**.

Mengambil jar hasil build:

1. Buka tab **Actions** di repositori, lalu klik run yang sukses (centang hijau).
2. Di bagian **Artifacts** paling bawah, unduh `astralrpg-jar`.
3. Ekstrak zip-nya, lalu taruh file `astralrpg-1.0.0.jar` di folder `mods` Minecraft Forge 1.20.1.

## Build di komputer sendiri

Butuh JDK 17.

```bash
./gradlew build        # hasil: build/libs/astralrpg-1.0.0.jar
./gradlew runClient    # jalankan game untuk uji coba
./gradlew runServer    # jalankan dedicated server
```

Untuk mengganti versi mod, versi Forge, atau info lain, edit `gradle.properties`.

## Checklist Tes dalam Game

- [ ] Actions sukses; client dan dedicated server tidak crash
- [ ] XP, level, dan poin sesuai angka
- [ ] Semua stat dan skill sesuai spesifikasi
- [ ] Data bertahan setelah mati, relog, pindah dimensi, dan pulang dari End
- [ ] Multiplayer: 2 pemain, data terpisah
- [ ] UI rapi di GUI scale 2-4
- [ ] Meracik tidak bisa menduplikasi item
- [ ] Level mob dan tahap kesulitan sesuai (uji dengan `/time add 240000`)
