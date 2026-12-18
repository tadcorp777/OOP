package ru.nsu.tikhonov;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Элемент Markdown-документа, представляющий таблицу.
 */
public final class Table extends Element {

    public static final String ALIGN_LEFT = "left";
    public static final String ALIGN_RIGHT = "right";
    public static final String ALIGN_CENTER = "center";
    private final List<List<Element>> rows;
    private final List<String> alignments;

    private Table(List<List<Element>> rows, List<String> alignments) {
        this.rows = new ArrayList<>();

        for (List<Element> row : rows) {
            this.rows.add(new ArrayList<>(row));
        }

        this.alignments = new ArrayList<>(alignments);
    }

    /**
     * Возвращает Markdown-представление таблицы.
     */
    @Override
    public String toMarkdown() {
        StringBuilder result = new StringBuilder();

        int columns = rows.getFirst().size();
        int[] widths = new int[columns];

        for (List<Element> row : rows) {
            for (int i = 0; i < columns; i++) {
                int width = row.get(i).toMarkdown().length();
                widths[i] = Math.max(widths[i], width);
            }
        }

        appendRow(result, rows.getFirst());

        result.append("\n| ");

        for (int i = 0; i < columns; i++) {
            if (i > 0) {
                result.append(" | ");
            }

            int width = Math.max(3, widths[i]);

            if (ALIGN_RIGHT.equals(alignments.get(i))) {
                result.append("-".repeat(width)).append(":");
            } else if (ALIGN_CENTER.equals(alignments.get(i))) {
                result.append(":")
                        .append("-".repeat(width))
                        .append(":");
            } else {
                result.append("-".repeat(width));
            }
        }

        result.append(" |");

        for (int i = 1; i < rows.size(); i++) {
            result.append("\n");
            appendRow(result, rows.get(i));
        }

        return result.toString();
    }

    /**
     * Добавляет отформатированную строку таблицы в результат.
     */
    private void appendRow(StringBuilder result, List<Element> row) {
        result.append("| ");

        for (int i = 0; i < row.size(); i++) {
            if (i > 0) {
                result.append(" | ");
            }

            result.append(row.get(i).toMarkdown());
        }

        result.append(" |");
    }

    /**
     * Сравнивает таблицу с другим объектом.
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }

        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }

        Table table = (Table) obj;

        return Objects.equals(rows, table.rows)
                && Objects.equals(alignments, table.alignments);
    }

    /**
     * Возвращает хеш-код таблицы.
     */
    @Override
    public int hashCode() {
        return Objects.hash(getClass(), rows, alignments);
    }

    /**
     * Проверяет корректность типа выравнивания.
     */
    private static boolean isValidAlignment(String alignment) {
        return ALIGN_LEFT.equals(alignment)
                || ALIGN_RIGHT.equals(alignment)
                || ALIGN_CENTER.equals(alignment);
    }

    /**
     * Строитель для создания экземпляров.
     */
    public static class Builder {

        private final List<List<Element>> rows = new ArrayList<>();
        private List<String> alignments = new ArrayList<>();

        private int rowLimit = Integer.MAX_VALUE;

        /**
         * Задаёт выравнивание для столбцов таблицы.
         */
        public Builder withAlignments(String... alignments) {
            if (alignments == null || alignments.length == 0) {
                throw new IllegalArgumentException(
                        "Необходимо указать выравнивание"
                );
            }

            List<String> newAlignments = new ArrayList<>();

            for (String alignment : alignments) {
                if (!isValidAlignment(alignment)) {
                    throw new IllegalArgumentException(
                            "Неправильный тип выравнивания"
                    );
                }

                newAlignments.add(alignment);
            }

            this.alignments = newAlignments;
            return this;
        }

        /**
         * Задаёт максимальное количество строк таблицы.
         */
        public Builder withRowLimit(int rowLimit) {
            if (rowLimit <= 0) {
                throw new IllegalArgumentException(
                        "Лимит строк должен быть больше нуля"
                );
            }

            if (rows.size() > rowLimit) {
                throw new IllegalStateException(
                        "Количество добавленных строк превышает лимит"
                );
            }

            this.rowLimit = rowLimit;
            return this;
        }

        /**
         * Добавляет строку в таблицу.
         */
        public Builder addRow(Object... values) {
            if (values == null || values.length == 0) {
                throw new IllegalArgumentException(
                        "Строка таблицы не может быть пустой"
                );
            }

            if (rows.size() >= rowLimit) {
                throw new IllegalStateException(
                        "Достигнут лимит строк таблицы"
                );
            }

            // Проверяем количество столбцов
            if (!rows.isEmpty() &&
                    values.length != rows.getFirst().size()) {
                throw new IllegalArgumentException(
                        "Количество столбцов должно совпадать"
                );
            }

            List<Element> row = new ArrayList<>();

            for (Object value : values) {
                if (value == null) {
                    throw new IllegalArgumentException(
                            "Ячейка таблицы не может быть null"
                    );
                }

                if (value instanceof Element) {
                    row.add((Element) value);
                } else {
                    row.add(new Text(String.valueOf(value)));
                }
            }

            rows.add(row);
            return this;
        }

        /**
         * Создаёт новую таблицу с заданными параметрами.
         */
        public Table build() {
            if (rows.isEmpty()) {
                throw new IllegalStateException(
                        "Таблица должна содержать хотя бы одну строку"
                );
            }

            int columns = rows.getFirst().size();

            List<String> finalAlignments = new ArrayList<>();

            if (alignments.isEmpty()) {
                for (int i = 0; i < columns; i++) {
                    finalAlignments.add(ALIGN_LEFT);
                }
            } else {
                if (alignments.size() != columns) {
                    throw new IllegalStateException(
                            "Количество выравниваний должно совпадать "
                                    + "с количеством столбцов"
                    );
                }

                finalAlignments.addAll(alignments);
            }

            return new Table(rows, finalAlignments);
        }
    }
}