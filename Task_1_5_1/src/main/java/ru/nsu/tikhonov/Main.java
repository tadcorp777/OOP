package ru.nsu.tikhonov;

/**
 * Главный класс.
 */
public class Main {

    // позжен будет добавлен КОНСОЛЬНЫЙ ИНТЕРФЕЙС
    // сейчас здесь нейротест

    private static int passed = 0;

    /**
     * Запускает программу и выполняет проверки.
     */
    public static void main(String[] args) {

        // 1. Проверка Text
        checkMarkdown("Обычный текст",
                new Text("Hello"),
                "Hello");

        checkMarkdown("Жирный текст",
                new Text.Bold("Hello"),
                "**Hello**");

        checkMarkdown("Курсив",
                new Text.Italic("Hello"),
                "*Hello*");

        checkMarkdown("Зачеркнутый текст",
                new Text.Strikethrough("Hello"),
                "~~Hello~~");

        checkMarkdown("Однострочный код",
                new Text.Code("System.out.println"),
                "`System.out.println`");


        // 2. Проверка Heading
        Heading heading = new Heading.Builder()
                .withLevel(2)
                .withContent(new Text("Заголовок"))
                .build();

        checkMarkdown("Заголовок",
                heading,
                "## Заголовок");


        // 3. Проверка Quote
        Quote quote = new Quote.Builder()
                .withContent(new Text("Первая строка\nВторая строка"))
                .build();

        checkMarkdown("Цитата",
                quote,
                "> Первая строка\n> Вторая строка");


        // 4. Проверка Link
        Link link = new Link.Builder()
                .withText(new Text("Google"))
                .withurl("https://google.com")
                .build();

        checkMarkdown("Ссылка",
                link,
                "[Google](https://google.com)");


        // 5. Проверка Image
        Image image = new Image.Builder()
                .withDescription("Кошка")
                .withurl("cat.jpg")
                .build();

        checkMarkdown("Изображение",
                image,
                "![Кошка](cat.jpg)");


        // 6. Проверка ListElement
        ListElements unorderedList = new ListElements.Builder()
                .addElement(new Text("Java"))
                .addElement(new Text.Bold("Python"))
                .build();

        checkMarkdown("Маркированный список",
                unorderedList,
                "- Java\n- **Python**");

        final ListElements orderedList = new ListElements.Builder()
                .withOrdered(true)
                .addElement(new Text("Первый"))
                .addElement(new Text("Второй"))
                .build();

        checkMarkdown("Нумерованный список",
                orderedList,
                "1. Первый\n2. Второй");


        // 7. Проверка Task
        Task task = new Task.Builder()
                .withContent(new Text("Изучить Java"))
                .withCompleted(true)
                .build();

        checkMarkdown("Выполненная задача",
                task,
                "- [x] Изучить Java");

        Task unfinishedTask = new Task.Builder()
                .withContent(new Text("Изучить Java"))
                .build();

        checkMarkdown("Невыполненная задача",
                unfinishedTask,
                "- [ ] Изучить Java");


        // 8. Проверка Table
        Table table = new Table.Builder()
                .withAlignments(
                        Table.ALIGN_RIGHT,
                        Table.ALIGN_LEFT
                )
                .addRow("Name", "Age")
                .addRow("Alice", 20)
                .addRow("Bob", 5)
                .build();

        checkMarkdown("Таблица",
                table,
                "| Name | Age |\n"
                        + "| -----: | --- |\n"
                        + "| Alice | 20 |\n"
                        + "| Bob | 5 |");


        // 9. Проверка CodeBlock
        CodeBlock codeBlock = new CodeBlock.Builder()
                .withLanguage("java")
                .withContent("System.out.println(\"Hello!\");")
                .build();

        checkMarkdown("Блок кода",
                codeBlock,
                "```java\n"
                        + "System.out.println(\"Hello!\");\n"
                        + "```");


        // 10. Проверка equals() и hashCode()
        checkEquals("Одинаковые Text",
                new Text("Hello"),
                new Text("Hello"),
                true);

        checkEquals("Разные виды Text",
                new Text("Hello"),
                new Text.Bold("Hello"),
                false);

        checkEquals("Одинаковые Link",
                link,
                new Link.Builder()
                        .withText(new Text("Google"))
                        .withurl("https://google.com")
                        .build(),
                true);

        checkEquals("Разные Task",
                task,
                unfinishedTask,
                false);

        checkEquals("Одинаковые Heading",
                heading,
                new Heading.Builder()
                        .withLevel(2)
                        .withContent(new Text("Заголовок"))
                        .build(),
                true);


        // 11. Проверка ошибок Builder
        checkThrows("Ошибка уровня Heading",
                IllegalArgumentException.class,
                () -> new Heading.Builder()
                        .withLevel(10)
                        .withContent(new Text("Ошибка"))
                        .build());

        checkThrows("Ошибка пустой ссылки",
                IllegalStateException.class,
                () -> new Link.Builder()
                        .withText(new Text("Google"))
                        .build());


        // Итог
        System.out.println();
        System.out.println("==============================");
        System.out.println("Пройдено проверок: " + passed);
        System.out.println("==============================");
    }


    // Проверка Markdown-строки
    private static void checkMarkdown(
            String name,
            Element element,
            String expected
    ) {
        String actual = element.toMarkdown();

        if (!expected.equals(actual)) {
            throw new AssertionError(
                    name
                            + "\nОжидалось:\n" + expected
                            + "\nПолучено:\n" + actual
            );
        }

        passed++;
        System.out.println("[OK] " + name);
    }


    // Проверка равенства двух элементов
    private static void checkEquals(
            String name,
            Element first,
            Element second,
            boolean expected
    ) {
        boolean actual = first.equals(second);

        if (actual != expected) {
            throw new AssertionError(name + ": неправильное сравнение");
        }

        if (actual && first.hashCode() != second.hashCode()) {
            throw new AssertionError(name + ": неправильный hashCode");
        }

        passed++;
        System.out.println("[OK] " + name);
    }


    // Проверка выбрасывания исключений
    private static void checkThrows(
            String name,
            Class<? extends RuntimeException> exception,
            Runnable action
    ) {
        try {
            action.run();
        } catch (RuntimeException e) {

            if (exception.isInstance(e)) {
                passed++;
                System.out.println("[OK] " + name);
                return;
            }

            throw new AssertionError(
                    name + ": получено неправильное исключение", e
            );
        }

        throw new AssertionError(
                name + ": исключение не было выброшено"
        );
    }
}