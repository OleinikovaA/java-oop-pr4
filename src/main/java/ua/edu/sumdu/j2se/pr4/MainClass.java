package ua.edu.sumdu.j2se.pr4;

import java.util.ArrayList;
import java.util.Scanner;

/**
 * Драйвер-клас із консольним меню для керування об'єктами 5-класової ієрархії,
 * пошуку в колекції за різними критеріями без її зміни та збереження у файл.
 */
public class MainClass {

    private static final String DATA_FILE = "input.txt";

    /**
     * Точка входу в програму.
     *
     * @param args аргументи командного рядка
     */
    public static void main(String[] args) {
        printHeader();

        EmployeeFileStorage storage = new EmployeeFileStorage();
        ArrayList<Employee> employees = storage.loadFromFile(DATA_FILE);

        Scanner scanner = new Scanner(System.in);
        boolean running = true;

        while (running) {
            printMainMenu();
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    handleSearchMenu(scanner, employees);
                    break;
                case "2":
                    handleCreateObjectMenu(scanner, employees);
                    break;
                case "3":
                    handlePrintAllObjects(employees);
                    break;
                case "4":
                    storage.saveToFile(employees, DATA_FILE);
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
     * Виводить інформаційну шапку програми.
     */
    private static void printHeader() {
        System.out.println("============================================================");
        System.out.println("  Практична робота №10: Пошук у колекціях");
        System.out.println("  Варіант: 4 | Виконала: Олейнікова Ангеліна");
        System.out.println("============================================================");
    }

    /**
     * Виводить головне меню програми.
     */
    private static void printMainMenu() {
        System.out.println("\n=== Головне меню ===");
        System.out.println("1. Пошук об'єкта");
        System.out.println("2. Створити новий об'єкт");
        System.out.println("3. Вивести інформацію про всі об'єкти");
        System.out.println("4. Завершити роботу програми (зі збереженням у файл)");
        System.out.print("Ваш вибір: ");
    }

    /**
     * Підменю вибору критерію пошуку без зміни вхідної колекції.
     *
     * @param scanner   сканер для читання з клавіатури
     * @param employees основна колекція працівників (не змінюється під час пошуку)
     */
    private static void handleSearchMenu(Scanner scanner, ArrayList<Employee> employees) {
        if (employees.isEmpty()) {
            System.out.println("Колекція порожня. Немає об'єктів для пошуку.");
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
                    ArrayList<Employee> byName = searchByFullName(employees, nameQuery);
                    printSearchResults(byName, "за ПІБ '" + nameQuery + "'");
                    break;
                case "2":
                    Department targetDepartment = readDepartment(scanner);
                    ArrayList<Employee> byDepartment = searchByDepartment(employees, targetDepartment);
                    printSearchResults(byDepartment, "у відділі " + targetDepartment);
                    break;
                case "3":
                    double minSalary = readDouble(scanner, "Мінімальна зарплата: ");
                    double maxSalary = readDouble(scanner, "Максимальна зарплата: ");
                    if (minSalary > maxSalary) {
                        System.out.println("Помилка! Мінімальна зарплата не може перевищувати максимальну.");
                    } else {
                        ArrayList<Employee> bySalary = searchBySalaryRange(employees, minSalary, maxSalary);
                        printSearchResults(bySalary, "із зарплатою від " + minSalary + " до " + maxSalary);
                    }
                    break;
                case "4":
                    Class<? extends Employee> targetClass = readEmployeeClass(scanner);
                    if (targetClass != null) {
                        ArrayList<Employee> byType = searchByClassType(employees, targetClass);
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

    /**
     * Виконує пошук працівників за частковим збігом ПІБ без урахування регістру.
     * Не змінює вхідну колекцію.
     *
     * @param employees вхідна колекція працівників
     * @param query     рядок для пошуку в ПІБ
     * @return новий список знайдених працівників
     */
    public static ArrayList<Employee> searchByFullName(ArrayList<Employee> employees, String query) {
        ArrayList<Employee> results = new ArrayList<>();
        if (employees == null || query == null || query.trim().isEmpty()) {
            return results;
        }
        String normalizedQuery = query.trim().toLowerCase();
        for (int i = 0; i < employees.size(); i++) {
            Employee current = employees.get(i);
            if (current.getFullName().toLowerCase().contains(normalizedQuery)) {
                results.add(current);
            }
        }
        return results;
    }

    /**
     * Виконує пошук працівників за вказаним відділом.
     * Не змінює вхідну колекцію.
     *
     * @param employees  вхідна колекція працівників
     * @param department цільовий відділ
     * @return новий список знайдених працівників
     */
    public static ArrayList<Employee> searchByDepartment(ArrayList<Employee> employees, Department department) {
        ArrayList<Employee> results = new ArrayList<>();
        if (employees == null || department == null) {
            return results;
        }
        for (int i = 0; i < employees.size(); i++) {
            Employee current = employees.get(i);
            if (current.getDepartment() == department) {
                results.add(current);
            }
        }
        return results;
    }

    /**
     * Виконує пошук працівників, чия зарплата потрапляє в заданий діапазон включно.
     * Не змінює вхідну колекцію.
     *
     * @param employees вхідна колекція працівників
     * @param minSalary нижня межа зарплати
     * @param maxSalary верхня межа зарплати
     * @return новий список знайдених працівників
     */
    public static ArrayList<Employee> searchBySalaryRange(ArrayList<Employee> employees,
                                                          double minSalary, double maxSalary) {
        ArrayList<Employee> results = new ArrayList<>();
        if (employees == null || minSalary > maxSalary) {
            return results;
        }
        for (int i = 0; i < employees.size(); i++) {
            Employee current = employees.get(i);
            double salary = current.getSalary();
            if (salary >= minSalary && salary <= maxSalary) {
                results.add(current);
            }
        }
        return results;
    }

    /**
     * Виконує пошук працівників конкретного класу ієрархії (точний збіг типу).
     * Не змінює вхідну колекцію.
     *
     * @param employees   вхідна колекція працівників
     * @param targetClass об'єкт класу з ієрархії {@link Employee}
     * @return новий список знайдених працівників
     */
    public static ArrayList<Employee> searchByClassType(ArrayList<Employee> employees,
                                                        Class<? extends Employee> targetClass) {
        ArrayList<Employee> results = new ArrayList<>();
        if (employees == null || targetClass == null) {
            return results;
        }
        for (int i = 0; i < employees.size(); i++) {
            Employee current = employees.get(i);
            if (current.getClass() == targetClass) {
                results.add(current);
            }
        }
        return results;
    }

    /**
     * Виводить результати пошуку або повідомлення про їх відсутність.
     *
     * @param results   список знайдених об'єктів
     * @param criterion опис критерію пошуку
     */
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
        System.out.println("Знайдено об'єктів: " + results.size());
    }

    /**
     * Допоміжний метод вибору конкретного класу ієрархії для пошуку.
     *
     * @param scanner сканер для читання з клавіатури
     * @return обраний клас ієрархії або null у разі скасування
     */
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

    /**
     * Підменю вибору типу об'єкта з 5 класів ієрархії з можливістю повернення
     * до головного меню без створення об'єкта.
     *
     * @param scanner   сканер для зчитування з клавіатури
     * @param employees спільна колекція об'єктів базового типу
     */
    private static void handleCreateObjectMenu(Scanner scanner, ArrayList<Employee> employees) {
        while (true) {
            System.out.println("\n--- Оберіть тип об'єкта для створення ---");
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
                    createBaseEmployee(scanner, employees);
                    return;
                case "2":
                    createContractEmployee(scanner, employees);
                    return;
                case "3":
                    createFullTimeEmployee(scanner, employees);
                    return;
                case "4":
                    createManager(scanner, employees);
                    return;
                case "5":
                    createIntern(scanner, employees);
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

    private static void createBaseEmployee(Scanner scanner, ArrayList<Employee> employees) {
        try {
            System.out.println("\n--- Створення Employee ---");
            String fullName = readNonEmptyString(scanner, "ПІБ: ");
            String position = readNonEmptyString(scanner, "Посада: ");
            Department department = readDepartment(scanner);
            int age = readInt(scanner, "Вік: ");
            int experienceYears = readInt(scanner, "Стаж роботи (років): ");
            double salary = readDouble(scanner, "Зарплата: ");

            Employee employee = new Employee(fullName, position, department, age, experienceYears, salary);
            employees.add(employee);
            System.out.println("Об'єкт Employee успішно додано до колекції!");
        } catch (IllegalArgumentException e) {
            System.out.println("Помилка валідації: " + e.getMessage());
        }
    }

    private static void createContractEmployee(Scanner scanner, ArrayList<Employee> employees) {
        try {
            System.out.println("\n--- Створення ContractEmployee ---");
            String fullName = readNonEmptyString(scanner, "ПІБ: ");
            String position = readNonEmptyString(scanner, "Посада: ");
            Department department = readDepartment(scanner);
            int age = readInt(scanner, "Вік: ");
            int experienceYears = readInt(scanner, "Стаж роботи (років): ");
            double salary = readDouble(scanner, "Місячна оплата за контрактом: ");
            int contractMonths = readInt(scanner, "Тривалість контракту (місяців, 1-60): ");
            double hourlyRate = readDouble(scanner, "Погодинна ставка: ");

            Employee employee = new ContractEmployee(
                    fullName, position, department, age, experienceYears, salary,
                    contractMonths, hourlyRate
            );
            employees.add(employee);
            System.out.println("Об'єкт ContractEmployee успішно додано до колекції!");
        } catch (IllegalArgumentException e) {
            System.out.println("Помилка валідації: " + e.getMessage());
        }
    }

    private static void createFullTimeEmployee(Scanner scanner, ArrayList<Employee> employees) {
        try {
            System.out.println("\n--- Створення FullTimeEmployee ---");
            String fullName = readNonEmptyString(scanner, "ПІБ: ");
            String position = readNonEmptyString(scanner, "Посада: ");
            Department department = readDepartment(scanner);
            int age = readInt(scanner, "Вік: ");
            int experienceYears = readInt(scanner, "Стаж роботи (років): ");
            double salary = readDouble(scanner, "Місячний оклад: ");
            double annualBonusPercent = readDouble(scanner, "Річна премія (%): ");
            boolean hasInsurance = readBoolean(scanner, "Наявність медстрахування (true/false): ");

            Employee employee = new FullTimeEmployee(
                    fullName, position, department, age, experienceYears, salary,
                    annualBonusPercent, hasInsurance
            );
            employees.add(employee);
            System.out.println("Об'єкт FullTimeEmployee успішно додано до колекції!");
        } catch (IllegalArgumentException e) {
            System.out.println("Помилка валідації: " + e.getMessage());
        }
    }

    private static void createManager(Scanner scanner, ArrayList<Employee> employees) {
        try {
            System.out.println("\n--- Створення Manager ---");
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

            Employee manager = new Manager(
                    fullName, position, department, age, experienceYears, salary,
                    annualBonusPercent, hasInsurance, teamSize, managementAllowance
            );
            employees.add(manager);
            System.out.println("Об'єкт Manager успішно додано до колекції!");
        } catch (IllegalArgumentException e) {
            System.out.println("Помилка валідації: " + e.getMessage());
        }
    }

    private static void createIntern(Scanner scanner, ArrayList<Employee> employees) {
        try {
            System.out.println("\n--- Створення Intern ---");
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

            Employee intern = new Intern(
                    fullName, position, department, age, experienceYears, salary,
                    contractMonths, hourlyRate, mentorName, university
            );
            employees.add(intern);
            System.out.println("Об'єкт Intern успішно додано до колекції!");
        } catch (IllegalArgumentException e) {
            System.out.println("Помилка валідації: " + e.getMessage());
        }
    }

    /**
     * Виводить інформацію про всі об'єкти у внутрішній колекції ArrayList
     * із використанням поліморфізму.
     *
     * @param employees спільна колекція працівників
     */
    private static void handlePrintAllObjects(ArrayList<Employee> employees) {
        System.out.println("\n=== Інформація про всі об'єкти в колекції ===");
        if (employees.isEmpty()) {
            System.out.println("Колекція порожня. Спочатку створіть хоча б один об'єкт.");
            return;
        }

        double totalAnnualBudget = 0.0;
        for (int i = 0; i < employees.size(); i++) {
            Employee emp = employees.get(i);
            System.out.println((i + 1) + ". [" + emp.getClass().getSimpleName() + "] " + emp.toString());
            totalAnnualBudget += emp.calculateAnnualIncome();
        }
        System.out.println("Сумарний річний бюджет усіх об'єктів ієрархії: " + totalAnnualBudget);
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