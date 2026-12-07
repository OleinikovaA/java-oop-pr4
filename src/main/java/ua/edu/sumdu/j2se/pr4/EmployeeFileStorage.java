package ua.edu.sumdu.j2se.pr4;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;

/**
 * Клас для збереження та завантаження об'єкта {@link Company} і колекції об'єктів
 * ієрархії {@link Employee} у текстовий файл у форматі з розділювачем ';'.
 */
public class EmployeeFileStorage {

    private static final String DELIMITER = ";";

    /**
     * Зберігає об'єкт компанії та всіх її працівників із кількістю у файл.
     *
     * @param company  об'єкт компанії
     * @param fileName шлях до файлу
     */
    public void saveCompanyToFile(Company company, String fileName) {
        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(fileName), StandardCharsets.UTF_8))) {
            writer.write("COMPANY" + DELIMITER
                    + sanitize(company.getName()) + DELIMITER
                    + sanitize(company.getIndustry()) + DELIMITER
                    + sanitize(company.getLocation()));
            writer.newLine();

            ArrayList<Employee> employees = company.getEmployees();
            ArrayList<Integer> quantities = company.getQuantities();

            for (int i = 0; i < employees.size(); i++) {
                Employee emp = employees.get(i);
                int qty = quantities.get(i).intValue();
                writer.write(serializeEmployeeWithQuantity(emp, qty));
                writer.newLine();
            }
            System.out.println("Дані компанії '" + company.getName() + "' збережено у файл '"
                    + fileName + "' (" + employees.size() + " позицій).");
        } catch (IOException e) {
            System.out.println("Помилка запису у файл '" + fileName + "': " + e.getMessage());
        }
    }

    /**
     * Зчитує об'єкт компанії та всіх її працівників із файлу.
     * Якщо файл відсутній або не містить рядка COMPANY, повертає компанію за замовчуванням.
     *
     * @param fileName шлях до вхідного файлу
     * @return відновлений об'єкт {@link Company}
     */
    public Company loadCompanyFromFile(String fileName) {
        File file = new File(fileName);
        if (!file.exists() || !file.isFile()) {
            System.out.println("Файл '" + fileName + "' не знайдено. Створено компанію за замовчуванням.");
            return new Company("SumDU Tech Solutions", "Software Engineering", "Суми");
        }

        Company company = null;
        ArrayList<Employee> pendingEmployees = new ArrayList<>();
        ArrayList<Integer> pendingQuantities = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                String trimmed = line.trim();
                if (trimmed.isEmpty() || trimmed.startsWith("#")) {
                    continue;
                }
                try {
                    if (trimmed.toUpperCase().startsWith("COMPANY" + DELIMITER)) {
                        company = deserializeCompany(trimmed);
                    } else {
                        int lastDelimiter = trimmed.lastIndexOf(DELIMITER);
                        if (lastDelimiter == -1) {
                            throw new IllegalArgumentException("Відсутній розділювач полів");
                        }
                        String employeePart = trimmed.substring(0, lastDelimiter);
                        String quantityPart = trimmed.substring(lastDelimiter + 1).trim();
                        int quantity = parseIntField(quantityPart, "кількість");
                        Employee emp = deserializeEmployee(employeePart);
                        pendingEmployees.add(emp);
                        pendingQuantities.add(Integer.valueOf(quantity));
                    }
                } catch (IllegalArgumentException e) {
                    System.out.println("Помилка у рядку #" + lineNumber + " файлу '" + fileName
                            + "': " + e.getMessage() + " (рядок пропущено)");
                }
            }
        } catch (IOException e) {
            System.out.println("Помилка читання файлу '" + fileName + "': " + e.getMessage());
        }

        if (company == null) {
            company = new Company("SumDU Tech Solutions", "Software Engineering", "Суми");
        }

        for (int i = 0; i < pendingEmployees.size(); i++) {
            try {
                company.addNewEmployee(pendingEmployees.get(i), pendingQuantities.get(i).intValue());
            } catch (IllegalArgumentException e) {
                System.out.println("Помилка додавання запису до компанії: " + e.getMessage());
            }
        }

        System.out.println("Із файлу '" + fileName + "' завантажено компанію '" + company.getName()
                + "' (унікальних позицій: " + company.getUniqueRecordsCount()
                + ", всього працівників: " + company.getTotalEmployeesCount() + ").");
        return company;
    }

    /**
     * Зберігає список працівників у зазначений файл (сумісність із ПР №9).
     *
     * @param employees колекція об'єктів ієрархії Employee
     * @param fileName  шлях до файлу для збереження
     */
    public void saveToFile(ArrayList<Employee> employees, String fileName) {
        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(fileName), StandardCharsets.UTF_8))) {
            for (int i = 0; i < employees.size(); i++) {
                Employee emp = employees.get(i);
                writer.write(serializeEmployee(emp));
                writer.newLine();
            }
            System.out.println("Дані успішно збережено у файл '" + fileName + "' (" + employees.size() + " записів).");
        } catch (IOException e) {
            System.out.println("Помилка запису у файл '" + fileName + "': " + e.getMessage());
        }
    }

    /**
     * Зчитує об'єкти ієрархії Employee із зазначеного файлу (сумісність із ПР №9).
     *
     * @param fileName шлях до вхідного файлу
     * @return список відновлених об'єктів
     */
    public ArrayList<Employee> loadFromFile(String fileName) {
        ArrayList<Employee> employees = new ArrayList<>();
        File file = new File(fileName);

        if (!file.exists() || !file.isFile()) {
            System.out.println("Файл '" + fileName + "' не знайдено. Колекцію ініціалізовано порожньою.");
            return employees;
        }

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                String trimmed = line.trim();
                if (trimmed.isEmpty() || trimmed.startsWith("#")) {
                    continue;
                }
                try {
                    Employee emp = deserializeEmployee(trimmed);
                    employees.add(emp);
                } catch (IllegalArgumentException e) {
                    System.out.println("Помилка у рядку #" + lineNumber + " файлу '" + fileName
                            + "': " + e.getMessage() + " (рядок пропущено)");
                }
            }
            System.out.println("Із файлу '" + fileName + "' завантажено об'єктів: " + employees.size());
        } catch (IOException e) {
            System.out.println("Помилка читання файлу '" + fileName + "': " + e.getMessage());
        }

        return employees;
    }

    private Company deserializeCompany(String line) {
        String[] parts = line.split(DELIMITER, -1);
        if (parts.length != 4) {
            throw new IllegalArgumentException("Очікувалося 4 поля для запису COMPANY");
        }
        return new Company(parts[1].trim(), parts[2].trim(), parts[3].trim());
    }

    private String serializeEmployeeWithQuantity(Employee emp, int quantity) {
        return serializeEmployee(emp) + DELIMITER + quantity;
    }

    private String serializeEmployee(Employee emp) {
        String baseFields = sanitize(emp.getFullName()) + DELIMITER
                + sanitize(emp.getPosition()) + DELIMITER
                + emp.getDepartment().name() + DELIMITER
                + emp.getAge() + DELIMITER
                + emp.getExperienceYears() + DELIMITER
                + emp.getSalary();

        if (emp instanceof Manager) {
            Manager manager = (Manager) emp;
            return "MANAGER" + DELIMITER + baseFields + DELIMITER
                    + manager.getAnnualBonusPercent() + DELIMITER
                    + manager.isHasMedicalInsurance() + DELIMITER
                    + manager.getTeamSize() + DELIMITER
                    + manager.getManagementAllowance();
        }
        if (emp instanceof FullTimeEmployee) {
            FullTimeEmployee fullTime = (FullTimeEmployee) emp;
            return "FULL_TIME_EMPLOYEE" + DELIMITER + baseFields + DELIMITER
                    + fullTime.getAnnualBonusPercent() + DELIMITER
                    + fullTime.isHasMedicalInsurance();
        }
        if (emp instanceof Intern) {
            Intern intern = (Intern) emp;
            return "INTERN" + DELIMITER + baseFields + DELIMITER
                    + intern.getContractMonths() + DELIMITER
                    + intern.getHourlyRate() + DELIMITER
                    + sanitize(intern.getMentorName()) + DELIMITER
                    + sanitize(intern.getUniversity());
        }
        if (emp instanceof ContractEmployee) {
            ContractEmployee contract = (ContractEmployee) emp;
            return "CONTRACT_EMPLOYEE" + DELIMITER + baseFields + DELIMITER
                    + contract.getContractMonths() + DELIMITER
                    + contract.getHourlyRate();
        }
        return "EMPLOYEE" + DELIMITER + baseFields;
    }

    private Employee deserializeEmployee(String line) {
        String[] parts = line.split(DELIMITER, -1);
        if (parts.length < 7) {
            throw new IllegalArgumentException("Недостатня кількість полів у записі");
        }

        String type = parts[0].trim().toUpperCase();
        String fullName = parts[1].trim();
        String position = parts[2].trim();
        Department department = parseDepartment(parts[3].trim());
        int age = parseIntField(parts[4].trim(), "вік");
        int experienceYears = parseIntField(parts[5].trim(), "стаж");
        double salary = parseDoubleField(parts[6].trim(), "зарплата");

        switch (type) {
            case "EMPLOYEE":
                if (parts.length != 7) {
                    throw new IllegalArgumentException("Очікувалося 7 полів для EMPLOYEE");
                }
                return new StandardEmployee(fullName, position, department, age, experienceYears, salary);

            case "CONTRACT_EMPLOYEE":
                if (parts.length != 9) {
                    throw new IllegalArgumentException("Очікувалося 9 полів для CONTRACT_EMPLOYEE");
                }
                int contractMonths = parseIntField(parts[7].trim(), "тривалість контракту");
                double hourlyRate = parseDoubleField(parts[8].trim(), "погодинна ставка");
                return new ContractEmployee(fullName, position, department, age, experienceYears,
                        salary, contractMonths, hourlyRate);

            case "FULL_TIME_EMPLOYEE":
                if (parts.length != 9) {
                    throw new IllegalArgumentException("Очікувалося 9 полів для FULL_TIME_EMPLOYEE");
                }
                double bonusPercent = parseDoubleField(parts[7].trim(), "річна премія");
                boolean hasInsurance = parseBooleanField(parts[8].trim(), "медстрахування");
                return new FullTimeEmployee(fullName, position, department, age, experienceYears,
                        salary, bonusPercent, hasInsurance);

            case "MANAGER":
                if (parts.length != 11) {
                    throw new IllegalArgumentException("Очікувалося 11 полів для MANAGER");
                }
                double mgrBonus = parseDoubleField(parts[7].trim(), "річна премія");
                boolean mgrInsurance = parseBooleanField(parts[8].trim(), "медстрахування");
                int teamSize = parseIntField(parts[9].trim(), "розмір команди");
                double allowance = parseDoubleField(parts[10].trim(), "управлінська надбавка");
                return new Manager(fullName, position, department, age, experienceYears,
                        salary, mgrBonus, mgrInsurance, teamSize, allowance);

            case "INTERN":
                if (parts.length != 11) {
                    throw new IllegalArgumentException("Очікувалося 11 полів для INTERN");
                }
                int internMonths = parseIntField(parts[7].trim(), "тривалість стажування");
                double internRate = parseDoubleField(parts[8].trim(), "погодинна ставка");
                String mentorName = parts[9].trim();
                String university = parts[10].trim();
                return new Intern(fullName, position, department, age, experienceYears,
                        salary, internMonths, internRate, mentorName, university);

            default:
                throw new IllegalArgumentException("Невідомий тип об'єкта: " + type);
        }
    }

    private Department parseDepartment(String value) {
        try {
            return Department.valueOf(value.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Невідомий відділ: " + value);
        }
    }

    private int parseIntField(String value, String fieldName) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Некоректне ціле число для поля '" + fieldName + "': " + value);
        }
    }

    private double parseDoubleField(String value, String fieldName) {
        try {
            return Double.parseDouble(value.replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Некоректне дійсне число для поля '" + fieldName + "': " + value);
        }
    }

    private boolean parseBooleanField(String value, String fieldName) {
        if ("true".equalsIgnoreCase(value)) {
            return true;
        }
        if ("false".equalsIgnoreCase(value)) {
            return false;
        }
        throw new IllegalArgumentException("Очікувалося true або false для поля '" + fieldName + "': " + value);
    }

    private String sanitize(String value) {
        return value.replace(DELIMITER, ",");
    }
}