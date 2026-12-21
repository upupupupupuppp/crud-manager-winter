
package com.crudmanager.service;

import com.crudmanager.dao.EntityDAO;
import com.crudmanager.model.Entity;

import java.sql.SQLException;
import java.util.List;
import java.util.UUID;

public class EntityService {

    private final EntityDAO entityDAO;

    public EntityService() {
        this.entityDAO = new EntityDAO();
    }

    // CREATE — создание записи
    public void createEntity(String name, String description)
            throws SQLException {

        EntityValidator.validate(name, description);

        Entity entity = new Entity(
                name.trim(),
                description == null ? "" : description.trim()
        );

        entityDAO.create(entity);
    }

    // READ — получение всех записей
    public List<Entity> getAllEntities() throws SQLException {
        return entityDAO.findAll();
    }

    // UPDATE — изменение записи
    public void updateEntity(UUID id, String name, String description)
            throws SQLException {

        EntityValidator.validate(name, description);

        Entity entity = findEntityById(id);

        if (entity == null) {
            throw new IllegalArgumentException(
                    "Запись не найдена!"
            );
        }

        entity.setName(name.trim());
        entity.setDescription(
                description == null ? "" : description.trim()
        );

        entityDAO.update(entity);
    }

    // DELETE — удаление записи
    public void deleteEntity(UUID id) throws SQLException {

        if (id == null) {
            throw new IllegalArgumentException(
                    "Не выбран объект для удаления!"
            );
        }

        entityDAO.delete(id);
    }

    // Поиск записи по ID
    public Entity findEntityById(UUID id) throws SQLException {

        if (id == null) {
            return null;
        }

        List<Entity> entities = entityDAO.findAll();

        for (Entity entity : entities) {
            if (entity.getId().equals(id)) {
                return entity;
            }
        }

        return null;
    }
}
