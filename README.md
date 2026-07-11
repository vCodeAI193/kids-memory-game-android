# Memo Monster 🧩👾

Ein buntes Memory-Kartenspiel für Kinder (3–8 Jahre), gebaut mit **Kotlin** und
**Jetpack Compose** für Android-Smartphones und -Tablets.

Kein Text zum Spielen nötig – alles läuft über Bilder, Farben und Animationen.
Die Monster werden prozedural mit Compose-Canvas gezeichnet, es sind also keine
Bild-Assets erforderlich.

## Spielprinzip

- Verdeckte Karten auf einem Raster
- Karte antippen → dreht sich um (3D-Flip) und zeigt ein Monster
- Zweite Karte antippen:
  - **Treffer** → Karten bleiben offen, leuchten auf und vergrößern sich kurz
  - **Kein Treffer** → Karten drehen sich nach kurzem Zeigen wieder zurück
- Ziel: alle Paare finden. Bei Gewinn regnet es Konfetti. 🎉

## Schwierigkeitsgrade

| Grad   | Raster | Karten |
|--------|--------|--------|
| Leicht | 4×3    | 12     |
| Mittel | 4×4    | 16     |
| Schwer | 5×4    | 20     |

## Features

- **Karten-Vorschau**: Zu Beginn zeigt das Spiel kurz alle Monster, dann werden
  die Karten verdeckt – hilft jüngeren Kindern beim Einprägen.
- **Timer & Züge-Zähler**: Zeit (mm:ss) und Züge live in der Kopfzeile.
- **Pause**: Pause-Button mit Overlay; der Timer stoppt, im Hintergrund automatisch.
- **Sternebewertung (1–3)**: fair und deterministisch anhand der Züge.
- **Bestwerte**: pro Schwierigkeitsgrad persistent gespeichert (Jetpack DataStore),
  „Neuer Rekord"-Hinweis, erreichte Sterne direkt auf dem StartScreen.
- **Einstellungen**: Umschalter für Ton, Hintergrundmusik und Vibration (persistent).
- **Austeil-Animation** der Karten und **Rotation/Landscape** ohne Spielstandsverlust.

## Screens

1. **StartScreen** – Titel, hüpfende Monster, Schwierigkeitsauswahl mit Bestwert-Sternen,
   Play-Button, Einstellungen-Zahnrad
2. **GameScreen** – responsives Spielfeld mit Timer, Züge-Zähler, Pause und Home
3. **WinScreen** – Konfetti, jubelnde Monster, Sterne, Kennzahlen (Züge/Zeit),
   „Neuer Rekord"-Badge und „Nochmal spielen"-Button
4. **SettingsScreen** – Ton / Musik / Vibration umschalten

## Technik

- **Sprache:** Kotlin
- **UI:** Jetpack Compose, Material 3
- **Architektur:** MVVM (`GameViewModel` + unveränderlicher `GameState`)
- **Min SDK:** 26 (Android 8.0) · **Target/Compile SDK:** 34
- **Build:** Gradle Kotlin DSL mit Version Catalog (`gradle/libs.versions.toml`)
- **Responsiv:** `WindowSizeClass` (Phone & Tablet)
- **Animationen:** `animateFloatAsState` + `graphicsLayer { rotationY }` für den
  Karten-Flip, Scale + Aufleuchten bei Treffern, gestaffelte Austeil-Animation
- **Konfetti:** `nl.dionsegijn:konfetti-compose:2.0.4`
- **Sound:** `SoundPool` (Flip/Treffer/Gewinn) + `MediaPlayer`-Loop für Musik in `res/raw/`
- **Haptik:** `Vibrator`/`VibratorManager` (Vibration bei Treffer)
- **Persistenz:** Jetpack DataStore (Preferences) für Einstellungen und Bestwerte

## Projektstruktur

```
app/src/main/java/com/memomonster/game/
├── MainActivity.kt              # Navigation + Lifecycle-Anbindung
├── model/
│   ├── Card.kt                  # Datenmodell einer Karte
│   ├── GameState.kt             # Spielzustand + Difficulty (inkl. Sterne-Logik)
│   ├── GameSettings.kt          # Ton/Musik/Haptik-Einstellungen
│   └── Highscore.kt             # Bestwert pro Schwierigkeitsgrad
├── data/
│   └── GameRepository.kt        # DataStore: Einstellungen + Bestwerte
├── viewmodel/
│   └── GameViewModel.kt         # Spiel, Navigation, Timer, Settings, Highscores
├── audio/
│   ├── SoundManager.kt          # SoundPool-Wrapper (Effekte)
│   └── MusicManager.kt          # MediaPlayer-Loop (Hintergrundmusik)
├── feedback/
│   └── HapticManager.kt         # Vibration
└── ui/
    ├── theme/                   # Farben, Typografie, Material3-Theme
    ├── components/
    │   ├── MonsterFace.kt       # prozedural gezeichnete Monster
    │   ├── MemoryCard.kt        # Karte mit Flip- & Austeil-Animation
    │   ├── GameGrid.kt          # responsives Raster
    │   └── StarRating.kt        # wiederverwendbare Sterne
    └── screens/
        ├── StartScreen.kt
        ├── GameScreen.kt
        ├── WinScreen.kt
        └── SettingsScreen.kt
```

## Bauen & Starten

Voraussetzung: Android SDK (API 34) und JDK 17+.

```bash
# local.properties mit dem SDK-Pfad anlegen (falls nicht vorhanden):
echo "sdk.dir=/pfad/zum/Android/sdk" > local.properties

./gradlew assembleDebug        # Debug-APK bauen
./gradlew installDebug         # auf verbundenem Gerät/Emulator installieren
```

Anschließend die App **Memo Monster** auf dem Gerät starten.
