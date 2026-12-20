package ru.nsu.tikhonov;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Проверяет консольный интерфейс генератора Markdown.
 */
class MainTest {

    /**
     * Временная директория для выходного файла.
     * */
    @TempDir
    private static Path tempDir;

    /**
     * Вывод единственного запуска приложения.
     **/
    private static String applicationOutput;

    /**
     * Путь к Markdown-файлу, сохранённому приложением.
     * */
    private static Path savedFile;

    /**
     * Один запуск приложения для проверки команд.
     */
    @BeforeAll
    static void runApplication() throws IOException {
        savedFile = tempDir.resolve("document.md");
        final List<String> commands = createInputCommands();
        final String input = String.join("\n", commands) + "\n";

        final InputStream originalInput = System.in;
        final PrintStream originalOutput = System.out;
        final ByteArrayOutputStream outputBuffer = new ByteArrayOutputStream();

        try (PrintStream capturedOutput = new PrintStream(
                outputBuffer,
                true,
                StandardCharsets.UTF_8
        )) {
            System.setIn(new ByteArrayInputStream(
                    input.getBytes(StandardCharsets.UTF_8)
            ));
            System.setOut(capturedOutput);

            Main.main(new String[0]);

            capturedOutput.flush();
            applicationOutput = outputBuffer.toString(StandardCharsets.UTF_8);
        } finally {
            System.setIn(originalInput);
            System.setOut(originalOutput);
        }
    }

    /**
     * Собирает все команды пользовательского сценария.
     */
    private static List<String> createInputCommands() {
        List<String> commands = new ArrayList<>();
        commands.addAll(getTextCommands());
        commands.addAll(getListAndTaskCommands());
        commands.addAll(getTableAndCodeCommands());
        commands.add("11");
        commands.add("12");
        commands.add(savedFile.toString());
        commands.add("0");
        return commands;
    }

    /**
     * Формирует команды для текста и его форматирования,
     * а также заголовка, цитаты, ссылки и изображения.
     */
    private static List<String> getTextCommands() {
        return List.of(
                "abc",
                "99",
                "1",
                "Обычный текст",
                "2",
                "1",
                "Жирный текст",
                "2",
                "2",
                "Курсивный текст",
                "2",
                "3",
                "Зачеркнутый текст",
                "2",
                "4",
                "Однострочный код",
                "2",
                "0",
                "3",
                "2",
                "Заголовок второго уровня",
                "4",
                "Первая строка цитаты",
                "Вторая строка цитаты",
                "END",
                "5",
                "Текст ссылки",
                "https://example.com",
                "6",
                "котик",
                "https://example.com/cat.png"
        );
    }

    /**
     * Формирует команды добавления списков и задач.
     */
    private static List<String> getListAndTaskCommands() {
        return List.of(
                "7",
                "0",
                "Первый пункт",
                "Второй пункт",
                "END",
                "7",
                "1",
                "Первый номер",
                "Второй номер",
                "END",
                "8",
                "Выполненная задача",
                "1",
                "8",
                "Невыполненная задача",
                "0"
        );
    }

    /**
     * Формирует команды добавления таблицы и блока кода.
     */
    private static List<String> getTableAndCodeCommands() {
        return List.of(
                "9",
                "Имя;Возраст",
                "1",
                "3",
                "Анна;20",
                "Боб;25;Москва",
                "Иван;30",
                "END",
                "10",
                "java",
                "System.out.println(\"Привет\");",
                "END"
        );
    }

    /**
     * Проверяет меню, обработку неверного ввода и выход.
     */
    @Test
    void handlesIncorrectInputAndExits() {
        assertTrue(applicationOutput.contains("MARKDOWN GENERATOR"));
        assertTrue(applicationOutput.contains(
                "Необходимо ввести целое число."
        ));
        assertTrue(applicationOutput.contains("Неизвестная команда."));
        assertTrue(applicationOutput.contains("До свидания."));
    }

    /**
     * Проверяет добавление и вывод Markdown-элементов.
     */
    @Test
    void addsAndDisplaysMarkdownElements() {
        assertTrue(applicationOutput.contains("MARKDOWN DOCUMENT"));
        assertTrue(applicationOutput.contains("Обычный текст"));
        assertTrue(applicationOutput.contains("Жирный текст"));
        assertTrue(applicationOutput.contains("Курсивный текст"));
        assertTrue(applicationOutput.contains("Зачеркнутый текст"));
        assertTrue(applicationOutput.contains("Однострочный код"));
        assertTrue(applicationOutput.contains("Заголовок второго уровня"));
        assertTrue(applicationOutput.contains("Первая строка цитаты"));
        assertTrue(applicationOutput.contains("Вторая строка цитаты"));
        assertTrue(applicationOutput.contains("Текст ссылки"));
        assertTrue(applicationOutput.contains("https://example.com"));
        assertTrue(applicationOutput.contains("котик"));
        assertTrue(applicationOutput.contains("Первый пункт"));
        assertTrue(applicationOutput.contains("Первый номер"));
        assertTrue(applicationOutput.contains("Выполненная задача"));
        assertTrue(applicationOutput.contains("Невыполненная задача"));
        assertTrue(applicationOutput.contains("System.out.println"));
    }

    /**
     * Проверяет обработку строк таблицы.
     */
    @Test
    void handlesTableRowsWithIncorrectNumberOfCells() {
        assertTrue(applicationOutput.contains(
                "Количество ячеек должно быть равно 2!"
        ));
        assertTrue(applicationOutput.contains("Таблица добавлена."));
    }

    /**
     * Проверяет сохранение Markdown-документа в файл.
     */
    @Test
    void savesDocument() throws IOException {
        assertTrue(Files.exists(savedFile));

        final String savedContent = Files.readString(
                savedFile,
                StandardCharsets.UTF_8
        );

        assertTrue(savedContent.contains("Обычный текст"));
        assertTrue(savedContent.contains("Заголовок второго уровня"));
        assertTrue(savedContent.contains("Текст ссылки"));
        assertTrue(savedContent.contains("котик"));
        assertTrue(savedContent.contains("Выполненная задача"));
        assertTrue(savedContent.contains("Имя"));
        assertTrue(savedContent.contains("Анна"));
        assertTrue(savedContent.contains("Иван"));
        assertTrue(savedContent.contains("System.out.println"));
        assertTrue(applicationOutput.contains("Документ сохранён:"));
    }
}
