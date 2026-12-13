package ru.nsu.tikhonov.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Представляет электронную зачётную книжку студента.
 */
public class Gradebook {
    private final Student student;
    private final List<Semester> semesters;

    /**
     * Создаёт зачётную книжку студента.
     */
    public Gradebook(Student student) {
        if (student == null) {
            throw new IllegalArgumentException("Студент не может быть null");
        }

        this.student = student;
        this.semesters = new ArrayList<>();
    }

    /**
     * Добавляет семестр в зачётную книжку.
     */
    public void addSemester(Semester semester) {
        if (semester == null) {
            throw new IllegalArgumentException("Семестр не может быть null");
        }

        for (Semester existingSemester : semesters) {
            if (existingSemester.getNumber() == semester.getNumber()) {
                throw new IllegalArgumentException(
                        "Семестр с таким номером уже существует"
                );
            }
        }

        semesters.add(semester);
    }

    /**
     * Возвращает студента, которому принадлежит зачётная книжка.
     */
    public Student getStudent() {
        return student;
    }

    /**
     * Возвращает семестры зачётной книжки.
     */
    public List<Semester> getSemesters() {
        List<Semester> result = new ArrayList<>(semesters);

        result.sort(Comparator.comparingInt(Semester::getNumber));

        return Collections.unmodifiableList(result);
    }

    /**
     * Возвращает все оценки за время обучения.
     */
    public List<Grade> getAllGrades() {
        List<Grade> result = new ArrayList<>();

        for (Semester semester : semesters) {
            result.addAll(semester.getGrades());
        }

        result.sort(Comparator.comparing(Grade::getDate));

        return Collections.unmodifiableList(result);
    }

    /**
     * Возвращает все экзаменационные сессии за время обучения.
     */
    public List<ExamSession> getAllExamSessions() {
        List<ExamSession> result = new ArrayList<>();

        for (Semester semester : semesters) {
            result.addAll(semester.getExamSessions());
        }

        result.sort(Comparator.comparing(ExamSession::getStartDate));

        return Collections.unmodifiableList(result);
    }

    /**
     * Ищет предмет по названию среди всех оценок зачётной книжки.
     */
    public Subject findSubjectByName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException(
                    "Название дисциплины не может быть пустым"
            );
        }

        for (Grade grade : getAllGrades()) {
            Subject subject = grade.getSubject();

            if (subject.getName().equalsIgnoreCase(name.trim())) {
                return subject;
            }
        }

        return null;
    }
}