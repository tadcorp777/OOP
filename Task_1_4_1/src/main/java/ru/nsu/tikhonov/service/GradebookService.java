package ru.nsu.tikhonov.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import ru.nsu.tikhonov.model.EducationType;
import ru.nsu.tikhonov.model.ExamSession;
import ru.nsu.tikhonov.model.Grade;
import ru.nsu.tikhonov.model.Gradebook;
import ru.nsu.tikhonov.model.GradeType;
import ru.nsu.tikhonov.model.Student;
import ru.nsu.tikhonov.model.Semester;
import ru.nsu.tikhonov.model.GradeValue;

/**
 * Содержит бизнес-логику работы с электронной зачётной книжкой.
 */
public class GradebookService {

    /**
     * Вычисляет средний балл студента за всё время обучения.
     */
    public double calculateAverageGrade(Gradebook gradebook) {
        if (gradebook == null) {
            throw new IllegalArgumentException("Зачётная книжка не может быть null");
        }

        int sum = 0;
        int count = 0;

        for (Grade grade : gradebook.getAllGrades()) {
            GradeValue value = grade.getGradeValue();

            if (value.isNumeric()) {
                sum += value.getNumericValue();
                count++;
            }
        }

        if (count == 0) {
            return 0.0;
        }

        return (double) sum / count;
    }

    /**
     * Проверяет возможность перевода студента с платной формы
     * обучения на бюджетную.
     */
    public boolean canTransferToBudget(Gradebook gradebook) {
        if (gradebook == null) {
            throw new IllegalArgumentException("Зачётная книжка не может быть null");
        }

        Student student = gradebook.getStudent();

        if (student.getEducationType() != EducationType.PAID) {
            return false;
        }

        List<ExamSession> sessions = gradebook.getAllExamSessions();

        if (sessions.size() < 2) {
            return false;
        }

        int size = sessions.size();

        for (int i = size - 2; i < size; i++) {
            ExamSession session = sessions.get(i);

            for (Grade grade : session.getGrades()) {
                if (grade.getGradeType() == GradeType.EXAM
                        && grade.getGradeValue() == GradeValue.SATISFACTORY) {
                    return false;
                }
            }
        }

        return true;
    }

    /**
     * Проверяет возможность получения красного диплома.
     */
    public boolean canGetRedDiploma(Gradebook gradebook) {
        if (gradebook == null) {
            throw new IllegalArgumentException("Зачётная книжка не может быть null");
        }

        List<Grade> finalGrades = getLastGradesBySubject(gradebook);

        if (finalGrades.isEmpty()) {
            return false;
        }

        int excellentCount = 0;

        for (Grade grade : finalGrades) {
            GradeValue value = grade.getGradeValue();

            if (value == GradeValue.SATISFACTORY
                    || value == GradeValue.UNSATISFACTORY) {
                return false;
            }

            if (value == GradeValue.EXCELLENT) {
                excellentCount++;
            }
        }

        if (excellentCount * 100 < finalGrades.size() * 75) {
            return false;
        }

        return hasExcellentQualificationWork(gradebook);
    }

    /**
     * Проверяет возможность получения повышенной стипендии
     * в текущем семестре.
     */
    public boolean canGetIncreasedScholarship(Gradebook gradebook) {
        if (gradebook == null) {
            throw new IllegalArgumentException("Зачётная книжка не может быть null");
        }

        List<Semester> semesters = gradebook.getSemesters();

        if (semesters.isEmpty()) {
            return false;
        }

        Semester currentSemester = semesters.get(semesters.size() - 1);
        List<Grade> grades = currentSemester.getGrades();

        boolean hasNumericGrade = false;

        for (Grade grade : grades) {
            GradeValue value = grade.getGradeValue();

            if (value == GradeValue.FAIL
                    || value == GradeValue.SATISFACTORY
                    || value == GradeValue.UNSATISFACTORY) {
                return false;
            }

            if (value.isNumeric()) {
                hasNumericGrade = true;

                if (value != GradeValue.EXCELLENT) {
                    return false;
                }
            }
        }

        return hasNumericGrade;
    }

    /**
     * Получает последние оценки по каждой дисциплине.
     */
    private List<Grade> getLastGradesBySubject(Gradebook gradebook) {
        Map<String, Grade> lastGrades = new HashMap<>();

        for (Grade grade : gradebook.getAllGrades()) {
            if (grade.getGradeType() == GradeType.QUALIFICATION_WORK) {
                continue;
            }

            if (!grade.getGradeValue().isNumeric()) {
                continue;
            }

            String subjectName = grade.getSubject().getName();
            Grade previousGrade = lastGrades.get(subjectName);

            if (previousGrade == null
                    || !grade.getDate().isBefore(previousGrade.getDate())) {
                lastGrades.put(subjectName, grade);
            }
        }

        return new ArrayList<>(lastGrades.values());
    }

    /**
     * Проверяет последнюю выставленную оценку
     * за квалификационную работу.
     */
    private boolean hasExcellentQualificationWork(Gradebook gradebook) {
        Grade qualificationWork = null;

        for (Grade grade : gradebook.getAllGrades()) {
            if (grade.getGradeType() == GradeType.QUALIFICATION_WORK) {
                if (qualificationWork == null
                        || !grade.getDate().isBefore(qualificationWork.getDate())) {
                    qualificationWork = grade;
                }
            }
        }

        return qualificationWork == null
                || qualificationWork.getGradeValue() == GradeValue.EXCELLENT;
    }
}