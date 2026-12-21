
package com.crudmanager.database;

import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

import static org.junit.jupiter.api.Assertions.*;

class DatabaseConnectionTest {

    @Test
    void getConnectionShouldReturnValidConnection() throws Exception {
        try (Connection connection = DatabaseConnection.getConnection()) {
            assertNotNull(connection);
            assertTrue(connection.isValid(2));
        }
    }

    @Test
    void databaseShouldContainEntitiesTable() throws Exception {
        DatabaseConnection.initializeDatabase();

        try (Connection connection = DatabaseConnection.getConnection();
             Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery(
                     "SELECT name FROM sqlite_master " +
                             "WHERE type='table' AND name='entities'")) {

            assertTrue(result.next());
            assertEquals("entities", result.getString("name"));
        }
    }
}
