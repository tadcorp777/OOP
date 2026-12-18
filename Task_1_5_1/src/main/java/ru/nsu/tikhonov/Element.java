package ru.nsu.tikhonov;

/**
 * Базовый абстрактный класс.
 */
public abstract class Element {

    /**
     * Преобразует элемент в строковое представление Markdown.
     */
    public abstract String toMarkdown();

    /**
     * Сравнивает текущий элемент с указанным объектом.
     */
    @Override
    public abstract boolean equals(Object obj);

    /**
     * Возвращает хеш-код элемента.
     */
    @Override
    public abstract int hashCode();

    /**
     * Возвращает строковое представление элемента.
     */
    @Override
    public final String toString() {
        return toMarkdown();
    }
}