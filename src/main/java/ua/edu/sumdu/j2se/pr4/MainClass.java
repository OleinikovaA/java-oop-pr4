package ua.edu.sumdu.j2se.pr4;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Scanner;

/**
 * Драйвер-клас із консольним меню для керування компанією ({@link Company}),
 * додавання працівників із кількістю, пошуку, збереження у файл та в БД через JDBC.
 */
public class MainClass {

    private static final String DATA_FILE = "input.txt";
    private static final String DEFAULT_DB_CONFIG = "db.properties";

    /**
     * Точка входу в програму. Шлях до конфігураційного файлу БД передається через {@code args[0]}.
     *
     * @param args аргументи командного рядка (args[0] — шлях до db.properties)
     */
    public static void main(String[] args) {
        printHeader();

        String configPath = (args != null && args.length > 0 && !args[0].trim().isEmpty())
                ? args[0].trim()
                : DEFAULT_DB_CONFIG;

        DatabaseManager databaseManager = initDatabaseManager(configPath);

        EmployeeFileStorage storage = new EmployeeFileStorage();
        Company company = storage.loadCompanyFromFile(DATA_FILE);

        Scanner scanner = new Scanner(System.in);
        boolean running = true;

        while (running) {
            printMainMenu();
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    handleSearchMenu(scanner, company);
                    break;
                case "2":
                    handleCreateObjectMenu(scanner, company, databaseManager);
                    break;
                case "3":
                    company.printCompanyReport();
                    break;
                case "4":
                    storage.saveCompanyToFile(company, DATA_FILE);
                    running = false;
                    System.out.println("Роботу програми завершено.");
                    break;
                default:
                    System.out.println("Помилка! Оберіть коректний пункт меню (1-4).");
                    break;
            }
        }

        scanner.close();
    }

    /**
     * Ініціалізує підключення до БД з файлу конфігурації та створює таблицю за потреби.
     *
     * @param configPath шлях до файлу налаштувань БД
     * @return ініціалізований {@link DatabaseManager} або {@code null} у разі помилки
     */
    private static DatabaseManager initDatabaseManager(String configPath) {
        try {
            DatabaseManager manager = new DatabaseManager(configPath);
            manager.initializeTable();
            System.out.println("[JDBC] Підключення до БД налаштовано з файлу '" + configPath + "'.");
            return manager;
        } catch (IOException e) {
            System.out.println("[JDBC Помилка конфігурації] Не вдалося прочитати '" + configPath + "': " + e.getMessage());
        } catch (IllegalArgumentException e) {
            System.out.println("[JDBC Помилка параметрів] " + e.getMessage());
        } catch (SQLException e) {
            System.out.println("[JDBC Помилка БД] Не вдалося підключитися або створити таблицю: " + e.getMessage());
        }
        return null;
    }

    /**
     * Зберігає створений об'єкт у базі даних через JDBC з обробкою {@link SQLException}.
     *
     * @param databaseManager менеджер БД
     * @param employee        створений працівник
     * @param quantity        кількість штатних одиниць
     */
    private static void persistEmployeeToDatabase(DatabaseManager databaseManager,
                                                  Employee employee, int quantity) {
        if (databaseManager == null) {
            System.out.println("[JDBC] Збереження в БД пропущено (підключення не ініціалізовано).");
            return;
        }
        try {
            databaseManager.saveEmployee(employee, quantity);
        } catch (SQLException e) {
            System.out.println("[JDBC Помилка SQL] Не вдалося виконати INSERT у таблицю: " + e.getMessage());
        }
    }

    private static void printHeader() {
        System.out.println("============================================================");
        System.out.println("  Практична робота №12: Збереження даних у базі даних (JDBC)");
        System.out.println("  Варіант: 4 | Виконала: Олейнікова Ангеліна");
        System.out.println("============================================================");
    }

    private static void printMainMenu() {
        System.out.println("\n=== Головне меню ===");
        System.out.println("1. Пошук об'єкта в компанії");
        System.out.println("2. Додати працівника до компанії (та зберегти в БД)");
        System.out.println("3. Вивести інформацію про компанію та всіх працівників");
        System.out.println("4. Завершити роботу програми (зі збереженням у файл)");
        System.out.print("Ваш вибір: ");
    }

    private static void handleSearchMenu(Scanner scanner, Company company) {
        if (company.getUniqueRecordsCount() == 0) {
            System.out.println("Колекція компанії порожня. Немає об'єктів для пошуку.");
            return;
        }

        while (true) {
            System.out.println("\n--- Підменю пошуку об'єкта ---");
            System.out.println("1. Пошук за ПІБ (частковий збіг)");
            System.out.println("2. Пошук за відділом (Department)");
            System.out.println("3. Пошук за діапазоном зарплати");
            System.out.println("4. Пошук за типом працівника (класом ієрархії)");
            System.out.println("0. Повернутися до головного меню");
            System.out.print("Оберіть критерій пошуку: ");

            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1":
                    String nameQuery = readNonEmptyString(scanner, "Введіть ПІБ або його частину: ");
                    ArrayList<Employee> byName = company.searchByFullName(nameQuery);
                    printSearchResults(byName, "за ПІБ '" + nameQuery + "'");
                    break;
                case "2":
                    Department targetDepartment = readDepartment(scanner);
                    ArrayList<Employee> byDepartment = company.searchByDepartment(targetDepartment);
                    printSearchResults(byDepartment, "у відділі " + targetDepartment);
                    break;
                case "3":
                    double minSalary = readDouble(scanner, "Мінімальна зарплата: ");
                    double maxSalary = readDouble(scanner, "Максимальна зарплата: ");
                    if (minSalary > maxSalary) {
                        System.out.println("Помилка! Мінімальна зарплата не може перевищувати максимальну.");
                    } else {
                        ArrayList<Employee> bySalary = company.searchBySalaryRange(minSalary, maxSalary);
                        printSearchResults(bySalary, "із зарплатою від " + minSalary + " до " + maxSalary);
                    }
                    break;
                case "4":
                    Class<? extends Employee> targetClass = readEmployeeClass(scanner);
                    if (targetClass != null) {
                        ArrayList<Employee> byType = company.searchByClassType(targetClass);
                        printSearchResults(byType, "за типом " + targetClass.getSimpleName());
                    }
                    break;
                case "0":
                    System.out.println("Повернення до головного меню...");
                    return;
                default:
                    System.out.println("Помилка! Оберіть пункт від 0 до 4.");
                    break;
            }
        }
    }

    private static void printSearchResults(ArrayList<Employee> results, String criterion) {
        System.out.println("\n=== Результати пошуку (" + criterion + ") ===");
        if (results.isEmpty()) {
            System.out.println("Жоден об'єкт не відповідає заданим умовам пошуку.");
            return;
        }
        for (int i = 0; i < results.size(); i++) {
            Employee emp = results.get(i);
            System.out.println((i + 1) + ". [" + emp.getClass().getSimpleName() + "] " + emp.toString());
        }
        System.out.println("Знайдено унікальних позицій: " + results.size());
    }

    private static Class<? extends Employee> readEmployeeClass(Scanner scanner) {
        while (true) {
            System.out.println("Оберіть тип працівника:");
            System.out.println("  1. Employee (Базовий працівник)");
            System.out.println("  2. ContractEmployee (Контрактний працівник)");
            System.out.println("  3. FullTimeEmployee (Штатний працівник)");
            System.out.println("  4. Manager (Керівник відділу)");
            System.out.println("  5. Intern (Стажер)");
            System.out.println("  0. Скасувати");
            int choice = readInt(scanner, "Номер типу (0-5): ");
            switch (choice) {
                case 1:
                    return Employee.class;
                case 2:
                    return ContractEmployee.class;
                case 3:
                    return FullTimeEmployee.class;
                case 4:
                    return Manager.class;
                case 5:
                    return Intern.class;
                case 0:
                    return null;
                default:
                    System.out.println("Помилка! Оберіть номер від 0 до 5.");
                    break;
            }
        }
    }

    private static void handleCreateObjectMenu(Scanner scanner, Company company,
                                               DatabaseManager databaseManager) {
        while (true) {
            System.out.println("\n--- Оберіть тип працівника для додавання ---");
            System.out.println("1. Базовий працівник (Employee)");
            System.out.println("2. Контрактний працівник (ContractEmployee)");
            System.out.println("3. Штатний працівник (FullTimeEmployee)");
            System.out.println("4. Керівник відділу (Manager)");
            System.out.println("5. Стажер (Intern)");
            System.out.println("0. Повернутися до головного меню");
            System.out.print("Ваш вибір: ");

            String typeChoice = scanner.nextLine().trim();
            switch (typeChoice) {
                case "1":
                    createBaseEmployee(scanner, company, databaseManager);
                    return;
                case "2":
                    createContractEmployee(scanner, company, databaseManager);
                    return;
                case "3":
                    createFullTimeEmployee(scanner, company, databaseManager);
                    return;
                case "4":
                    createManager(scanner, company, databaseManager);
                    return;
                case "5":
                    createIntern(scanner, company, databaseManager);
                    return;
                case "0":
                    System.out.println("Повернення до головного меню...");
                    return;
                default:
                    System.out.println("Помилка! Оберіть номер від 0 до 5.");
                    break;
            }
        }
    }

    private static void createBaseEmployee(Scanner scanner, Company company,
                                           DatabaseManager databaseManager) {
        try {
            System.out.println("\n--- Додавання Employee ---");
            String fullName = readNonEmptyString(scanner, "ПІБ: ");
            String position = readNonEmptyString(scanner, "Посада: ");
            Department department = readDepartment(scanner);
            int age = readInt(scanner, "Вік: ");
            int experienceYears = readInt(scanner, "Стаж роботи (років): ");
            double salary = readDouble(scanner, "Зарплата: ");
            int quantity = readInt(scanner, "Кількість штатних одиниць: ");

            Employee employee = new Employee(fullName, position, department, age, experienceYears, salary);
            company.addNewEmployee(employee, quantity);
            System.out.println("Працівника Employee успішно додано до компанії (кількість: " + quantity + ")!");
            persistEmployeeToDatabase(databaseManager, employee, quantity);
        } catch (IllegalArgumentException e) {
            System.out.println("Помилка валідації: " + e.getMessage());
        }
    }

    private static void createContractEmployee(Scanner scanner, Company company,
                                               DatabaseManager databaseManager) {
        try {
            System.out.println("\n--- Додавання ContractEmployee ---");
            String fullName = readNonEmptyString(scanner, "ПІБ: ");
            String position = readNonEmptyString(scanner, "Посада: ");
            Department department = readDepartment(scanner);
            int age = readInt(scanner, "Вік: ");
            int experienceYears = readInt(scanner, "Стаж роботи (років): ");
            double salary = readDouble(scanner, "Місячна оплата за контрактом: ");
            int contractMonths = readInt(scanner, "Тривалість контракту (місяців, 1-60): ");
            double hourlyRate = readDouble(scanner, "Погодинна ставка: ");
            int quantity = readInt(scanner, "Кількість штатних одиниць: ");

            Employee employee = new ContractEmployee(
                    fullName, position, department, age, experienceYears, salary,
                    contractMonths, hourlyRate
            );
            company.addNewEmployee(employee, quantity);
            System.out.println("Працівника ContractEmployee успішно додано до компанії (кількість: " + quantity + ")!");
            persistEmployeeToDatabase(databaseManager, employee, quantity);
        } catch (IllegalArgumentException e) {
            System.out.println("Помилка валідації: " + e.getMessage());
        }
    }

    private static void createFullTimeEmployee(Scanner scanner, Company company,
                                               DatabaseManager databaseManager) {
        try {
            System.out.println("\n--- Додавання FullTimeEmployee ---");
            String fullName = readNonEmptyString(scanner, "ПІБ: ");
            String position = readNonEmptyString(scanner, "Посада: ");
            Department department = readDepartment(scanner);
            int age = readInt(scanner, "Вік: ");
            int experienceYears = readInt(scanner, "Стаж роботи (років): ");
            double salary = readDouble(scanner, "Місячний оклад: ");
            double annualBonusPercent = readDouble(scanner, "Річна премія (%): ");
            boolean hasInsurance = readBoolean(scanner, "Наявність медстрахування (true/false): ");
            int quantity = readInt(scanner, "Кількість штатних одиниць: ");

            Employee employee = new FullTimeEmployee(
                    fullName, position, department, age, experienceYears, salary,
                    annualBonusPercent, hasInsurance
            );
            company.addNewEmployee(employee, quantity);
            System.out.println("Працівника FullTimeEmployee успішно додано до компанії (кількість: " + quantity + ")!");
            persistEmployeeToDatabase(databaseManager, employee, quantity);
        } catch (IllegalArgumentException e) {
            System.out.println("Помилка валідації: " + e.getMessage());
        }
    }

    private static void createManager(Scanner scanner, Company company,
                                      DatabaseManager databaseManager) {
        try {
            System.out.println("\n--- Додавання Manager ---");
            String fullName = readNonEmptyString(scanner, "ПІБ: ");
            String position = readNonEmptyString(scanner, "Посада: ");
            Department department = readDepartment(scanner);
            int age = readInt(scanner, "Вік: ");
            int experienceYears = readInt(scanner, "Стаж роботи (років): ");
            double salary = readDouble(scanner, "Місячний оклад: ");
            double annualBonusPercent = readDouble(scanner, "Річна премія (%): ");
            boolean hasInsurance = readBoolean(scanner, "Наявність медстрахування (true/false): ");
            int teamSize = readInt(scanner, "Кількість підлеглих у команді (1-500): ");
            double managementAllowance = readDouble(scanner, "Щомісячна управлінська надбавка: ");
            int quantity = readInt(scanner, "Кількість штатних одиниць: ");

            Employee manager = new Manager(
                    fullName, position, department, age, experienceYears, salary,
                    annualBonusPercent, hasInsurance, teamSize, managementAllowance
            );
            company.addNewEmployee(manager, quantity);
            System.out.println("Керівника Manager успішно додано до компанії (кількість: " + quantity + ")!");
            persistEmployeeToDatabase(databaseManager, manager, quantity);
        } catch (IllegalArgumentException e) {
            System.out.println("Помилка валідації: " + e.getMessage());
        }
    }

    private static void createIntern(Scanner scanner, Company company,
                                     DatabaseManager databaseManager) {
        try {
            System.out.println("\n--- Додавання Intern ---");
            String fullName = readNonEmptyString(scanner, "ПІБ: ");
            String position = readNonEmptyString(scanner, "Напрям стажування (посада): ");
            Department department = readDepartment(scanner);
            int age = readInt(scanner, "Вік: ");
            int experienceYears = readInt(scanner, "Стаж роботи (років): ");
            double salary = readDouble(scanner, "Місячна стипендія / оплата: ");
            int contractMonths = readInt(scanner, "Тривалість стажування (місяців, 1-60): ");
            double hourlyRate = readDouble(scanner, "Погодинна ставка: ");
            String mentorName = readNonEmptyString(scanner, "ПІБ ментора: ");
            String university = readNonEmptyString(scanner, "Університет: ");
            int quantity = readInt(scanner, "Кількість стажерів: ");

            Employee intern = new Intern(
                    fullName, position, department, age, experienceYears, salary,
                    contractMonths, hourlyRate, mentorName, university
            );
            company.addNewEmployee(intern, quantity);
            System.out.println("Стажера Intern успішно додано до компанії (кількість: " + quantity + ")!");
            persistEmployeeToDatabase(databaseManager, intern, quantity);
        } catch (IllegalArgumentException e) {
            System.out.println("Помилка валідації: " + e.getMessage());
        }
    }

    private static Department readDepartment(Scanner scanner) {
        Department[] departments = Department.values();
        while (true) {
            System.out.println("Оберіть відділ:");
            for (int i = 0; i < departments.length; i++) {
                System.out.println("  " + (i + 1) + ". " + departments[i].toString());
            }
            int choice = readInt(scanner, "Номер відділу (1-" + departments.length + "): ");
            if (choice >= 1 && choice <= departments.length) {
                return departments[choice - 1];
            }
            System.out.println("Помилка! Оберіть номер від 1 до " + departments.length + ".");
        }
    }

    private static String readNonEmptyString(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            if (!line.isEmpty()) {
                return line;
            }
            System.out.println("Помилка! Рядок не може бути порожнім.");
        }
    }

    private static int readInt(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("Помилка! Введіть коректне ціле число.");
            }
        }
    }

    private static double readDouble(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim().replace(',', '.');
            try {
                return Double.parseDouble(line);
            } catch (NumberFormatException e) {
                System.out.println("Помилка! Введіть коректне число.");
            }
        }
    }

    private static boolean readBoolean(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim().toLowerCase();
            if ("true".equals(line) || "так".equals(line) || "+".equals(line)) {
                return true;
            }
            if ("false".equals(line) || "ні".equals(line) || "-".equals(line)) {
                return false;
            }
            System.out.println("Помилка! Введіть true або false.");
        }
    }
}