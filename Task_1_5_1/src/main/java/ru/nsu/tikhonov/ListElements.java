package ru.nsu.tikhonov;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Элемент Markdown-документа, представляющий список.
 */
public final class ListElements extends Element {

    private final List<Element> elements;
    private final boolean order;

    private ListElements(List<Element> elements, boolean ordered) {
        this.elements = new ArrayList<>(elements);
        this.order = ordered;
    }

    /**
     * Возвращает Markdown-представление списка.
     */
    @Override
    public String toMarkdown() {
        StringBuilder result = new StringBuilder();

        for (int i = 0; i < elements.size(); i++) {

            if (order) {
                result.append(i + 1).append(". ");
            } else {
                result.append("- ");
            }

            result.append(elements.get(i).toMarkdown());

            if (i < elements.size() - 1) {
                result.append("\n");
            }
        }

        return result.toString();
    }

    /**
     * Сравнивает список с другим объектом.
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }

        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }

        ListElements list = (ListElements) obj;

        return order == list.order && Objects.equals(elements, list.elements);
    }

    /**
     * Возвращает хеш-код списка.
     */
    @Override
    public int hashCode() {
        return Objects.hash(elements, order);
    }

    /**
     * Строитель для создания экземпляров.
     */
    public static class Builder {

        private final List<Element> elements = new ArrayList<>();
        private boolean ordered = false;

        /**
         * Добавляет элемент в список.
         */
        public Builder addElement(Element element) {
            if (element == null) {
                throw new IllegalArgumentException(
                        "Элемент списка не может быть null"
                );
            }

            elements.add(element);
            return this;
        }

        /**
         * Задаёт тип списка: упорядоченный или неупорядоченный.
         */
        public Builder withOrdered(boolean ordered) {
            this.ordered = ordered;
            return this;
        }

        /**
         * Создаёт новый список с заданными параметрами.
         */
        public ListElements build() {
            if (elements.isEmpty()) {
                throw new IllegalStateException(
                        "Список не может быть пустым"
                );
            }

            return new ListElements(elements, ordered);
        }
    }
}