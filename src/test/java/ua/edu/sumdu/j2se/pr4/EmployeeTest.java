package ua.edu.sumdu.j2se.pr4;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Модульні тести для перевірки валідації та винятків у класі Employee.
 */
class EmployeeTest {

    @Test
    void shouldCreateEmployeeWithValidData() {
        Employee employee = new Employee("Іваненко Іван", "Розробник", "IT", 25, 3, 45000.0);
        assertEquals("Іваненко Іван", employee.getFullName());
        assertEquals("Розробник", employee.getPosition());
        assertEquals("IT", employee.getDepartment());
        assertEquals(25, employee.getAge());
        assertEquals(3, employee.getExperienceYears());
        assertEquals(45000.0, employee.getSalary());
    }

    @Test
    void shouldThrowExceptionWhenInvalidConstructorData() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Employee("", "Розробник", "IT", 25, 3, 45000.0);
        });

        assertThrows(IllegalArgumentException.class, () -> {
            new Employee("Іваненко Іван", null, "IT", 12, 0, -1000.0);
        });
    }

    @Test
    void shouldThrowExceptionWhenInvalidValueInSetter() {
        Employee employee = new Employee("Іваненко Іван", "Розробник", "IT", 25, 3, 45000.0);

        assertThrows(IllegalArgumentException.class, () -> employee.setSalary(-500.0));
        assertThrows(IllegalArgumentException.class, () -> employee.setAge(14));
        assertThrows(IllegalArgumentException.class, () -> employee.setExperienceYears(20));
        assertThrows(IllegalArgumentException.class, () -> employee.setDepartment("   "));
    }
}