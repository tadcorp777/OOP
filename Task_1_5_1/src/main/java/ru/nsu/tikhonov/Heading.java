package ru.nsu.tikhonov;

import java.util.Objects;

/**
 * Элемент Markdown-документа, представляющий заголовок.
 */
public final class Heading extends Element {

    private final int level;
    private final Element content;

    private Heading(int level, Element content) {
        this.level = level;
        this.content = content;
    }

    /**
     * Возвращает Markdown-представление заголовка.
     */
    @Override
    public String toMarkdown() {
        return "#".repeat(level) + " " + content.toMarkdown();
    }

    /**
     * Сравнивает заголовок с другим объектом.
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }

        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }

        Heading heading = (Heading) obj;

        return (level == heading.level && Objects.equals(content, heading.content));
    }

    /**
     * Возвращает хеш-код заголовка.
     */
    @Override
    public int hashCode() {
        return Objects.hash(getClass(), level, content);
    }

    /**
     * Строитель для создания экземпляров.
     */
    public static class Builder {

        private int level = 1;
        private Element content;

        /**
         * Задаёт уровень заголовка.
         */
        public Builder withLevel(int level) {
            this.level = level;
            return this;
        }

        /**
         * Задаёт содержимое заголовка.
         */
        public Builder withContent(Element content) {
            this.content = content;
            return this;
        }

        /**
         * Создаёт новый заголовок с заданными параметрами.
         */
        public Heading build() {
            if (level < 1 || level > 6) {
                throw new IllegalArgumentException(
                        "Уровень заголовка должен быть от 1 до 6"
                );
            }

            if (content == null) {
                throw new IllegalStateException(
                        "Содержимое заголовка не задано"
                );
            }

            return new Heading(level, content);
        }
    }
}