package ua.edu.sumdu.j2se.pr4;

import java.util.Scanner;

/**
 * Драйвер-клас із консольним меню для керування компанією та працівниками.
 * Демонструє роботу статичних членів, конструктора копіювання, enum та агрегації.
 */
public class MainClass {

    /**
     * Точка входу в програму.
     *
     * @param args аргументи командного рядка
     */
    public static void main(String[] args) {
        printHeader();

        Scanner scanner = new Scanner(System.in);
        Company company = initializeCompany(scanner);
        boolean running = true;

        while (running) {
            printMenu();
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    handleCreateEmployee(scanner, company);
                    break;
                case "2":
                    handleCopyLastEmployee(company);
                    break;
                case "3":
                    handlePrintCompanyInfo(company);
                    break;
                case "4":
                    handlePrintStaticCounter();
                    break;
                case "5":
                    running = false;
                    System.out.println("Роботу програми завершено.");
                    break;
                default:
                    System.out.println("Помилка! Оберіть коректний пункт меню (1-5).");
                    break;
            }
        }

        scanner.close();
    }

    /**
     * Виводить інформаційну шапку програми (реалізована виключно в драйвері).
     */
    private static void printHeader() {
        System.out.println("============================================================");
        System.out.println("  Практична робота №6: Статичні члени, агрегація, enum");
        System.out.println("  Варіант: 4 | Виконала: Олейнікова Ангеліна");
        System.out.println("============================================================");
    }

    /**
     * Ініціалізує об'єкт компанії з перевіркою введеної назви.
     *
     * @param scanner сканер для читання з консолі
     * @return створений об'єкт {@link Company}
     */
    private static Company initializeCompany(Scanner scanner) {
        while (true) {
            try {
                String name = readNonEmptyString(scanner, "Введіть назву компанії: ");
                return new Company(name);
            } catch (IllegalArgumentException e) {
                System.out.println("Помилка: " + e.getMessage());
            }
        }
    }

    /**
     * Виводить пункти консольного меню.
     */
    private static void printMenu() {
        System.out.println("\n=== Головне меню ===");
        System.out.println("1. Створити нового працівника та додати до компанії");
        System.out.println("2. Створити копію останнього працівника (конструктор копіювання)");
        System.out.println("3. Вивести інформацію про компанію та всіх працівників");
        System.out.println("4. Показати кількість створених об'єктів Employee (static)");
        System.out.println("5. Завершити роботу");
        System.out.print("Ваш вибір: ");
    }

    /**
     * Створює нового працівника з вибором відділу з enum та додає його до компанії.
     *
     * @param scanner сканер для читання з консолі
     * @param company об'єкт компанії (агрегатор)
     */
    private static void handleCreateEmployee(Scanner scanner, Company company) {
        try {
            System.out.println("\n--- Додавання нового працівника ---");
            String fullName = readNonEmptyString(scanner, "ПІБ: ");
            String position = readNonEmptyString(scanner, "Посада: ");
            Department department = readDepartment(scanner);
            int age = readInt(scanner, "Вік: ");
            int experienceYears = readInt(scanner, "Стаж роботи (років): ");
            double salary = readDouble(scanner, "Зарплата: ");

            Employee employee = new Employee(fullName, position, department, age, experienceYears, salary);
            company.addEmployee(employee);
            System.out.println("Працівника успішно додано до компанії '" + company.getCompanyName() + "'!");
        } catch (IllegalArgumentException e) {
            System.out.println("Помилка валідації даних: " + e.getMessage());
            System.out.println("Об'єкт не створено. Повернення до меню...");
        }
    }

    /**
     * Демонструє роботу конструктора копіювання на останньому доданому працівнику.
     *
     * @param company об'єкт компанії
     */
    private static void handleCopyLastEmployee(Company company) {
        if (company.getStaffSize() == 0) {
            System.out.println("У компанії ще немає працівників для копіювання.");
            return;
        }
        Employee lastEmployee = company.getEmployees().get(company.getStaffSize() - 1);
        Employee copiedEmployee = new Employee(lastEmployee);
        company.addEmployee(copiedEmployee);

        System.out.println("Створено копію працівника: " + copiedEmployee);
        System.out.println("Перевірка рівності (equals): " + lastEmployee.equals(copiedEmployee));
        System.out.println("Перевірка різних посилань (==): " + (lastEmployee == copiedEmployee));
    }

    /**
     * Виводить зведену інформацію про компанію та її працівників.
     *
     * @param company об'єкт компанії
     */
    private static void handlePrintCompanyInfo(Company company) {
        System.out.println("\n=== Інформація про компанію ===");
        System.out.println(company.toString());
        if (company.getStaffSize() == 0) {
            System.out.println("Штат компанії поки порожній.");
            return;
        }
        for (int i = 0; i < company.getStaffSize(); i++) {
            System.out.println((i + 1) + ". " + company.getEmployees().get(i).toString());
        }
    }

    /**
     * Виводить значення статичного лічильника створених об'єктів класу Employee.
     */
    private static void handlePrintStaticCounter() {
        System.out.println("Загальна кількість створених об'єктів Employee: "
                + Employee.getCreatedEmployeesCount());
    }

    /**
     * Дозволяє користувачеві обрати відділ із перерахування {@link Department}.
     *
     * @param scanner сканер для читання з консолі
     * @return обраний елемент {@link Department}
     */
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
}