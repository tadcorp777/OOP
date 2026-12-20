package ru.nsu.tikhonov;

import java.util.Objects;

/**
 * Элемент Markdown-документа, представляющий ссылку.
 */
public final class Link extends Element {

    private final Element text;
    private final String url;

    private Link(Element text, String url) {
        this.text = text;
        this.url = url;
    }

    /**
     * Возвращает Markdown-представление ссылки.
     */
    @Override
    public String toMarkdown() {
        return "[" + text.toMarkdown() + "](" + url + ")";
    }

    /**
     * Сравнивает ссылку с другим объектом.
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }

        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }

        Link link = (Link) obj;

        return Objects.equals(text, link.text) && Objects.equals(url, link.url);
    }

    /**
     * Возвращает хеш-код ссылки.
     */
    @Override
    public int hashCode() {
        return Objects.hash(getClass(), text, url);
    }

    /**
     * Строитель для создания экземпляров.
     */
    public static class Builder {
        private Element text;
        private String url;

        /**
         * Задаёт текст ссылки.
         */
        public Builder withText(Element text) {
            this.text = text;
            return this;
        }

        /**
         * Задаёт адрес ссылки.
         */
        public Builder withurl(String url) {
            this.url = url;
            return this;
        }

        /**
         * Создаёт новую ссылку с заданными параметрами.
         */
        public Link build() {
            if (text == null) {
                throw new IllegalStateException(
                        "текст ссылки не задан"
                );
            }

            if (url == null || url.isBlank()) {
                throw new IllegalStateException(
                        "Адрес ссылки не задан"
                );
            }

            return new Link(text, url);
        }
    }
}