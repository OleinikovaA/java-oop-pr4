package ua.edu.sumdu.j2se.pr4;

import org.junit.jupiter.api.Test;
import ua.edu.sumdu.j2se.pr4.exception.InvalidFieldValueException;
import ua.edu.sumdu.j2se.pr4.exception.ObjectNotFoundException;

import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Модульні тести для перевірки кидання власних винятків
 * {@link InvalidFieldValueException} та {@link ObjectNotFoundException}.
 */
class CustomExceptionsTest {

    @Test
    void shouldThrowInvalidFieldValueExceptionWhenCreatingEmployeeWithInvalidData() {
        assertThrows(InvalidFieldValueException.class, () ->
                new StandardEmployee("", "Інженер", Department.IT, 25, 2, 30000.0)
        );
        assertThrows(InvalidFieldValueException.class, () ->
                new StandardEmployee("Іваненко Іван", "Інженер", Department.IT, 12, 0, 30000.0)
        );
        assertThrows(InvalidFieldValueException.class, () ->
                new StandardEmployee("Іваненко Іван", "Інженер", Department.IT, 25, 2, -5000.0)
        );
    }

    @Test
    void shouldThrowObjectNotFoundExceptionWhenDeletingNonExistingEmployee() {
        Company company = new Company("SumDU Tech", "IT", "Суми");
        Employee missing = new StandardEmployee("Петренко Петро", "Розробник", Department.IT, 30, 5, 45000.0);

        assertThrows(ObjectNotFoundException.class, () -> company.delete(missing));
    }

    @Test
    void shouldThrowObjectNotFoundExceptionWhenUpdatingNonExistingEmployee() {
        Company company = new Company("SumDU Tech", "IT", "Суми");
        Employee existing = new StandardEmployee("Сидоренко Анна", "Аналітик", Department.IT, 27, 3, 40000.0);
        Employee updated = new StandardEmployee("Сидоренко Анна", "Старший аналітик", Department.IT, 27, 3, 50000.0);

        assertThrows(ObjectNotFoundException.class, () -> company.update(existing, updated));
    }
}