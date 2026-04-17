package org.example.database;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {
    private static final String DATA_DIR = "data";
    private static final String DB_FILE = "students.db";
    private static final String JDBC_PREFIX = "jdbc:sqlite:";

    public static Connection connect() throws SQLException {
        try {
            Files.createDirectories(Path.of(DATA_DIR));
        } catch (Exception e) {
            e.printStackTrace();
        }
        String dbPath = Path.of(DATA_DIR, DB_FILE).toAbsolutePath().toString();
        String url = JDBC_PREFIX + dbPath + "?journal_mode=WAL";
        return DriverManager.getConnection(url);
    }
}
