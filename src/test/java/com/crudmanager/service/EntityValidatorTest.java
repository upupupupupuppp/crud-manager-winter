package com.crudmanager.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EntityValidatorTest {

    @Test
    void shouldAcceptValidData() {
        assertDoesNotThrow(() ->
                EntityValidator.validate("Моя запись", "Описание записи"));
    }

    @Test
    void shouldRejectNameShorterThanThreeCharacters() {
        assertThrows(IllegalArgumentException.class, () ->
                EntityValidator.validate("ab", "Описание"));
    }

    @Test
    void shouldRejectNameLongerThanFiftyCharacters() {
        String longName = "А".repeat(51);

        assertThrows(IllegalArgumentException.class, () ->
                EntityValidator.validate(longName, "Описание"));
    }

    @Test
    void shouldRejectEmptyName() {
        assertThrows(IllegalArgumentException.class, () ->
                EntityValidator.validate("", "Описание"));
    }

    @Test
    void shouldRejectNullName() {
        assertThrows(IllegalArgumentException.class, () ->
                EntityValidator.validate(null, "Описание"));
    }

    @Test
    void shouldAcceptNullDescription() {
        assertDoesNotThrow(() ->
                EntityValidator.validate("Название", null));
    }

    @Test
    void shouldRejectDescriptionLongerThan255Characters() {
        String longDescription = "А".repeat(256);

        assertThrows(IllegalArgumentException.class, () ->
                EntityValidator.validate("Название", longDescription));
    }

    @Test
    void shouldAcceptDescriptionWith255Characters() {
        String description = "А".repeat(255);

        assertDoesNotThrow(() ->
                EntityValidator.validate("Название", description));
    }
}