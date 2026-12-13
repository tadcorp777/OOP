package ru.nsu.tikhonov.model;

/**
 * Представляет возможные значения оценок студента.
 */
public enum GradeValue {
    EXCELLENT(5),
    GOOD(4),
    SATISFACTORY(3),
    UNSATISFACTORY(2),
    PASS(null),
    FAIL(null);

    private final Integer numericValue;

    GradeValue(Integer numericValue) {
        this.numericValue = numericValue;
    }

    /**
     * Возвращает числовое значение оценки.
     */
    public Integer getNumericValue() {
        return numericValue;
    }

    /**
     * Проверяет, является ли оценка числовой.
     */
    public boolean isNumeric() {
        return numericValue != null;
    }

    /**
     * Проверяет, является ли результат положительным.
     */
    public boolean isPositive() {
        return this == EXCELLENT
                || this == GOOD
                || this == SATISFACTORY
                || this == PASS;
    }
}