# Vision: Memo Monster

> **Lebendes Dokument** – wird bei jeder neuen Funktion oder Richtungsentscheidung
> aktualisiert (siehe `CLAUDE.md`). Stand: nach der 50-Feature-Ausbaustufe.

## Was ist Memo Monster?

Ein buntes Memory-Kartenspiel für Kinder von **3 bis 8 Jahren** auf Android-
Smartphones und -Tablets. Bunte, prozedural gezeichnete Monster sind die
Kartenmotive; gespielt wird allein oder zu zweit auf einem Gerät.

## Für wen?

- **3–4 Jahre**: Suchspiel-Modus (ein Ziel finden statt Paare merken),
  kleine Raster, Vorschau zum Einprägen, keinerlei Lesen nötig.
- **5–6 Jahre**: klassisches Memory in Leicht/Mittel, Sammelalbum als Antrieb.
- **7–8 Jahre**: Schwer, Klang-Memory (nach Gehör), Joker-Strategie,
  Sterne- und Rekordjagd.
- **Eltern**: Einstellungen mit Text (Ton/Musik/Vibration), Fortschritts-Reset,
  keine Überraschungen.

## Kernprinzipien (Leitplanken für jedes neue Feature)

1. **Textfrei spielbar.** Alles Spielrelevante funktioniert über Bilder, Farben,
   Töne und Animationen. Text nur in Eltern-Bereichen (Einstellungen, Dialoge).
2. **Sanfte Rückmeldungen, keine Bestrafung.** Fehlversuche wackeln kurz und
   klingen freundlich; es gibt kein „Game Over", keine harten Countdowns,
   keinen Verlust von Erspieltem.
3. **Belohnen statt drängen.** Motivation über Sammeln (Album), Sterne,
   Erfolge, freischaltbare Kartenrücken und das eigene Monster – nie über
   Druck oder künstliche Verknappung.
4. **Für Kinderhände.** Große Touch-Ziele (≥ 48 dp), klare Kontraste,
   TalkBack-Unterstützung, Portrait und Landscape.
5. **Vertrauenswürdig.** Keine Werbung, keine In-App-Käufe, keine
   Datensammlung, alles lokal auf dem Gerät.
6. **Robust.** Rotation, App-Wechsel und sogar Prozess-Tod dürfen niemals
   den Spielstand eines Kindes zerstören.

## Ist-Stand (50-Feature-Ausbaustufe)

- **Modi:** Klassik, Klang-Memory, Suchspiel, Endlos; 1–2 Spieler, wahlweise
  gegeneinander oder im Koop auf ein gemeinsames Konto.
- **Grade & Decks:** Leicht, Mittel, Schwer, Profi (6×5); Kartenmotive als
  Monster, Zahlen (Ziffer ↔ Punktemenge) oder Formen (gefüllt ↔ Umriss).
- **Belohnung:** Sammelalbum mit 16 Monstern + eigenem Monster, Fundzähler,
  Accessoires (Brille/Hut/Krone), Lieblingsmonster, 16 Erfolge, 12 Sticker
  über Tagesaufgaben, Sternenkonto, Spieltage-Serie, 8 Kartenrücken.
- **Strategie:** Joker Lupe/Blitz/Wirbel, Schütteln zum Mischen, adaptive
  Vorschauzeit, Serien-Flamme, Paar-Fortschritt.
- **Spielgefühl:** blinzelnde Monster, Spannungsmoment vor der Auflösung,
  Anstups-Reaktionen, Zwillings-Duett, Sieger-Parade, sanfte Hilfe nach drei
  Fehlversuchen, Sofort-Start beim ersten Öffnen.
- **Familie & Eltern:** Tisch-Modus, wählbare Spielfiguren, Schlafenszeit-
  Erinnerung (Opt-in), Eltern-Schloss, Fortschritts-Reset.
- **Barrierefreiheit:** TalkBack mit Auswahl- und Button-Rollen, reduzierte
  Bewegung, hoher Kontrast, Touch-Ziele ab 48 dp, Portrait und Landscape,
  Deutsch/Englisch im Spiel umschaltbar.
- **Technik:** Prozess-Tod-Sicherung über einen reinen Codec, R8-Release mit
  optionaler Signierung, monochromes Icon, CI mit JVM-Unit-Tests.

## Wohin als Nächstes? (Richtung, nicht Zusage)

Priorität hat, was Kinder aktiver macht und Familien verbindet – siehe
`docs/IDEEN.md` für den bewerteten Backlog. Nicht verhandelbar bleiben die
Kernprinzipien oben; ein Feature, das ihnen widerspricht, kommt nicht ins Spiel.
