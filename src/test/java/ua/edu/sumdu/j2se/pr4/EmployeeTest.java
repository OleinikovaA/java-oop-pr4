package ua.edu.sumdu.j2se.pr4;

import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Модульні тести для перевірки базового класу Employee,
 * його нащадків (ContractEmployee, FullTimeEmployee) та поліморфізму.
 */
class EmployeeTest {

    @Test
    void shouldCreateEmployeeWithValidData() {
        Employee employee = new Employee("Іваненко Іван", "Розробник", Department.IT, 25, 3, 45000.0);

        assertEquals("Іваненко Іван", employee.getFullName());
        assertEquals("Розробник", employee.getPosition());
        assertEquals(Department.IT, employee.getDepartment());
        assertEquals(540000.0, employee.calculateAnnualIncome());
    }

    @Test
    void shouldThrowExceptionWhenInvalidConstructorData() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Employee("", "Розробник", Department.IT, 25, 3, 45000.0);
        });

        assertThrows(IllegalArgumentException.class, () -> {
            new ContractEmployee("Петренко Петро", "Аналітик", Department.FINANCE, 30, 5, 30000.0, 0, 250.0);
        });

        assertThrows(IllegalArgumentException.class, () -> {
            new FullTimeEmployee("Сидоренко Анна", "HR", Department.HR, 28, 4, 25000.0, 150.0, true);
        });
    }

    @Test
    void shouldThrowExceptionWhenInvalidValueInSetter() {
        Employee employee = new Employee("Іваненко Іван", "Розробник", Department.IT, 25, 3, 45000.0);

        assertThrows(IllegalArgumentException.class, () -> employee.setSalary(-500.0));
        assertThrows(IllegalArgumentException.class, () -> employee.setAge(14));
        assertThrows(IllegalArgumentException.class, () -> employee.setDepartment(null));
    }

    @Test
    void shouldDemonstratePolymorphismInArrayList() {
        ArrayList<Employee> staff = new ArrayList<>();
        staff.add(new Employee("Базовий Працівник", "Спеціаліст", Department.MARKETING, 27, 2, 20000.0));
        staff.add(new ContractEmployee("Контрактник", "Консультант", Department.IT, 32, 6, 40000.0, 6, 300.0));
        staff.add(new FullTimeEmployee("Штатний Працівник", "Тімлід", Department.IT, 35, 10, 50000.0, 20.0, true));

        assertEquals(240000.0, staff.get(0).calculateAnnualIncome());
        assertEquals(240000.0, staff.get(1).calculateAnnualIncome());
        assertEquals(720000.0, staff.get(2).calculateAnnualIncome());
        assertTrue(staff.get(1).toString().startsWith("ContractEmployee{"));
        assertTrue(staff.get(2).toString().startsWith("FullTimeEmployee{"));
    }
}