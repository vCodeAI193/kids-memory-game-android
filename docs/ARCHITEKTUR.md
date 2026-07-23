# Architektur: Memo Monster

> **Lebendes Dokument** – bei Architektur-Änderungen mitpflegen (siehe
> `CLAUDE.md`). Stand: nach Runde 6. Zielgruppe: Entwickler:innen, die das
> Projekt zum ersten Mal sehen.

## Überblick in einem Absatz

Memo Monster ist eine Single-Activity-Compose-App nach **MVVM**: Eine einzige
`GameViewModel` hält den gesamten veränderlichen Zustand (Spielstand, Navigation,
Einstellungen, Fortschritt) als Compose-States; die UI besteht aus zustandslosen
Composables, die diesen Zustand nur darstellen und Ereignisse als Callbacks
zurückmelden. Persistenz läuft über **eine** DataStore-Instanz (`GameRepository`),
kurzlebige Wiederherstellung (Prozess-Tod) über den **SavedStateHandle**.
Es gibt keine Bild-Assets: Alle Monster, Icons und Kartenrücken werden zur
Laufzeit mit Compose-`Canvas` gezeichnet; alle Sounds sind generierte WAVs.

## Schichten & Verzeichnisse

```
app/src/main/java/com/memomonster/game/
├── MainActivity.kt        # Einstieg: Theme, WindowSizeClass, Navigation (when über Screen),
│                          # BackHandler, Lifecycle-Weiterleitung an die VM
├── model/                 # Pure Kotlin, keine Android-Abhängigkeiten → JVM-testbar
│   ├── Card.kt            # Eine Karte (id, monsterId, isFaceUp, isMatched)
│   ├── GameState.kt       # Unveränderlicher Partie-Zustand + Difficulty, GameMode,
│   │                      # buildShuffledCards, pickNextSearchTarget, jokerChargesAfterMatch
│   ├── MonsterSpec.kt     # Aussehen eines Monsters (Farbe/Form/Hörner/Augen) + fromId
│   ├── GameSettings.kt / GameStats.kt / Highscore.kt / Achievement.kt
├── data/
│   └── GameRepository.kt  # Einzige DataStore-Instanz: Einstellungen, Bestwerte,
│                          # Statistiken, Album, Theme, Tutorial, eigenes Monster
├── viewmodel/
│   ├── GameViewModel.kt   # Herzstück: Spiellogik aller Modi, Timer, Navigation (Screen),
│   │                      # Joker, Sound-/Musik-/Haptik-Ansteuerung
│   └── GameStateSaver.kt  # Prozess-Tod-Sicherung (SavedStateHandle-Serialisierung)
├── audio/
│   ├── SoundManager.kt    # SoundPool-Effekte; Monster-„Stimmen" über Abspielrate
│   └── MusicManager.kt    # MediaPlayer-Loop (Hintergrundmusik)
├── feedback/
│   └── HapticManager.kt   # Vibration (API-Level-sicher)
└── ui/
    ├── theme/             # Farben (MonsterColors!), Typografie, Material3-Theme
    ├── components/        # Wiederverwendbare Bausteine (MonsterFace, MemoryCard,
    │                      # GameGrid, StarRating, PlayerBadge, TutorialOverlay, Grayscale,
    │                      # Glyphs [alle Canvas-Icons], RoundIconButton, IconValuePill,
    │                      # Format [formatTime])
    └── screens/           # Ein File pro Screen (Start, Game, Win, Settings,
                           # Collection, Trophy, Editor)
```

## Der Datenfluss (wichtigstes Konzept)

1. **Zustand**: `GameState` ist eine unveränderliche `data class`. Die VM hält ihn
   als `var state by mutableStateOf(...)` und ersetzt ihn bei jeder Änderung
   komplett (`state.copy(...)` über den Helfer `updateState`).
2. **Darstellung**: `MainActivity` liest `viewModel.screen` (ein Enum) und zeigt
   den passenden Screen; jeder Screen bekommt nur die Daten und Callbacks, die er
   braucht. Composables halten selbst keinen Spielzustand (nur lokale UI-States
   wie „ausgewählte Kachel").
3. **Ereignisse**: UI ruft VM-Funktionen (`onCardClicked`, `togglePause`,
   `useLupe` …); die VM entscheidet, ändert den Zustand, spielt Effekte.
4. **Nebenläufigkeit**: Alles läuft im `viewModelScope` (Timer-Loop, Vorschau-
   Verzögerung, Zurückdreh-Verzögerung). `busy`/`isPreviewing`/`isPaused`
   sperren Eingaben während Animationsphasen.

## Spielmodi (GameMode)

- **CLASSIC**: Zwei Karten aufdecken; `firstFlippedId` merkt die erste,
  `evaluatePair` entscheidet Treffer/Fehlversuch. 1–2 Spieler; nur hier gibt es
  Joker und Bestwerte.
- **SOUND**: Wie CLASSIC, aber `MemoryCard` zeigt eine Note statt des Monsters
  (`hideMonster`), bis das Paar gefunden ist; keine Anfangsvorschau.
- **SEARCH**: Kein Paar-Mechanismus. `searchTargetId` zeigt das gesuchte Monster
  im Header; `onSearchGuess` prüft den Tipp direkt.

## Persistenz (zwei Ebenen)

- **Dauerhaft** (`GameRepository`, DataStore „memo_monster"): Einstellungen,
  Bestwerte je Schwierigkeitsgrad, Statistiken, freigeschaltete Monster,
  Kartenrücken-Theme, Tutorial-Status, eigenes Monster. Alles als Flows
  exponiert; die VM sammelt sie im `init` in Compose-States.
- **Prozess-Tod** (`GameStateSaver` um den `SavedStateHandle`): `save()` schreibt
  bei jeder Zustandsänderung Primitive (Screen-/Mode-Name, Zähler, Karten als
  IntArray/BooleanArray); `restore()` stellt eine laufende Partie **pausiert**
  wieder her (offene, ungematchte Karten kommen zugedreht zurück). Rotation
  braucht das nicht – die Activity behält die VM (`configChanges`).

## Zeichnung & Audio

- `MonsterFace(spec)` zeichnet ein Monster rein prozedural; `MonsterSpec.fromId`
  leitet die 16 Standard-Monster eindeutig aus der ID ab (Beweis:
  `MonsterSpecTest`). Das eigene Monster nutzt `CUSTOM_MONSTER_ID` und die
  gespeicherte Spec.
- Kartenrücken: `drawCardBackTheme(theme)` in `MemoryCard.kt` (auch für die
  Vorschauen in den Einstellungen).
- Sounds liegen als generierte WAVs in `res/raw/`; die 16 Monster-Stimmen
  entstehen aus **einem** Sample über die SoundPool-Abspielrate.

## Wie füge ich … hinzu?

**… einen neuen Screen?**
1. Enum-Wert in `Screen` (GameViewModel.kt) + Navigations-Funktion in der VM.
2. Composable unter `ui/screens/`, Zweig im `when` in `MainActivity`,
   ggf. Fall im `BackHandler`.

**… ein persistentes Feld?**
1. Key + Flow + Setter in `GameRepository`.
2. State + `collect` im VM-`init`; Reset ggf. in `resetProgress()` ergänzen.

**… einen neuen Spielmodus?**
1. `GameMode`-Wert; Verhalten in `newGame`/`onCardClicked` der VM.
2. Auswahlkachel im `StartScreen`, ggf. Header-Variante im `GameScreen`.
3. Entscheiden: zählt er für Bestwerte (`submitResult`) und Statistiken?

## Qualität

- **Unit-Tests** (`app/src/test/`): pure Logik aus `model/` – Sterne-Schwellen,
  Erfolge, Deck-Invarianten, Spec-Eindeutigkeit, Joker, Suchziel.
- **CI** (`.github/workflows/build.yml`): `./gradlew build` bei jedem Push/PR.
- **Manuell**: Testpfad im README (Dinge, die man hören/sehen muss).

## Bewusste Entscheidungen

- **Eine ViewModel** statt mehrerer + DI-Framework: Die App ist klein genug,
  dass Kohäsion hier mehr wert ist als Entkopplung.
- **Keine Navigation-Library**: Ein Enum + `when` reicht für 7 Screens und
  macht Prozess-Tod-Restore trivial.
- **Keine Assets**: Prozedurale Grafik/Audio halten die APK winzig und machen
  Varianten (Editor!) zu reiner Parametrik.
