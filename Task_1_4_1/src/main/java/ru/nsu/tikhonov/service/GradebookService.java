package ru.nsu.tikhonov.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import ru.nsu.tikhonov.model.EducationType;
import ru.nsu.tikhonov.model.ExamSession;
import ru.nsu.tikhonov.model.Grade;
import ru.nsu.tikhonov.model.GradeType;
import ru.nsu.tikhonov.model.GradeValue;
import ru.nsu.tikhonov.model.Gradebook;
import ru.nsu.tikhonov.model.Semester;
import ru.nsu.tikhonov.model.Student;

/**
 * Содержит бизнес-логику работы с электронной зачётной книжкой.
 */
public class GradebookService {

    /**
     * Вычисляет средний балл студента за всё время обучения.
     */
    public double calculateAverageGrade(Gradebook gradebook) {
        if (gradebook == null) {
            throw new IllegalArgumentException(
                    "Зачётная книжка не может быть null"
            );
        }

        List<Grade> latestGrades = new ArrayList<>(
                getLatestPositiveGradesBySubject(
                        gradebook.getAllGrades(),
                        null
                ).values()
        );

        int sum = 0;
        int count = 0;

        for (Grade grade : latestGrades) {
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
            throw new IllegalArgumentException(
                    "Зачётная книжка не может быть null"
            );
        }

        Student student = gradebook.getStudent();

        if (student.getEducationType() != EducationType.PAID) {
            return false;
        }

        List<ExamSession> sessions = gradebook.getAllExamSessions();

        if (sessions.size() < 2) {
            return false;
        }

        List<Grade> examGrades = new ArrayList<>();

        int size = sessions.size();

        for (int i = size - 2; i < size; i++) {
            for (Grade grade : sessions.get(i).getGrades()) {
                if (grade.getGradeType() == GradeType.EXAM) {
                    examGrades.add(grade);
                }
            }
        }

        if (examGrades.isEmpty()) {
            return false;
        }

        Map<String, Grade> latestExamGrades =
                getLatestPositiveGradesBySubject(
                        examGrades,
                        GradeType.EXAM
                );

        if (!hasPositiveGradeForEverySubject(
                examGrades,
                latestExamGrades
        )) {
            return false;
        }

        for (Grade grade : latestExamGrades.values()) {
            if (grade.getGradeValue() == GradeValue.SATISFACTORY) {
                return false;
            }
        }

        return true;
    }

    /**
     * Проверяет возможность получения красного диплома.
     */
    public boolean canGetRedDiploma(Gradebook gradebook) {
        List<Grade> finalGrades = getLastGradesBySubject(gradebook);

        if (finalGrades.isEmpty()) {
            return false;
        }

        int excellentCount = 0;

        for (Grade grade : finalGrades) {
            if (grade.getGradeValue() == GradeValue.EXCELLENT) {
                excellentCount++;
            }
        }

        if (excellentCount * 100 < finalGrades.size() * 75) {
            return false;
        }

        return hasValidExamAndDifferentiatedCreditGrades(gradebook)
                && hasExcellentQualificationWork(gradebook);
    }

    /**
     * Проверяет последние положительные результаты экзаменов
     * и дифференцированных зачётов.
     */
    private boolean hasValidExamAndDifferentiatedCreditGrades(
            Gradebook gradebook
    ) {
        Map<String, List<Grade>> gradesBySubjectAndType = new HashMap<>();

        for (Grade grade : gradebook.getAllGrades()) {
            GradeType type = grade.getGradeType();

            if (type != GradeType.EXAM
                    && type != GradeType.DIFFERENTIATED_CREDIT) {
                continue;
            }

            String subjectName = grade.getSubject()
                    .getName()
                    .trim()
                    .toLowerCase(Locale.ROOT);

            String key = type.name() + ":" + subjectName;

            gradesBySubjectAndType
                    .computeIfAbsent(key, unused -> new ArrayList<>())
                    .add(grade);
        }

        for (List<Grade> grades : gradesBySubjectAndType.values()) {
            Grade latestPositiveGrade = null;

            for (Grade grade : grades) {
                if (!grade.getGradeValue().isPositive()) {
                    continue;
                }

                if (latestPositiveGrade == null
                        || !grade.getDate().isBefore(
                        latestPositiveGrade.getDate()
                )) {
                    latestPositiveGrade = grade;
                }
            }

            if (latestPositiveGrade == null
                    || latestPositiveGrade.getGradeValue()
                    == GradeValue.SATISFACTORY) {
                return false;
            }
        }

        return true;
    }

    /**
     * Проверяет возможность получения повышенной стипендии
     * в текущем семестре.
     */
    public boolean canGetIncreasedScholarship(Gradebook gradebook) {
        if (gradebook == null) {
            throw new IllegalArgumentException(
                    "Зачётная книжка не может быть null"
            );
        }

        List<Semester> semesters = gradebook.getSemesters();

        if (semesters.isEmpty()) {
            return false;
        }

        Semester currentSemester = semesters.get(semesters.size() - 1);

        List<Grade> currentGrades = currentSemester.getGrades();

        if (currentGrades.isEmpty()) {
            return false;
        }

        Map<String, Grade> latestGrades =
                getLatestPositiveGradesBySubject(
                        currentGrades,
                        null
                );

        if (!hasPositiveGradeForEverySubject(
                currentGrades,
                latestGrades
        )) {
            return false;
        }

        boolean hasNumericGrade = false;

        for (Grade grade : latestGrades.values()) {
            GradeValue value = grade.getGradeValue();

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
     * Получает последние положительные оценки по каждому предмету.
     */
    private Map<String, Grade> getLatestPositiveGradesBySubject(
            List<Grade> grades,
            GradeType requiredType
    ) {
        Map<String, Grade> latestGrades = new HashMap<>();

        for (Grade grade : grades) {
            if (!grade.getGradeValue().isPositive()) {
                continue;
            }

            if (requiredType != null
                    && grade.getGradeType() != requiredType) {
                continue;
            }

            String subjectName = normalizeSubjectName(
                    grade.getSubject().getName()
            );

            Grade previousGrade = latestGrades.get(subjectName);

            if (previousGrade == null
                    || !grade.getDate().isBefore(previousGrade.getDate())) {
                latestGrades.put(subjectName, grade);
            }
        }

        return latestGrades;
    }

    /**
     * Проверяет, имеется ли положительная оценка по каждой дисциплине
     * из переданного списка.
     */
    private boolean hasPositiveGradeForEverySubject(
            List<Grade> grades,
            Map<String, Grade> latestGrades
    ) {
        if (grades.isEmpty()) {
            return false;
        }

        for (Grade grade : grades) {
            String subjectName = normalizeSubjectName(
                    grade.getSubject().getName()
            );

            if (!latestGrades.containsKey(subjectName)) {
                return false;
            }
        }

        return true;
    }

    /**
     * Проверяет, остались ли дисциплины без положительной попытки
     * для указанного вида контроля.
     */
    private boolean hasUnresolvedAttempts(
            List<Grade> grades,
            GradeType gradeType
    ) {
        List<Grade> filteredGrades = getGradesByType(grades, gradeType);

        if (filteredGrades.isEmpty()) {
            return false;
        }

        Map<String, Grade> latestGrades =
                getLatestPositiveGradesBySubject(
                        filteredGrades,
                        gradeType
                );

        return !hasPositiveGradeForEverySubject(
                filteredGrades,
                latestGrades
        );
    }

    /**
     * Проверяет, имеется ли последняя положительная
     * удовлетворительная оценка по указанному виду контроля.
     */
    private boolean hasSatisfactoryGrade(
            List<Grade> grades,
            GradeType gradeType
    ) {
        Map<String, Grade> latestGrades =
                getLatestPositiveGradesBySubject(
                        grades,
                        gradeType
                );

        for (Grade grade : latestGrades.values()) {
            if (grade.getGradeValue() == GradeValue.SATISFACTORY) {
                return true;
            }
        }

        return false;
    }

    /**
     * Возвращает последние положительные числовые оценки
     * по дисциплинам, исключая квалификационную работу.
     */
    private List<Grade> getLastGradesBySubject(Gradebook gradebook) {
        List<Grade> grades = new ArrayList<>();

        for (Grade grade : gradebook.getAllGrades()) {
            if (grade.getGradeType() != GradeType.QUALIFICATION_WORK) {
                grades.add(grade);
            }
        }

        Map<String, Grade> latestGrades =
                getLatestPositiveGradesBySubject(
                        grades,
                        null
                );

        List<Grade> result = new ArrayList<>();

        for (Grade grade : latestGrades.values()) {
            if (grade.getGradeValue().isNumeric()) {
                result.add(grade);
            }
        }

        return result;
    }

    /**
     * Проверяет последнюю положительную оценку
     * за квалификационную работу.
     */
    private boolean hasExcellentQualificationWork(Gradebook gradebook) {
        List<Grade> qualificationGrades = getGradesByType(
                gradebook.getAllGrades(),
                GradeType.QUALIFICATION_WORK
        );

        if (qualificationGrades.isEmpty()) {
            return false;
        }

        Map<String, Grade> latestGrades =
                getLatestPositiveGradesBySubject(
                        qualificationGrades,
                        GradeType.QUALIFICATION_WORK
                );

        if (!hasPositiveGradeForEverySubject(
                qualificationGrades,
                latestGrades
        )) {
            return false;
        }

        for (Grade grade : latestGrades.values()) {
            if (grade.getGradeValue() != GradeValue.EXCELLENT) {
                return false;
            }
        }

        return true;
    }

    /**
     * Возвращает оценки указанного вида контроля.
     */
    private List<Grade> getGradesByType(
            List<Grade> grades,
            GradeType gradeType
    ) {
        List<Grade> result = new ArrayList<>();

        for (Grade grade : grades) {
            if (grade.getGradeType() == gradeType) {
                result.add(grade);
            }
        }

        return result;
    }

    /**
     * Приводит название дисциплины к единому формату
     * для корректной группировки оценок.
     */
    private String normalizeSubjectName(String name) {
        return name.trim().toLowerCase(Locale.ROOT);
    }
}