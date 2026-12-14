package edu.hsog.db;

import org.apache.commons.dbcp2.BasicDataSource;
import java.sql.Connection;
import java.sql.SQLException;

public class Globals {
    static final String JDBC_URL = "jdbc:oracle:thin:@//127.0.0.1:1521/FREE";
    private static BasicDataSource pool;

    public static synchronized void initConnectionPool() {
        if (pool != null) return;
        pool = new BasicDataSource();
        pool.setUrl(JDBC_URL);
        pool.setUsername("chris");
        pool.setPassword("xyz"); // Lokaler Laborzugang im Image grabow/oracle-free
        pool.setMaxTotal(5);
    }

    public static Connection getPoolConnection() {
        initConnectionPool();
        try {
            return pool.getConnection();
        } catch (SQLException e) {
            throw new IllegalStateException("Keine Verbindung zu 127.0.0.1:1521/FREE. "
                    + "Ist grabow/oracle-free mit Port-Mapping 1521:1521 gestartet und bereit?", e);
        }
    }
}
