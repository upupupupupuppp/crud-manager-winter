
package com.crudmanager.service;

import com.crudmanager.database.DatabaseConnection;
import com.crudmanager.model.Entity;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class EntityServiceTest {

    private final EntityService service = new EntityService();

    @BeforeAll
    static void setUp() {
        DatabaseConnection.initializeDatabase();
    }

    @Test
    void createEntity() throws SQLException {
        String name = "Service " + UUID.randomUUID();

        service.createEntity(name, "Test description");

        List<Entity> entities = service.getAllEntities();

        assertTrue(entities.stream()
                .anyMatch(e -> e.getName().equals(name)));
    }

    @Test
    void updateEntity() throws SQLException {
        String name = "Before " + UUID.randomUUID();

        service.createEntity(name, "Old description");

        Entity entity = service.getAllEntities().stream()
                .filter(e -> e.getName().equals(name))
                .findFirst()
                .orElseThrow();

        service.updateEntity(
                entity.getId(),
                "Updated name",
                "Updated description"
        );

        Entity updated = service.findEntityById(entity.getId());

        assertNotNull(updated);
        assertEquals("Updated name", updated.getName());
        assertEquals("Updated description", updated.getDescription());

        service.deleteEntity(entity.getId());
    }

    @Test
    void deleteEntity() throws SQLException {
        String name = "Delete " + UUID.randomUUID();

        service.createEntity(name, "Description");

        Entity entity = service.getAllEntities().stream()
                .filter(e -> e.getName().equals(name))
                .findFirst()
                .orElseThrow();

        service.deleteEntity(entity.getId());

        assertNull(service.findEntityById(entity.getId()));
    }

    @Test
    void findEntityById() throws SQLException {
        String name = "Find " + UUID.randomUUID();

        service.createEntity(name, "Description");

        Entity entity = service.getAllEntities().stream()
                .filter(e -> e.getName().equals(name))
                .findFirst()
                .orElseThrow();

        Entity found = service.findEntityById(entity.getId());

        assertNotNull(found);
        assertEquals(name, found.getName());

        service.deleteEntity(entity.getId());
    }

    @Test
    void findEntityByNullId() throws SQLException {
        assertNull(service.findEntityById(null));
    }

    @Test
    void deleteEntityWithNullId() {
        assertThrows(IllegalArgumentException.class,
                () -> service.deleteEntity(null));
    }

    @Test
    void updateNonExistingEntity() {
        assertThrows(IllegalArgumentException.class,
                () -> service.updateEntity(
                        UUID.randomUUID(),
                        "Valid name",
                        "Description"
                ));
    }

    @Test
    void createEntityWithInvalidName() {
        assertThrows(IllegalArgumentException.class,
                () -> service.createEntity("AB", "Description"));
    }
}
