# GadgetDB: Labor 5 einrichten

Ziel der Einrichtung: `GUI.form` lässt sich im Swing UI Designer bearbeiten und
`Main` öffnet mit Oracle ein leeres Fenster. Die Studierenden bauen die GUI und
die Abfragen selbst. Verändere bei der Einrichtung weder Quellcode, Formulare,
Tests noch Projektdateien. Löse keine Laboraufgaben und überschreibe keine lokale Arbeit.

## Voraussetzungen

1. Lies `README.md`. Arbeite im Ordner mit `pom.xml`.
   Liegt diese Datei in einem bereits geklonten Projekt, klone es nicht erneut.
   Prüfe den aktuellen Branch und vorhandene Änderungen. Für den Einstieg ist
   `main` vorgesehen. Wechsle bei abweichendem Stand nicht ungefragt den Branch.
   Fehlt der Ordner `.git`, stammt das Projekt aus dem ZIP-Download. Die Branch-Prüfung
   entfällt dann. Installiere Git dafür nicht und lege kein neues Repository an.
2. Prüfe IntelliJ IDEA, JDK 21 (mindestens 17) und `docker info`.
   Starte Docker Desktop bei Bedarf. IntelliJs integriertes Maven reicht aus.
3. Frage vor der Installation, Aktivierung oder Aktualisierung von Software und Plugins
   um Zustimmung. Fehlen dir Rechte oder Werkzeuge, nenne den nächsten manuellen Schritt.

## Oracle-Container starten

Verwende ausschließlich `grabow/oracle-free`. Bevorzuge den bisherigen Container
mit seinen Daten. Führe die folgenden Schritte im lokalen Docker-Kontext aus,
bevor du `Main` startest.

1. Liste auch gestoppte Container auf:
   `docker ps -a --format "table {{.Names}}\t{{.Image}}\t{{.Status}}\t{{.Ports}}"`.
   Prüfe für Kandidaten aus `grabow/oracle-free` (auch mit Tag) die gespeicherte
   Konfiguration, auch wenn die Spalte `PORTS` leer ist:
   `docker inspect -f "{{.Config.Image}} {{.State.Running}} {{json .HostConfig.PortBindings}}" NAME`.
   Ersetze `NAME` durch den tatsächlichen Containernamen.
2. Wähle den Container, der `1521/tcp` auf Host-Port `1521` für `127.0.0.1`
   veröffentlicht (`HostIp` leer, `0.0.0.0` oder `127.0.0.1`). Ein bloßes
   `1521/tcp` ohne Host-Port reicht nicht. Bevorzuge einen bereits laufenden,
   passenden Container. Bei Mehrdeutigkeit oder einem fremden Dienst auf Port 1521
   frage nach, statt etwas zu stoppen oder den Java-Code zu ändern.
3. Läuft der passende Container, lass ihn laufen. Ist er gestoppt, führe
   `docker start NAME` aus. Gehe in beiden Fällen direkt zu Schritt 6, ohne
   ein Image zu laden. Bei einem Startfehler kläre die Ursache, statt einen
   zweiten Container anzulegen.
4. Nur wenn kein passender Container existiert: Prüfe, ob Port 1521 frei ist,
   und prüfe das lokale Image mit `docker image inspect grabow/oracle-free:latest`.
   Erkläre bei fehlendem Mapping, dass `docker start` keine Portfreigabe ergänzt.
   Frage vor dem Anlegen eines separaten Containers um Zustimmung. Er übernimmt
   keine bisherigen Daten. Lösche, ersetze oder stoppe keinen vorhandenen Container.
5. Ist das Image lokal vorhanden, überspringe den Download. Meldet Docker ausdrücklich
   ein fehlendes Image, kündige den Download von mehreren GB bei der Rückfrage an
   und führe nach Zustimmung `docker pull docker.io/grabow/oracle-free:latest` aus.
   Bei anderen Fehlern oder fehlgeschlagenem Download halte an und melde die Ursache.
   Erstelle den Container einmalig mit einem freien Namen (hier `db-labor5`):
   `docker run --pull=never -d --name db-labor5 -p 127.0.0.1:1521:1521 -e ORACLE_PASSWORD=xyz grabow/oracle-free:latest`.
6. Prüfe für den gestarteten Container `docker port NAME 1521/tcp`.
   Warte auf `docker exec NAME healthcheck.sh FREE` (Exit-Code 0, bei Bedarf
   alle 5 Sekunden bis zu 4 Minuten erneut prüfen). Bei fehlendem Prüfskript
   prüfe die JDBC-Verbindung über `Main`, sobald Oracle bereit ist.

`Main` startet kein Docker. Im Schema `CHRIS` legt es die drei Labortabellen nur
an, wenn alle drei fehlen. Beispieldaten lädt es nur in leere Tabellen. Bei
Namenskonflikten oder unvollständigem Schema nichts löschen und Rücksprache halten.

## Swing UI Designer einrichten

Prüfe in der tatsächlich verwendeten IntelliJ-Installation das JetBrains-Plugin
**Swing UI Designer** (`com.intellij.uiDesigner`). Ist es aktiv und kompatibel,
installiere es nicht erneut. Ist es nur deaktiviert, aktiviere es unter
**Settings → Plugins → Installed**. Bei mehreren IDE-Versionen kläre die Zielversion.

**Bei geöffnetem IntelliJ oder einem Agenten innerhalb der IDE:** Öffne den
Projektordner. `.idea/externalDependencies.xml` markiert das Plugin als erforderlich.
Nutze den IntelliJ-Hinweis zur Installation oder Aktivierung. Fehlt der Hinweis,
suche unter **Settings → Plugins → Marketplace** nach **Swing UI Designer** von JetBrains.
Bitte bei Bedarf darum, die Installation oder den Neustart zu bestätigen.
Beende niemals die laufende Sitzung des Studierenden.

**Bei geschlossener IDE und externem Agenten mit Terminalzugriff:** Wenn das Plugin
fehlt, führe nach Zustimmung genau den passenden Befehl für die Zielinstallation aus.
Ermittle den tatsächlichen Pfad der App bzw. des Launchers, falls er abweicht.
Verwende den JetBrains Marketplace ohne zusätzliche Plugin-Quellen.

- macOS: `open -W -na "IntelliJ IDEA.app" --args installPlugins com.intellij.uiDesigner`
- Windows (PowerShell im `bin`-Verzeichnis der IDE): `.\idea64.exe installPlugins com.intellij.uiDesigner`
- Linux (im `bin`-Verzeichnis der IDE): `./idea.sh installPlugins com.intellij.uiDesigner`

Prüfe das Ergebnis und öffne das Projekt anschließend erneut. Bei einem
Versionskonflikt prüfe den IDE-Build und die Plugin-Kompatibilität. Nutze eine
kompatible Marketplace-Version oder schlage ein IDE-Update vor. Erzwinge keine
bestimmte Plugin-Version und umgehe keine Kompatibilitätsprüfung.

## Funktion prüfen

1. Öffne in IntelliJ den Projektordner, wähle das Projekt-JDK und lade das Maven-Projekt.
   Falls es nicht automatisch erkannt wird, verwende **Add as Maven Project** bei `pom.xml`.
   Verwende den IntelliJ-Compiler für die Swing-Formulare.
2. Öffne `src/main/java/edu/hsog/db/GUI.form`. Prüfe, dass der grafische Editor
   das leere `masterPanel` und die Komponentenpalette zeigt, nicht nur XML.
   Ohne Zugriff auf den Editor bitte den Studierenden um diese Bestätigung.
3. Starte `edu.hsog.db.Main` mit dem bereits laufenden Oracle-Service `127.0.0.1:1521/FREE`.
   Prüfe, dass das leere Fenster **GadgetDB | Labor 5** erscheint.
   Starte weder `RestoreDB.main()` noch `GuiTests` und lösche keine Daten oder Volumes.
4. Nenne den vollständigen Pfad des Projektordners mit `pom.xml`, der in IntelliJ zu öffnen ist.
   Berichte Containername und Port-Mapping sowie getrennt den Status von Designer und Anwendungsstart.
   Das Fenster allein belegt die Plugin-Funktion nicht: Es gibt eine Swing-Ersatzansicht.
   Auch ein erfolgreiches `mvn test` ersetzt diese Prüfung nicht.
