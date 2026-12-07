package ua.edu.sumdu.j2se.pr4;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Модульні тести для перевірки пошуку в колекції за різними критеріями
 * та незмінності вихідного списку.
 */
class CollectionSearchTest {

    private ArrayList<Employee> staff;

    @BeforeEach
    void setUp() {
        staff = new ArrayList<>();
        staff.add(new Employee("Базовий Працівник", "Спеціаліст", Department.MARKETING, 27, 2, 20000.0));
        staff.add(new ContractEmployee("Коваленко Леонід", "Консультант", Department.IT, 32, 6, 40000.0, 6, 300.0));
        staff.add(new FullTimeEmployee("Олейнікова Ангеліна", "Java-розробник", Department.IT, 24, 3, 50000.0, 15.0, true));
        staff.add(new Manager("Петренко Олександр", "Керівник відділу", Department.IT, 38, 12, 65000.0, 20.0, true, 10, 5000.0));
        staff.add(new Intern("Сидоренко Марія", "Стажер Java", Department.HR, 20, 0, 12000.0, 3, 120.0, "Олейнікова Ангеліна", "СумДУ"));
    }

    @Test
    void shouldSearchByFullNameCaseInsensitiveWithoutMutatingList() {
        ArrayList<Employee> snapshot = new ArrayList<>(staff);

        ArrayList<Employee> found = MainClass.searchByFullName(staff, "олейнікова");

        assertEquals(1, found.size());
        assertEquals("Олейнікова Ангеліна", found.get(0).getFullName());
        assertEquals(snapshot, staff);
    }

    @Test
    void shouldSearchByDepartmentCorrectly() {
        ArrayList<Employee> found = MainClass.searchByDepartment(staff, Department.IT);

        assertEquals(3, found.size());
        assertEquals(0, MainClass.searchByDepartment(staff, Department.FINANCE).size());
    }

    @Test
    void shouldSearchBySalaryRangeCorrectly() {
        ArrayList<Employee> found = MainClass.searchBySalaryRange(staff, 20000.0, 50000.0);

        assertEquals(3, found.size());
        assertEquals(0, MainClass.searchBySalaryRange(staff, 100000.0, 200000.0).size());
    }

    @Test
    void shouldSearchByExactClassTypeCorrectly() {
        ArrayList<Employee> managers = MainClass.searchByClassType(staff, Manager.class);
        ArrayList<Employee> interns = MainClass.searchByClassType(staff, Intern.class);

        assertEquals(1, managers.size());
        assertInstanceOf(Manager.class, managers.get(0));
        assertEquals(1, interns.size());
        assertInstanceOf(Intern.class, interns.get(0));
    }
}