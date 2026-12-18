
package ru.nsu.tikhonov;

import java.util.Objects;

/**
 * Элемент Markdown-документа, представляющий изображение.
 */
public final class Image extends Element {

    private final String description;
    private final String url;

    private Image(String description, String url) {
        this.description = description;
        this.url = url;
    }

    /**
     * Возвращает Markdown-представление изображения.
     */
    @Override
    public String toMarkdown() {
        return "![" + description + "](" + url + ")";
    }

    /**
     * Сравнивает изображение с другим объекто.
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }

        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }

        Image image = (Image) obj;

        return Objects.equals(description, image.description) &&
                Objects.equals(url, image.url);
    }

    /**
     * Возвращает хеш-код изображения.
     */
    @Override
    public int hashCode() {
        return Objects.hash(getClass(), description, url);
    }

    /**
     * Строитель для создания экземпляров изображений.
     */
    public static class Builder {

        private String description = "";
        private String url;

        /**
         * Задаёт описание изображения.
         */
        public Builder withDescription(String description) {
            this.description = description;
            return this;
        }

        /**
         * Задаёт адрес изображения.
         */
        public Builder withUrl(String url) {
            this.url = url;
            return this;
        }

        /**
         * Сохраняет старое название метода для совместимости.
         */
        public Builder withurl(String url) {
            return withUrl(url);
        }

        /**
         * Создаёт новое изображение с заданными параметрами.
         */
        public Image build() {
            if (description == null) {
                throw new IllegalStateException(
                        "Описание изображения не может быть null"
                );
            }

            if (url == null || url.isBlank()) {
                throw new IllegalStateException(
                        "Адрес изображения не задан"
                );
            }

            return new Image(description, url);
        }
    }
}
