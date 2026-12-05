package ua.edu.sumdu.j2se.pr4;

import java.util.ArrayList;
import java.util.Scanner;

/**
 * Драйвер-клас для демонстрації роботи з колекцією об'єктів Employee.
 */
public class MainClass {

    /**
     * Точка входу в програму.
     *
     * @param args аргументи командного рядка
     */
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        int count = readPositiveInt(scanner, "Введіть кількість працівників: ");
        ArrayList<Employee> employees = new ArrayList<>();

        for (int i = 0; i < count; i++) {
            System.out.println("\n--- Працівник #" + (i + 1) + " ---");
            String fullName = readNonEmptyString(scanner, "ПІБ: ");
            String position = readNonEmptyString(scanner, "Посада: ");
            int age = readPositiveInt(scanner, "Вік: ");
            double salary = readNonNegativeDouble(scanner, "Зарплата: ");

            Employee employee = new Employee(fullName, position, age, salary);
            employees.add(employee);
        }

        System.out.println("\n=== Список створених працівників ===");
        for (Employee employee : employees) {
            System.out.println(employee.toString());
        }

        if (employees.size() >= 2) {
            System.out.println("\nПорівняння першого та другого працівника (equals): "
                    + employees.get(0).equals(employees.get(1)));
        }

        scanner.close();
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

    private static int readPositiveInt(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            try {
                int value = Integer.parseInt(line);
                if (value > 0) {
                    return value;
                }
                System.out.println("Помилка! Введіть ціле додатне число більше 0.");
            } catch (NumberFormatException e) {
                System.out.println("Помилка! Введіть коректне ціле число.");
            }
        }
    }

    private static double readNonNegativeDouble(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim().replace(',', '.');
            try {
                double value = Double.parseDouble(line);
                if (value >= 0) {
                    return value;
                }
                System.out.println("Помилка! Значення не може бути від'ємним.");
            } catch (NumberFormatException e) {
                System.out.println("Помилка! Введіть коректне число.");
            }
        }
    }
}