package ru.nsu.tikhonov.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Представляет учебную дисциплину и историю попыток её сдачи.
 */
public class Subject {
    private final String name;
    private final List<Grade> grades;

    /**
     * Создаёт учебную дисциплину.
     */
    public Subject(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException(
                    "Название дисциплины не может быть пустым"
            );
        }

        this.name = name.trim();
        this.grades = new ArrayList<>();
    }

    /**
     * Возвращает название дисциплины.
     */
    public String getName() {
        return name;
    }

    /**
     * Добавляет новую попытку сдачи дисциплины.
     */
    void addGrade(Grade grade) {
        if (grade == null) {
            throw new IllegalArgumentException("Оценка не может быть null");
        }

        grades.add(grade);
    }

    /**
     * Возвращает историю всех попыток сдачи дисциплины.
     */
    public List<Grade> getGrades() {
        return Collections.unmodifiableList(new ArrayList<>(grades));
    }

    /**
     * Проверяет равенство дисциплин по названию.
     */
    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }

        if (!(object instanceof Subject)) {
            return false;
        }

        Subject subject = (Subject) object;

        return name.equalsIgnoreCase(subject.name);
    }

    /**
     * Возвращает хеш-код дисциплины.
     */
    @Override
    public int hashCode() {
        return name.toLowerCase(java.util.Locale.ROOT).hashCode();
    }
}