package ua.edu.sumdu.j2se.pr4;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Модульні тести для {@link DatabaseManager}: зчитування конфігурації та INSERT усіх типів ієрархії.
 */
class DatabaseManagerTest {

    @TempDir
    Path tempDir;

    @Test
    void shouldLoadConfigAndInsertAllFiveHierarchyTypes() throws Exception {
        Path configFile = tempDir.resolve("test_db.properties");
        String props = "db.url=jdbc:h2:mem:test_employees;MODE=PostgreSQL;DB_CLOSE_DELAY=-1\n"
                + "db.user=sa\n"
                + "db.password=\n";
        Files.writeString(configFile, props, StandardCharsets.UTF_8);

        DatabaseManager dbManager = new DatabaseManager(configFile.toString());
        dbManager.initializeTable();

        dbManager.saveEmployee(new Employee("Базовий Працівник", "Спеціаліст", Department.MARKETING, 27, 2, 20000.0), 1);
        dbManager.saveEmployee(new ContractEmployee("Коваленко Леонід", "Консультант", Department.IT, 32, 6, 40000.0, 6, 300.0), 1);
        dbManager.saveEmployee(new FullTimeEmployee("Олейнікова Ангеліна", "Java-розробник", Department.IT, 24, 3, 50000.0, 15.0, true), 1);
        dbManager.saveEmployee(new Manager("Петренко Олександр", "Керівник відділу", Department.IT, 38, 12, 65000.0, 20.0, true, 10, 5000.0), 1);
        dbManager.saveEmployee(new Intern("Сидоренко Марія", "Стажер Java", Department.HR, 20, 0, 12000.0, 3, 120.0, "Олейнікова Ангеліна", "СумДУ"), 2);

        try (Connection conn = dbManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM employees")) {
            assertTrue(rs.next());
            assertEquals(5, rs.getInt(1));
        }

        try (Connection conn = dbManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT type, full_name, team_size, university, quantity FROM employees ORDER BY id")) {
            assertTrue(rs.next());
            assertEquals("Employee", rs.getString("type"));

            assertTrue(rs.next());
            assertEquals("ContractEmployee", rs.getString("type"));

            assertTrue(rs.next());
            assertEquals("FullTimeEmployee", rs.getString("type"));

            assertTrue(rs.next());
            assertEquals("Manager", rs.getString("type"));
            assertEquals(10, rs.getInt("team_size"));

            assertTrue(rs.next());
            assertEquals("Intern", rs.getString("type"));
            assertEquals("СумДУ", rs.getString("university"));
            assertEquals(2, rs.getInt("quantity"));
        }
    }
}