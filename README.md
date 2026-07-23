# Memo Monster 🧩👾

![Build](https://github.com/vCodeAI193/kids-memory-game-android/actions/workflows/build.yml/badge.svg)

📚 **Projekt-Dokumente:** [Vision](docs/VISION.md) · [Ideen-Backlog](docs/IDEEN.md) · [Architektur](docs/ARCHITEKTUR.md)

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

- **3 Spielmodi**: Klassisches Memory, **Klang-Memory** (Paare nur nach Gehör
  finden – jede Karte spielt ihre Monster-Stimme) und **Suchspiel** (einprägen,
  dann das gezeigte Monster antippen – ideal für die Jüngsten).
- **Joker**: Treffer-Serie 3 verdient eine Lupe (alle Karten kurz ansehen),
  Serie 5 einen Blitz (ein Paar aufdecken) – nur im 1-Spieler-Klassikmodus.
- **Monster-Werkstatt**: eigenes Monster aus Farbe, Form, Hörnern und Augen
  gestalten; es bekommt eine Ehrenzelle im Album und mischt im Spiel mit.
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
- **Erfolge & Statistiken**: acht Abzeichen (z. B. erster Sieg, perfektes Spiel,
  alle Monster) plus Statistiken (Partien, Siege, Bestzeit) auf dem Trophäen-Screen.
- **Karten-Themes**: vier Kartenrücken-Designs (Standard, Sterne, Regenbogen,
  Nachthimmel), freigeschaltet über Gesamtsiege (0/3/10/20), Auswahl in den Einstellungen.
- **Tutorial**: textfreie Anleitung beim allerersten Spiel – eine animierte Hand
  deckt ein Beispielpaar auf.
- **Monster-Stimmen**: jedes Monster hat beim Aufdecken seine eigene Tonhöhe
  (ein Sample, 16 Stimmen über die SoundPool-Rate).
- **Einstellungen**: Umschalter für Ton, Hintergrundmusik und Vibration (persistent).
- **Austeil-Animation** der Karten und **Rotation/Landscape** ohne Spielstandsverlust;
  im Querformat ordnet sich das Feld in zwei Reihen an (kein Scrollen).
- **Barrierefreiheit**: TalkBack liest den Kartenzustand (verdeckt/aufgedeckt/gefunden)
  sowie Timer, Züge und Spielerstände vor.
- **Prozess-Tod-sicher**: Eine laufende Partie wird nach App-Kill pausiert
  wiederhergestellt (SavedStateHandle).
- **Zurück-Taste kindersicher**: System-Back pausiert erst das Spiel bzw. führt
  zum Startbildschirm, statt die App zu beenden.
- **Eltern-Reset**: Fortschritt (Bestwerte, Statistiken, Album, Themes) lässt sich
  in den Einstellungen mit Bestätigungsdialog zurücksetzen.
- **Zweisprachig**: Deutsch (Standard) und Englisch.
- **CI + Unit-Tests**: GitHub Actions baut jeden Push und führt die Tests für
  Sterne-Schwellen, Erfolgs-Bedingungen und Kartenaufbau aus.

## Screens

1. **StartScreen** – Titel, hüpfende Monster, 1/2-Spieler-Umschalter,
   Schwierigkeitsauswahl mit Bestwert-Sternen, Play-Button, Album- und Einstellungs-Zugang
2. **GameScreen** – responsives Spielfeld mit Timer/Züge-Zähler (1P) bzw.
   Spieler-Pillen (2P), Pause und Home
3. **WinScreen** – Konfetti, jubelnde Monster, Sterne + Kennzahlen (1P) bzw.
   Endstand mit Sieger (2P), „Neue Monster!"-Reihe, „Nochmal spielen"-Button
4. **SettingsScreen** – Ton / Musik / Vibration umschalten + Kartenrücken wählen
5. **CollectionScreen** – Sammelalbum mit Fortschritt (z. B. 9/16)
6. **TrophyScreen** – Statistiken und acht Erfolgs-Abzeichen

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
│   ├── GameStats.kt             # Spielstatistiken
│   ├── Achievement.kt           # Erfolge (aus Stats/Album/Bestwerten abgeleitet)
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
    │   │                        # + 4 Kartenrücken-Themes
    │   ├── GameGrid.kt          # responsives Raster (Portrait + Landscape)
    │   ├── StarRating.kt        # wiederverwendbare Sterne
    │   ├── PlayerBadge.kt       # Spieler-Pillen (Avatar + Punkte)
    │   ├── TutorialOverlay.kt   # textfreie Anleitung mit animierter Hand
    │   └── Grayscale.kt         # Silhouetten-Effekt (Album, Erfolge, Themes)
    └── screens/
        ├── StartScreen.kt
        ├── GameScreen.kt
        ├── WinScreen.kt
        ├── SettingsScreen.kt
        ├── CollectionScreen.kt
        └── TrophyScreen.kt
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
7. **Tutorial**: Bei frischer Installation zeigt das erste Spiel die animierte
   Anleitung; nach dem Schließen erscheint sie nie wieder.
8. **Monster-Stimmen**: Verschiedene Karten aufdecken → jedes Monster klingt
   unterschiedlich hoch.
9. **Themes**: Nach 3 Siegen das Sterne-Design in den Einstellungen wählen →
   Kartenrücken ändert sich im Spiel.
10. **Trophäen**: Pokal-Button auf dem Start → Statistiken zählen hoch,
    Abzeichen schalten sich frei (z. B. „Erster Sieg" sofort nach Sieg 1).
11. **Querformat**: Gerät im Spiel drehen → Raster ordnet sich in zwei Reihen an,
    Spielstand bleibt erhalten.
12. **TalkBack**: Karten werden als „Verdeckte Karte" bzw. „Monster Nummer X"
    vorgelesen.
13. **Zurück-Taste**: Im Spiel pausiert die erste Back-Geste, die zweite führt
    zum Start; von Unterseiten geht es zum Start statt aus der App.
14. **Reset**: In den Einstellungen „Fortschritt zurücksetzen" → Dialog bestätigen
    → Album/Erfolge/Bestwerte sind leer, Ton-Einstellungen bleiben.
15. **Klang-Memory**: Modus mit der Note wählen → Karten zeigen Noten, jede
    klingt anders; erst der Treffer enthüllt die Monster.
16. **Suchspiel**: Modus mit der Lupe wählen → nach der Vorschau das oben
    gezeigte Monster antippen; falscher Tipp wackelt nur.
17. **Joker**: Im Klassikmodus 3 Treffer in Folge erzielen → Lupen-Button wird
    aktiv (alle Karten kurz sichtbar); 5 in Folge → Blitz deckt ein Paar auf.
18. **Werkstatt**: Im Album den Stift antippen → Monster gestalten, speichern →
    eigenes Monster erscheint im Album (grüner Rahmen) und im nächsten Spiel.

## Tests & CI

```bash
./gradlew test           # JVM-Unit-Tests (Sterne, Erfolge, Kartenaufbau)
./gradlew build          # kompletter Build inkl. Tests
```

GitHub Actions (`.github/workflows/build.yml`) führt `./gradlew build` bei jedem
Push und Pull Request aus.
