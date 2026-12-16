# BlockChess for Paper

Ein eigenständiges Zwei-Spieler-Schachplugin für Paper. Es baut ein großes Blockbrett und voxelartige Figuren direkt im Minecraft-Server.

## Build

Das Projekt wird separat vom SkyPvP-Hauptplugin gebaut. GitHub Actions baut es bei Änderungen im Ordner `paper-chess` und stellt `BlockChess-1.0.0.jar` als Workflow-Artefakt bereit. Lokal im Ordner `paper-chess` mit Java 25 und Gradle:

```powershell
gradle build --no-daemon
```

Die JAR liegt danach unter `paper-chess/build/libs/` und kommt in den `plugins`-Ordner des Paper-Servers.

## Spielen

- `/chess create` erstellt das Brett an deiner Position.
- `/chess join` nimmt den ersten freien Spielerplatz ein (Weiß, dann Schwarz).
- Rechtsklick auf eine eigene Figur zeigt mögliche Züge: grün für freie Felder, rot für gegnerische Figuren.
- Rechtsklick auf ein markiertes Feld zieht die Figur.
- `/chess leave` verlässt die Partie; `/chess reset` startet sie neu.

Das Brett wird horizontal ausgerichtet: Die erste Reihe beginnt einen Block östlich und südlich vom Befehlsort; der Spieler sollte auf ebenem Boden stehen.

Regeln in dieser ersten Version: Grundzüge aller Figuren, Schlagen und Bauernumwandlung zur Dame. Rochade, en passant sowie Schach-, Matt- und Remiserkennung fehlen noch.
