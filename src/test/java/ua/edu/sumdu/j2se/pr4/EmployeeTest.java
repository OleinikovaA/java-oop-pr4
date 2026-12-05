package ua.edu.sumdu.j2se.pr4;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Модульні тести для перевірки валідації, винятків, копіювання,
 * статичного лічильника та агрегації.
 */
class EmployeeTest {

    @Test
    void shouldCreateEmployeeWithValidData() {
        int beforeCount = Employee.getCreatedEmployeesCount();
        Employee employee = new Employee("Іваненко Іван", "Розробник", Department.IT, 25, 3, 45000.0);

        assertEquals("Іваненко Іван", employee.getFullName());
        assertEquals("Розробник", employee.getPosition());
        assertEquals(Department.IT, employee.getDepartment());
        assertEquals(25, employee.getAge());
        assertEquals(3, employee.getExperienceYears());
        assertEquals(45000.0, employee.getSalary());
        assertEquals(beforeCount + 1, Employee.getCreatedEmployeesCount());
    }

    @Test
    void shouldCopyEmployeeCorrectly() {
        Employee original = new Employee("Петренко Петро", "Аналітик", Department.FINANCE, 30, 5, 38000.0);
        int beforeCopyCount = Employee.getCreatedEmployeesCount();

        Employee copy = new Employee(original);

        assertEquals(original, copy);
        assertNotSame(original, copy);
        assertEquals(beforeCopyCount + 1, Employee.getCreatedEmployeesCount());
        assertThrows(IllegalArgumentException.class, () -> new Employee(null));
    }

    @Test
    void shouldThrowExceptionWhenInvalidConstructorData() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Employee("", "Розробник", Department.IT, 25, 3, 45000.0);
        });

        assertThrows(IllegalArgumentException.class, () -> {
            new Employee("Іваненко Іван", "Розробник", null, 25, 3, 45000.0);
        });
    }

    @Test
    void shouldThrowExceptionWhenInvalidValueInSetter() {
        Employee employee = new Employee("Іваненко Іван", "Розробник", Department.IT, 25, 3, 45000.0);

        assertThrows(IllegalArgumentException.class, () -> employee.setSalary(-500.0));
        assertThrows(IllegalArgumentException.class, () -> employee.setAge(14));
        assertThrows(IllegalArgumentException.class, () -> employee.setExperienceYears(20));
        assertThrows(IllegalArgumentException.class, () -> employee.setDepartment(null));
    }

    @Test
    void shouldAggregateEmployeesInCompany() {
        Company company = new Company("TechNova");
        Employee emp1 = new Employee("Коваль Олег", "Менеджер", Department.SALES, 28, 4, 30000.0);
        Employee emp2 = new Employee("Сидоренко Анна", "HR-спеціаліст", Department.HR, 26, 2, 25000.0);

        company.addEmployee(emp1);
        company.addEmployee(emp2);

        assertEquals(2, company.getStaffSize());
        assertEquals(55000.0, company.calculateTotalSalary());
        assertThrows(IllegalArgumentException.class, () -> company.addEmployee(null));
    }
}