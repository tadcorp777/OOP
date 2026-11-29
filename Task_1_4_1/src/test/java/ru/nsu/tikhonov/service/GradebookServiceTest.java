package ru.nsu.tikhonov.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.nsu.tikhonov.model.EducationType;
import ru.nsu.tikhonov.model.ExamSession;
import ru.nsu.tikhonov.model.Grade;
import ru.nsu.tikhonov.model.GradeType;
import ru.nsu.tikhonov.model.GradeValue;
import ru.nsu.tikhonov.model.Gradebook;
import ru.nsu.tikhonov.model.Semester;
import ru.nsu.tikhonov.model.Student;
import ru.nsu.tikhonov.model.Subject;

/**
 * Проверяет работу сервиса электронной зачётной книжки.
 */
class GradebookServiceTest {

    private GradebookService service;

    /**
     * Создаёт сервис перед каждым тестом.
     */
    @BeforeEach
    void setUp() {
        service = new GradebookService();
    }

    /**
     * Проверяет вычисление среднего балла по оценкам
     * из нескольких семестров и экзаменационных сессий.
     */
    @Test
    void calculatesAverageFromAllGrades() {
        Student student = new Student(
                "Иванов Иван Иванович",
                EducationType.BUDGET
        );

        final Gradebook gradebook = new Gradebook(student);

        Semester firstSemester = new Semester(1);

        firstSemester.addGrade(new Grade(
                new Subject("Математика"),
                GradeType.ASSIGNMENT,
                GradeValue.EXCELLENT,
                LocalDate.of(2026, 1, 5)
        ));

        ExamSession firstSession = new ExamSession(
                LocalDate.of(2026, 1, 10),
                LocalDate.of(2026, 1, 20)
        );

        firstSession.addGrade(new Grade(
                new Subject("Программирование"),
                GradeType.EXAM,
                GradeValue.GOOD,
                LocalDate.of(2026, 1, 15)
        ));

        firstSemester.addExamSession(firstSession);

        Semester secondSemester = new Semester(2);

        ExamSession secondSession = new ExamSession(
                LocalDate.of(2026, 6, 10),
                LocalDate.of(2026, 6, 20)
        );

        secondSession.addGrade(new Grade(
                new Subject("Физика"),
                GradeType.DIFFERENTIATED_CREDIT,
                GradeValue.SATISFACTORY,
                LocalDate.of(2026, 6, 15)
        ));

        secondSemester.addExamSession(secondSession);

        secondSemester.addGrade(new Grade(
                new Subject("История"),
                GradeType.CONTROL_WORK,
                GradeValue.EXCELLENT,
                LocalDate.of(2026, 6, 5)
        ));

        gradebook.addSemester(firstSemester);
        gradebook.addSemester(secondSemester);

        double result = service.calculateAverageGrade(gradebook);

        assertEquals(4.25, result, 0.001);
    }

    /**
     * Проверяет, что зачтено и не зачтено
     * не учитываются при вычислении среднего балла.
     */
    @Test
    void ignoresPassAndFailGrades() {
        Student student = new Student(
                "Иванов Иван Иванович",
                EducationType.BUDGET
        );

        Gradebook gradebook = new Gradebook(student);
        Semester semester = new Semester(1);

        semester.addGrade(new Grade(
                new Subject("Физкультура"),
                GradeType.CREDIT,
                GradeValue.PASS,
                LocalDate.of(2026, 1, 10)
        ));

        semester.addGrade(new Grade(
                new Subject("Иностранный язык"),
                GradeType.CREDIT,
                GradeValue.FAIL,
                LocalDate.of(2026, 1, 15)
        ));

        gradebook.addSemester(semester);

        double result = service.calculateAverageGrade(gradebook);

        assertEquals(0.0, result, 0.001);
    }

    /**
     * Проверяет, что при отсутствии оценок
     * средний балл равен нулю.
     */
    @Test
    void returnsZeroWhenNoGradesExist() {
        Student student = new Student(
                "Иванов Иван Иванович",
                EducationType.BUDGET
        );

        Gradebook gradebook = new Gradebook(student);

        double result = service.calculateAverageGrade(gradebook);

        assertEquals(0.0, result, 0.001);
    }

    /**
     * Проверяет обработку передачи null
     * вместо зачётной книжки.
     */
    @Test
    void throwsExceptionWhenGradebookIsNull() {
        assertThrows(
                IllegalArgumentException.class,
                () -> service.calculateAverageGrade(null)
        );
    }

    /**
     * Проверяет перевод на бюджет при отсутствии троек
     * по экзаменам в двух последних сессиях.
     */
    @Test
    void allowsTransferWhenLastTwoSessionsHaveNoSatisfactoryExams() {
        Gradebook gradebook = createGradebookWithTwoExamSessions(
                EducationType.PAID,
                GradeValue.GOOD,
                GradeValue.EXCELLENT
        );

        assertTrue(service.canTransferToBudget(gradebook));
    }

    /**
     * Проверяет запрет перевода, если в последней сессии
     * имеется тройка за экзамен.
     */
    @Test
    void doesNotAllowTransferWhenLastSessionHasSatisfactoryExam() {
        Gradebook gradebook = createGradebookWithTwoExamSessions(
                EducationType.PAID,
                GradeValue.GOOD,
                GradeValue.SATISFACTORY
        );

        assertFalse(service.canTransferToBudget(gradebook));
    }

    /**
     * Проверяет запрет перевода, если тройка за экзамен
     * имеется в предпоследней сессии.
     */
    @Test
    void doesNotAllowTransferWhenPreviousSessionHasSatisfactoryExam() {
        Gradebook gradebook = createGradebookWithTwoExamSessions(
                EducationType.PAID,
                GradeValue.SATISFACTORY,
                GradeValue.EXCELLENT
        );

        assertFalse(service.canTransferToBudget(gradebook));
    }

    /**
     * Проверяет, что тройка за дифференцированный зачёт
     * не препятствует переводу на бюджет.
     */
    @Test
    void allowsTransferWhenDifferentiatedCreditIsSatisfactory() {
        Gradebook gradebook = createGradebookWithTwoExamSessions(
                EducationType.PAID,
                GradeValue.GOOD,
                GradeValue.GOOD
        );

        ExamSession lastSession = gradebook
                .getAllExamSessions()
                .get(1);

        lastSession.addGrade(new Grade(
                new Subject("Физика"),
                GradeType.DIFFERENTIATED_CREDIT,
                GradeValue.SATISFACTORY,
                LocalDate.of(2026, 6, 16)
        ));

        assertTrue(service.canTransferToBudget(gradebook));
    }

    /**
     * Проверяет, что студент на бюджетной форме обучения
     * не может повторно претендовать на перевод на бюджет.
     */
    @Test
    void doesNotAllowTransferForBudgetStudent() {
        Gradebook gradebook = createGradebookWithTwoExamSessions(
                EducationType.BUDGET,
                GradeValue.EXCELLENT,
                GradeValue.EXCELLENT
        );

        assertFalse(service.canTransferToBudget(gradebook));
    }

    /**
     * Проверяет запрет перевода при наличии
     * только одной экзаменационной сессии.
     */
    @Test
    void doesNotAllowTransferWhenThereIsOnlyOneSession() {
        Student student = new Student(
                "Иванов Иван Иванович",
                EducationType.PAID
        );

        Gradebook gradebook = new Gradebook(student);
        Semester semester = new Semester(1);

        semester.addExamSession(createSession(
                1,
                GradeValue.EXCELLENT
        ));

        gradebook.addSemester(semester);

        assertFalse(service.canTransferToBudget(gradebook));
    }

    /**
     * Проверяет получение красного диплома при ровно 75 процентах пятёрок.
     * Оценка за ВКР ещё не выставлена.
     */
    @Test
    void allowsRedDiplomaWhenExactly75PercentGradesAreExcellent() {
        Gradebook gradebook = createGradebookWithFinalGrades(
                GradeValue.EXCELLENT,
                GradeValue.EXCELLENT,
                GradeValue.EXCELLENT,
                GradeValue.GOOD
        );

        assertTrue(service.canGetRedDiploma(gradebook));
    }

    /**
     * Проверяет запрет получения красного диплома,
     * если процент пятёрок меньше 75.
     */
    @Test
    void doesNotAllowRedDiplomaWhenLessThan75PercentGradesAreExcellent() {
        Gradebook gradebook = createGradebookWithFinalGrades(
                GradeValue.EXCELLENT,
                GradeValue.EXCELLENT,
                GradeValue.GOOD,
                GradeValue.GOOD
        );

        assertFalse(service.canGetRedDiploma(gradebook));
    }

    /**
     * Проверяет запрет получения красного диплома
     * при наличии итоговой оценки удовлетворительно.
     */
    @Test
    void doesNotAllowRedDiplomaWhenFinalGradeIsSatisfactory() {
        Gradebook gradebook = createGradebookWithFinalGrades(
                GradeValue.EXCELLENT,
                GradeValue.EXCELLENT,
                GradeValue.EXCELLENT,
                GradeValue.SATISFACTORY
        );

        assertFalse(service.canGetRedDiploma(gradebook));
    }

    /**
     * Проверяет запрет получения красного диплома
     * при наличии итоговой оценки неудовлетворительно.
     */
    @Test
    void doesNotAllowRedDiplomaWhenFinalGradeIsUnsatisfactory() {
        Gradebook gradebook = createGradebookWithFinalGrades(
                GradeValue.EXCELLENT,
                GradeValue.EXCELLENT,
                GradeValue.EXCELLENT,
                GradeValue.UNSATISFACTORY
        );

        assertFalse(service.canGetRedDiploma(gradebook));
    }

    /**
     * Проверяет, что при определении итоговой оценки
     * учитывается последняя оценка по дисциплине.
     */
    @Test
    void usesLastGradeForEachSubject() {
        Student student = new Student(
                "Иванов Иван Иванович",
                EducationType.BUDGET
        );

        final Gradebook gradebook = new Gradebook(student);
        Semester semester = new Semester(1);

        semester.addGrade(new Grade(
                new Subject("Математика"),
                GradeType.ASSIGNMENT,
                GradeValue.SATISFACTORY,
                LocalDate.of(2026, 1, 5)
        ));

        semester.addGrade(new Grade(
                new Subject("Математика"),
                GradeType.ASSIGNMENT,
                GradeValue.EXCELLENT,
                LocalDate.of(2026, 1, 20)
        ));

        semester.addGrade(new Grade(
                new Subject("Физика"),
                GradeType.ASSIGNMENT,
                GradeValue.EXCELLENT,
                LocalDate.of(2026, 1, 15)
        ));

        semester.addGrade(new Grade(
                new Subject("История"),
                GradeType.ASSIGNMENT,
                GradeValue.EXCELLENT,
                LocalDate.of(2026, 1, 16)
        ));

        semester.addGrade(new Grade(
                new Subject("Информатика"),
                GradeType.ASSIGNMENT,
                GradeValue.GOOD,
                LocalDate.of(2026, 1, 17)
        ));

        gradebook.addSemester(semester);

        assertTrue(service.canGetRedDiploma(gradebook));
    }

    /**
     * Проверяет запрет получения красного диплома,
     * если последняя оценка по дисциплине неудовлетворительная.
     */
    @Test
    void doesNotAllowRedDiplomaWhenLastGradeIsSatisfactory() {
        Student student = new Student(
                "Иванов Иван Иванович",
                EducationType.BUDGET
        );

        final Gradebook gradebook = new Gradebook(student);
        Semester semester = new Semester(1);

        semester.addGrade(new Grade(
                new Subject("Математика"),
                GradeType.ASSIGNMENT,
                GradeValue.EXCELLENT,
                LocalDate.of(2026, 1, 5)
        ));

        semester.addGrade(new Grade(
                new Subject("Математика"),
                GradeType.ASSIGNMENT,
                GradeValue.SATISFACTORY,
                LocalDate.of(2026, 1, 20)
        ));

        semester.addGrade(new Grade(
                new Subject("Физика"),
                GradeType.ASSIGNMENT,
                GradeValue.EXCELLENT,
                LocalDate.of(2026, 1, 15)
        ));

        semester.addGrade(new Grade(
                new Subject("История"),
                GradeType.ASSIGNMENT,
                GradeValue.EXCELLENT,
                LocalDate.of(2026, 1, 16)
        ));

        gradebook.addSemester(semester);

        assertFalse(service.canGetRedDiploma(gradebook));
    }

    /**
     * Проверяет получение красного диплома,
     * если за квалификационную работу выставлена пятёрка.
     */
    @Test
    void allowsRedDiplomaWhenQualificationWorkIsExcellent() {
        Gradebook gradebook = createGradebookWithFinalGrades(
                GradeValue.EXCELLENT,
                GradeValue.EXCELLENT,
                GradeValue.EXCELLENT,
                GradeValue.GOOD
        );

        addQualificationWork(gradebook, GradeValue.EXCELLENT);

        assertTrue(service.canGetRedDiploma(gradebook));
    }

    /**
     * Проверяет запрет получения красного диплома,
     * если за квалификационную работу выставлена четвёрка.
     */
    @Test
    void doesNotAllowRedDiplomaWhenQualificationWorkIsGood() {
        Gradebook gradebook = createGradebookWithFinalGrades(
                GradeValue.EXCELLENT,
                GradeValue.EXCELLENT,
                GradeValue.EXCELLENT,
                GradeValue.GOOD
        );

        addQualificationWork(gradebook, GradeValue.GOOD);

        assertFalse(service.canGetRedDiploma(gradebook));
    }

    /**
     * Проверяет невозможность прогноза получения красного диплома,
     * если в зачётной книжке ещё нет оценок.
     */
    @Test
    void doesNotAllowRedDiplomaWhenThereAreNoGrades() {
        Student student = new Student(
                "Иванов Иван Иванович",
                EducationType.BUDGET
        );

        Gradebook gradebook = new Gradebook(student);

        assertFalse(service.canGetRedDiploma(gradebook));
    }

    /**
     * Проверяет получение повышенной стипендии,
     * если все оценки текущего семестра отличные.
     */
    @Test
    void allowsIncreasedScholarshipWhenAllGradesAreExcellent() {
        Gradebook gradebook = createGradebookWithCurrentSemesterGrades(
                GradeValue.EXCELLENT,
                GradeValue.EXCELLENT,
                GradeValue.EXCELLENT
        );

        assertTrue(service.canGetIncreasedScholarship(gradebook));
    }

    /**
     * Проверяет запрет повышенной стипендии
     * при наличии оценки хорошо.
     */
    @Test
    void doesNotAllowIncreasedScholarshipWhenGradeIsGood() {
        Gradebook gradebook = createGradebookWithCurrentSemesterGrades(
                GradeValue.EXCELLENT,
                GradeValue.GOOD
        );

        assertFalse(service.canGetIncreasedScholarship(gradebook));
    }

    /**
     * Проверяет запрет повышенной стипендии
     * при наличии оценки удовлетворительно.
     */
    @Test
    void doesNotAllowIncreasedScholarshipWhenGradeIsSatisfactory() {
        Gradebook gradebook = createGradebookWithCurrentSemesterGrades(
                GradeValue.EXCELLENT,
                GradeValue.SATISFACTORY
        );

        assertFalse(service.canGetIncreasedScholarship(gradebook));
    }

    /**
     * Проверяет запрет повышенной стипендии
     * при наличии незачёта.
     */
    @Test
    void doesNotAllowIncreasedScholarshipWhenThereIsFail() {
        Gradebook gradebook = createGradebookWithCurrentSemesterGrades(
                GradeValue.EXCELLENT,
                GradeValue.FAIL
        );

        assertFalse(service.canGetIncreasedScholarship(gradebook));
    }

    /**
     * Проверяет получение повышенной стипендии,
     * если среди результатов есть зачёт и все числовые оценки отличные.
     */
    @Test
    void allowsIncreasedScholarshipWhenThereIsPassAndExcellentGrade() {
        Gradebook gradebook = createGradebookWithCurrentSemesterGrades(
                GradeValue.PASS,
                GradeValue.EXCELLENT
        );

        assertTrue(service.canGetIncreasedScholarship(gradebook));
    }

    /**
     * Проверяет запрет повышенной стипендии,
     * если в текущем семестре имеются только обычные зачёты.
     */
    @Test
    void doesNotAllowIncreasedScholarshipWhenThereAreNoNumericGrades() {
        Gradebook gradebook = createGradebookWithCurrentSemesterGrades(
                GradeValue.PASS,
                GradeValue.PASS
        );

        assertFalse(service.canGetIncreasedScholarship(gradebook));
    }

    /**
     * Проверяет, что оценки предыдущего семестра
     * не влияют на получение повышенной стипендии в текущем семестре.
     */
    @Test
    void ignoresGradesFromPreviousSemestersForScholarship() {
        Student student = new Student(
                "Иванов Иван Иванович",
                EducationType.BUDGET
        );

        Gradebook gradebook = new Gradebook(student);

        Semester firstSemester = new Semester(1);

        firstSemester.addGrade(new Grade(
                new Subject("Математика"),
                GradeType.ASSIGNMENT,
                GradeValue.GOOD,
                LocalDate.of(2026, 1, 15)
        ));

        Semester secondSemester = new Semester(2);

        secondSemester.addGrade(new Grade(
                new Subject("Физика"),
                GradeType.ASSIGNMENT,
                GradeValue.EXCELLENT,
                LocalDate.of(2026, 6, 15)
        ));

        gradebook.addSemester(firstSemester);
        gradebook.addSemester(secondSemester);

        assertTrue(service.canGetIncreasedScholarship(gradebook));
    }

    /**
     * Проверяет запрет повышенной стипендии,
     * если текущий семестр ещё не содержит оценок.
     */
    @Test
    void doesNotAllowIncreasedScholarshipWhenCurrentSemesterIsEmpty() {
        Student student = new Student(
                "Иванов Иван Иванович",
                EducationType.BUDGET
        );

        Gradebook gradebook = new Gradebook(student);
        gradebook.addSemester(new Semester(1));

        assertFalse(service.canGetIncreasedScholarship(gradebook));
    }

    /**
     * Создаёт зачётную книжку с двумя экзаменационными сессиями.
     */
    private Gradebook createGradebookWithTwoExamSessions(
            EducationType educationType,
            GradeValue firstExam,
            GradeValue secondExam
    ) {
        Student student = new Student(
                "Иванов Иван Иванович",
                educationType
        );

        Gradebook gradebook = new Gradebook(student);

        Semester firstSemester = new Semester(1);
        firstSemester.addExamSession(createSession(1, firstExam));

        Semester secondSemester = new Semester(2);
        secondSemester.addExamSession(createSession(6, secondExam));

        gradebook.addSemester(firstSemester);
        gradebook.addSemester(secondSemester);

        return gradebook;
    }

    /**
     * Создаёт экзаменационную сессию с одной экзаменационной оценкой.
     */
    private ExamSession createSession(int month, GradeValue gradeValue) {
        LocalDate startDate = LocalDate.of(2026, month, 10);
        LocalDate endDate = LocalDate.of(2026, month, 20);

        ExamSession session = new ExamSession(startDate, endDate);

        session.addGrade(new Grade(
                new Subject("Математика"),
                GradeType.EXAM,
                gradeValue,
                LocalDate.of(2026, month, 15)
        ));

        return session;
    }

    /**
     * Создаёт зачётную книжку с заданными итоговыми оценками
     * по разным дисциплинам.
     */
    private Gradebook createGradebookWithFinalGrades(GradeValue... values) {
        Student student = new Student(
                "Иванов Иван Иванович",
                EducationType.BUDGET
        );

        Gradebook gradebook = new Gradebook(student);
        Semester semester = new Semester(1);

        for (int i = 0; i < values.length; i++) {
            semester.addGrade(new Grade(
                    new Subject("Дисциплина " + (i + 1)),
                    GradeType.ASSIGNMENT,
                    values[i],
                    LocalDate.of(2026, 1, i + 1)
            ));
        }

        gradebook.addSemester(semester);

        return gradebook;
    }

    /**
     * Добавляет оценку за квалификационную работу.
     */
    private void addQualificationWork(
            Gradebook gradebook,
            GradeValue value
    ) {
        Semester semester = gradebook.getSemesters().get(0);

        semester.addGrade(new Grade(
                new Subject("Квалификационная работа"),
                GradeType.QUALIFICATION_WORK,
                value,
                LocalDate.of(2026, 12, 1)
        ));
    }

    /**
     * Создаёт зачётную книжку с оценками текущего семестра.
     */
    private Gradebook createGradebookWithCurrentSemesterGrades(
            GradeValue... values
    ) {
        Student student = new Student(
                "Иванов Иван Иванович",
                EducationType.BUDGET
        );

        Gradebook gradebook = new Gradebook(student);
        Semester semester = new Semester(1);

        for (int i = 0; i < values.length; i++) {
            GradeValue value = values[i];

            GradeType type = value == GradeValue.PASS
                    || value == GradeValue.FAIL
                    ? GradeType.CREDIT
                    : GradeType.ASSIGNMENT;

            semester.addGrade(new Grade(
                    new Subject("Дисциплина " + (i + 1)),
                    type,
                    value,
                    LocalDate.of(2026, 6, i + 1)
            ));
        }

        gradebook.addSemester(semester);

        return gradebook;
    }
}
