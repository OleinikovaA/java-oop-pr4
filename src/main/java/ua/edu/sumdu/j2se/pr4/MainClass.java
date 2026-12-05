package ua.edu.sumdu.j2se.pr4;

import java.util.ArrayList;
import java.util.Scanner;

/**
 * Драйвер-клас із консольним меню для демонстрації успадкування та поліморфізму.
 * Зберігає об'єкти базового та похідних класів у єдиній колекції ArrayList.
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
        ArrayList<Employee> employees = new ArrayList<>();
        boolean running = true;

        while (running) {
            printMenu();
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    handleCreateBaseEmployee(scanner, employees);
                    break;
                case "2":
                    handleCreateContractEmployee(scanner, employees);
                    break;
                case "3":
                    handleCreateFullTimeEmployee(scanner, employees);
                    break;
                case "4":
                    handlePrintAllPolymorphic(employees);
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
     * Виводить інформаційну шапку програми.
     */
    private static void printHeader() {
        System.out.println("============================================================");
        System.out.println("  Практична робота №7: Наслідування, поліморфізм, ArrayList");
        System.out.println("  Варіант: 4 | Виконала: Олейнікова Ангеліна");
        System.out.println("============================================================");
    }

    /**
     * Виводить пункти консольного меню.
     */
    private static void printMenu() {
        System.out.println("\n=== Головне меню ===");
        System.out.println("1. Створити базового працівника (Employee)");
        System.out.println("2. Створити контрактного працівника (ContractEmployee)");
        System.out.println("3. Створити штатного працівника (FullTimeEmployee)");
        System.out.println("4. Вивести інформацію про всіх працівників (поліморфізм)");
        System.out.println("5. Завершити роботу");
        System.out.print("Ваш вибір: ");
    }

    /**
     * Створює об'єкт базового класу Employee та додає його до списку.
     */
    private static void handleCreateBaseEmployee(Scanner scanner, ArrayList<Employee> employees) {
        try {
            System.out.println("\n--- Новий базовий працівник (Employee) ---");
            String fullName = readNonEmptyString(scanner, "ПІБ: ");
            String position = readNonEmptyString(scanner, "Посада: ");
            Department department = readDepartment(scanner);
            int age = readInt(scanner, "Вік: ");
            int experienceYears = readInt(scanner, "Стаж роботи (років): ");
            double salary = readDouble(scanner, "Зарплата: ");

            Employee employee = new Employee(fullName, position, department, age, experienceYears, salary);
            employees.add(employee);
            System.out.println("Базового працівника успішно додано!");
        } catch (IllegalArgumentException e) {
            System.out.println("Помилка валідації: " + e.getMessage());
        }
    }

    /**
     * Створює об'єкт похідного класу ContractEmployee та додає його до спільного списку.
     */
    private static void handleCreateContractEmployee(Scanner scanner, ArrayList<Employee> employees) {
        try {
            System.out.println("\n--- Новий контрактний працівник (ContractEmployee) ---");
            String fullName = readNonEmptyString(scanner, "ПІБ: ");
            String position = readNonEmptyString(scanner, "Посада: ");
            Department department = readDepartment(scanner);
            int age = readInt(scanner, "Вік: ");
            int experienceYears = readInt(scanner, "Стаж роботи (років): ");
            double salary = readDouble(scanner, "Місячна оплата за контрактом: ");
            int contractMonths = readInt(scanner, "Тривалість контракту (місяців, 1-60): ");
            double hourlyRate = readDouble(scanner, "Погодинна ставка: ");

            Employee contractEmployee = new ContractEmployee(
                    fullName, position, department, age, experienceYears, salary,
                    contractMonths, hourlyRate
            );
            employees.add(contractEmployee);
            System.out.println("Контрактного працівника успішно додано!");
        } catch (IllegalArgumentException e) {
            System.out.println("Помилка валідації: " + e.getMessage());
        }
    }

    /**
     * Створює об'єкт похідного класу FullTimeEmployee та додає його до спільного списку.
     */
    private static void handleCreateFullTimeEmployee(Scanner scanner, ArrayList<Employee> employees) {
        try {
            System.out.println("\n--- Новий штатний працівник (FullTimeEmployee) ---");
            String fullName = readNonEmptyString(scanner, "ПІБ: ");
            String position = readNonEmptyString(scanner, "Посада: ");
            Department department = readDepartment(scanner);
            int age = readInt(scanner, "Вік: ");
            int experienceYears = readInt(scanner, "Стаж роботи (років): ");
            double salary = readDouble(scanner, "Місячний оклад: ");
            double annualBonusPercent = readDouble(scanner, "Річна премія (%): ");
            boolean hasInsurance = readBoolean(scanner, "Наявність медстрахування (true/false): ");

            Employee fullTimeEmployee = new FullTimeEmployee(
                    fullName, position, department, age, experienceYears, salary,
                    annualBonusPercent, hasInsurance
            );
            employees.add(fullTimeEmployee);
            System.out.println("Штатного працівника успішно додано!");
        } catch (IllegalArgumentException e) {
            System.out.println("Помилка валідації: " + e.getMessage());
        }
    }

    /**
     * Демонструє поліморфізм: обходить єдиний список ArrayList<Employee> через посилання
     * базового типу та викликає перевизначені методи toString() і calculateAnnualIncome().
     */
    private static void handlePrintAllPolymorphic(ArrayList<Employee> employees) {
        System.out.println("\n=== Список усіх працівників (поліморфний вивід) ===");
        if (employees.isEmpty()) {
            System.out.println("Список порожній. Спочатку додайте хоча б одного працівника.");
            return;
        }

        double totalAnnualBudget = 0.0;
        for (int i = 0; i < employees.size(); i++) {
            Employee emp = employees.get(i);
            System.out.println((i + 1) + ". [" + emp.getClass().getSimpleName() + "] " + emp.toString());
            totalAnnualBudget += emp.calculateAnnualIncome();
        }
        System.out.println("Загальний річний фонд оплати праці всіх працівників: " + totalAnnualBudget);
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