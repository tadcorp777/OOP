package ru.nsu.tikhonov.model;

/**
 * Представляет студента университета.
 */
public class Student {
    private final String fullName;
    private EducationType educationType;

    /**
     * Создаёт студента.
     */
    public Student(String fullName, EducationType educationType) {
        if (fullName == null || fullName.isBlank()) {
            throw new IllegalArgumentException("ФИО не может быть пустым");
        }

        if (educationType == null) {
            throw new IllegalArgumentException("Форма обучения не может быть null");
        }

        this.fullName = fullName.trim();
        this.educationType = educationType;
    }

    /**
     * Возвращает ФИО студента.
     */
    public String getFullName() {
        return fullName;
    }

    /**
     * Возвращает форму обучения.
     */
    public EducationType getEducationType() {
        return educationType;
    }

    /**
     * Изменяет форму обучения студента.
     */
    public void setEducationType(EducationType educationType) {
        if (educationType == null) {
            throw new IllegalArgumentException("Форма обучения не может быть null");
        }

        this.educationType = educationType;
    }
}