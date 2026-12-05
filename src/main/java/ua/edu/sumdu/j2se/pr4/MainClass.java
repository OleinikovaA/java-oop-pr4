package ua.edu.sumdu.j2se.pr4;

import java.util.ArrayList;
import java.util.Scanner;

/**
 * Драйвер-клас із консольним меню для керування списком працівників
 * та обробкою винятків при введенні даних.
 */
public class MainClass {

    /**
     * Точка входу в програму.
     *
     * @param args аргументи командного рядка
     */
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        ArrayList<Employee> employees = new ArrayList<>();
        boolean running = true;

        while (running) {
            printMenu();
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    handleCreateEmployee(scanner, employees);
                    break;
                case "2":
                    handlePrintEmployees(employees);
                    break;
                case "3":
                    running = false;
                    System.out.println("Роботу програми завершено.");
                    break;
                default:
                    System.out.println("Помилка! Оберіть коректний пункт меню (1, 2 або 3).");
                    break;
            }
        }

        scanner.close();
    }

    /**
     * Виводить пункти консольного меню на екран.
     */
    private static void printMenu() {
        System.out.println("\n=== Головне меню ===");
        System.out.println("1. Створити новий об'єкт");
        System.out.println("2. Вивести інформацію про всі об'єкти");
        System.out.println("3. Завершити роботу");
        System.out.print("Ваш вибір: ");
    }

    /**
     * Зчитує дані працівника, створює об'єкт із перевіркою бізнес-логіки
     * та обробляє винятки без аварійного завершення програми.
     *
     * @param scanner   сканер для читання з консолі
     * @param employees список працівників
     */
    private static void handleCreateEmployee(Scanner scanner, ArrayList<Employee> employees) {
        try {
            System.out.println("\n--- Додавання нового працівника ---");
            String fullName = readNonEmptyString(scanner, "ПІБ: ");
            String position = readNonEmptyString(scanner, "Посада: ");
            String department = readNonEmptyString(scanner, "Відділ: ");
            int age = readInt(scanner, "Вік: ");
            int experienceYears = readInt(scanner, "Стаж роботи (років): ");
            double salary = readDouble(scanner, "Зарплата: ");

            Employee employee = new Employee(fullName, position, department, age, experienceYears, salary);
            employees.add(employee);
            System.out.println("Працівника успішно додано до списку!");
        } catch (IllegalArgumentException e) {
            System.out.println("Помилка валідації даних: " + e.getMessage());
            System.out.println("Об'єкт не створено. Повернення до меню...");
        }
    }

    /**
     * Виводить інформацію про всіх створених працівників у консоль.
     *
     * @param employees список працівників
     */
    private static void handlePrintEmployees(ArrayList<Employee> employees) {
        System.out.println("\n=== Список працівників ===");
        if (employees.isEmpty()) {
            System.out.println("Список порожній. Спочатку додайте хоча б одного працівника.");
            return;
        }
        for (int i = 0; i < employees.size(); i++) {
            System.out.println((i + 1) + ". " + employees.get(i).toString());
        }
    }

    /**
     * Зчитує непорожній рядок з клавіатури.
     *
     * @param scanner сканер для читання з консолі
     * @param prompt  текст підказки
     * @return непорожній рядок
     */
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

    /**
     * Зчитує ціле число з обробкою нечислового введення.
     *
     * @param scanner сканер для читання з консолі
     * @param prompt  текст підказки
     * @return ціле число
     */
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

    /**
     * Зчитує дійсне число з обробкою нечислового введення.
     *
     * @param scanner сканер для читання з консолі
     * @param prompt  текст підказки
     * @return дійсне число
     */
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