package ru.nsu.tikhonov.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Представляет экзаменационную сессию студента.
 */
public class ExamSession {
    private final LocalDate startDate;
    private final LocalDate endDate;
    private final List<Grade> grades;

    /**
     * Создаёт экзаменационную сессию.
     */
    public ExamSession(LocalDate startDate, LocalDate endDate) {
        if (startDate == null || endDate == null) {
            throw new IllegalArgumentException(
                    "Даты сессии не могут быть null"
            );
        }

        if (startDate.isAfter(endDate)) {
            throw new IllegalArgumentException(
                    "Дата начала не может быть позже даты окончания"
            );
        }

        this.startDate = startDate;
        this.endDate = endDate;
        this.grades = new ArrayList<>();
    }

    /**
     * Добавляет оценку в экзаменационную сессию.
     */
    public void addGrade(Grade grade) {
        if (grade == null) {
            throw new IllegalArgumentException("Оценка не может быть null");
        }

        GradeType type = grade.getGradeType();

        if (type != GradeType.EXAM
                && type != GradeType.DIFFERENTIATED_CREDIT) {
            throw new IllegalArgumentException(
                    "В экзаменационную сессию можно добавлять только экзамены "
                            + "и дифференцированные зачёты"
            );
        }

        if (grade.getDate().isBefore(startDate)
                || grade.getDate().isAfter(endDate)) {
            throw new IllegalArgumentException(
                    "Дата оценки не входит в период экзаменационной сессии"
            );
        }

        grades.add(grade);
        grade.getSubject().addGrade(grade);
    }

    /**
     * Возвращает дату начала сессии.
     */
    public LocalDate getStartDate() {
        return startDate;
    }

    /**
     * Возвращает дату окончания сессии.
     */
    public LocalDate getEndDate() {
        return endDate;
    }

    /**
     * Возвращает список оценок сессии.
     */
    public List<Grade> getGrades() {
        return Collections.unmodifiableList(
                new ArrayList<>(grades)
        );
    }
}