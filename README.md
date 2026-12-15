# GadgetDB | Datenbanksysteme, Labor 5

**Einstieg: ein leeres Fenster.** Wir verwenden euren bisherigen Oracle-Container aus `grabow/oracle-free`.
Die Oberfläche bauen wir gemeinsam im Labor auf.

## Einrichtung mit KI-Agent

Der Agent (z. B. DeepSeek) klont das Projekt in den Ordner, den ihr in ihm als Workspace gewählt habt.

1. Legt einen Ordner an, z. B. `DB-Labor` in eurem Benutzerverzeichnis (unter Windows möglichst nicht in OneDrive).
2. Wählt diesen Ordner in DeepSeek über **Choose workspace** aus. Startet bei anderen Agenten
   die Sitzung in diesem Ordner.
3. Gebt diesen Auftrag ein:

```text
Klone den Branch main von https://github.com/grabow/DB-Labor5-GadgetDB.git
in den Unterordner DB-Labor5-GadgetDB des aktuellen Workspace.
Existiert der Ordner schon, überschreibe nichts und frage nach.
Ist Git nicht installiert, lade stattdessen
https://github.com/grabow/DB-Labor5-GadgetDB/archive/refs/heads/main.zip
und entpacke es so, dass pom.xml direkt in DB-Labor5-GadgetDB liegt.
Lies danach die AGENTS.md darin und richte das Projekt danach ein.
Nenne mir am Ende den vollständigen Pfad, den ich in IntelliJ öffnen muss.
```

Das Projekt liegt danach in `DB-Labor/DB-Labor5-GadgetDB`. Öffnet diesen Ordner in IntelliJ, nicht den Ordner `DB-Labor`.

Die [Agentenanleitung](AGENTS.md) enthält die Schritte für macOS, Windows und Linux.
Das Klonen allein installiert keine Plugins. Bestätigt bei Bedarf die Installation
in IntelliJ und prüft, dass sich `GUI.form` grafisch öffnen lässt.

## Vor dem Labor einmal starten

1. **Docker Desktop starten** und den [bisherigen Oracle-Container](#lokale-datenbank)
   mit Port-Mapping `1521:1521` starten. In Docker Desktop unter **Containers** nachsehen,
   nicht unter **Images** einen weiteren Container starten.
2. In IntelliJ IDEA **Get from VCS** wählen und `https://github.com/grabow/DB-Labor5-GadgetDB.git` klonen.
   **Ohne Git:** Das [ZIP herunterladen](https://github.com/grabow/DB-Labor5-GadgetDB/archive/refs/heads/main.zip),
   entpacken und in IntelliJ über **Open** den Ordner öffnen, in dem `pom.xml` liegt. Spätere Änderungen
   am Projekt bekommt ihr dann nur durch erneutes Herunterladen in einen neuen Ordner.
3. Als Projekt-SDK **JDK 21** auswählen (mindestens 17). Bei Nachfrage das Maven-Projekt laden.
   IntelliJ lädt den Oracle-JDBC-Treiber und die übrigen Bibliotheken automatisch.
4. Der **Swing UI Designer** ist als erforderliches Plugin eingetragen. Falls IntelliJ beim
   Öffnen dazu auffordert, das Plugin installieren oder aktivieren und bei Bedarf neu starten.
   Alternativ unter **Settings → Plugins** nach **Swing UI Designer** von JetBrains suchen.
   [GUI.form](src/main/java/edu/hsog/db/GUI.form) öffnen und prüfen, ob der grafische Editor
   ein leeres Panel und die Komponentenpalette zeigt. Das leere Programmfenster allein genügt nicht.
5. [Main.java](src/main/java/edu/hsog/db/Main.java) öffnen und das grüne Dreieck neben `main` anklicken.
   Oracle muss bereits bereit sein. Java startet keinen Container und lädt kein Image herunter.
   Wenn das leere Fenster **GadgetDB | Labor 5** erscheint, ist die Vorbereitung abgeschlossen.
   Schließt es über die Titelleiste. Fügt vor dem Labor noch keine Bedienelemente hinzu.

Kein manuelles SQL-Skript, kein Hinzufügen von JAR-Dateien und kein SQL Developer erforderlich.

## Im Labor

1. Wir erstellen zuerst den **Exit**-Button im Swing UI Designer und verbinden ihn in
   [GUI.java](src/main/java/edu/hsog/db/GUI.java) mit der Aktion zum Beenden.
2. Danach erstellen wir den **Count**-Button und ein Label für die Ausgabe.
3. Wir implementieren [DBQueries.count()](src/main/java/edu/hsog/db/DBQueries.java) mit JDBC.
   Mit den Beispieldaten soll ein Klick auf **Count** dann **`Count: 7`** anzeigen.

Startet die Anwendung mit dem IntelliJ-Compiler. Ohne aktiven Swing UI Designer oder bei
einem reinen Maven-Build bleibt das Fenster auch nach Änderungen an `GUI.form` leer.

Für Gadget-Bilder unterstützt [Converter](src/main/java/edu/hsog/db/Converter.java)
PNG, JPEG und WebP. Bei WebP wird nur die Vorschau skaliert. Im BLOB bleibt die
Originaldatei erhalten. Maven lädt die WebP-Bibliothek automatisch.

## Lokale Datenbank

Nutzt den vorhandenen Container aus `grabow/oracle-free` mit Service `FREE`,
Benutzer `chris` und lokalem Übungspasswort `xyz`. Alternative zu Docker Desktop im Terminal:

1. `docker ps -a` zeigt die Container. Ersetzt `NAME` unten durch den Namen eures Containers.
2. Falls gestoppt: `docker start NAME`. Falls er schon läuft, überspringt diesen Schritt.
3. `docker port NAME 1521/tcp` muss z. B. `127.0.0.1:1521` oder `0.0.0.0:1521` anzeigen.
   **`1521/tcp` allein ist kein Port-Mapping.**
4. Wartet, bis Oracle bereit ist, und startet dann `Main` in IntelliJ.

**Kein passender Container vorhanden?** Ein Neustart ergänzt kein fehlendes Port-Mapping.
Löscht den bisherigen Container nicht, denn er kann eure Daten enthalten. Ein neuer
Container übernimmt diese Daten nicht.

Nur wenn ihr einen neuen Container benötigt und Port 1521 frei ist, prüft zuerst mit
`docker image inspect grabow/oracle-free:latest`, ob das Image lokal vorhanden ist.
**Nur bei fehlendem Image** ladet ihr es von Docker Hub herunter (mehrere GB):

```sh
docker pull docker.io/grabow/oracle-free:latest
```

Erstellt anschließend einmalig den Container mit einem freien Namen:

```sh
docker run --pull=never -d --name db-labor5 -p 127.0.0.1:1521:1521 -e ORACLE_PASSWORD=xyz grabow/oracle-free:latest
```

Beim nächsten Mal genügt `docker start db-labor5`.

`Main` verbindet sich mit `127.0.0.1:1521/FREE`. Fehlen `USERS`, `GADGETS` und `BEWERTUNG`
alle drei, legt es die Tabellen aus der [SQL-Vorlage](db/Gadgets_Schema_Oracle.sql) an.
Nur wenn alle drei Tabellen leer sind, werden die Beispieldaten geladen. Bei einem
unvollständigen Schema bitte im Labor nachfragen und keine Tabellen löschen.

- **Beenden:** Das Fenster schließen. Der bisherige Oracle-Container bleibt laufen.
- **Zurücksetzen:** [RestoreDB.main()](src/main/java/edu/hsog/db/RestoreDB.java) ersetzt die Inhalte der drei Labortabellen durch die Beispieldaten. Eigene Einträge gehen dabei verloren.

## Tests

`mvn test` prüft den Starter ohne Datenbank. Die [GUI-Tests](src/test/java/edu/hsog/db/GuiTests.java)
sind für die schrittweise fertiggestellte Aufgabe gedacht. **Jeder GUI-Test setzt die Labordaten zurück**
und steuert Maus und Tastatur. **Benutzt beides während des Testlaufs nicht selbst.**

### macOS: IntelliJ IDEA für GUI-Tests freigeben

Damit die GUI-Tests Maus und Tastatur steuern können, benötigt IntelliJ IDEA unter macOS
Zugriff auf die Bedienungshilfen. Prüft diese Berechtigung vor dem ersten GUI-Test:

1. Öffnet **Systemeinstellungen → Datenschutz & Sicherheit → Bedienungshilfen**.
2. Aktiviert **IntelliJ IDEA**. Fehlt die App in der Liste, klickt auf **+**, wählt
   **IntelliJ IDEA** im Ordner **Programme** aus und klickt auf **Öffnen**.
3. Startet IntelliJ IDEA bei Bedarf neu.

### GUI-Tests starten

Setzt im Designer die Eigenschaft `name` auf `exitJBtn`, `countJBtn` bzw. `countJLbl`.
Nach der Implementierung von `count()` wählt ihr oben in IntelliJ die mitgelieferte
[JUnit-Konfiguration **Labor 5 - Count**](.run/Count.run.xml) und klickt auf **Run**.
Sie startet nur `COUNT_SHOULD_RETURN_CORRECT_NUMBER_WHEN_DATA_IS_PRESENT` und enthält
bereits die für AssertJ Swing nötige VM-Option. Ein Start direkt am Methodennamen
kann eine separate Konfiguration ohne diese Option verwenden.

**Tests beschleunigen:** Die GUI-Tests warten nach jeder simulierten Eingabe 2 Sekunden, damit ihr zuschauen könnt.
Damit sie schneller durchlaufen, setzt in [GuiTests.java](src/test/java/edu/hsog/db/GuiTests.java)
den Wert von `DELAY` (Millisekunden) herunter, z. B. auf `100`:

```java
private final int DELAY = 100;
```

Schlagen Tests danach unregelmäßig fehl, erhöht den Wert wieder.
