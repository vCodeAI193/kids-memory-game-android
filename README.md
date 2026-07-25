# Memo Monster 🧩👾

![Build](https://github.com/vCodeAI193/kids-memory-game-android/actions/workflows/build.yml/badge.svg)

📚 **Projekt-Dokumente:** [Vision](docs/VISION.md) · [Ideen-Backlog](docs/IDEEN.md) · [Architektur](docs/ARCHITEKTUR.md) · [50-Feature-Ausbaustufe](docs/FEATURES-50.md)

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
| Profi  | 6×5    | 30     |

## Features

- **4 Spielmodi**: Klassisches Memory, **Klang-Memory** (Paare nur nach Gehör
  finden – jede Karte spielt ihre Monster-Stimme), **Suchspiel** (einprägen,
  dann das gezeigte Monster antippen – ideal für die Jüngsten) und
  **Endlos-Modus** (gefundene Paare werden sofort ersetzt, Bestwert wird
  gespeichert).
- **3 Kartendecks** (im Klassikmodus): Monster, **Zahlen** (Ziffer ↔ gleich
  viele Punkte) und **Formen** (gefüllte Form ↔ Umriss) – Lernen ganz nebenbei.
- **Koop-Modus**: zu zweit auf ein gemeinsames Konto spielen, ohne Verlierer.
- **Joker**: Treffer-Serie 3 verdient eine Lupe (alle Karten kurz ansehen),
  Serie 5 einen Blitz (ein Paar aufdecken), Serie 7 einen Wirbel (verdeckte
  Karten neu mischen) – im Solo-Spiel von Klassik und Endlos. Einmal pro Partie
  mischt außerdem kräftiges **Schütteln** das Feld.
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
- **Erfolge & Statistiken**: sechzehn Abzeichen (erster Sieg, perfektes Spiel,
  Profi-Raster, Endlos-Serie, Spieltage, Sticker …) plus Statistiken (Partien,
  Siege, Bestzeit, Sternenkonto, Spieltage-Serie, Endlos-Bestwert).
- **Tagesaufgabe & Sticker**: jeder Kalendertag stellt eine kleine Aufgabe
  („finde dieses Monster X-mal"); der Abschluss bringt einen von zwölf Stickern.
- **Monster wachsen**: oft gefundene Monster tragen ab 5/15/30 Funden Brille,
  Hut oder Krone; ein **Lieblingsmonster** lässt sich mit Herz markieren und ist
  dann in jeder Partie dabei.
- **Karten-Themes**: acht Kartenrücken-Designs (Standard, Sterne, Regenbogen,
  Nachthimmel, Wellen, Punkte, Zickzack, Blüten), freigeschaltet über
  Gesamtsiege (0/3/10/20/30/45/60/80), Auswahl in den Einstellungen.
- **Tutorial**: textfreie Anleitung beim allerersten Spiel – eine animierte Hand
  deckt ein Beispielpaar auf.
- **Monster-Stimmen**: jedes Monster hat beim Aufdecken seine eigene Tonhöhe
  (ein Sample, 16 Stimmen über die SoundPool-Rate).
- **Einstellungen**: Umschalter für Ton, Hintergrundmusik und Vibration (persistent).
- **Austeil-Animation** der Karten und **Rotation/Landscape** ohne Spielstandsverlust;
  im Querformat ordnet sich das Feld in zwei Reihen an (kein Scrollen).
- **Lebendige Monster**: Sie blinzeln, quietschen beim Antippen, singen als
  wiedervereintes Paar ein kurzes Duett und ziehen nach dem Sieg als Parade
  über den Bildschirm. Vor der Auflösung eines Zuges gibt es einen kurzen
  Spannungsmoment.
- **Sanfte Hilfe**: Nach drei Fehlversuchen in Folge zwinkert im leichten
  Solo-Klassikmodus die Partnerkarte kurz – ohne sich umzudrehen.
- **Familie**: Tisch-Modus (Anzeige des zweiten Spielers steht auf dem Kopf),
  wählbare Spielfiguren und eine optionale Schlafenszeit-Erinnerung.
- **Barrierefreiheit**: TalkBack liest Kartenzustand, Timer, Züge, Spielerstände
  und Auswahlzustände vor; dazu **weniger Bewegung**, **hoher Kontrast** und
  Touch-Ziele ab 48 dp.
- **Eltern-Schloss**: Die Einstellungen lassen sich optional hinter einer
  kleinen Rechenaufgabe verbergen.
- **Prozess-Tod-sicher**: Eine laufende Partie wird nach App-Kill pausiert
  wiederhergestellt (SavedStateHandle).
- **Zurück-Taste kindersicher**: System-Back pausiert erst das Spiel bzw. führt
  zum Startbildschirm, statt die App zu beenden.
- **Eltern-Reset**: Fortschritt (Bestwerte, Statistiken, Album, Themes) lässt sich
  in den Einstellungen mit Bestätigungsdialog zurücksetzen.
- **Zweisprachig**: Deutsch (Standard) und Englisch – im Spiel umschaltbar,
  ohne die Systemsprache zu ändern.
- **CI + Unit-Tests**: GitHub Actions baut jeden Push (inklusive R8-Release)
  und führt die Tests für Sterne-Schwellen, Erfolge, Kartenaufbau, Spielmodi,
  Joker, Tagesaufgabe und den Save-/Restore-Rundlauf aus.
- **Release-fertig**: R8 mit Resource-Shrinking, optionale Signierung über
  Umgebungsvariablen und ein monochromes Icon für Android-13-Themed-Icons.

## Screens

1. **StartScreen** – Titel, hüpfende Monster, 1/2-Spieler-Umschalter,
   Schwierigkeitsauswahl mit Bestwert-Sternen, Play-Button, Album- und Einstellungs-Zugang
2. **GameScreen** – responsives Spielfeld mit Timer/Züge-Zähler (1P) bzw.
   Spieler-Pillen (2P), Pause und Home
3. **WinScreen** – Konfetti, jubelnde Monster, Sterne + Kennzahlen (1P) bzw.
   Endstand mit Sieger (2P), „Neue Monster!"-Reihe, „Nochmal spielen"-Button
4. **SettingsScreen** – Ton / Musik / Vibration, Tisch-Modus, Schlafenszeit,
   weniger Bewegung, hoher Kontrast, Eltern-Schloss, Sprache und Kartenrücken
5. **CollectionScreen** – Sammelalbum mit Fortschritt, Fundzähler und Herz
6. **TrophyScreen** – Statistiken, Sticker-Album und sechzehn Erfolgs-Abzeichen
7. **EditorScreen** – Monster-Werkstatt für das eigene Monster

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
- **Persistenz:** Jetpack DataStore (Preferences) für Einstellungen, Bestwerte,
  Album, Fundzähler, Sticker und Tagesaufgabe
- **Sensorik:** `SensorManager` (Beschleunigung) für „Schütteln mischt"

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
19. **Profi-Raster**: Vierte Schwierigkeitskachel wählen → 30 Karten; im
    Querformat ordnen sie sich in drei Reihen à 10 an.
20. **Endlos-Modus**: ∞-Kachel wählen → gefundene Paare werden nach kurzer
    Feier durch neue Monster ersetzt; Home beendet und speichert den Bestwert.
21. **Zahlen-/Formen-Deck**: Deck-Kachel umschalten → Paare bestehen aus Ziffer
    und Punktemenge bzw. gefüllter Form und Umriss.
22. **Koop**: Zwei Spieler wählen, Herz-Kachel aktivieren → der WinScreen zeigt
    ein gemeinsames Ergebnis ohne Sieger-Krone.
23. **Tagesaufgabe**: Auf dem Start das Monster in der Aufgaben-Pille suchen →
    Fortschrittspunkte füllen sich; nach Abschluss erscheint ein Häkchen und im
    Erfolge-Bildschirm ein neuer Sticker.
24. **Lieblingsmonster & Accessoires**: Im Album ein Herz setzen → das Monster
    ist in jeder Partie dabei; nach 5 Funden trägt es eine Brille.
25. **Schütteln**: Im Spiel das Gerät kräftig schütteln → verdeckte Karten
    werden einmalig neu gemischt.
26. **Weniger Bewegung / Hoher Kontrast**: In den Einstellungen aktivieren →
    Hüpfen, Pulsieren, Parade und Konfetti bleiben aus, Karten und Kacheln
    bekommen deutliche Ränder.
27. **Eltern-Schloss**: Aktivieren, Einstellungen verlassen und erneut öffnen →
    erst die Rechenaufgabe lösen.
28. **Sprache**: In den Einstellungen auf Englisch umschalten → alle Texte
    wechseln sofort, ohne die Systemsprache zu ändern.

## Tests & CI

```bash
./gradlew test           # JVM-Unit-Tests (Sterne, Erfolge, Decks, Modi,
                         # Joker, Tagesaufgabe, Save-/Restore-Rundlauf)
./gradlew build          # kompletter Build inkl. Tests
```

GitHub Actions (`.github/workflows/build.yml`) führt `./gradlew build` bei jedem
Push und Pull Request aus.
