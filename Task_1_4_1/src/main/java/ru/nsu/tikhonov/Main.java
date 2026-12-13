package ru.nsu.tikhonov;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

import ru.nsu.tikhonov.model.EducationType;
import ru.nsu.tikhonov.model.ExamSession;
import ru.nsu.tikhonov.model.Grade;
import ru.nsu.tikhonov.model.GradeType;
import ru.nsu.tikhonov.model.GradeValue;
import ru.nsu.tikhonov.model.Gradebook;
import ru.nsu.tikhonov.model.Semester;
import ru.nsu.tikhonov.model.Student;
import ru.nsu.tikhonov.model.Subject;
import ru.nsu.tikhonov.service.GradebookService;

/**
 * Главный класс приложения электронной зачётной книжки.
 */
public class Main {

    /**
     * Запускает приложение.
     */
    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in)) {
            Student student = createStudent(scanner);
            Gradebook gradebook = new Gradebook(student);
            GradebookService service = new GradebookService();

            runMenu(scanner, gradebook, service);
        }
    }

    /**
     * Создаёт студента на основе введённых пользователем данных.
     */
    private static Student createStudent(Scanner scanner) {
        System.out.println("================================");
        System.out.println("   ЭЛЕКТРОННАЯ ЗАЧЁТНАЯ КНИЖКА");
        System.out.println("================================");

        System.out.print("Введите ФИО студента: ");
        final String fullName = readNonEmptyLine(scanner);

        System.out.println("\nВыберите форму обучения:");
        System.out.println("1. Бюджетная");
        System.out.println("2. Платная");

        int choice = readInt(scanner, "Ваш выбор: ", 1, 2);

        EducationType educationType = choice == 1
                ? EducationType.BUDGET
                : EducationType.PAID;

        return new Student(fullName, educationType);
    }

    /**
     * Запускает основной цикл взаимодействия с пользователем.
     */
    private static void runMenu(
            Scanner scanner,
            Gradebook gradebook,
            GradebookService service
    ) {
        boolean running = true;

        while (running) {
            printMenu(gradebook.getStudent());

            int choice = readInt(scanner, "Выберите действие: ", 0, 8);

            switch (choice) {
                case 1:
                    addSemester(scanner, gradebook);
                    break;
                case 2:
                    addExamSession(scanner, gradebook);
                    break;
                case 3:
                    addGrade(scanner, gradebook);
                    break;
                case 4:
                    printGradebook(gradebook);
                    break;
                case 5:
                    printAverageGrade(gradebook, service);
                    break;
                case 6:
                    checkBudgetTransfer(gradebook, service);
                    break;
                case 7:
                    checkRedDiploma(gradebook, service);
                    break;
                case 8:
                    checkScholarship(gradebook, service);
                    break;
                case 0:
                    running = false;
                    System.out.println("\nРабота программы завершена.");
                    break;
                default:
                    System.out.println("Неизвестная команда.");
            }
        }
    }

    /**
     * Выводит главное меню приложения.
     */
    private static void printMenu(Student student) {
        System.out.println("\n================================");
        System.out.println("       ЭЛЕКТРОННАЯ ЗАЧЁТКА");
        System.out.println("================================");
        System.out.println("Студент: " + student.getFullName());
        System.out.println("Форма обучения: "
                + getEducationTypeName(student.getEducationType()));

        System.out.println("\n1. Добавить семестр");
        System.out.println("2. Добавить экзаменационную сессию");
        System.out.println("3. Добавить оценку");
        System.out.println("4. Просмотреть зачётную книжку");
        System.out.println("5. Вычислить средний балл");
        System.out.println("6. Проверить возможность перевода на бюджет");
        System.out.println("7. Проверить возможность получения красного диплома");
        System.out.println("8. Проверить возможность получения повышенной стипендии");
        System.out.println("0. Выход");
        System.out.println("================================");
    }

    /**
     * Добавляет новый семестр в зачётную книжку.
     */
    private static void addSemester(Scanner scanner, Gradebook gradebook) {
        System.out.println("\n--- Добавление семестра ---");

        int number = readInt(scanner, "Введите номер семестра: ", 1, 100);

        try {
            gradebook.addSemester(new Semester(number));
            System.out.println("Семестр успешно добавлен.");
        } catch (IllegalArgumentException exception) {
            System.out.println("Ошибка: " + exception.getMessage());
        }
    }

    /**
     * Создаёт экзаменационную сессию и добавляет её в выбранный семестр.
     */
    private static void addExamSession(Scanner scanner, Gradebook gradebook) {
        System.out.println("\n--- Добавление экзаменационной сессии ---");

        Semester semester = selectSemester(scanner, gradebook);

        if (semester == null) {
            return;
        }

        LocalDate startDate = readDate(scanner, "Дата начала (гггг-мм-дд): ");
        LocalDate endDate = readDate(scanner, "Дата окончания (гггг-мм-дд): ");

        try {
            ExamSession session = new ExamSession(startDate, endDate);
            semester.addExamSession(session);

            System.out.println("Экзаменационная сессия успешно добавлена.");
        } catch (IllegalArgumentException exception) {
            System.out.println("Ошибка: " + exception.getMessage());
        }
    }

    /**
     * Добавляет оценку в выбранный семестр или экзаменационную сессию.
     */
    private static void addGrade(Scanner scanner, Gradebook gradebook) {
        System.out.println("\n--- Добавление оценки ---");

        Semester semester = selectSemester(scanner, gradebook);

        if (semester == null) {
            return;
        }

        System.out.println("\nКуда добавить оценку?");
        System.out.println("1. Обычный контроль семестра");
        System.out.println("2. Экзамен или дифференцированный зачёт");

        int destination = readInt(scanner, "Ваш выбор: ", 1, 2);

        GradeType gradeType;

        ExamSession session = null;

        if (destination == 1) {
            gradeType = selectRegularGradeType(scanner);
        } else {
            session = selectExamSession(scanner, semester);

            if (session == null) {
                return;
            }

            System.out.println("\nВыберите вид контроля:");
            System.out.println("1. Экзамен");
            System.out.println("2. Дифференцированный зачёт");

            int typeChoice = readInt(scanner, "Ваш выбор: ", 1, 2);

            gradeType = typeChoice == 1
                    ? GradeType.EXAM
                    : GradeType.DIFFERENTIATED_CREDIT;
        }

        System.out.print("\nВведите название дисциплины: ");
        String subjectName = readNonEmptyLine(scanner);

        GradeValue gradeValue = selectGradeValue(scanner);

        LocalDate date = readDate(scanner, "Дата получения оценки (гггг-мм-дд): ");

        try {
            Subject subject = gradebook.findSubjectByName(subjectName);

            if (subject == null) {
                subject = new Subject(subjectName);
            }

            Grade grade = new Grade(subject, gradeType, gradeValue, date);

            if (destination == 1) {
                semester.addGrade(grade);
            } else {
                session.addGrade(grade);
            }

            System.out.println("Оценка успешно добавлена.");
        } catch (IllegalArgumentException exception) {
            System.out.println("Ошибка: " + exception.getMessage());
        }
    }

    /**
     * Позволяет выбрать обычный вид контроля.
     */
    private static GradeType selectRegularGradeType(Scanner scanner) {
        GradeType[] types = {
                GradeType.ASSIGNMENT,
                GradeType.CONTROL_WORK,
                GradeType.COLLOQUIUM,
                GradeType.CREDIT,
                GradeType.PRACTICE_REPORT,
                GradeType.QUALIFICATION_WORK
        };

        System.out.println("\nВыберите вид контроля:");

        for (int i = 0; i < types.length; i++) {
            System.out.println((i + 1) + ". " + getGradeTypeName(types[i]));
        }

        int choice = readInt(scanner, "Ваш выбор: ", 1, types.length);

        return types[choice - 1];
    }

    /**
     * Позволяет выбрать значение оценки.
     */
    private static GradeValue selectGradeValue(Scanner scanner) {
        GradeValue[] values = GradeValue.values();

        System.out.println("\nВыберите оценку:");

        for (int i = 0; i < values.length; i++) {
            System.out.println((i + 1) + ". " + getGradeValueName(values[i]));
        }

        int choice = readInt(scanner, "Ваш выбор: ", 1, values.length);

        return values[choice - 1];
    }

    /**
     * Позволяет выбрать семестр из зачётной книжки.
     */
    private static Semester selectSemester(Scanner scanner, Gradebook gradebook) {
        List<Semester> semesters = gradebook.getSemesters();

        if (semesters.isEmpty()) {
            System.out.println("Сначала необходимо добавить семестр.");
            return null;
        }

        System.out.println("\nВыберите семестр:");

        for (int i = 0; i < semesters.size(); i++) {
            System.out.println((i + 1) + ". Семестр №"
                    + semesters.get(i).getNumber());
        }

        int choice = readInt(scanner, "Ваш выбор: ", 1, semesters.size());

        return semesters.get(choice - 1);
    }

    /**
     * Позволяет выбрать экзаменационную сессию из семестра.
     */
    private static ExamSession selectExamSession(
            Scanner scanner,
            Semester semester
    ) {
        List<ExamSession> sessions = semester.getExamSessions();

        if (sessions.isEmpty()) {
            System.out.println("В выбранном семестре нет экзаменационных сессий.");
            System.out.println("Сначала добавьте сессию через главное меню.");
            return null;
        }

        System.out.println("\nВыберите экзаменационную сессию:");

        for (int i = 0; i < sessions.size(); i++) {
            ExamSession session = sessions.get(i);

            System.out.println(
                    (i + 1) + ". "
                            + session.getStartDate() + " — " + session.getEndDate()
            );
        }

        int choice = readInt(scanner, "Ваш выбор: ", 1, sessions.size());

        return sessions.get(choice - 1);
    }

    /**
     * Выводит содержимое зачётной книжки.
     */
    private static void printGradebook(Gradebook gradebook) {
        System.out.println("\n================================");
        System.out.println("       ЗАЧЁТНАЯ КНИЖКА");
        System.out.println("================================");

        List<Semester> semesters = gradebook.getSemesters();

        if (semesters.isEmpty()) {
            System.out.println("Зачётная книжка пока пуста.");
            return;
        }

        for (Semester semester : semesters) {
            System.out.println("\nСЕМЕСТР №" + semester.getNumber());

            List<Grade> grades = semester.getGrades();

            if (grades.isEmpty()) {
                System.out.println("Оценок пока нет.");
            } else {
                for (Grade grade : grades) {
                    printGrade(grade);
                }
            }

            List<ExamSession> sessions = semester.getExamSessions();

            if (!sessions.isEmpty()) {
                System.out.println("Экзаменационные сессии:");

                for (ExamSession session : sessions) {
                    System.out.println(
                            "  " + session.getStartDate()
                                    + " — " + session.getEndDate()
                    );
                }
            }
        }
    }

    /**
     * Выводит информацию об одной оценке.
     */
    private static void printGrade(Grade grade) {
        System.out.println(
                "  Дисциплина: " + grade.getSubject().getName()
                        + " | Вид контроля: " + getGradeTypeName(grade.getGradeType())
                        + " | Оценка: " + getGradeValueName(grade.getGradeValue())
                        + " | Дата: " + grade.getDate()
        );
    }

    /**
     * Вычисляет и выводит средний балл студента.
     */
    private static void printAverageGrade(
            Gradebook gradebook,
            GradebookService service
    ) {
        double average = service.calculateAverageGrade(gradebook);

        System.out.printf(
                "\nСредний балл за всё время обучения: %.2f%n",
                average
        );
    }

    /**
     * Проверяет возможность перевода студента на бюджет.
     */
    private static void checkBudgetTransfer(
            Gradebook gradebook,
            GradebookService service
    ) {
        System.out.println("\n--- Проверка перевода на бюджет ---");

        if (service.canTransferToBudget(gradebook)) {
            System.out.println("Студент может претендовать на перевод на бюджет.");
        } else {
            System.out.println("Условия для перевода на бюджет не выполнены.");
        }
    }

    /**
     * Проверяет возможность получения красного диплома.
     */
    private static void checkRedDiploma(
            Gradebook gradebook,
            GradebookService service
    ) {
        System.out.println("\n--- Проверка красного диплома ---");

        if (service.canGetRedDiploma(gradebook)) {
            System.out.println(
                    "Текущее состояние зачётной книжки позволяет претендовать "
                            + "на красный диплом."
            );
        } else {
            System.out.println(
                    "На текущем этапе условия для получения красного диплома не выполнены."
            );
        }
    }

    /**
     * Проверяет возможность получения повышенной стипендии.
     */
    private static void checkScholarship(
            Gradebook gradebook,
            GradebookService service
    ) {
        System.out.println("\n--- Проверка повышенной стипендии ---");

        if (service.canGetIncreasedScholarship(gradebook)) {
            System.out.println(
                    "Текущие оценки соответствуют принятому критерию "
                            + "повышенной стипендии."
            );
        } else {
            System.out.println(
                    "Условия для получения повышенной стипендии не выполнены."
            );
        }
    }

    /**
     * Считывает непустую строку.
     */
    private static String readNonEmptyLine(Scanner scanner) {
        while (true) {
            String input = scanner.nextLine().trim();

            if (!input.isEmpty()) {
                return input;
            }

            System.out.print("Значение не может быть пустым. Повторите ввод: ");
        }
    }

    /**
     * Считывает целое число в заданном диапазоне.
     */
    private static int readInt(
            Scanner scanner,
            String message,
            int min,
            int max
    ) {
        while (true) {
            System.out.print(message);
            String input = scanner.nextLine().trim();

            try {
                int value = Integer.parseInt(input);

                if (value >= min && value <= max) {
                    return value;
                }

                System.out.println(
                        "Введите число от " + min + " до " + max + "."
                );
            } catch (NumberFormatException exception) {
                System.out.println("Необходимо ввести целое число.");
            }
        }
    }

    /**
     * Считывает дату в формате гггг-мм-дд.
     */
    private static LocalDate readDate(Scanner scanner, String message) {
        while (true) {
            System.out.print(message);
            String input = scanner.nextLine().trim();

            try {
                return LocalDate.parse(input);
            } catch (DateTimeParseException exception) {
                System.out.println(
                        "Неверная дата. Используйте формат гггг-мм-дд."
                );
            }
        }
    }

    /**
     * Возвращает русское название формы обучения.
     */
    private static String getEducationTypeName(EducationType educationType) {
        if (educationType == EducationType.BUDGET) {
            return "Бюджетная";
        }

        return "Платная";
    }

    /**
     * Возвращает русское название вида контроля.
     */
    private static String getGradeTypeName(GradeType type) {
        switch (type) {
            case ASSIGNMENT:
                return "Задание";
            case CONTROL_WORK:
                return "Контрольная";
            case COLLOQUIUM:
                return "Коллоквиум";
            case EXAM:
                return "Экзамен";
            case DIFFERENTIATED_CREDIT:
                return "Дифференцированный зачёт";
            case CREDIT:
                return "Зачёт";
            case PRACTICE_REPORT:
                return "Защита отчёта по практике";
            case QUALIFICATION_WORK:
                return "Защита ВКР";
            default:
                return "Неизвестный вид контроля";
        }
    }

    /**
     * Возвращает русское название значения оценки.
     */
    private static String getGradeValueName(GradeValue value) {
        switch (value) {
            case EXCELLENT:
                return "Отлично (5)";
            case GOOD:
                return "Хорошо (4)";
            case SATISFACTORY:
                return "Удовлетворительно (3)";
            case UNSATISFACTORY:
                return "Неудовлетворительно (2)";
            case PASS:
                return "Зачтено";
            case FAIL:
                return "Не сдал";
            default:
                return "Неизвестная оценка";
        }
    }
}