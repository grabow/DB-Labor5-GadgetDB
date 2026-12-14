package edu.hsog.db;

import com.opencsv.CSVReader;
import com.opencsv.exceptions.CsvValidationException;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.sql.*;
import java.util.Base64;

public class RestoreDB {
    public static void main(String[] args) {
        restoreDB();
    }

    static void fillIfEmpty() {
        try (Connection con = Globals.getPoolConnection()) {
            ensureSchema(con);
            try (Statement st = con.createStatement();
                 ResultSet rows = st.executeQuery("""
                         SELECT 1 FROM users WHERE ROWNUM = 1
                         UNION ALL SELECT 1 FROM gadgets WHERE ROWNUM = 1
                         UNION ALL SELECT 1 FROM bewertung WHERE ROWNUM = 1
                         """)) {
                if (rows.next()) return;
            }
            importData(con, false);
        } catch (SQLException e) {
            throw new IllegalStateException("Labordaten konnten nicht geladen werden.", e);
        }
    }

    private static void ensureSchema(Connection con) throws SQLException {
        // CHRIS kann noch Tabellen aus frueheren Laboren enthalten.
        try (Statement st = con.createStatement()) {
            int existing = 0;
            try (ResultSet objects = st.executeQuery("""
                    SELECT object_type FROM user_objects
                    WHERE object_name IN ('USERS', 'GADGETS', 'BEWERTUNG')
                    AND object_type NOT IN ('INDEX', 'TRIGGER')
                    """)) {
                while (objects.next()) {
                    if (!"TABLE".equals(objects.getString(1))) {
                        throw new IllegalStateException("Namenskonflikt im Schema CHRIS. Bitte im Labor nachfragen.");
                    }
                    existing++;
                }
            }
            if (existing == 0) {
                createSchema(st);
            } else if (existing != 3) {
                throw new IllegalStateException("GadgetDB ist unvollstaendig. Vorhandene Tabellen bleiben unveraendert.");
            }
            // Auch vor dem expliziten Reset gleichnamige Tabellen mit anderen Spalten erkennen.
            try (ResultSet ignored = st.executeQuery("""
                    SELECT u.email, u.passwd, g.url, g.email, g.keywords, g.description, g.cover,
                           b.email, b.url, b.gefallen, b.kommentar
                    FROM users u, gadgets g, bewertung b WHERE 1 = 0
                    """)) {
                // Nur die Spalten pruefen, keine Daten laden.
            }
        }
    }

    private static void createSchema(Statement st) throws SQLException {
        String file = "/db/Gadgets_Schema_Oracle.sql";
        try (InputStream input = RestoreDB.class.getResourceAsStream(file)) {
            if (input == null) throw new FileNotFoundException(file);
            // Die Vorlage enthaelt nur einfache, mit Semikolon abgeschlossene DDL-Anweisungen.
            String ddl = new String(input.readAllBytes(), StandardCharsets.UTF_8);
            for (String sql : ddl.split(";")) {
                if (!sql.isBlank()) st.executeUpdate(sql.strip());
            }
        } catch (IOException e) {
            throw new IllegalStateException("SQL-Vorlage fehlt. Maven-Projekt neu laden.", e);
        }
    }

    // Nur fuer explizites Zuruecksetzen und die GUI-Tests.
    public static void restoreDB() {
        try (Connection con = Globals.getPoolConnection()) {
            ensureSchema(con);
            importData(con, true);
        } catch (SQLException e) {
            throw new IllegalStateException("Zuruecksetzen fehlgeschlagen.", e);
        }
    }

    private static void importData(Connection con, boolean reset) throws SQLException {
        con.setAutoCommit(false);
        try (Statement st = con.createStatement()) {
            if (reset) {
                st.executeUpdate("DELETE FROM bewertung");
                st.executeUpdate("DELETE FROM gadgets");
                st.executeUpdate("DELETE FROM users");
            }
            load(con, "db_users.csv", "INSERT INTO users (email, passwd) VALUES (?, ?)",
                    (ps, row) -> {
                        ps.setString(1, row[0]);
                        ps.setString(2, row[1]);
                    });
            load(con, "db_gadgets.csv",
                    "INSERT INTO gadgets (url, email, keywords, description, cover) VALUES (?, ?, ?, ?, ?)",
                    (ps, row) -> {
                        ps.setString(1, row[0]);
                        ps.setString(2, row[1]);
                        ps.setString(3, row[2]);
                        ps.setString(4, row[3]);
                        ps.setBytes(5, row[4].isEmpty() ? null : Base64.getDecoder().decode(row[4]));
                    });
            load(con, "db_bewertungen.csv",
                    "INSERT INTO bewertung (email, url, gefallen, kommentar) VALUES (?, ?, ?, ?)",
                    (ps, row) -> {
                        ps.setString(1, row[0]);
                        ps.setString(2, row[1]);
                        ps.setInt(3, Integer.parseInt(row[2]));
                        ps.setString(4, row[3]);
                    });
            con.commit();
            System.out.println("Beispieldaten geladen.");
        } catch (Exception e) {
            con.rollback();
            throw new IllegalStateException("CSV-Import abgebrochen.", e);
        }
    }

    private interface RowBinder {
        void bind(PreparedStatement ps, String[] row) throws SQLException;
    }

    private static void load(Connection con, String file, String sql, RowBinder binder)
            throws SQLException, IOException, CsvValidationException {
        InputStream input = RestoreDB.class.getResourceAsStream("/" + file);
        if (input == null) throw new FileNotFoundException(file);
        try (CSVReader reader = new CSVReader(new InputStreamReader(input, StandardCharsets.UTF_8));
             PreparedStatement ps = con.prepareStatement(sql)) {
            reader.readNext(); // Kopfzeile
            String[] row;
            while ((row = reader.readNext()) != null) {
                binder.bind(ps, row);
                ps.executeUpdate();
            }
        }
    }
}
