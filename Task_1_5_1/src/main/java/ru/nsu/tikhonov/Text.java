package ru.nsu.tikhonov;

import java.util.Objects;

/**
 * Элемент Markdown-документа, представляющий текстовый фрагмент.
 */
public class Text extends Element {

    protected final String value;

    public Text(String value) {
        this.value = value;
    }

    /**
     * Возвращает Markdown-представление текста.
     */
    @Override
    public String toMarkdown() {
        return value;
    }

    /**
     * Сравнивает текст с другим объектом.
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }

        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }

        Text text = (Text) obj;
        return Objects.equals(value, text.value);
    }

    /**
     * Возвращает хеш-код текста.
     */
    @Override
    public int hashCode() {
        return Objects.hash(getClass(), value);
    }

    /**
     * Текстовый фрагмент, выделенный жирным.
     */
    public static class Bold extends Text {

        public Bold(String value) {
            super(value);
        }

        /**
         * Возвращает Markdown-представление жирного текста.
         */
        @Override
        public String toMarkdown() {
            return "**" + value + "**";
        }
    }

    /**
     * Текстовый фрагмент, выделенный курсивом.
     */
    public static class Italic extends Text {

        public Italic(String value) {
            super(value);
        }

        /**
         * Возвращает Markdown-представление курсивного текста.
         */
        @Override
        public String toMarkdown() {
            return "*" + value + "*";
        }
    }

    /**
     * Текстовый фрагмент, выделенный зачёркиванием.
     */
    public static class Strikethrough extends Text {

        public Strikethrough(String value) {
            super(value);
        }

        /**
         * Возвращает Markdown-представление зачёркнутого текста.
         */
        @Override
        public String toMarkdown() {
            return "~~" + value + "~~";
        }
    }

    /**
     * Текстовый фрагмент, оформленный как код.
     */
    public static class Code extends Text {

        public Code(String value) {
            super(value);
        }

        /**
         * Возвращает Markdown-представление кода.
         */
        @Override
        public String toMarkdown() {
            return "`" + value + "`";
        }
    }
}