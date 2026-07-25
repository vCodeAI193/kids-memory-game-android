# 50 Features für Memo Monster

> **Arbeitsdokument dieser Ausbaustufe.** Es listet 50 Features, die aus der
> Vision (`docs/VISION.md`) und dem Ideen-Backlog (`docs/IDEEN.md`) abgeleitet
> sind. Jedes Feature ist erst dann fertig, wenn es umgesetzt **und** – soweit
> es reine Logik enthält – durch Tests abgesichert ist.
>
> Status: ✅ umgesetzt · 🔨 in Arbeit · 💡 offen

## Leitplanken (aus der Vision, für jedes Feature bindend)

Textfrei spielbar · keine Bestrafung, keine harten Timer · Belohnen statt
drängen · große Touch-Ziele (≥ 48 dp) + TalkBack · keine Werbung/IAP/
Datensammlung · Spielstand übersteht Rotation und Prozess-Tod.

---

## A · Lebendige Monster (Spielgefühl)

| # | Status | Feature | Abnahmekriterium |
|---|--------|---------|------------------|
| 1 | ✅ | Blinzelnde Monster | `MonsterFace(blinking = true)` schließt die Augen gelegentlich; Monster blinzeln versetzt (Seed aus Farbe/Variante). |
| 2 | ✅ | Spannungsmoment | Vor der Auflösung eines Zuges zoomen beide Karten kurz heran (`GameState.suspenseIds`), erst danach fällt die Entscheidung. |
| 3 | ✅ | Anstups-Reaktion | Monster auf Start-Bildschirm und im Album quietschen beim Antippen mit ihrer eigenen Stimme. |
| 4 | ✅ | Zwillings-Duett | Ein gefundenes Paar singt zwei Töne (gleiche Stimme, leicht versetzte Tonhöhe). |
| 5 | ✅ | Sieger-Parade | Auf dem Gewinnbildschirm ziehen die Monster der Partie über den Bildschirm; das eigene Monster führt an. |
| 6 | ✅ | Schlafenszeit-Erinnerung | Opt-in: Nach jeder fünften gewonnenen Partie einer Sitzung schlägt ein müdes Monster eine Pause vor (wegtippbar, kein Zwang). |

## B · Erste Minute & Familie

| # | Status | Feature | Abnahmekriterium |
|---|--------|---------|------------------|
| 7 | ✅ | Sofort-Start | Beim allerersten Öffnen startet direkt eine leichte Partie – kein Auswahlbildschirm vor dem ersten Spiel. |
| 8 | ✅ | Raster-Vorschau | Die Schwierigkeitskacheln zeigen das echte Kartenraster als Miniatur statt abstrakter Punkte. |
| 9 | ✅ | Sanfte Hilfe | Nach drei Fehlversuchen in Folge zwinkert im leichten 1-Spieler-Klassikmodus die Partnerkarte kurz (`shouldOfferHint`). |
| 10 | ✅ | Tisch-Modus | Zu zweit über Eck: Anzeige des zweiten Spielers steht auf dem Kopf, wenn der Tisch-Modus aktiv ist. |
| 11 | ✅ | Spieler-Avatare | Beide Spieler wählen vor der Partie ein Monster als Spielfigur; es erscheint in Pille und Endstand. |

## C · Modi, Grade & Decks

| # | Status | Feature | Abnahmekriterium |
|---|--------|---------|------------------|
| 12 | ✅ | Profi-Raster 6×5 | Vierter Schwierigkeitsgrad `EXPERT` mit 30 Karten; im Querformat drei Reihen à 10. |
| 13 | ✅ | Endlos-Modus | Gefundene Paare werden sofort durch ein neues Monsterpaar ersetzt; die Partie endet nie von selbst, Bestwert wird gespeichert. |
| 14 | ✅ | Koop-Modus | Zu zweit auf ein gemeinsames Konto spielen: ein Punktestand, abwechselnd, gemeinsamer Sieg. |
| 15 | ✅ | Zahlen-Deck | Paar = Ziffer ↔ gleich viele Punkte (Zählen lernen); im Klassikmodus wählbar. |
| 16 | ✅ | Formen-Deck | Paar = gleiche Form, einmal gefüllt, einmal als Umriss (Abstraktion); im Klassikmodus wählbar. |
| 17 | ✅ | Tagesaufgabe | Jeder Kalendertag hat eine deterministische Aufgabe („finde X× dieses Monster"); Abschluss bringt einen Sticker. |

## D · Strategie & Anspruch

| # | Status | Feature | Abnahmekriterium |
|---|--------|---------|------------------|
| 18 | ✅ | Wirbel-Joker | Serie 7 lädt einen dritten Joker, der alle verdeckten Karten neu mischt. |
| 19 | ✅ | Adaptive Vorschau | Die Vorschauzeit sinkt mit wachsender Siegzahl und steigt nach schwachen Partien – unsichtbare Schwierigkeitskurve. |
| 20 | ✅ | Serien-Flamme | Ab zwei Treffern in Folge zeigt der Kopfbereich eine wachsende Flamme mit Serienzahl. |
| 21 | ✅ | Paar-Fortschritt | Textfreier Fortschrittsbalken der gefundenen Paare im Kopfbereich. |
| 22 | ✅ | Schütteln mischt | Einmal pro Partie mischt kräftiges Schütteln das verdeckte Feld (Beschleunigungssensor). |

## E · Sammeln, Stolz & Belohnung

| # | Status | Feature | Abnahmekriterium |
|---|--------|---------|------------------|
| 23 | ✅ | Fundzähler je Monster | Wie oft jedes Monster gefunden wurde, wird dauerhaft gespeichert und im Album angezeigt. |
| 24 | ✅ | Monster wachsen | Ab 5/15/30 Funden bekommt ein Monster Brille, Hut bzw. Krone – im Album und im Spiel. |
| 25 | ✅ | Lieblingsmonster | Im Album lässt sich ein Lieblingsmonster mit Herz markieren; es kommt in jeder Partie vor. |
| 26 | ✅ | Sticker-Album | Zwölf Sticker, verdient über Tagesaufgaben; eigene Fläche im Erfolge-Bildschirm. |
| 27 | ✅ | Sternenkonto | Alle je erspielten Sterne summieren sich zu einem Sternenkonto auf dem Startbildschirm. |
| 28 | ✅ | Acht neue Erfolge | 16 statt 8 Erfolge (u. a. Profi-Raster, Endlos-Serie, Sticker, Spieltage). |
| 29 | ✅ | Vier neue Kartenrücken | 8 statt 4 Designs, gestaffelt freischaltbar. |
| 30 | ✅ | Spieltage-Serie | Aufeinanderfolgende Spieltage werden gezählt (Kalendertag-Logik, lückentolerant beim selben Tag). |

## F · Barrierefreiheit & Eltern

| # | Status | Feature | Abnahmekriterium |
|---|--------|---------|------------------|
| 31 | ✅ | Auswahl-Zustände | Alle Auswahlkacheln melden TalkBack ihren Zustand (`selected` + Rolle), Buttons ihre Rolle. |
| 32 | ✅ | Reduzierte Bewegung | Einstellung schaltet Dauer-Animationen (Hüpfen, Pulsieren, Parade, Konfetti) ab. |
| 33 | ✅ | Hoher Kontrast | Einstellung verstärkt Rahmen und Kontraste auf Karten und Kacheln. |
| 34 | ✅ | Eltern-Schloss | Die Einstellungen sind optional durch eine kleine Rechenaufgabe geschützt. |
| 35 | ✅ | Sprache umschaltbar | Deutsch/Englisch lassen sich im Spiel umschalten, ohne das Systemgerät zu ändern. |
| 36 | ✅ | Touch-Ziele ≥ 48 dp | Alle interaktiven Flächen erfüllen die Mindestgröße (zentral über `RoundIconButton` und Kachel-Mindestmaße). |
| 37 | ✅ | Erweiterte Statistik | Der Erfolge-Bildschirm zeigt zusätzlich Sternenkonto, Spieltage-Serie, Endlos-Bestwert und Sticker. |

## G · Technik, Release & Robustheit

| # | Status | Feature | Abnahmekriterium |
|---|--------|---------|------------------|
| 38 | ✅ | R8 & Resource-Shrinking | Release-Build minifiziert und schrumpft Ressourcen; CI baut Release mit. |
| 39 | ✅ | Optionale Signierung | Release wird signiert, wenn Keystore-Umgebungsvariablen gesetzt sind; sonst unsigniert baubar. |
| 40 | ✅ | Monochromes App-Icon | Themed Icons ab Android 13 über `<monochrome>`. |
| 41 | ✅ | Musik-Audiokanal | Hintergrundmusik meldet sich als `CONTENT_TYPE_MUSIC` (korrektes Lautstärke-Routing). |
| 42 | ✅ | Zustands-Kodierung | Prozess-Tod-Sicherung liegt als reiner, testbarer Codec vor und deckt alle neuen Felder ab (Deck, Modus, Joker, Avatare). |
| 43 | ✅ | Ressourcen-Hygiene | Keine ungenutzten Strings; DE- und EN-Katalog haben identische Namen und Platzhalter. |

## H · Tests & Abnahme

> **Verbindlich:** Diese Ausbaustufe gilt erst als fertig, wenn *alle* 50 Punkte
> oben auf ✅ stehen, die unten genannten Tests implementiert sind **und der
> gesamte Testlauf grün ist** (GitHub-Actions-Workflow `build.yml`, der
> `./gradlew build` inklusive aller JVM-Unit-Tests ausführt). Ein roter Lauf
> bedeutet: nachbessern und erneut prüfen, bis alles grün ist. Ein lokaler
> Gradle-Build ist in dieser Umgebung nicht möglich (`dl.google.com` gesperrt),
> deshalb ist der CI-Lauf die maßgebliche Prüfinstanz.

| # | Status | Feature | Abnahmekriterium |
|---|--------|---------|------------------|
| 44 | ✅ | Deck-Tests | Kartenaufbau für alle vier Grade und alle drei Decktypen: Paar-Invarianten, IDs = Indizes, Formen-/Zahlen-Zuordnung eindeutig, Lieblingsmonster immer dabei. |
| 45 | ✅ | Modus-Tests | Endlos-Ersetzung, Koop-Punktezählung, Suchziel-Wahl, Landscape-Raster für alle Grade. |
| 46 | ✅ | Strategie-Tests | Joker-Vergabe inkl. Wirbel, adaptive Vorschauzeit, Mischen der verdeckten Karten (Permutations-Invarianten). |
| 47 | ✅ | Sammel-Tests | Fundzähler, Accessoire-Schwellen, Sticker-Vergabe, Tagesaufgabe (deterministisch), Spieltage-Serie, Sternenkonto. |
| 48 | ✅ | Erfolgs-Tests | Alle 16 Erfolge: gesperrt bei zu geringen Werten, frei genau ab der Schwelle. |
| 49 | ✅ | Zustands-Tests | Save-/Restore-Rundlauf über den reinen Codec inklusive aller neuen Felder und defekter Eingaben. |
| 50 | ✅ | Grüner CI-Lauf | `./gradlew build` läuft in GitHub Actions ohne Fehler; Testberichte werden bei Fehlern hochgeladen. |

---

## Prüfprotokoll

Wird während der Umsetzung gefüllt: pro Batch die umgesetzten Punkte und das
Ergebnis des zugehörigen CI-Laufs (nur echte, tatsächlich beobachtete Läufe).

| Batch | Umgesetzte Punkte | CI-Ergebnis |
|-------|-------------------|-------------|
| 1 | 1–11 sowie Teile von 31 | grün (Lauf #9, `b5d0821`) |
| 2 | 12–19, 22, 42 und Tests 44–47, 49 | grün (Lauf #11, `1cf6681`) |
| 3+4 | 20–21, 23–41, 43 und Test 48 | grün (Lauf #13, `93b881a`) |
| Feinschliff | Hoher Kontrast auf Kacheln, README, Architektur | grün (Lauf #14, `e5604bb`) |
| Korrektur 1 | Lern-Decks auf Klassik begrenzt (Symbolzuordnung) | grün (Lauf #16, `79ba9f0`) |
| Korrektur 2 | `effectiveDeckFor` als reine Funktion samt Test | grün (Lauf #18, `4402391`) |
| Korrektur 3 | Tagesaufgabe: Anzahl variiert wieder (2/3/4) | grün (Lauf #20, `e4c5bb6`) |

**Abnahme:** Alle 50 Punkte stehen auf ✅. Der Workflow `build.yml` führt
`./gradlew build` aus – Debug- und Release-Build (mit R8) sowie alle
JVM-Unit-Tests – und ist auf dem Kopf-Commit `e4c5bb6` grün durchgelaufen
(Lauf #20, Schritt „Build and run unit tests": success).

### Testumfang

| Testklasse | Prüft |
|------------|-------|
| `GameLogicTest` | Deck-Invarianten, Vorschau-Zustand, Querformat |
| `DifficultyTest` | Rastergrößen und Sterne-Schwellen aller Grade |
| `DeckAndModeTest` | Profi-Raster, Darstellungsvarianten, Lieblingsmonster, Symbolindizes, Endlos-Ersetzung, Mischen, Wirbel, adaptive Vorschau, Deck-Regel |
| `GameModeTest` | Suchziel-Wahl, Joker-Vergabe, eigenes Monster im Deck |
| `CollectionProgressTest` | Tagesaufgabe, Sticker, Spieltage-Serie, Accessoire-Schwellen |
| `AchievementTest` / `AchievementExtraTest` | alle 16 Erfolge inkl. Grenzwerte |
| `GameStateCodecTest` | Save-/Restore-Rundlauf, transiente Felder, defekte Daten |
| `FeelAndFamilyTest` | sanfte Hilfe, Spielfiguren-Wahl |
| `HighscoreTest` / `MonsterSpecTest` | Bestwert-Vergleich, Eindeutigkeit der 16 Monster |
