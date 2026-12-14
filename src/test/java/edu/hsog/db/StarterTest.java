package edu.hsog.db;

import com.opencsv.CSVReader;
import org.junit.Test;
import javax.swing.*;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.DriverManager;
import static org.junit.Assert.*;

public class StarterTest {
    @Test
    public void driverAndExampleDataAreOnClasspath() throws Exception {
        assertNotNull(DriverManager.getDriver(Globals.JDBC_URL));
        assertNotNull(getClass().getResource("/db/Gadgets_Schema_Oracle.sql"));
        assertEquals(3, rows("db_users.csv"));
        assertEquals(7, rows("db_gadgets.csv"));
        assertEquals(11, rows("db_bewertungen.csv"));
    }

    private int rows(String file) throws Exception {
        try (CSVReader reader = new CSVReader(new InputStreamReader(
                getClass().getResourceAsStream("/" + file), StandardCharsets.UTF_8))) {
            return reader.readAll().size() - 1;
        }
    }

    @Test
    public void starterPanelCanBeCreatedWithoutOracle() throws Exception {
        SwingUtilities.invokeAndWait(() -> assertNotNull(new GUI().getMasterPanel()));
    }
}
