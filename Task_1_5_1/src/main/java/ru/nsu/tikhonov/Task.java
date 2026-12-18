package ru.nsu.tikhonov;

import java.util.Objects;

/**
 * Элемент Markdown-документа, представляющий задачу.
 */
public final class Task extends Element {

    private final Element content;
    private final boolean completed;

    private Task(Element content, boolean completed) {
        this.content = content;
        this.completed = completed;
    }

    /**
     * Возвращает Markdown-представление задачи.
     */
    @Override
    public String toMarkdown() {
        String check;
        if (completed) {
            check = "[x]";
        } else {
            check = "[ ]";
        }

        return "- " + check + " " + content.toMarkdown();
    }

    /**
     * Сравнивает задачу с другим объектом.
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }

        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }

        Task task = (Task) obj;

        return completed == task.completed && Objects.equals(content, task.content);
    }

    /**
     * Возвращает хеш-код задачи.
     */
    @Override
    public int hashCode() {
        return Objects.hash(getClass(), content, completed);
    }

    /**
     * Строитель для создания экземпляров.
     */
    public static class Builder {

        private Element content;
        private boolean completed = false;

        /**
         * Задаёт текст задачи.
         */
        public Builder withContent(Element content) {
            this.content = content;
            return this;
        }

        /**
         * Задаёт статус выполнения задачи.
         */
        public Builder withCompleted(boolean completed) {
            this.completed = completed;
            return this;
        }

        /**
         * Создаёт новую задачу с заданными параметрами.
         */
        public Task build() {
            if (content == null) {
                throw new IllegalStateException(
                        "Текст задачи не задан"
                );
            }

            return new Task(content, completed);
        }
    }
}