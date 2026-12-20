
package ru.nsu.tikhonov;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import static java.awt.SystemColor.text;

/**
 * Главный класс консольного приложения для создания Markdown-документов.
 */
public class Main {

    /**
     * Сканер для чтения пользовательского ввода.
     */
    private static final Scanner SCANNER = new Scanner(System.in);

    /**
     * Элементы текущего Markdown-документа.
     * */
    private static final List<Element> DOCUMENT = new ArrayList<>();

    /**
     * Запускает консольное приложение.
     */
    public static void main(String[] args) {

        boolean running = true;

        while (running) {
            printMenu();

            int choice = readInt("Выберите действие: ");

            switch (choice) {
                case 1 -> addPlainText();
                case 2 -> addFormattedText();
                case 3 -> addHeading();
                case 4 -> addQuote();
                case 5 -> addLink();
                case 6 -> addImage();
                case 7 -> addList();
                case 8 -> addTask();
                case 9 -> addTable();
                case 10 -> addCodeBlock();
                case 11 -> showDocument();
                case 12 -> saveDocument();
                case 0 -> {
                    running = false;
                    System.out.println("До свидания.");
                }
                default -> System.out.println("Неизвестная команда.");
            }
        }

        SCANNER.close();
    }

    /**
     * Выводит главное меню приложения.
     */
    private static void printMenu() {
        System.out.println();
        System.out.println("========== MARKDOWN GENERATOR ==========");
        System.out.println("1. Добавить обычный текст");
        System.out.println("2. Добавить форматированный текст");
        System.out.println("3. Добавить заголовок");
        System.out.println("4. Добавить цитату");
        System.out.println("5. Добавить ссылку");
        System.out.println("6. Добавить изображение");
        System.out.println("7. Добавить список");
        System.out.println("8. Добавить задачу");
        System.out.println("9. Добавить таблицу");
        System.out.println("10. Добавить блок кода");
        System.out.println("11. Показать документ");
        System.out.println("12. Сохранить документ");
        System.out.println("0. Выход");
        System.out.println("========================================");
    }


    // Методы ввода ========

    /**
     * Считывает целое число в заданном диапазоне.
     */
    private static int readInt(String message) {
        while (true) {
            System.out.print(message);
            String input = SCANNER.nextLine().trim();

            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println(
                        "Необходимо ввести целое число."
                );
            }
        }
    }

    /**
     * Считывает несколько строк.
     */
    private static String readMultiline() {
        StringBuilder result = new StringBuilder();

        System.out.println("Введите текст.");
        System.out.println("Для завершения введите END на отдельной строке:");

        boolean firstLine = true;

        while (SCANNER.hasNextLine()) {
            String line = SCANNER.nextLine();

            if (line.equals("END")) {
                break;
            }

            if (!firstLine) {
                result.append("\n");
            }

            result.append(line);
            firstLine = false;
        }

        return result.toString();
    }

    // Markdown =============

    /**
     * Добавляет обычный текст в документ.
     */
    private static void addPlainText() {
        System.out.print("Введите текст: ");

        String value = SCANNER.nextLine();

        DOCUMENT.add(new Text(value));

        System.out.println("Текст добавлен.");
    }

    /**
     * Добавляет форматированный текст в документ.
     */
    private static void addFormattedText() {
        System.out.println();
        System.out.println("====== ФОРМАТИРОВАНИЕ ТЕКСТА ======");
        System.out.println("1. Жирный текст");
        System.out.println("2. Курсив");
        System.out.println("3. Зачеркнутый текст");
        System.out.println("4. Однострочный код");
        System.out.println("0. Назад");

        int choice = readInt("Выберите форматирование: ");

        if (choice == 0) {
            return;
        }

        System.out.print("Введите текст: ");

        String value = SCANNER.nextLine();

        if (value == null) {
            return;
        }

        Element element;

        switch (choice) {
            case 1 -> element = new Text.Bold(value);
            case 2 -> element = new Text.Italic(value);
            case 3 -> element = new Text.Strikethrough(value);
            case 4 -> element = new Text.Code(value);
            default -> {
                System.out.println("Неизвестный тип форматирования.");
                return;
            }
        }

        DOCUMENT.add(element);

        System.out.println("Форматированный текст добавлен.");
    }

    /**
     * Добавляет заголовок выбранного уровня.
     */
    private static void addHeading() {
        System.out.println();
        System.out.println("========== ДОБАВЛЕНИЕ ЗАГОЛОВКА ==========");

        int level = readInt("Введите уровень заголовка (1-6): ");

        if (level == 0) {
            return;
        }

        System.out.print("Введите текст: ");

        String text = SCANNER.nextLine();

        if (text == null) {
            return;
        }

        Heading heading = new Heading.Builder()
                .withLevel(level)
                .withContent(new Text(text))
                .build();

        DOCUMENT.add(heading);

        System.out.println("Заголовок добавлен.");
    }

    /**
     * Добавляет многострочную цитату.
     */
    private static void addQuote() {
        System.out.println();
        System.out.println("========== ДОБАВЛЕНИЕ ЦИТАТЫ ==========");

        String text = readMultiline();

        Quote quote = new Quote.Builder()
                .withContent(new Text(text))
                .build();

        DOCUMENT.add(quote);

        System.out.println("Цитата добавлена.");
    }

    /**
     * Добавляет ссылку в документ.
     */
    private static void addLink() {
        System.out.println();
        System.out.println("========== ДОБАВЛЕНИЕ ССЫЛКИ ==========");

        System.out.print("Введите текст: ");

        String text = SCANNER.nextLine();

        if (text == null) {
            return;
        }

        System.out.print("Введите ссылку: ");

        String url = SCANNER.nextLine();

        if (url == null || url.isBlank()) {
            System.out.println("Адрес ссылки не может быть пустым.");
            return;
        }

        Link link = new Link.Builder()
                .withText(new Text(text))
                .withurl(url)
                .build();

        DOCUMENT.add(link);

        System.out.println("Ссылка добавлена.");
    }

    /**
     * Добавляет изображение в документ.
     */
    private static void addImage() {
        System.out.println();
        System.out.println("========== ДОБАВЛЕНИЕ ИЗОБРАЖЕНИЯ ==========");

        System.out.print("Введите описание изображения (можно оставить пустым): ");

        String description = SCANNER.nextLine();

        if (description == null) {
            return;
        }

        System.out.print("Введите адрес изображения: ");

        String url = SCANNER.nextLine();

        if (url == null || url.isBlank()) {
            System.out.println("Адрес изображения не может быть пустым.");
            return;
        }

        Image image = new Image.Builder()
                .withDescription(description)
                .withurl(url)
                .build();

        DOCUMENT.add(image);

        System.out.println("Изображение добавлено.");
    }

    /**
     * Добавляет маркированный или нумерованный список.
     */
    private static void addList() {
        System.out.println();
        System.out.println("========== ДОБАВЛЕНИЕ СПИСКА ==========");
        System.out.println("0. Маркированный список");
        System.out.println("1. Нумерованный список");

        int choice = readInt("Выберите тип списка: ");

        boolean ordered = choice == 1;

        List<String> lines = new ArrayList<>();

        System.out.println("Вводите строки по одной.");
        System.out.println(
                "Для завершения введите: END"
        );

        while (SCANNER.hasNextLine()) {
            String line = SCANNER.nextLine();

            if (line.equals("END")) {
                break;
            }

            lines.add(line);
        }

        if (lines.isEmpty()) {
            System.out.println("Список не может быть пустым.");
            return;
        }

        ListElements.Builder builder = new ListElements.Builder()
                .withOrdered(ordered);

        for (String item : lines) {
            builder.addElement(new Text(item));
        }

        DOCUMENT.add(builder.build());

        System.out.println("Список добавлен.");
    }

    /**
     * Добавляет задачу с выбранным состоянием выполнения.
     */
    private static void addTask() {
        System.out.println();
        System.out.println("========== ДОБАВЛЕНИЕ ЗАДАЧИ ==========");

        System.out.print("Введите текст задачи: ");

        String content = SCANNER.nextLine();

        if (content == null) {
            return;
        }

        int completed = readInt(
                "Задача выполнена? (0 - нет, 1 - да): ");

        Task task = new Task.Builder()
                .withContent(new Text(content))
                .withCompleted(completed == 1)
                .build();

        DOCUMENT.add(task);

        System.out.println("Задача добавлена.");
    }

    /**
     * Разбивает строку на ячейки таблицы по символу ;.
     */
    private static String[] parseTableCells(String input) {
        String[] cells = input.split(";", -1);

        for (int i = 0; i < cells.length; i++) {
            cells[i] = cells[i].trim();
        }

        return cells;
    }

    /**
     * Добавляет таблицу с возможностью настройки выравнивания столбцов.
     */
    private static void addTable() {
        System.out.println();
        System.out.println("========== ДОБАВЛЕНИЕ ТАБЛИЦЫ ==========");
        System.out.println("Введите заголовки столбцов через ;");
        System.out.println("Например: Имя;Возраст;Город");

        System.out.print("Заголовки: ");

        String headerInput = SCANNER.nextLine();

        if (headerInput == null || headerInput.isBlank()) {
            System.out.println("Необходимо указать заголовки.");
            return;
        }

        String[] headers = parseTableCells(headerInput);
        String[] alignments = new String[headers.length];

        for (int i = 0; i < headers.length; i++) {
            System.out.println();
            System.out.println("Столбец: " + headers[i]);
            System.out.println("1. По левому краю");
            System.out.println("2. По правому краю");
            System.out.println("3. По центру");

            int choice = readInt("Выравнивание: ");

            if (choice == 0) {
                return;
            }

            if (choice == 1) {
                alignments[i] = Table.ALIGN_LEFT;
            } else if (choice == 2) {
                alignments[i] = Table.ALIGN_RIGHT;
            } else {
                alignments[i] = Table.ALIGN_CENTER;
            }
        }

        Table.Builder builder = new Table.Builder()
                .withAlignments(alignments)
                .addRow((Object[]) headers);

        System.out.println();
        System.out.println("Введите строки таблицы.");
        System.out.println("Значения разделяйте символом ;");
        System.out.println("Для завершения введите END.");

        while (SCANNER.hasNextLine()) {
            System.out.print("Строка: ");

            String rowInput = SCANNER.nextLine();

            if (rowInput.equals("END")) {
                break;
            }

            String[] cells = parseTableCells(rowInput);

            if (cells.length != headers.length) {
                System.out.println(
                        "Количество ячеек должно быть равно "
                                + headers.length + "!"
                );
                continue;
            }

            builder.addRow((Object[]) cells);
        }

        DOCUMENT.add(builder.build());

        System.out.println("Таблица добавлена.");
    }

    /**
     * Добавляет многострочный блок программного кода.
     */
    private static void addCodeBlock() {
        System.out.println();
        System.out.println("========== ДОБАВЛЕНИЕ БЛОКА КОДА ==========");

        System.out.print("Введите язык программирования: ");

        String lang = SCANNER.nextLine();

        if (lang == null) {
            return;
        }

        String content = readMultiline();

        CodeBlock codeBlock = new CodeBlock.Builder()
                .withLanguage(lang.trim())
                .withContent(content)
                .build();

        DOCUMENT.add(codeBlock);

        System.out.println("Блок кода добавлен.");
    }

    /**
     * Выводит содержимое текущего документа.
     */
    private static void showDocument() {
        if (DOCUMENT.isEmpty()) {
            System.out.println("Документ пока пуст.");
            return;
        }

        System.out.println();
        System.out.println("========== MARKDOWN DOCUMENT ==========");
        StringBuilder result = new StringBuilder();

        for (int i = 0; i < DOCUMENT.size(); i++) {
            if (i > 0) {
                result.append("\n\n");
            }

            result.append(DOCUMENT.get(i).toMarkdown());
        }

        System.out.println(result);
        System.out.println("=======================================");
    }

    /**
     * Сохраняет текущий документ в Markdown-файл.
     */
    private static void saveDocument() {
        if (DOCUMENT.isEmpty()) {
            System.out.println("Сохранять нечего.");
            return;
        }

        System.out.print("Введите имя файла (например doc.md): ");

        String fileName = SCANNER.nextLine();

        if (fileName == null || fileName.isBlank()) {
            System.out.println("Имя файла не задано.");
            return;
        }

        try {
            Path path = Path.of(fileName.trim());

            StringBuilder result = new StringBuilder();

            for (int i = 0; i < DOCUMENT.size(); i++) {
                if (i > 0) {
                    result.append("\n\n");
                }

                result.append(DOCUMENT.get(i).toMarkdown());
            }

            Files.writeString(path, result);

            System.out.println(
                    "Документ сохранён: " + path.toAbsolutePath()
            );

        } catch (IOException | InvalidPathException e) {
            System.out.println("Не удалось сохранить файл: " + e.getMessage());
        }
    }
}
