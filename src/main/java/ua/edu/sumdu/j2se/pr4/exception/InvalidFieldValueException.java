package ua.edu.sumdu.j2se.pr4.exception;

/**
 * Власний виняток, що виникає при передачі некоректного значення поля
 * під час створення або редагування об'єктів предметної області.
 */
public class InvalidFieldValueException extends IllegalArgumentException {

    /**
     * Створює виняток із детальним повідомленням про порушення валідації поля.
     *
     * @param message опис помилки валідації
     */
    public InvalidFieldValueException(String message) {
        super(message);
    }

    /**
     * Створює виняток із детальним повідомленням та першопричиною.
     *
     * @param message опис помилки валідації
     * @param cause   першопричина винятку
     */
    public InvalidFieldValueException(String message, Throwable cause) {
        super(message, cause);
    }
}