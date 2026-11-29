package ru.nsu.tikhonov.model;

/**
 * Представляет учебную дисциплину.
 */
public class Subject {
    private final String name;

    /**
     * Создаёт учебную дисциплину.
     */
    public Subject(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Название дисциплины не может быть пустым");
        }

        this.name = name;
    }

    /**
     * Возвращает название дисциплины.
     */
    public String getName() {
        return name;
    }
}