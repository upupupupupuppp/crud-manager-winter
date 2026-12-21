
package com.crudmanager.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class EntityTest {

    @Test
    void createEntity() {
        Entity entity = new Entity("Test name", "Test description");

        assertNotNull(entity.getId());
        assertEquals("Test name", entity.getName());
        assertEquals("Test description", entity.getDescription());
        assertNotNull(entity.getCreatedAt());
        assertNotNull(entity.getUpdatedAt());
    }

    @Test
    void createEntityWithExistingData() {
        UUID id = UUID.randomUUID();
        LocalDateTime created = LocalDateTime.now().minusDays(1);
        LocalDateTime updated = LocalDateTime.now();

        Entity entity = new Entity(
                id, "Existing name", "Existing description",
                created, updated
        );

        assertEquals(id, entity.getId());
        assertEquals("Existing name", entity.getName());
        assertEquals("Existing description", entity.getDescription());
        assertEquals(created, entity.getCreatedAt());
        assertEquals(updated, entity.getUpdatedAt());
    }

    @Test
    void setName() {
        Entity entity = new Entity("Old name", "Description");

        entity.setName("New name");

        assertEquals("New name", entity.getName());
        assertNotNull(entity.getUpdatedAt());
    }

    @Test
    void setDescription() {
        Entity entity = new Entity("Name", "Old description");

        entity.setDescription("New description");

        assertEquals("New description", entity.getDescription());
        assertNotNull(entity.getUpdatedAt());
    }
}
