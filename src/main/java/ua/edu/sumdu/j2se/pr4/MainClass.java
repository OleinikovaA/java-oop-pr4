package ua.edu.sumdu.j2se.pr4;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Scanner;
import ua.edu.sumdu.j2se.pr4.exception.InvalidFieldValueException;
import ua.edu.sumdu.j2se.pr4.exception.ObjectNotFoundException;

/**
 * Драйвер-клас із консольним меню для керування компанією ({@link Company}),
 * додавання, модифікації, видалення, пошуку, сортування працівників та збереження у файл.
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
                    handleCreateObjectMenu(scanner, company);
                    break;
                case "3":
                    handleModifyEmployeeMenu(scanner, company);
                    break;
                case "4":
                    handleDeleteEmployeeMenu(scanner, company);
                    break;
                case "5":
                    company.printCompanyReport();
                    break;
                case "6":
                    handleSortMenu(scanner, company);
                    break;
                case "7":
                    storage.saveCompanyToFile(company, DATA_FILE);
                    running = false;
                    System.out.println("Роботу програми завершено.");
                    break;
                default:
                    System.out.println("Помилка! Оберіть коректний пункт меню (1-7).");
                    break;
            }
        }

        scanner.close();
    }

    private static void printHeader() {
        System.out.println("============================================================");
        System.out.println("  Лабораторна робота №18: Custom exceptions & unit tests");
        System.out.println("  Варіант: 4 | Виконала: Олейнікова Ангеліна");
        System.out.println("============================================================");
    }

    private static void printMainMenu() {
        System.out.println("\n=== Головне меню ===");
        System.out.println("1. Пошук об'єкта в компанії");
        System.out.println("2. Додати працівника до компанії (з урахуванням кількості)");
        System.out.println("3. Модифікувати працівника");
        System.out.println("4. Видалити працівника");
        System.out.println("5. Вивести інформацію про компанію та всіх працівників");
        System.out.println("6. Вивести відсортовану інформацію про всі об'єкти");
        System.out.println("7. Завершити роботу програми (зі збереженням у файл)");
        System.out.print("Ваш вибір: ");
    }

    /**
     * Інтерактивний сценарій вибору працівника та модифікації його атрибута
     * через метод {@link Company#update(Employee, Employee)}.
     */
    private static void handleModifyEmployeeMenu(Scanner scanner, Company company) {
        if (company.getUniqueRecordsCount() == 0) {
            System.out.println("Колекція компанії порожня. Немає об'єктів для модифікації.");
            return;
        }

        Employee existing = selectEmployeeForAction(scanner, company, "модифікації");
        if (existing == null) {
            return;
        }

        Employee updated = company.copyEmployee(existing);

        System.out.println("\nОбраний об'єкт: [" + existing.getClass().getSimpleName() + "] " + existing);
        System.out.println("Оберіть атрибут для зміни:");
        System.out.println("1. ПІБ");
        System.out.println("2. Посада");
        System.out.println("3. Відділ (Department)");
        System.out.println("4. Вік");
        System.out.println("5. Стаж роботи (років)");
        System.out.println("6. Місячна зарплата / оплата");
        System.out.println("0. Скасувати");
        System.out.print("Ваш вибір: ");

        String attrChoice = scanner.nextLine().trim();
        try {
            switch (attrChoice) {
                case "1":
                    updated.setFullName(readNonEmptyString(scanner, "Нове ПІБ: "));
                    break;
                case "2":
                    updated.setPosition(readNonEmptyString(scanner, "Нова посада: "));
                    break;
                case "3":
                    updated.setDepartment(readDepartment(scanner));
                    break;
                case "4":
                    updated.setAge(readInt(scanner, "Новий вік (16-100): "));
                    break;
                case "5":
                    updated.setExperienceYears(readInt(scanner, "Новий стаж роботи (0-80): "));
                    break;
                case "6":
                    updated.setSalary(readDouble(scanner, "Нова зарплата: "));
                    break;
                case "0":
                    System.out.println("Модифікацію скасовано.");
                    return;
                default:
                    System.out.println("Помилка! Некоректний вибір атрибута.");
                    return;
            }

            boolean isUpdated = company.update(existing, updated);
            if (isUpdated) {
                System.out.println("Дані працівника успішно оновлено!");
                System.out.println("Оновлений запис: [" + updated.getClass().getSimpleName() + "] " + updated);
            }
        } catch (InvalidFieldValueException e) {
            System.out.println("Помилка валідації поля: " + e.getMessage());
        } catch (ObjectNotFoundException e) {
            System.out.println("Помилка пошуку об'єкта: " + e.getMessage());
        } catch (IllegalArgumentException e) {
            System.out.println("Помилка некоректного значення: " + e.getMessage());
        }
    }

    /**
     * Інтерактивний сценарій вибору працівника, підтвердження дії
     * та видалення через метод {@link Company#delete(Employee)}.
     */
    /**
     * Інтерактивний сценарій вибору працівника, підтвердження дії
     * та видалення через метод {@link Company#delete(Employee)}
     * із перехопленням власних винятків.
     */
    private static void handleDeleteEmployeeMenu(Scanner scanner, Company company) {
        if (company.getUniqueRecordsCount() == 0) {
            System.out.println("Колекція компанії порожня. Немає об'єктів для видалення.");
            return;
        }

        Employee target = selectEmployeeForAction(scanner, company, "видалення");
        if (target == null) {
            return;
        }

        System.out.println("\nВи обрали для видалення: " + target.toShortString());
        boolean confirmed = readBoolean(scanner, "Підтвердити видалення? (true/false або так/ні): ");
        if (!confirmed) {
            System.out.println("Видалення скасовано користувачем.");
            return;
        }

        try {
            boolean isDeleted = company.delete(target);
            if (isDeleted) {
                System.out.println("Об'єкт успішно видалено з колекції компанії.");
            }
        } catch (ObjectNotFoundException e) {
            System.out.println("Помилка видалення: " + e.getMessage());
        } catch (InvalidFieldValueException e) {
            System.out.println("Помилка переданих даних: " + e.getMessage());
        }
    }

    /**
     * Допоміжний метод вибору об'єкта працівника за порядковим номером у списку або за UUID.
     */
    private static Employee selectEmployeeForAction(Scanner scanner, Company company, String actionLabel) {
        ArrayList<Employee> list = company.getEmployees();
        System.out.println("\n--- Список працівників для " + actionLabel + " ---");
        for (int i = 0; i < list.size(); i++) {
            System.out.println((i + 1) + ". " + list.get(i).toShortString());
        }
        System.out.println("0. Повернутися до головного меню");
        System.out.print("Введіть номер зі списку (1-" + list.size() + ") або UUID працівника: ");

        String input = scanner.nextLine().trim();
        if ("0".equals(input)) {
            System.out.println("Операцію скасовано.");
            return null;
        }

        try {
            int index = Integer.parseInt(input);
            if (index >= 1 && index <= list.size()) {
                return list.get(index - 1);
            }
            System.out.println("Помилка! Працівника з номером " + index + " не знайдено.");
            return null;
        } catch (NumberFormatException ignored) {
            try {
                Employee byUuid = company.searchByUuid(input);
                if (byUuid == null) {
                    System.out.println("Об'єкт із вказаним UUID не знайдено.");
                }
                return byUuid;
            } catch (IllegalArgumentException e) {
                System.out.println("Помилка! Введено некоректний номер або формат UUID.");
                return null;
            }
        }
    }

    private static void handleSortMenu(Scanner scanner, Company company) {
        if (company.getUniqueRecordsCount() == 0) {
            System.out.println("Колекція компанії порожня. Немає об'єктів для сортування.");
            return;
        }

        while (true) {
            System.out.println("\n--- Оберіть критерій сортування ---");
            System.out.println("1. Сортувати за зарплатою (від меншої до більшої)");
            System.out.println("2. Сортувати за віком працівника (від молодших до старших)");
            System.out.println("3. Сортувати за стажем роботи (від більшого до меншого)");
            System.out.println("4. Сортувати за ПІБ (природний порядок Comparable)");
            System.out.println("0. Повернутися в головне меню");
            System.out.print("Ваш вибір: ");

            String sortChoice = scanner.nextLine().trim();
            switch (sortChoice) {
                case "1":
                    Comparator<Employee> bySalaryComparator = (o1, o2) -> {
                        int result = Double.compare(o1.getSalary(), o2.getSalary());
                        if (result != 0) {
                            return result;
                        }
                        return o1.compareTo(o2);
                    };
                    company.printSortedCompanyReportBy(bySalaryComparator, "за зарплатою за зростанням");
                    break;
                case "2":
                    Comparator<Employee> byAgeComparator = (o1, o2) -> {
                        int result = Integer.compare(o1.getAge(), o2.getAge());
                        if (result != 0) {
                            return result;
                        }
                        return o1.compareTo(o2);
                    };
                    company.printSortedCompanyReportBy(byAgeComparator, "за віком за зростанням");
                    break;
                case "3":
                    Comparator<Employee> byExperienceComparator = (o1, o2) -> {
                        int result = Integer.compare(o2.getExperienceYears(), o1.getExperienceYears());
                        if (result != 0) {
                            return result;
                        }
                        return o1.compareTo(o2);
                    };
                    company.printSortedCompanyReportBy(byExperienceComparator, "за стажем за спаданням");
                    break;
                case "4":
                    company.printSortedCompanyReport();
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
            System.out.println("5. Пошук за UUID");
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
                case "5":
                    String uuidInput = readNonEmptyString(scanner, "Введіть UUID працівника: ");
                    try {
                        Employee foundByUuid = company.searchByUuid(uuidInput);
                        if (foundByUuid != null) {
                            System.out.println("\n=== Знайдений об'єкт за UUID ===");
                            System.out.println("[" + foundByUuid.getClass().getSimpleName() + "] " + foundByUuid);
                        } else {
                            System.out.println("Працівника з таким UUID не знайдено.");
                        }
                    } catch (IllegalArgumentException e) {
                        System.out.println("Помилка! Некоректний формат UUID: " + e.getMessage());
                    }
                    break;
                case "0":
                    System.out.println("Повернення до головного меню...");
                    return;
                default:
                    System.out.println("Помилка! Оберіть пункт від 0 до 5.");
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
            System.out.println("  1. StandardEmployee (Загальний спеціаліст)");
            System.out.println("  2. ContractEmployee (Контрактний працівник)");
            System.out.println("  3. FullTimeEmployee (Штатний працівник)");
            System.out.println("  4. Manager (Керівник відділу)");
            System.out.println("  5. Intern (Стажер)");
            System.out.println("  0. Скасувати");
            int choice = readInt(scanner, "Номер типу (0-5): ");
            switch (choice) {
                case 1:
                    return StandardEmployee.class;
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

    private static void handleCreateObjectMenu(Scanner scanner, Company company) {
        while (true) {
            System.out.println("\n--- Оберіть тип працівника для додавання ---");
            System.out.println("1. Загальний спеціаліст (StandardEmployee)");
            System.out.println("2. Контрактний працівник (ContractEmployee)");
            System.out.println("3. Штатний працівник (FullTimeEmployee)");
            System.out.println("4. Керівник відділу (Manager)");
            System.out.println("5. Стажер (Intern)");
            System.out.println("0. Повернутися до головного меню");
            System.out.print("Ваш вибір: ");

            String typeChoice = scanner.nextLine().trim();
            switch (typeChoice) {
                case "1":
                    createStandardEmployee(scanner, company);
                    return;
                case "2":
                    createContractEmployee(scanner, company);
                    return;
                case "3":
                    createFullTimeEmployee(scanner, company);
                    return;
                case "4":
                    createManager(scanner, company);
                    return;
                case "5":
                    createIntern(scanner, company);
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

    private static void createStandardEmployee(Scanner scanner, Company company) {
        try {
            System.out.println("\n--- Додавання StandardEmployee ---");
            String fullName = readNonEmptyString(scanner, "ПІБ: ");
            String position = readNonEmptyString(scanner, "Посада: ");
            Department department = readDepartment(scanner);
            int age = readInt(scanner, "Вік: ");
            int experienceYears = readInt(scanner, "Стаж роботи (років): ");
            double salary = readDouble(scanner, "Зарплата: ");
            int quantity = readInt(scanner, "Кількість штатних одиниць: ");

            Employee employee = new StandardEmployee(fullName, position, department, age, experienceYears, salary);
            company.addNewEmployee(employee, quantity);
            System.out.println("Працівника StandardEmployee успішно додано до компанії (кількість: " + quantity + ")!");
        } catch (IllegalArgumentException e) {
            System.out.println("Помилка валідації: " + e.getMessage());
        }
    }

    private static void createContractEmployee(Scanner scanner, Company company) {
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
        } catch (IllegalArgumentException e) {
            System.out.println("Помилка валідації: " + e.getMessage());
        }
    }

    private static void createFullTimeEmployee(Scanner scanner, Company company) {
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
        } catch (IllegalArgumentException e) {
            System.out.println("Помилка валідації: " + e.getMessage());
        }
    }

    private static void createManager(Scanner scanner, Company company) {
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
        } catch (IllegalArgumentException e) {
            System.out.println("Помилка валідації: " + e.getMessage());
        }
    }

    private static void createIntern(Scanner scanner, Company company) {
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