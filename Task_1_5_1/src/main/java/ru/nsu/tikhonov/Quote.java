package ru.nsu.tikhonov;

import java.util.Objects;

/**
 * Элемент Markdown-документа, представляющий цитату.
 */
public final class Quote extends Element {

    private final Element content;

    private Quote(Element content) {
        this.content = content;
    }

    /**
     * Возвращает Markdown-представление цитаты.
     */
    @Override
    public String toMarkdown() {
        return "> " + content.toMarkdown().replace("\n", "\n> ");
    }

    /**
     * Сравнивает цитату с другим объектом.
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }

        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }

        Quote quote = (Quote) obj;

        return Objects.equals(content, quote.content);
    }

    /**
     * Возвращает хеш-код цитаты.
     */
    @Override
    public int hashCode() {
        return Objects.hash(getClass(), content);
    }

    /**
     * Строитель для создания экземпляров.
     */
    public static class Builder {

        private Element content;

        /**
         * Задаёт содержимое цитаты.
         */
        public Builder withContent(Element content) {
            this.content = content;
            return this;
        }

        /**
         * Создаёт новую цитату с заданным содержимым.
         */
        public Quote build() {
            if (content == null) {
                throw new IllegalStateException(
                        "Содержимое цитаты не задано"
                );
            }

            return new Quote(content);
        }
    }
}