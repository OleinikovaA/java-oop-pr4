package ua.edu.sumdu.j2se.pr4;

import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Модульні тести для перевірки 5-класової ієрархії працівників,
 * валідації параметрів та поліморфної поведінки.
 */
class EmployeeTest {

    @Test
    void shouldCreateEmployeeWithValidData() {
        Employee employee = new StandardEmployee("Іваненко Іван", "Розробник", Department.IT, 25, 3, 45000.0);

        assertEquals("Іваненко Іван", employee.getFullName());
        assertEquals("Розробник", employee.getPosition());
        assertEquals(Department.IT, employee.getDepartment());
        assertEquals(540000.0, employee.calculateAnnualIncome());
    }

    @Test
    void shouldThrowExceptionWhenInvalidConstructorData() {
        assertThrows(IllegalArgumentException.class, () -> {
            new StandardEmployee("", "Розробник", Department.IT, 25, 3, 45000.0);
        });

        assertThrows(IllegalArgumentException.class, () -> {
            new ContractEmployee("Петренко Петро", "Аналітик", Department.FINANCE, 30, 5, 30000.0, 0, 250.0);
        });

        assertThrows(IllegalArgumentException.class, () -> {
            new FullTimeEmployee("Сидоренко Анна", "HR", Department.HR, 28, 4, 25000.0, 150.0, true);
        });

        assertThrows(IllegalArgumentException.class, () -> {
            new Manager("Коваль Олег", "Head of IT", Department.IT, 38, 12, 70000.0, 15.0, true, 0, 5000.0);
        });

        assertThrows(IllegalArgumentException.class, () -> {
            new Intern("Бойко Марія", "Java Intern", Department.IT, 20, 0, 10000.0, 3, 100.0, "", "СумДУ");
        });
    }

    @Test
    void shouldThrowExceptionWhenInvalidValueInSetter() {
        Employee employee = new StandardEmployee("Іваненко Іван", "Розробник", Department.IT, 25, 3, 45000.0);

        assertThrows(IllegalArgumentException.class, () -> employee.setSalary(-500.0));
        assertThrows(IllegalArgumentException.class, () -> employee.setAge(14));
        assertThrows(IllegalArgumentException.class, () -> employee.setDepartment(null));
    }

    @Test
    void shouldDemonstratePolymorphismAcrossAllFiveHierarchyClasses() {
        ArrayList<Employee> staff = new ArrayList<>();
        staff.add(new StandardEmployee("Базовий Працівник", "Спеціаліст", Department.MARKETING, 27, 2, 20000.0));
        staff.add(new ContractEmployee("Контрактник", "Консультант", Department.IT, 32, 6, 40000.0, 6, 300.0));
        staff.add(new FullTimeEmployee("Штатний Працівник", "Розробник", Department.IT, 30, 5, 50000.0, 20.0, true));
        staff.add(new Manager("Керівник Відділу", "Engineering Manager", Department.IT, 38, 12, 60000.0, 10.0, true, 12, 5000.0));
        staff.add(new Intern("Стажер Студент", "Junior Java Intern", Department.IT, 20, 0, 12000.0, 3, 120.0, "Штатний Працівник", "СумДУ"));

        assertEquals(240000.0, staff.get(0).calculateAnnualIncome());
        assertEquals(240000.0, staff.get(1).calculateAnnualIncome());
        assertEquals(720000.0, staff.get(2).calculateAnnualIncome());
        assertEquals(852000.0, staff.get(3).calculateAnnualIncome());
        assertEquals(36000.0, staff.get(4).calculateAnnualIncome());

        assertTrue(staff.get(3).toString().startsWith("Manager{"));
        assertTrue(staff.get(4).toString().startsWith("Intern{"));
    }
}