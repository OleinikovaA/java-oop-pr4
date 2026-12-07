package ua.edu.sumdu.j2se.pr4;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.Properties;

/**
 * Клас для взаємодії з реляційною базою даних через JDBC.
 * Зчитує параметри підключення з конфігураційного файлу та зберігає об'єкти
 * ієрархії {@link Employee} у єдину таблицю з дискримінатором типу.
 */
public class DatabaseManager {

    private static final String CREATE_TABLE_SQL =
            "CREATE TABLE IF NOT EXISTS employees ("
                    + "id SERIAL PRIMARY KEY, "
                    + "type VARCHAR(50) NOT NULL, "
                    + "full_name VARCHAR(150) NOT NULL, "
                    + "position VARCHAR(100) NOT NULL, "
                    + "department VARCHAR(50) NOT NULL, "
                    + "age INT NOT NULL, "
                    + "experience_years INT NOT NULL, "
                    + "salary DOUBLE PRECISION NOT NULL, "
                    + "annual_bonus_percent DOUBLE PRECISION, "
                    + "has_medical_insurance BOOLEAN, "
                    + "team_size INT, "
                    + "management_allowance DOUBLE PRECISION, "
                    + "contract_months INT, "
                    + "hourly_rate DOUBLE PRECISION, "
                    + "mentor_name VARCHAR(150), "
                    + "university VARCHAR(150), "
                    + "quantity INT NOT NULL DEFAULT 1"
                    + ")";

    private static final String INSERT_EMPLOYEE_SQL =
            "INSERT INTO employees ("
                    + "type, full_name, position, department, age, experience_years, salary, "
                    + "annual_bonus_percent, has_medical_insurance, team_size, management_allowance, "
                    + "contract_months, hourly_rate, mentor_name, university, quantity"
                    + ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

    private final String url;
    private final String user;
    private final String password;

    /**
     * Створює менеджер БД, завантажуючи налаштування з файлу конфігурації.
     *
     * @param configFilePath шлях до файлу .properties
     * @throws IOException              якщо файл не знайдено або не вдалося прочитати
     * @throws IllegalArgumentException якщо у файлі відсутні обов'язкові параметри
     */
    public DatabaseManager(String configFilePath) throws IOException {
        if (configFilePath == null || configFilePath.trim().isEmpty()) {
            throw new IllegalArgumentException("Шлях до конфігураційного файлу не може бути порожнім");
        }
        Properties properties = new Properties();
        try (InputStreamReader reader = new InputStreamReader(
                new FileInputStream(configFilePath), StandardCharsets.UTF_8)) {
            properties.load(reader);
        }

        this.url = properties.getProperty("db.url");
        this.user = properties.getProperty("db.user");
        this.password = properties.getProperty("db.password");

        if (this.url == null || this.url.trim().isEmpty()) {
            throw new IllegalArgumentException("У конфігураційному файлі відсутній параметр db.url");
        }
        if (this.user == null) {
            throw new IllegalArgumentException("У конфігураційному файлі відсутній параметр db.user");
        }
        if (this.password == null) {
            throw new IllegalArgumentException("У конфігураційному файлі відсутній параметр db.password");
        }
    }

    /**
     * Відкриває з'єднання з базою даних за параметрами з конфігураційного файлу.
     *
     * @return активний об'єкт {@link Connection}
     * @throws SQLException у разі помилки підключення до БД
     */
    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url.trim(), user.trim(), password);
    }

    /**
     * Створює таблицю employees у базі даних, якщо вона ще не існує.
     *
     * @throws SQLException у разі помилки виконання DDL-запиту
     */
    public void initializeTable() throws SQLException {
        try (Connection connection = getConnection();
             Statement statement = connection.createStatement()) {
            statement.execute(CREATE_TABLE_SQL);
        }
    }

    /**
     * Зберігає об'єкт ієрархії {@link Employee} у таблицю БД за допомогою {@link PreparedStatement}.
     *
     * @param emp      об'єкт працівника конкретного класу ієрархії
     * @param quantity кількість штатних одиниць
     * @throws SQLException у разі помилки підключення або виконання INSERT
     */
    public void saveEmployee(Employee emp, int quantity) throws SQLException {
        if (emp == null) {
            throw new IllegalArgumentException("Об'єкт працівника не може бути null");
        }

        try (Connection connection = getConnection();
             PreparedStatement ps = connection.prepareStatement(INSERT_EMPLOYEE_SQL)) {

            String typeDiscriminator = resolveTypeDiscriminator(emp);

            ps.setString(1, typeDiscriminator);
            ps.setString(2, emp.getFullName());
            ps.setString(3, emp.getPosition());
            ps.setString(4, emp.getDepartment().name());
            ps.setInt(5, emp.getAge());
            ps.setInt(6, emp.getExperienceYears());
            ps.setDouble(7, emp.getSalary());

            // Поля FullTimeEmployee та Manager
            if (emp instanceof FullTimeEmployee) {
                FullTimeEmployee ft = (FullTimeEmployee) emp;
                ps.setDouble(8, ft.getAnnualBonusPercent());
                ps.setBoolean(9, ft.isHasMedicalInsurance());
            } else {
                ps.setNull(8, Types.DOUBLE);
                ps.setNull(9, Types.BOOLEAN);
            }

            // Поля Manager
            if (emp instanceof Manager) {
                Manager manager = (Manager) emp;
                ps.setInt(10, manager.getTeamSize());
                ps.setDouble(11, manager.getManagementAllowance());
            } else {
                ps.setNull(10, Types.INTEGER);
                ps.setNull(11, Types.DOUBLE);
            }

            // Поля ContractEmployee та Intern
            if (emp instanceof ContractEmployee) {
                ContractEmployee contract = (ContractEmployee) emp;
                ps.setInt(12, contract.getContractMonths());
                ps.setDouble(13, contract.getHourlyRate());
            } else {
                ps.setNull(12, Types.INTEGER);
                ps.setNull(13, Types.DOUBLE);
            }

            // Поля Intern
            if (emp instanceof Intern) {
                Intern intern = (Intern) emp;
                ps.setString(14, intern.getMentorName());
                ps.setString(15, intern.getUniversity());
            } else {
                ps.setNull(14, Types.VARCHAR);
                ps.setNull(15, Types.VARCHAR);
            }

            ps.setInt(16, quantity);

            int affectedRows = ps.executeUpdate();
            if (affectedRows > 0) {
                System.out.println("[JDBC] Об'єкт типу " + typeDiscriminator
                        + " ('" + emp.getFullName() + "') успішно збережено в БД.");
            }
        }
    }

    /**
     * Визначає значення дискримінатора type за конкретним класом об'єкта.
     *
     * @param emp об'єкт працівника
     * @return назва типу для збереження в колонку type
     */
    private String resolveTypeDiscriminator(Employee emp) {
        if (emp instanceof Manager) {
            return "Manager";
        }
        if (emp instanceof FullTimeEmployee) {
            return "FullTimeEmployee";
        }
        if (emp instanceof Intern) {
            return "Intern";
        }
        if (emp instanceof ContractEmployee) {
            return "ContractEmployee";
        }
        return "Employee";
    }
}