package com.crudmanager.service;

public final class EntityValidator {
    private EntityValidator() {}

    public static void validate(String name, String description) {
        if (name == null || name.trim().length() < 3 || name.trim().length() > 50) {
            throw new IllegalArgumentException("Название должно содержать от 3 до 50 символов.");
        }
        if (description != null && description.length() > 255) {
            throw new IllegalArgumentException("Описание не должно превышать 255 символов.");
        }
    }
}
