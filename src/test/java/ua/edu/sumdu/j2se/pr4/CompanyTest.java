package ua.edu.sumdu.j2se.pr4;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import ua.edu.sumdu.j2se.pr4.exception.InvalidFieldValueException;
import ua.edu.sumdu.j2se.pr4.exception.ObjectNotFoundException;

import java.nio.file.Path;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Модульні тести для класу-контейнера {@link Company}, агрегації з кількістю,
 * методів пошуку та збереження компанії у файл.
 */
class CompanyTest {

    private Company company;

    @BeforeEach
    void setUp() {
        company = new Company("SumDU Tech Solutions", "Software Engineering", "Суми");
        company.addNewEmployee(new StandardEmployee("Базовий Працівник", "Спеціаліст", Department.MARKETING, 27, 2, 20000.0), 2);
        company.addNewEmployee(new ContractEmployee("Коваленко Леонід", "Консультант", Department.IT, 32, 6, 40000.0, 6, 300.0), 1);
        company.addNewEmployee(new FullTimeEmployee("Олейнікова Ангеліна", "Java-розробник", Department.IT, 24, 3, 50000.0, 15.0, true), 1);
        company.addNewEmployee(new Manager("Петренко Олександр", "Керівник відділу", Department.IT, 38, 12, 65000.0, 20.0, true, 10, 5000.0), 1);
        company.addNewEmployee(new Intern("Сидоренко Марія", "Стажер Java", Department.HR, 20, 0, 12000.0, 3, 120.0, "Олейнікова Ангеліна", "СумДУ"), 3);
    }

    @Test
    void shouldIncrementQuantityWhenAddingDuplicateEmployee() {
        assertEquals(5, company.getUniqueRecordsCount());
        assertEquals(8, company.getTotalEmployeesCount());

        Employee duplicateIntern = new Intern("Сидоренко Марія", "Стажер Java", Department.HR,
                20, 0, 12000.0, 3, 120.0, "Олейнікова Ангеліна", "СумДУ");
        company.addNewEmployee(duplicateIntern, 2);

        assertEquals(5, company.getUniqueRecordsCount());
        assertEquals(10, company.getTotalEmployeesCount());
        assertEquals(5, company.getQuantityAt(4));
    }

    @Test
    void shouldRejectInvalidQuantityOrNullEmployee() {
        Employee emp = new StandardEmployee("Іван Іванов", "Тестувальник", Department.IT, 25, 2, 30000.0);
        assertThrows(IllegalArgumentException.class, () -> company.addNewEmployee(emp, 0));
        assertThrows(IllegalArgumentException.class, () -> company.addNewEmployee(emp, -3));
        assertThrows(IllegalArgumentException.class, () -> company.addNewEmployee(null, 1));
    }

    @Test
    void shouldSearchInCompanyWithoutMutatingCollections() {
        ArrayList<Employee> byName = company.searchByFullName("олейнікова");
        assertEquals(1, byName.size());

        ArrayList<Employee> byDept = company.searchByDepartment(Department.IT);
        assertEquals(3, byDept.size());

        ArrayList<Employee> bySalary = company.searchBySalaryRange(20000.0, 50000.0);
        assertEquals(3, bySalary.size());

        ArrayList<Employee> managers = company.searchByClassType(Manager.class);
        assertEquals(1, managers.size());
        assertEquals(5, company.getUniqueRecordsCount());
    }

    @Test
    void shouldSaveAndLoadCompanyWithQuantitiesFromFile(@TempDir Path tempDir) {
        Path file = tempDir.resolve("company_input.txt");
        EmployeeFileStorage storage = new EmployeeFileStorage();

        storage.saveCompanyToFile(company, file.toString());
        Company loaded = storage.loadCompanyFromFile(file.toString());

        assertEquals(company, loaded);
        assertEquals(company.getUniqueRecordsCount(), loaded.getUniqueRecordsCount());
        assertEquals(company.getTotalEmployeesCount(), loaded.getTotalEmployeesCount());
        assertEquals(company.calculateTotalAnnualBudget(), loaded.calculateTotalAnnualBudget(), 0.01);
    }

    @Test
    void shouldSortEmployeesUsingComparableForEmptySingleAndMultipleElements() {
        Company emptyCompany = new Company("EmptyCorp", "IT", "Суми");
        assertTrue(emptyCompany.getSortedEmployees().isEmpty());

        emptyCompany.addNewEmployee(new Manager("Яковенко Олег", "Керівник", Department.IT, 40, 15, 70000.0, 20.0, true, 8, 4000.0), 1);
        assertEquals(1, emptyCompany.getSortedEmployees().size());

        ArrayList<Employee> sorted = company.getSortedEmployees();
        assertEquals(5, sorted.size());
        assertEquals("Базовий Працівник", sorted.get(0).getFullName());
        assertEquals("Коваленко Леонід", sorted.get(1).getFullName());
        assertEquals("Олейнікова Ангеліна", sorted.get(2).getFullName());
        assertEquals("Петренко Олександр", sorted.get(3).getFullName());
        assertEquals("Сидоренко Марія", sorted.get(4).getFullName());
    }

    @Test
    void shouldSortEmployeesByMultipleAnonymousComparatorsWithoutMutatingCompany() {
        ArrayList<Employee> bySalary = company.getSortedBySalaryAsc();
        assertEquals("Сидоренко Марія", bySalary.get(0).getFullName());
        assertEquals("Петренко Олександр", bySalary.get(4).getFullName());

        ArrayList<Employee> byAge = company.getSortedByAgeAsc();
        assertEquals("Сидоренко Марія", byAge.get(0).getFullName());
        assertEquals("Петренко Олександр", byAge.get(4).getFullName());

        ArrayList<Employee> byExpDesc = company.getSortedByExperienceDesc();
        assertEquals("Петренко Олександр", byExpDesc.get(0).getFullName());
        assertEquals("Сидоренко Марія", byExpDesc.get(4).getFullName());

        assertEquals("Базовий Працівник", company.getEmployees().get(0).getFullName());
    }

    @Test
    void shouldHandleEdgeCasesForLambdaComparators() {
        Company edgeCompany = new Company("EdgeCorp", "IT", "Суми");
        assertTrue(edgeCompany.getSortedBySalaryAsc().isEmpty());
        assertTrue(edgeCompany.getSortedByAgeAsc().isEmpty());
        assertTrue(edgeCompany.getSortedByExperienceDesc().isEmpty());

        Employee empB = new StandardEmployee("Бондаренко Ірина", "Аналітик", Department.IT, 30, 5, 45000.0);
        Employee empA = new StandardEmployee("Авраменко Дмитро", "Розробник", Department.IT, 30, 5, 45000.0);

        edgeCompany.addNewEmployee(empB, 1);
        assertEquals(1, edgeCompany.getSortedBySalaryAsc().size());

        edgeCompany.addNewEmployee(empA, 1);
        ArrayList<Employee> equalFieldsSorted = edgeCompany.getSortedBySalaryAsc();
        assertEquals(2, equalFieldsSorted.size());
        assertEquals("Авраменко Дмитро", equalFieldsSorted.get(0).getFullName());
        assertEquals("Бондаренко Ірина", equalFieldsSorted.get(1).getFullName());
    }

    @Test
    void shouldFindEmployeeByUuidAndHandleInvalidUuid() {
        Employee target = company.getEmployees().get(0);
        assertTrue(target instanceof Identifiable);
        assertNotNull(target.getUuid());

        Employee found = company.searchByUuid(target.getUuid().toString());
        assertSame(target, found);

        assertNull(company.searchByUuid("00000000-0000-0000-0000-000000000000"));
        assertThrows(IllegalArgumentException.class, () -> company.searchByUuid("not-a-valid-uuid"));
    }

    @Test
    void shouldUpdateAndDeleteEmployeesCorrectlyAndThrowCustomExceptions() {
        Employee existing = company.getEmployees().get(0);
        Employee updated = company.copyEmployee(existing);
        updated.setSalary(99000.0);
        updated.setPosition("Головний архітектор");

        assertTrue(company.update(existing, updated));
        assertEquals(99000.0, company.getEmployees().get(0).getSalary());
        assertEquals("Головний архітектор", company.getEmployees().get(0).getPosition());

        Employee nonExistent = new StandardEmployee("Невідомий Тест", "Інженер", Department.IT, 25, 1, 20000.0);
        assertThrows(ObjectNotFoundException.class, () -> company.update(nonExistent, updated));
        assertThrows(InvalidFieldValueException.class, () -> company.update(null, updated));
        assertThrows(InvalidFieldValueException.class, () -> company.update(updated, null));

        int initialUnique = company.getUniqueRecordsCount();
        assertTrue(company.delete(updated));
        assertEquals(initialUnique - 1, company.getUniqueRecordsCount());
        assertThrows(ObjectNotFoundException.class, () -> company.delete(nonExistent));
        assertThrows(InvalidFieldValueException.class, () -> company.delete(null));

        Company emptyCompany = new Company("EmptyCorp", "IT", "Суми");
        assertThrows(ObjectNotFoundException.class, () -> emptyCompany.update(nonExistent, updated));
        assertThrows(ObjectNotFoundException.class, () -> emptyCompany.delete(nonExistent));
    }
}