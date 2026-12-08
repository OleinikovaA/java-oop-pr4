package ua.edu.sumdu.j2se.pr4.exception;

/**
 * Власний виняток, що виникає при спробі виконати операцію (оновлення, видалення або пошук)
 * над об'єктом, який відсутній у колекції компанії.
 */
public class ObjectNotFoundException extends RuntimeException {

    /**
     * Створює виняток із повідомленням про відсутність об'єкта в колекції.
     *
     * @param message опис помилки пошуку/операції
     */
    public ObjectNotFoundException(String message) {
        super(message);
    }
}