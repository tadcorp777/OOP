package ru.nsu.tikhonov.model;

import java.time.LocalDate;

/**
 * Представляет оценку студента по определённой дисциплине.
 */
public class Grade {
    private final Subject subject;
    private final GradeType gradeType;
    private final GradeValue gradeValue;
    private final LocalDate date;

    /**
     * Создаёт запись об оценке.
     */
    public Grade(
            Subject subject,
            GradeType gradeType,
            GradeValue gradeValue,
            LocalDate date
    ) {
        if (subject == null || gradeType == null ||
                gradeValue == null || date == null) {
            throw new IllegalArgumentException("Поля оценки не могут быть null");
        }

        this.subject = subject;
        this.gradeType = gradeType;
        this.gradeValue = gradeValue;
        this.date = date;
    }

    /**
     * Возвращает дисциплину.
     */
    public Subject getSubject() {
        return subject;
    }

    /**
     * Возвращает вид контроля.
     */
    public GradeType getGradeType() {
        return gradeType;
    }

    /**
     * Возвращает значение оценки.
     */
    public GradeValue getGradeValue() {
        return gradeValue;
    }

    /**
     * Возвращает дату получения оценки.
     */
    public LocalDate getDate() {
        return date;
    }
}