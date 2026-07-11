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

- **1–2 Spieler (Pass-and-Play)**: Treffer = nochmal dran, Fehlversuch = Wechsel;
  aktiver Spieler wird hervorgehoben, der WinScreen kürt den Sieger.
- **Monster-Sammelalbum**: 16 einzigartige Monster; jede gewonnene Partie schaltet
  ihre Monster dauerhaft frei. Album mit Silhouetten + Fragezeichen für Unentdeckte.
- **Karten-Vorschau**: Zu Beginn zeigt das Spiel kurz alle Monster, dann werden
  die Karten verdeckt – hilft jüngeren Kindern beim Einprägen.
- **Timer & Züge-Zähler**: Zeit (mm:ss) und Züge live in der Kopfzeile (1P-Modus).
- **Pause**: Pause-Button mit Overlay; der Timer stoppt, im Hintergrund automatisch.
- **Sternebewertung (1–3)**: fair und deterministisch anhand der Züge (1P-Modus).
- **Bestwerte**: pro Schwierigkeitsgrad persistent gespeichert (Jetpack DataStore),
  „Neuer Rekord"-Hinweis, erreichte Sterne direkt auf dem StartScreen.
- **Treffer-Serien**: steigende Tonhöhe und Mini-Konfetti ab zwei Treffern in Folge.
- **Sanfte Fehlversuch-Rückmeldung**: Karten wackeln kurz, dazu ein leiser Ton.
- **Einstellungen**: Umschalter für Ton, Hintergrundmusik und Vibration (persistent).
- **Austeil-Animation** der Karten und **Rotation/Landscape** ohne Spielstandsverlust.
- **Prozess-Tod-sicher**: Eine laufende Partie wird nach App-Kill pausiert
  wiederhergestellt (SavedStateHandle).

## Screens

1. **StartScreen** – Titel, hüpfende Monster, 1/2-Spieler-Umschalter,
   Schwierigkeitsauswahl mit Bestwert-Sternen, Play-Button, Album- und Einstellungs-Zugang
2. **GameScreen** – responsives Spielfeld mit Timer/Züge-Zähler (1P) bzw.
   Spieler-Pillen (2P), Pause und Home
3. **WinScreen** – Konfetti, jubelnde Monster, Sterne + Kennzahlen (1P) bzw.
   Endstand mit Sieger (2P), „Neue Monster!"-Reihe, „Nochmal spielen"-Button
4. **SettingsScreen** – Ton / Musik / Vibration umschalten
5. **CollectionScreen** – Sammelalbum mit Fortschritt (z. B. 9/16)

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
│   └── GameViewModel.kt         # Spiel (1–2 Spieler), Navigation, Timer, Settings,
│                                # Highscores, Album, Prozess-Tod-Restore
├── audio/
│   ├── SoundManager.kt          # SoundPool-Wrapper (Effekte)
│   └── MusicManager.kt          # MediaPlayer-Loop (Hintergrundmusik)
├── feedback/
│   └── HapticManager.kt         # Vibration
└── ui/
    ├── theme/                   # Farben, Typografie, Material3-Theme
    ├── components/
    │   ├── MonsterFace.kt       # prozedural gezeichnete Monster (16 Motive)
    │   ├── MemoryCard.kt        # Karte mit Flip-, Austeil- & Wackel-Animation
    │   ├── GameGrid.kt          # responsives Raster
    │   ├── StarRating.kt        # wiederverwendbare Sterne
    │   └── PlayerBadge.kt       # Spieler-Pillen (Avatar + Punkte)
    └── screens/
        ├── StartScreen.kt
        ├── GameScreen.kt
        ├── WinScreen.kt
        ├── SettingsScreen.kt
        └── CollectionScreen.kt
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

## Manueller Testpfad

1. **1P-Partie**: Vorschau → spielen → Fehlversuch wackelt + leiser Ton → zwei Treffer
   in Folge lösen Mini-Konfetti mit steigender Tonhöhe aus → Gewinn zeigt Sterne,
   Züge/Zeit, ggf. „Neuer Rekord!" und „Neue Monster!".
2. **2P-Partie**: Umschalter auf zwei Monster → Treffer: gleicher Spieler bleibt dran,
   Fehlversuch: Wechsel (aktive Pille pulsiert) → WinScreen zeigt Endstand + Sieger.
3. **Album**: Nach einem Sieg füllt sich das Sammelalbum; Unentdeckte bleiben graue
   Silhouetten mit Fragezeichen.
4. **Pause/Hintergrund**: Pause-Overlay stoppt den Timer; App in den Hintergrund →
   Musik und Timer pausieren.
5. **Prozess-Tod**: Partie starten, App im Task-Manager beenden, neu öffnen →
   Partie wird pausiert wiederhergestellt (offene Karten zugedreht).
6. **Einstellungen**: Ton/Musik/Vibration einzeln aus- und wieder einschalten.
