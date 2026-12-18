package ru.nsu.tikhonov;

import java.util.Objects;

/**
 * Элемент Markdown-документа, представляющий блок кода.
 */
public final class CodeBlock extends Element {

    private final String content;
    private final String lang;

    private CodeBlock(String content, String lang) {
        this.content = content;
        this.lang = lang;
    }

    /**
     * Возвращает Markdown-представление блока кода.
     */
    @Override
    public String toMarkdown() {
        return "```" + lang + "\n" +
                content + "\n" +
                "```";
    }

    /**
     * Сравнивает блок кода с другим объектом.
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }

        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }

        CodeBlock codeBlock = (CodeBlock) obj;

        return Objects.equals(content, codeBlock.content)
                && Objects.equals(lang, codeBlock.lang);
    }

    /**
     * Возвращает хеш-код блока кода.
     */
    @Override
    public int hashCode() {
        return Objects.hash(getClass(), content, lang);
    }

    /**
     * Строитель для создания экземпляров.
     */
    public static class Builder {

        private String content;
        private String lang = "";

        /**
         * Задаёт содержимое блока кода.
         */
        public Builder withContent(String content) {
            this.content = content;
            return this;
        }

        /**
         * Задаёт язык программирования для блока кода.
         */
        public Builder withLanguage(String lang) {
            this.lang = lang;
            return this;
        }

        /**
         * Создаёт новый блок кода с заданными параметрами.
         */
        public CodeBlock build() {
            if (content == null) {
                throw new IllegalStateException(
                        "Содержимое блока кода не задано"
                );
            }

            if (lang == null) {
                throw new IllegalStateException(
                        "Язык программирования не может быть null"
                );
            }

            if (lang.equals("Haskell") || lang.equals("Prolog")) {
                throw new IllegalStateException(
                        "Данный язык программирования предосудителен"
                );
            }

            return new CodeBlock(content, lang);
        }
    }
}