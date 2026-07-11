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

## Screens

1. **StartScreen** – Titel, hüpfende Monster, Schwierigkeitsauswahl, großer Play-Button
2. **GameScreen** – responsives Spielfeld mit Züge-Zähler und Home-Button
3. **WinScreen** – Konfetti-Animation, jubelnde Monster, „Nochmal spielen“-Button

## Technik

- **Sprache:** Kotlin
- **UI:** Jetpack Compose, Material 3
- **Architektur:** MVVM (`GameViewModel` + unveränderlicher `GameState`)
- **Min SDK:** 26 (Android 8.0) · **Target/Compile SDK:** 34
- **Build:** Gradle Kotlin DSL mit Version Catalog (`gradle/libs.versions.toml`)
- **Responsiv:** `WindowSizeClass` (Phone & Tablet)
- **Animationen:** `animateFloatAsState` + `graphicsLayer { rotationY }` für den
  Karten-Flip, Scale + Aufleuchten bei Treffern
- **Konfetti:** `nl.dionsegijn:konfetti-compose:2.0.4`
- **Sound:** `SoundPool` mit Effekten in `res/raw/` (Flip, Treffer, Gewinn)

## Projektstruktur

```
app/src/main/java/com/memomonster/game/
├── MainActivity.kt              # Navigation zwischen den Screens
├── model/
│   ├── Card.kt                  # Datenmodell einer Karte
│   └── GameState.kt             # Spielzustand + Difficulty-Enum
├── viewmodel/
│   └── GameViewModel.kt         # Mischen, Paarprüfung, Gewinn, Sound
├── audio/
│   └── SoundManager.kt          # SoundPool-Wrapper
└── ui/
    ├── theme/                   # Farben, Typografie, Material3-Theme
    ├── components/
    │   ├── MonsterFace.kt       # prozedural gezeichnete Monster
    │   ├── MemoryCard.kt        # Karte mit Flip-Animation
    │   └── GameGrid.kt          # responsives Raster
    └── screens/
        ├── StartScreen.kt
        ├── GameScreen.kt
        └── WinScreen.kt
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
