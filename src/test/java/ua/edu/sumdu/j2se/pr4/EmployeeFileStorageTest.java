package ua.edu.sumdu.j2se.pr4;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Модульні тести для перевірки збереження та відновлення об'єктів ієрархії з файлу.
 */
class EmployeeFileStorageTest {

    @TempDir
    Path tempDir;

    @Test
    void shouldSaveAndLoadAllFiveHierarchyTypesCorrectly() {
        Path testFile = tempDir.resolve("test_input.txt");
        EmployeeFileStorage storage = new EmployeeFileStorage();

        ArrayList<Employee> original = new ArrayList<>();
        original.add(new StandardEmployee("Базовий Працівник", "Спеціаліст", Department.MARKETING, 27, 2, 20000.0));
        original.add(new ContractEmployee("Контрактник", "Консультант", Department.IT, 32, 6, 40000.0, 6, 300.0));
        original.add(new FullTimeEmployee("Штатний Працівник", "Розробник", Department.IT, 30, 5, 50000.0, 20.0, true));
        original.add(new Manager("Керівник Відділу", "Manager", Department.IT, 38, 12, 60000.0, 10.0, true, 12, 5000.0));
        original.add(new Intern("Стажер Студент", "Intern", Department.IT, 20, 0, 12000.0, 3, 120.0, "Ментор Іван", "СумДУ"));

        storage.saveToFile(original, testFile.toString());
        ArrayList<Employee> loaded = storage.loadFromFile(testFile.toString());

        assertEquals(original.size(), loaded.size());
        for (int i = 0; i < original.size(); i++) {
            assertEquals(original.get(i).getClass(), loaded.get(i).getClass());
            assertEquals(original.get(i), loaded.get(i));
        }
    }

    @Test
    void shouldSkipCorruptedLinesWhenLoadingFile() throws IOException {
        Path corruptedFile = tempDir.resolve("corrupted.txt");
        String content = "EMPLOYEE;Іваненко Іван;Інженер;IT;28;4;35000.0\n"
                + "UNKNOWN_TYPE;Хтось;Посада;IT;25;2;10000.0\n"
                + "EMPLOYEE;Помилковий Вік;Інженер;IT;10;0;15000.0\n"
                + "INTERN;Петренко Анна;Стажер;HR;21;0;11000.0;4;100.0;Куратор;СумДУ\n";
        Files.writeString(corruptedFile, content, StandardCharsets.UTF_8);

        EmployeeFileStorage storage = new EmployeeFileStorage();
        ArrayList<Employee> loaded = storage.loadFromFile(corruptedFile.toString());

        assertEquals(2, loaded.size());
        assertInstanceOf(Employee.class, loaded.get(0));
        assertInstanceOf(Intern.class, loaded.get(1));
    }
}