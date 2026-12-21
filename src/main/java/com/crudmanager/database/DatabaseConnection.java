
package com.crudmanager.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.nio.file.Files;
import java.nio.file.Path;

public class DatabaseConnection {

    private static final String URL =
            "jdbc:sqlite:data/crudmanager.db";

    public static Connection getConnection()
            throws SQLException {

        return DriverManager.getConnection(URL);
    }

    public static void initializeDatabase() {

        try {
            Files.createDirectories(Path.of("data"));

            try (Connection connection = getConnection();
                 Statement statement = connection.createStatement()) {

                String sql = """
                    CREATE TABLE IF NOT EXISTS entities (
                        id TEXT PRIMARY KEY,
                        name TEXT NOT NULL,
                        description TEXT,
                        created_at TEXT NOT NULL,
                        updated_at TEXT NOT NULL
                    )
                    """;

                statement.execute(sql);

                System.out.println("База данных успешно создана!");
            }

        } catch (Exception e) {
            System.out.println("Ошибка базы данных: " + e.getMessage());
            throw new RuntimeException(e);
        }
    }
}
