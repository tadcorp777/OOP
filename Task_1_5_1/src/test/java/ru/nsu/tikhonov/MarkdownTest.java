package ru.nsu.tikhonov;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

/**
 * Набор unit-тестов для проверки Markdown-библиотеки.
 */
class MarkdownTest {

    // ELEMENT

    /**
     * Проверяет, что toString() возвращает Markdown-представление.
     */
    @Test
    void shouldConvertElementToString() {
        Element element = new Text("Hello");

        assertEquals("Hello", element.toString());
    }


    // TEXT

    /**
     * Проверяет сериализацию обычного текста.
     */
    @Test
    void shouldSerializePlainText() {
        Text text = new Text("Hello");

        assertEquals("Hello", text.toMarkdown());
    }

    /**
     * Проверяет сериализацию всех видов форматирования текста.
     */
    @Test
    void shouldSerializeFormattedText() {
        assertEquals("**Hello**",
                new Text.Bold("Hello").toMarkdown());

        assertEquals("*Hello*",
                new Text.Italic("Hello").toMarkdown());

        assertEquals("~~Hello~~",
                new Text.Strikethrough("Hello").toMarkdown());

        assertEquals("`code`",
                new Text.Code("code").toMarkdown());
    }

    /**
     * Проверяет равенство одинаковых текстовых элементов.
     */
    @Test
    void shouldCompareEqualTexts() {
        Text first = new Text("Hello");
        Text second = new Text("Hello");

        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
        assertEquals(first, first);
    }

    /**
     * Проверяет, что разные виды форматирования не равны.
     */
    @Test
    void shouldCompareDifferentTextTypes() {
        Text text = new Text("Hello");
        Text.Bold bold = new Text.Bold("Hello");

        assertNotEquals(text, bold);
    }

    /**
     * Проверяет обработку null и объектов другого класса в equals().
     */
    @Test
    void textEqualsShouldHandleNullAndDifferentTypes() {
        Text text = new Text("Hello");

        assertFalse(text.equals(null));
        assertFalse(text.equals(new Object()));
    }

    /**
     * Проверяет равенство одинаковых форматированных элементов.
     */
    @Test
    void shouldCompareEqualFormattedTexts() {
        assertEquals(
                new Text.Bold("Hello"),
                new Text.Bold("Hello")
        );

        assertEquals(
                new Text.Italic("Hello"),
                new Text.Italic("Hello")
        );

        assertEquals(
                new Text.Code("code"),
                new Text.Code("code")
        );
    }


    // HEADING

    /**
     * Проверяет генерацию заголовков всех шести уровней.
     */
    @Test
    void shouldSerializeAllHeadingLevels() {
        for (int level = 1; level <= 6; level++) {
            Heading heading = new Heading.Builder()
                    .withLevel(level)
                    .withContent(new Text("Title"))
                    .build();

            assertEquals(
                    "#".repeat(level) + " Title",
                    heading.toMarkdown()
            );
        }
    }

    /**
     * Проверяет создание заголовка с форматированным текстом.
     */
    @Test
    void shouldSerializeFormattedHeading() {
        Heading heading = new Heading.Builder()
                .withLevel(2)
                .withContent(new Text.Bold("Important"))
                .build();

        assertEquals("## **Important**", heading.toMarkdown());
    }

    /**
     * Проверяет уровень заголовка по умолчанию.
     */
    @Test
    void headingShouldHaveDefaultLevelOne() {
        Heading heading = new Heading.Builder()
                .withContent(new Text("Title"))
                .build();

        assertEquals("# Title", heading.toMarkdown());
    }

    /**
     * Проверяет равенство одинаковых заголовков.
     */
    @Test
    void shouldCompareEqualHeadings() {
        Heading first = new Heading.Builder()
                .withLevel(2)
                .withContent(new Text("Title"))
                .build();

        Heading second = new Heading.Builder()
                .withLevel(2)
                .withContent(new Text("Title"))
                .build();

        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
        assertEquals(first, first);
    }

    /**
     * Проверяет, что заголовки с разными уровнями или содержимым не равны.
     */
    @Test
    void shouldCompareDifferentHeadings() {
        Heading first = new Heading.Builder()
                .withLevel(1)
                .withContent(new Text("Title"))
                .build();

        Heading differentLevel = new Heading.Builder()
                .withLevel(2)
                .withContent(new Text("Title"))
                .build();

        Heading differentContent = new Heading.Builder()
                .withLevel(1)
                .withContent(new Text("Other"))
                .build();

        assertNotEquals(first, differentLevel);
        assertNotEquals(first, differentContent);
        assertNotEquals(first, null);
        assertNotEquals(first, new Text("Title"));
    }

    /**
     * Проверяет, что Builder отклоняет уровни вне диапазона от 1 до 6.
     */
    @Test
    void headingShouldRejectInvalidLevels() {
        assertAll(
                () -> assertThrows(
                        IllegalArgumentException.class,
                        () -> new Heading.Builder()
                                .withLevel(0)
                                .withContent(new Text("Title"))
                                .build()
                ),
                () -> assertThrows(
                        IllegalArgumentException.class,
                        () -> new Heading.Builder()
                                .withLevel(7)
                                .withContent(new Text("Title"))
                                .build()
                )
        );
    }

    /**
     * Проверяет, что Builder не позволяет создать заголовок без содержимого.
     */
    @Test
    void headingShouldRequireContent() {
        assertThrows(
                IllegalStateException.class,
                () -> new Heading.Builder()
                        .build()
        );
    }


    // QUOTE

    /**
     * Проверяет сериализацию обычной цитаты.
     */
    @Test
    void shouldSerializeQuote() {
        Quote quote = new Quote.Builder()
                .withContent(new Text("Hello"))
                .build();

        assertEquals("> Hello", quote.toMarkdown());
    }

    /**
     * Проверяет сериализацию многострочной цитаты.
     */
    @Test
    void shouldSerializeMultilineQuote() {
        Quote quote = new Quote.Builder()
                .withContent(new Text("First line\nSecond line\nThird line"))
                .build();

        assertEquals(
                "> First line\n> Second line\n> Third line",
                quote.toMarkdown()
        );
    }

    /**
     * Проверяет использование форматированного текста внутри цитаты.
     */
    @Test
    void shouldSerializeFormattedQuote() {
        Quote quote = new Quote.Builder()
                .withContent(new Text.Bold("Important"))
                .build();

        assertEquals("> **Important**", quote.toMarkdown());
    }

    /**
     * Проверяет равенство одинаковых цитат.
     */
    @Test
    void shouldCompareQuotes() {
        Quote first = new Quote.Builder()
                .withContent(new Text("Hello"))
                .build();

        Quote second = new Quote.Builder()
                .withContent(new Text("Hello"))
                .build();

        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
        assertEquals(first, first);

        assertNotEquals(first, null);
        assertNotEquals(first, new Text("Hello"));
    }

    /**
     * Проверяет, что Builder требует содержимое цитаты.
     */
    @Test
    void quoteShouldRequireContent() {
        assertThrows(
                IllegalStateException.class,
                () -> new Quote.Builder().build()
        );
    }


    // LINK

    /**
     * Проверяет генерацию обычной ссылки.
     */
    @Test
    void shouldSerializeLink() {
        Link link = new Link.Builder()
                .withText(new Text("Google"))
                .withurl("https://google.com")
                .build();

        assertEquals(
                "[Google](https://google.com)",
                link.toMarkdown()
        );
    }

    /**
     * Проверяет генерацию ссылки с форматированным текстом.
     */
    @Test
    void shouldSerializeFormattedLink() {
        Link link = new Link.Builder()
                .withText(new Text.Bold("Google"))
                .withurl("https://google.com")
                .build();

        assertEquals(
                "[**Google**](https://google.com)",
                link.toMarkdown()
        );
    }

    /**
     * Проверяет равенство ссылок с одинаковыми текстом и адресом.
     */
    @Test
    void shouldCompareEqualLinks() {
        Link first = new Link.Builder()
                .withText(new Text("Google"))
                .withurl("https://google.com")
                .build();

        Link second = new Link.Builder()
                .withText(new Text("Google"))
                .withurl("https://google.com")
                .build();

        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
        assertEquals(first, first);
    }

    /**
     * Проверяет, что ссылки с разным текстом или адресом не равны.
     */
    @Test
    void shouldCompareDifferentLinks() {
        Link first = new Link.Builder()
                .withText(new Text("Google"))
                .withurl("https://google.com")
                .build();

        Link differentText = new Link.Builder()
                .withText(new Text("Yandex"))
                .withurl("https://google.com")
                .build();

        Link differentUrl = new Link.Builder()
                .withText(new Text("Google"))
                .withurl("https://yandex.ru")
                .build();

        assertNotEquals(first, differentText);
        assertNotEquals(first, differentUrl);
        assertNotEquals(first, null);
        assertNotEquals(first, new Text("Google"));
    }

    /**
     * Проверяет, что Builder требует текст ссылки.
     */
    @Test
    void linkShouldRequireText() {
        assertThrows(
                IllegalStateException.class,
                () -> new Link.Builder()
                        .withurl("https://google.com")
                        .build()
        );
    }

    /**
     * Проверяет, что Builder отклоняет пустой адрес и null.
     */
    @Test
    void linkShouldRequireValidUrl() {
        assertAll(
                () -> assertThrows(
                        IllegalStateException.class,
                        () -> new Link.Builder()
                                .withText(new Text("Google"))
                                .build()
                ),
                () -> assertThrows(
                        IllegalStateException.class,
                        () -> new Link.Builder()
                                .withText(new Text("Google"))
                                .withurl("")
                                .build()
                ),
                () -> assertThrows(
                        IllegalStateException.class,
                        () -> new Link.Builder()
                                .withText(new Text("Google"))
                                .withurl("   ")
                                .build()
                )
        );
    }


    // IMAGE

    /**
     * Проверяет генерацию изображения с альтернативным описанием.
     */
    @Test
    void shouldSerializeImage() {
        Image image = new Image.Builder()
                .withDescription("Cat")
                .withurl("cat.jpg")
                .build();

        assertEquals("![Cat](cat.jpg)", image.toMarkdown());
    }

    /**
     * Проверяет генерацию изображения без альтернативного описания.
     */
    @Test
    void shouldSerializeImageWithoutAlt() {
        Image image = new Image.Builder()
                .withurl("cat.jpg")
                .build();

        assertEquals("![](cat.jpg)", image.toMarkdown());
    }

    /**
     * Проверяет равенство одинаковых изображений.
     */
    @Test
    void shouldCompareEqualImages() {
        Image first = new Image.Builder()
                .withDescription("Cat")
                .withurl("cat.jpg")
                .build();

        Image second = new Image.Builder()
                .withDescription("Cat")
                .withurl("cat.jpg")
                .build();

        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
        assertEquals(first, first);
    }

    /**
     * Проверяет неравенство изображений с разными параметрами.
     */
    @Test
    void shouldCompareDifferentImages() {
        Image first = new Image.Builder()
                .withDescription("Cat")
                .withurl("cat.jpg")
                .build();

        Image differentAlt = new Image.Builder()
                .withDescription("Dog")
                .withurl("cat.jpg")
                .build();

        Image differentUrl = new Image.Builder()
                .withDescription("Cat")
                .withurl("dog.jpg")
                .build();

        assertNotEquals(first, differentAlt);
        assertNotEquals(first, differentUrl);
        assertNotEquals(first, null);
        assertNotEquals(first, new Text("Cat"));
    }

    /**
     * Проверяет, что Builder отклоняет null в описании изображения.
     */
    @Test
    void imageShouldRejectNullAlt() {
        assertThrows(
                IllegalStateException.class,
                () -> new Image.Builder()
                        .withDescription(null)
                        .withurl("cat.jpg")
                        .build()
        );
    }

    /**
     * Проверяет, что Builder требует непустой адрес изображения.
     */
    @Test
    void imageShouldRequireValidUrl() {
        assertAll(
                () -> assertThrows(
                        IllegalStateException.class,
                        () -> new Image.Builder()
                                .withDescription("Cat")
                                .build()
                ),
                () -> assertThrows(
                        IllegalStateException.class,
                        () -> new Image.Builder()
                                .withDescription("Cat")
                                .withurl("")
                                .build()
                ),
                () -> assertThrows(
                        IllegalStateException.class,
                        () -> new Image.Builder()
                                .withDescription("Cat")
                                .withurl("   ")
                                .build()
                )
        );
    }


    // LIST ELEMENTS

    /**
     * Проверяет генерацию маркированного списка.
     */
    @Test
    void shouldSerializeUnorderedList() {
        ListElements list = new ListElements.Builder()
                .addElement(new Text("Java"))
                .addElement(new Text("Python"))
                .addElement(new Text("C++"))
                .build();

        assertEquals(
                "- Java\n- Python\n- C++",
                list.toMarkdown()
        );
    }

    /**
     * Проверяет генерацию нумерованного списка.
     */
    @Test
    void shouldSerializeOrderedList() {
        ListElements list = new ListElements.Builder()
                .withOrdered(true)
                .addElement(new Text("First"))
                .addElement(new Text("Second"))
                .addElement(new Text("Third"))
                .build();

        assertEquals(
                "1. First\n2. Second\n3. Third",
                list.toMarkdown()
        );
    }

    /**
     * Проверяет генерацию списка с разными видами элементов.
     */
    @Test
    void shouldSerializeListWithDifferentElements() {
        ListElements list = new ListElements.Builder()
                .addElement(new Text("Java"))
                .addElement(new Text.Bold("Python"))
                .addElement(new Text.Italic("C++"))
                .build();

        assertEquals(
                "- Java\n- **Python**\n- *C++*",
                list.toMarkdown()
        );
    }

    /**
     * Проверяет, что пустой список создать нельзя.
     */
    @Test
    void listShouldNotBeEmpty() {
        assertThrows(
                IllegalStateException.class,
                () -> new ListElements.Builder().build()
        );
    }

    /**
     * Проверяет, что null нельзя добавить в список.
     */
    @Test
    void listShouldRejectNullElement() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new ListElements.Builder()
                        .addElement(null)
        );
    }

    /**
     * Проверяет равенство одинаковых списков и различие порядка элементов.
     */
    @Test
    void shouldCompareLists() {
        ListElements first = new ListElements.Builder()
                .addElement(new Text("A"))
                .addElement(new Text("B"))
                .build();

        ListElements second = new ListElements.Builder()
                .addElement(new Text("A"))
                .addElement(new Text("B"))
                .build();

        ListElements reversed = new ListElements.Builder()
                .addElement(new Text("B"))
                .addElement(new Text("A"))
                .build();

        final ListElements ordered = new ListElements.Builder()
                .withOrdered(true)
                .addElement(new Text("A"))
                .addElement(new Text("B"))
                .build();

        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
        assertNotEquals(first, reversed);
        assertNotEquals(first, ordered);
        assertNotEquals(first, null);
        assertNotEquals(first, new Text("A"));
    }


    // TASK

    /**
     * Проверяет генерацию невыполненной задачи.
     */
    @Test
    void shouldSerializeUncompletedTask() {
        Task task = new Task.Builder()
                .withContent(new Text("Learn Java"))
                .build();

        assertEquals("- [ ] Learn Java", task.toMarkdown());
    }

    /**
     * Проверяет генерацию выполненной задачи.
     */
    @Test
    void shouldSerializeCompletedTask() {
        Task task = new Task.Builder()
                .withContent(new Text("Learn Java"))
                .withCompleted(true)
                .build();

        assertEquals("- [x] Learn Java", task.toMarkdown());
    }

    /**
     * Проверяет генерацию задачи с форматированным содержимым.
     */
    @Test
    void shouldSerializeFormattedTask() {
        Task task = new Task.Builder()
                .withContent(new Text.Bold("Important"))
                .withCompleted(true)
                .build();

        assertEquals("- [x] **Important**", task.toMarkdown());
    }

    /**
     * Проверяет равенство одинаковых задач.
     */
    @Test
    void shouldCompareEqualTasks() {
        Task first = new Task.Builder()
                .withContent(new Text("Learn Java"))
                .withCompleted(true)
                .build();

        Task second = new Task.Builder()
                .withContent(new Text("Learn Java"))
                .withCompleted(true)
                .build();

        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
        assertEquals(first, first);
    }

    /**
     * Проверяет, что задачи с разным содержимым или состоянием не равны.
     */
    @Test
    void shouldCompareDifferentTasks() {
        Task first = new Task.Builder()
                .withContent(new Text("Learn Java"))
                .build();

        Task completed = new Task.Builder()
                .withContent(new Text("Learn Java"))
                .withCompleted(true)
                .build();

        Task differentContent = new Task.Builder()
                .withContent(new Text("Learn Python"))
                .build();

        assertNotEquals(first, completed);
        assertNotEquals(first, differentContent);
        assertNotEquals(first, null);
        assertNotEquals(first, new Text("Learn Java"));
    }

    /**
     * Проверяет, что Builder не позволяет создать задачу без содержимого.
     */
    @Test
    void taskShouldRequireContent() {
        assertThrows(
                IllegalStateException.class,
                () -> new Task.Builder().build()
        );
    }


    // TABLE

    /**
     * Проверяет генерацию таблицы с правым и левым выравниванием.
     */
    @Test
    void shouldSerializeTableWithAlignments() {
        Table table = new Table.Builder()
                .withAlignments(
                        Table.ALIGN_RIGHT,
                        Table.ALIGN_LEFT
                )
                .addRow("Index", "Random")
                .addRow(1, 8)
                .addRow(2, 5)
                .build();

        assertEquals(
                "| Index | Random |\n"
                        + "| -----: | ------ |\n"
                        + "| 1 | 8 |\n"
                        + "| 2 | 5 |",
                table.toMarkdown()
        );
    }

    /**
     * Проверяет все три варианта выравнивания столбцов.
     */
    @Test
    void shouldSerializeTableWithAllAlignments() {
        Table table = new Table.Builder()
                .withAlignments(
                        Table.ALIGN_RIGHT,
                        Table.ALIGN_LEFT,
                        Table.ALIGN_CENTER
                )
                .addRow("A", "B", "C")
                .addRow("1", "2", "3")
                .build();

        assertEquals(
                "| A | B | C |\n"
                        + "| ---: | --- | :---: |\n"
                        + "| 1 | 2 | 3 |",
                table.toMarkdown()
        );
    }

    /**
     * Проверяет, что без указания выравнивания используется левое.
     */
    @Test
    void tableShouldUseLeftAlignmentByDefault() {
        Table table = new Table.Builder()
                .addRow("Name")
                .addRow("Alice")
                .build();

        assertEquals(
                "| Name |\n"
                        + "| ----- |\n"
                        + "| Alice |",
                table.toMarkdown()
        );
    }

    /**
     * Проверяет использование форматированных элементов внутри ячеек.
     */
    @Test
    void shouldSerializeFormattedTableCells() {
        Table table = new Table.Builder()
                .addRow("Name", "Value")
                .addRow("Alice", new Text.Bold("10"))
                .build();

        assertEquals(
                "| Name | Value |\n"
                        + "| ----- | ------ |\n"
                        + "| Alice | **10** |",
                table.toMarkdown()
        );
    }

    /**
     * Проверяет равенство таблиц с одинаковым содержимым и выравниванием.
     */
    @Test
    void shouldCompareEqualTables() {
        Table first = new Table.Builder()
                .withAlignments(Table.ALIGN_LEFT)
                .addRow("Name")
                .addRow("Alice")
                .build();

        Table second = new Table.Builder()
                .withAlignments(Table.ALIGN_LEFT)
                .addRow("Name")
                .addRow("Alice")
                .build();

        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
        assertEquals(first, first);
    }

    /**
     * Проверяет, что таблицы с разными данными или выравниванием не равны.
     */
    @Test
    void shouldCompareDifferentTables() {
        Table first = new Table.Builder()
                .withAlignments(Table.ALIGN_LEFT)
                .addRow("Name")
                .build();

        Table differentAlignment = new Table.Builder()
                .withAlignments(Table.ALIGN_RIGHT)
                .addRow("Name")
                .build();

        Table differentContent = new Table.Builder()
                .withAlignments(Table.ALIGN_LEFT)
                .addRow("Age")
                .build();

        assertNotEquals(first, differentAlignment);
        assertNotEquals(first, differentContent);
        assertNotEquals(first, null);
        assertNotEquals(first, new Text("Name"));
    }

    /**
     * Проверяет, что таблица должна содержать хотя бы одну строку.
     */
    @Test
    void tableShouldRequireAtLeastOneRow() {
        assertThrows(
                IllegalStateException.class,
                () -> new Table.Builder().build()
        );
    }

    /**
     * Проверяет допустимость вариантов выравнивания.
     */
    @Test
    void tableShouldRejectInvalidAlignments() {
        assertAll(
                () -> assertThrows(
                        IllegalArgumentException.class,
                        () -> new Table.Builder()
                                .withAlignments("diagonal")
                ),
                () -> assertThrows(
                        IllegalArgumentException.class,
                        () -> new Table.Builder()
                                .withAlignments((String[]) null)
                ),
                () -> assertThrows(
                        IllegalArgumentException.class,
                        () -> new Table.Builder()
                                .withAlignments()
                )
        );
    }

    /**
     * Проверяет, что количество выравниваний должно совпадать
     * с количеством столбцов таблицы.
     */
    @Test
    void tableShouldRequireCorrectNumberOfAlignments() {
        assertThrows(
                IllegalStateException.class,
                () -> new Table.Builder()
                        .withAlignments(Table.ALIGN_LEFT)
                        .addRow("Name", "Age")
                        .build()
        );
    }

    /**
     * Проверяет, что все строки таблицы должны иметь одинаковое число ячеек.
     */
    @Test
    void tableRowsShouldHaveSameNumberOfColumns() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Table.Builder()
                        .addRow("Name", "Age")
                        .addRow("Alice")
        );
    }

    /**
     * Проверяет, что null нельзя добавить в ячейку или вместо строки.
     */
    @Test
    void tableShouldRejectNullValues() {
        assertAll(
                () -> assertThrows(
                        IllegalArgumentException.class,
                        () -> new Table.Builder()
                                .addRow((Object) null)
                ),
                () -> assertThrows(
                        IllegalArgumentException.class,
                        () -> new Table.Builder()
                                .addRow((Object[]) null)
                ),
                () -> assertThrows(
                        IllegalArgumentException.class,
                        () -> new Table.Builder()
                                .addRow()
                )
        );
    }

    /**
     * Проверяет ограничение максимального количества строк таблицы.
     */
    @Test
    void tableShouldRespectRowLimit() {
        Table table = new Table.Builder()
                .withRowLimit(2)
                .addRow("Name")
                .addRow("Alice")
                .build();

        assertEquals(
                "| Name |\n| ----- |\n| Alice |",
                table.toMarkdown()
        );

        assertThrows(
                IllegalStateException.class,
                () -> new Table.Builder()
                        .withRowLimit(1)
                        .addRow("Name")
                        .addRow("Alice")
        );
    }

    /**
     * Проверяет, что лимит строк должен быть положительным.
     */
    @Test
    void tableShouldRejectInvalidRowLimits() {
        assertAll(
                () -> assertThrows(
                        IllegalArgumentException.class,
                        () -> new Table.Builder()
                                .withRowLimit(0)
                ),
                () -> assertThrows(
                        IllegalArgumentException.class,
                        () -> new Table.Builder()
                                .withRowLimit(-1)
                )
        );
    }

    /**
     * Проверяет изменение лимита после добавления строк.
     */
    @Test
    void tableShouldRejectLimitBelowCurrentRowCount() {
        assertThrows(
                IllegalStateException.class,
                () -> new Table.Builder()
                        .addRow("A")
                        .addRow("B")
                        .withRowLimit(1)
        );
    }


    // CODE BLOCK

    /**
     * Проверяет сериализацию блока кода с указанным языком.
     */
    @Test
    void shouldSerializeCodeBlock() {
        CodeBlock codeBlock = new CodeBlock.Builder()
                .withLanguage("java")
                .withContent("System.out.println(\"Hello!\");")
                .build();

        assertEquals(
                "```java\n"
                        + "System.out.println(\"Hello!\");\n"
                        + "```",
                codeBlock.toMarkdown()
        );
    }

    /**
     * Проверяет сериализацию блока кода без указания языка.
     */
    @Test
    void shouldSerializeCodeBlockWithoutLanguage() {
        CodeBlock codeBlock = new CodeBlock.Builder()
                .withContent("print('Hello')")
                .build();

        assertEquals(
                "```\nprint('Hello')\n```",
                codeBlock.toMarkdown()
        );
    }

    /**
     * Проверяет создание пустого блока кода.
     */
    @Test
    void shouldSerializeEmptyCodeBlock() {
        CodeBlock codeBlock = new CodeBlock.Builder()
                .withLanguage("java")
                .withContent("")
                .build();

        assertEquals(
                "```java\n\n```",
                codeBlock.toMarkdown()
        );
    }

    /**
     * Проверяет равенство одинаковых блоков кода.
     */
    @Test
    void shouldCompareEqualCodeBlocks() {
        CodeBlock first = new CodeBlock.Builder()
                .withLanguage("java")
                .withContent("int a = 10;")
                .build();

        CodeBlock second = new CodeBlock.Builder()
                .withLanguage("java")
                .withContent("int a = 10;")
                .build();

        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
        assertEquals(first, first);
    }

    /**
     * Проверяет, что блоки кода с разным содержимым или языком не равны.
     */
    @Test
    void shouldCompareDifferentCodeBlocks() {
        CodeBlock first = new CodeBlock.Builder()
                .withLanguage("java")
                .withContent("int a = 10;")
                .build();

        CodeBlock differentLanguage = new CodeBlock.Builder()
                .withLanguage("python")
                .withContent("int a = 10;")
                .build();

        CodeBlock differentContent = new CodeBlock.Builder()
                .withLanguage("java")
                .withContent("int a = 20;")
                .build();

        assertNotEquals(first, differentLanguage);
        assertNotEquals(first, differentContent);
        assertNotEquals(first, null);
        assertNotEquals(first, new Text("int a = 10;"));
    }

    /**
     * Проверяет, что Builder требует содержимое блока кода.
     */
    @Test
    void codeBlockShouldRequireContent() {
        assertThrows(
                IllegalStateException.class,
                () -> new CodeBlock.Builder().build()
        );
    }

    /**
     * Проверяет, что Builder отклоняет null вместо языка программирования.
     */
    @Test
    void codeBlockShouldRejectNullLanguage() {
        assertThrows(
                IllegalStateException.class,
                () -> new CodeBlock.Builder()
                        .withContent("code")
                        .withLanguage(null)
                        .build()
        );
    }


    // COMPOSITION

    /**
     * Проверяет совместную работу нескольких вложенных Markdown-элементов.
     */
    @Test
    void shouldSupportNestedElements() {
        Heading heading = new Heading.Builder()
                .withLevel(2)
                .withContent(new Text.Bold("Important"))
                .build();

        Quote quote = new Quote.Builder()
                .withContent(heading)
                .build();

        ListElements list = new ListElements.Builder()
                .addElement(new Text("Java"))
                .addElement(quote)
                .build();

        assertEquals(
                "- Java\n- > ## **Important**",
                list.toMarkdown()
        );
    }
}
