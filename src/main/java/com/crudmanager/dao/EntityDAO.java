
package com.crudmanager.dao;

import com.crudmanager.database.DatabaseConnection;
import com.crudmanager.model.Entity;
import com.crudmanager.service.EntityValidator;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class EntityDAO {

    // CREATE — добавление записи
    public void create(Entity entity) throws SQLException {

        EntityValidator.validate(
                entity.getName(),
                entity.getDescription()
        );

        String sql = """
                INSERT INTO entities
                (id, name, description, created_at, updated_at)
                VALUES (?, ?, ?, ?, ?)
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, entity.getId().toString());
            statement.setString(2, entity.getName());
            statement.setString(3, entity.getDescription());
            statement.setString(4, entity.getCreatedAt().toString());
            statement.setString(5, entity.getUpdatedAt().toString());

            statement.executeUpdate();
        }
    }

    // READ — получение всех записей
    public List<Entity> findAll() throws SQLException {

        List<Entity> entities = new ArrayList<>();

        String sql = "SELECT * FROM entities ORDER BY created_at DESC";

        try (Connection connection = DatabaseConnection.getConnection();
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(sql)) {

            while (resultSet.next()) {

                Entity entity = new Entity(
                        UUID.fromString(resultSet.getString("id")),
                        resultSet.getString("name"),
                        resultSet.getString("description"),
                        LocalDateTime.parse(resultSet.getString("created_at")),
                        LocalDateTime.parse(resultSet.getString("updated_at"))
                );

                entities.add(entity);
            }
        }

        return entities;
    }

    // UPDATE — обновление записи
    public void update(Entity entity) throws SQLException {

        EntityValidator.validate(
                entity.getName(),
                entity.getDescription()
        );

        String sql = """
                UPDATE entities
                SET name = ?, description = ?, updated_at = ?
                WHERE id = ?
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, entity.getName());
            statement.setString(2, entity.getDescription());
            statement.setString(3, entity.getUpdatedAt().toString());
            statement.setString(4, entity.getId().toString());

            statement.executeUpdate();
        }
    }

    // DELETE — удаление записи
    public void delete(UUID id) throws SQLException {

        String sql = "DELETE FROM entities WHERE id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, id.toString());

            statement.executeUpdate();
        }
    }
}
