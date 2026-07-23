# Memo Monster – Hinweise für Claude

Natives Android-Memory-Spiel für Kinder (3–8), Kotlin + Jetpack Compose, MVVM.
Details: `docs/ARCHITEKTUR.md` (Aufbau), `docs/VISION.md` (Prinzipien),
`docs/IDEEN.md` (Feature-Backlog).

## Dokumentations-Pflege (wichtig)

Die drei Dokumente unter `docs/` sind **lebende Dokumente**:

- Neues Feature umgesetzt → Status in `docs/IDEEN.md` aktualisieren und
  Ist-Stand in `docs/VISION.md` nachziehen.
- Neue Idee besprochen → in `docs/IDEEN.md` mit Status `💡 offen` eintragen.
- Architektur geändert (neue Schicht, neuer Mechanismus, neue Persistenz) →
  `docs/ARCHITEKTUR.md` anpassen.
- Feature-Änderungen außerdem im README (Features/Testpfad) spiegeln.

## Leitplanken (aus der Vision, nicht verhandelbar)

Textfrei spielbar · keine Bestrafung/harte Timer · Belohnen statt drängen ·
große Touch-Ziele + TalkBack · keine Werbung/IAP/Datensammlung · Spielstand
übersteht Rotation und Prozess-Tod.

## Arbeitsweise

- Entwicklungs-Branch: `claude/memo-monster-android-t84etz`; nie ungefragt
  auf andere Branches pushen.
- Strings immer in `values/strings.xml` **und** `values-en/strings.xml`
  (gleiche Namen, gleiche Platzhalter).
- Pure Logik nach `model/` legen und mit JVM-Tests abdecken
  (`app/src/test/`); CI (`.github/workflows/build.yml`) muss grün bleiben.
- In dieser Remote-Umgebung ist `dl.google.com` gesperrt → kein lokaler
  Gradle-Build; Verifikation über statisches Review + CI-Lauf nach dem Push.
