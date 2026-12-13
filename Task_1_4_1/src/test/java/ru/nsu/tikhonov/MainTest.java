package ru.nsu.tikhonov;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Проверяет работу консольного интерфейса электронной зачётной книжки.
 */
class MainTest {

    private InputStream originalIn;
    private PrintStream originalOut;
    private PrintStream capturedOut;

    /**
     * Сохраняет стандартные потоки ввода и вывода перед тестом.
     */
    @BeforeEach
    void setUp() {
        originalIn = System.in;
        originalOut = System.out;
    }

    /**
     * Восстанавливает стандартные потоки после теста.
     */
    @AfterEach
    void tearDown() {
        System.setIn(originalIn);
        System.setOut(originalOut);

        if (capturedOut != null) {
            capturedOut.close();
        }
    }

    /**
     * Создаёт студента и проверяет корректное завершение программы.
     */
    @Test
    void createsStudentAndExits() {
        String output = runApplication(
                "Иванов Иван Иванович\n"
                        + "1\n"
                        + "0\n"
        );

        assertTrue(output.contains("Иванов Иван Иванович"));
        assertTrue(output.contains("Бюджетная"));
        assertTrue(output.contains("Работа программы завершена."));
    }

    /**
     * Проверяет добавление семестра и отображение пустой зачётной книжки.
     */
    @Test
    void addsSemesterAndDisplaysEmptyGradebook() {
        String output = runApplication(
                "Иванов Иван Иванович\n"
                        + "1\n"
                        + "1\n"
                        + "1\n"
                        + "4\n"
                        + "0\n"
        );

        assertTrue(output.contains("Семестр успешно добавлен."));
        assertTrue(output.contains("СЕМЕСТР №1"));
        assertTrue(output.contains("Оценок пока нет."));
    }

    /**
     * Проверяет добавление обычных оценок,
     * отображение дисциплин и вычисление среднего балла.
     */
    @Test
    void addsGradesAndCalculatesAverage() {
        String output = runApplication(
                "Иванов Иван Иванович\n"
                        + "1\n"

                        + "1\n"
                        + "1\n"

                        + "3\n"
                        + "1\n"
                        + "1\n"
                        + "1\n"
                        + "Математика\n"
                        + "1\n"
                        + "2026-01-05\n"

                        + "3\n"
                        + "1\n"
                        + "1\n"
                        + "6\n"
                        + "ВКР\n"
                        + "1\n"
                        + "2026-01-20\n"

                        + "4\n"
                        + "5\n"
                        + "0\n"
        );

        assertTrue(output.contains("Оценка успешно добавлена."));
        assertTrue(output.contains("Вид контроля: Задание"));
        assertTrue(output.contains("Вид контроля: Защита ВКР"));
        assertTrue(output.contains("Оценка: Отлично (5)"));
        assertTrue(output.contains("Средний балл за всё время обучения: 5,00")
                || output.contains("Средний балл за всё время обучения: 5.00"));
    }

    /**
     * Проверяет создание экзаменационной сессии
     * и добавление экзамена с дифференцированным зачётом.
     */
    @Test
    void addsExamAndDifferentiatedCredit() {
        String output = runApplication(
                "Петров Пётр Петрович\n"
                        + "2\n"

                        + "1\n"
                        + "1\n"

                        + "2\n"
                        + "1\n"
                        + "2026-01-10\n"
                        + "2026-01-20\n"

                        + "3\n"
                        + "1\n"
                        + "2\n"
                        + "1\n"
                        + "1\n"
                        + "Математика\n"
                        + "2\n"
                        + "2026-01-15\n"

                        + "3\n"
                        + "1\n"
                        + "2\n"
                        + "1\n"
                        + "2\n"
                        + "Физика\n"
                        + "1\n"
                        + "2026-01-16\n"

                        + "4\n"
                        + "0\n"
        );

        assertTrue(output.contains("Экзаменационная сессия успешно добавлена."));
        assertTrue(output.contains("Экзаменационные сессии:"));
        assertTrue(output.contains("Вид контроля: Экзамен"));
        assertTrue(output.contains("Вид контроля: Дифференцированный зачёт"));
        assertTrue(output.contains("Оценка: Хорошо (4)"));
    }

    /**
     * Проверяет вызов всех четырёх функций бизнес-логики через меню.
     */
    @Test
    void displaysAllCalculationResults() {
        String output = runApplication(
                "Сидоров Сидор Сидорович\n"
                        + "2\n"

                        + "1\n"
                        + "1\n"

                        + "3\n"
                        + "1\n"
                        + "1\n"
                        + "1\n"
                        + "Математика\n"
                        + "1\n"
                        + "2026-01-05\n"

                        + "3\n"
                        + "1\n"
                        + "1\n"
                        + "6\n"
                        + "Квалификационная работа\n"
                        + "1\n"
                        + "2026-01-15\n"

                        + "5\n"
                        + "6\n"
                        + "7\n"
                        + "8\n"
                        + "0\n"
        );

        assertTrue(output.contains("Средний балл за всё время обучения: 5"));
        assertTrue(output.contains("Условия для перевода на бюджет не выполнены."));
        assertTrue(output.contains("Текущее состояние зачётной книжки позволяет претендовать"));
        assertTrue(output.contains("Текущие оценки соответствуют принятому критерию"));
    }

    /**
     * Проверяет обработку пустого ФИО и некорректного пользовательского ввода.
     */
    @Test
    void handlesIncorrectInput() {
        String output = runApplication(
                "\n"
                        + "Сидоров Сидор Сидорович\n"
                        + "abc\n"
                        + "9\n"
                        + "1\n"
                        + "abc\n"
                        + "9\n"
                        + "0\n"
        );

        assertTrue(output.contains(
                "Значение не может быть пустым. Повторите ввод:"
        ));
        assertTrue(output.contains("Необходимо ввести целое число."));
        assertTrue(output.contains("Введите число от 1 до 2."));
        assertTrue(output.contains("Введите число от 0 до 8."));
        assertTrue(output.contains("Работа программы завершена."));
    }

    /**
     * Проверяет обработку действий, требующих наличия семестра,
     * когда зачётная книжка ещё пуста.
     */
    @Test
    void handlesOperationsWithoutSemester() {
        String output = runApplication(
                "Иванов Иван Иванович\n"
                        + "1\n"
                        + "2\n"
                        + "3\n"
                        + "4\n"
                        + "0\n"
        );

        assertTrue(output.contains("Сначала необходимо добавить семестр."));
        assertTrue(output.contains("Зачётная книжка пока пуста."));
    }

    /**
     * Проверяет обработку попытки добавить экзаменационную оценку
     * в семестре без экзаменационных сессий.
     */
    @Test
    void handlesMissingExamSession() {
        String output = runApplication(
                "Иванов Иван Иванович\n"
                        + "1\n"

                        + "1\n"
                        + "1\n"

                        + "3\n"
                        + "1\n"
                        + "2\n"

                        + "0\n"
        );

        assertTrue(output.contains(
                "В выбранном семестре нет экзаменационных сессий."
        ));
    }

    /**
     * Проверяет обработку неправильной даты
     * и невозможности создания сессии с некорректным периодом.
     */
    @Test
    void handlesInvalidDates() {
        String output = runApplication(
                "Иванов Иван Иванович\n"
                        + "1\n"

                        + "1\n"
                        + "1\n"

                        + "2\n"
                        + "1\n"
                        + "not-a-date\n"
                        + "2026-01-20\n"
                        + "2026-01-10\n"

                        + "0\n"
        );

        assertTrue(output.contains(
                "Неверная дата. Используйте формат гггг-мм-дд."
        ));

        assertTrue(output.contains(
                "Дата начала не может быть позже даты окончания"
        ));
    }

    /**
     * Запускает приложение с заданным пользовательским вводом
     * и возвращает содержимое консольного вывода.
     */
    private String runApplication(String input) {
        ByteArrayOutputStream output = new ByteArrayOutputStream();

        System.setIn(new ByteArrayInputStream(
                input.getBytes(StandardCharsets.UTF_8)
        ));

        capturedOut = new PrintStream(
                output,
                true,
                StandardCharsets.UTF_8
        );

        System.setOut(capturedOut);

        Main.main(new String[0]);

        capturedOut.flush();

        return output.toString(StandardCharsets.UTF_8);
    }

    /**
     * Проверяет добавление неудачной попытки,
     * пересдачу дисциплины и отображение истории оценок.
     */
    @Test
    void handlesSubjectRetake() {
        String output = runApplication(
                "Иванов Иван Иванович\n"
                        + "1\n"
                        + "1\n"
                        + "1\n"
                        + "3\n"
                        + "1\n"
                        + "1\n"
                        + "1\n"
                        + "Математика\n"
                        + "6\n"
                        + "2026-01-05\n"
                        + "3\n"
                        + "1\n"
                        + "1\n"
                        + "1\n"
                        + "Математика\n"
                        + "2\n"
                        + "2026-01-15\n"
                        + "4\n"
                        + "5\n"
                        + "0\n"
        );

        assertTrue(output.contains("Не сдал"));
        assertTrue(output.contains("Хорошо (4)"));
        assertTrue(
                output.contains("Средний балл за всё время обучения: 4,00")
                        || output.contains(
                        "Средний балл за всё время обучения: 4.00"
                )
        );
    }
}