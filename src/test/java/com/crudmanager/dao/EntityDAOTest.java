
package com.crudmanager.dao;

import com.crudmanager.database.DatabaseConnection;
import com.crudmanager.model.Entity;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class EntityDAOTest {

    private final EntityDAO dao = new EntityDAO();

    @BeforeAll
    static void setUp() {
        DatabaseConnection.initializeDatabase();
    }

    @Test
    void createAndFindAll() throws SQLException {
        Entity entity = new Entity("DAO Test", "Test description");

        dao.create(entity);

        List<Entity> entities = dao.findAll();

        assertTrue(entities.stream()
                .anyMatch(e -> e.getId().equals(entity.getId())));

        dao.delete(entity.getId());
    }

    @Test
    void updateEntity() throws SQLException {
        Entity entity = new Entity("Old Name", "Old description");
        dao.create(entity);

        entity.setName("New Name");
        entity.setDescription("New description");

        dao.update(entity);

        Entity updated = dao.findAll().stream()
                .filter(e -> e.getId().equals(entity.getId()))
                .findFirst()
                .orElseThrow();

        assertEquals("New Name", updated.getName());
        assertEquals("New description", updated.getDescription());

        dao.delete(entity.getId());
    }

    @Test
    void deleteEntity() throws SQLException {
        Entity entity = new Entity("Delete Test", "Description");
        dao.create(entity);

        dao.delete(entity.getId());

        assertFalse(dao.findAll().stream()
                .anyMatch(e -> e.getId().equals(entity.getId())));
    }

    @Test
    void createWithInvalidName() {
        Entity entity = new Entity("AB", "Description");

        assertThrows(IllegalArgumentException.class,
                () -> dao.create(entity));
    }
}
