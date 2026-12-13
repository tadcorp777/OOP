package ru.nsu.tikhonov.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Представляет семестр обучения студента.
 */
public class Semester {
    private final int number;
    private final List<Grade> grades;
    private final List<ExamSession> examSessions;

    /**
     * Создаёт семестр.
     */
    public Semester(int number) {
        if (number <= 0) {
            throw new IllegalArgumentException(
                    "Номер семестра должен быть положительным"
            );
        }

        this.number = number;
        this.grades = new ArrayList<>();
        this.examSessions = new ArrayList<>();
    }

    /**
     * Добавляет обычную оценку в семестр.
     */
    public void addGrade(Grade grade) {
        if (grade == null) {
            throw new IllegalArgumentException("Оценка не может быть null");
        }

        GradeType type = grade.getGradeType();

        if (type == GradeType.EXAM
                || type == GradeType.DIFFERENTIATED_CREDIT) {
            throw new IllegalArgumentException(
                    "Экзамены и дифференцированные зачёты необходимо добавлять в ExamSession"
            );
        }

        grades.add(grade);
        grade.getSubject().addGrade(grade);
    }

    /**
     * Добавляет экзаменационную сессию в семестр.
     */
    public void addExamSession(ExamSession examSession) {
        if (examSession == null) {
            throw new IllegalArgumentException(
                    "Экзаменационная сессия не может быть null"
            );
        }

        examSessions.add(examSession);
    }

    /**
     * Возвращает номер семестра.
     */
    public int getNumber() {
        return number;
    }

    /**
     * Возвращает все оценки семестра, включая оценки сессий.
     */
    public List<Grade> getGrades() {
        List<Grade> result = new ArrayList<>(grades);

        for (ExamSession session : examSessions) {
            result.addAll(session.getGrades());
        }

        result.sort(Comparator.comparing(Grade::getDate));

        return Collections.unmodifiableList(result);
    }

    /**
     * Возвращает экзаменационные сессии семестра.
     */
    public List<ExamSession> getExamSessions() {
        return Collections.unmodifiableList(
                new ArrayList<>(examSessions)
        );
    }
}