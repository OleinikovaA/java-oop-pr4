package ua.edu.sumdu.j2se.pr4;

import java.util.ArrayList;
import java.util.Objects;

/**
 * Клас предметної області, що описує компанію та агрегує список працівників.
 */
public class Company {

    private String companyName;
    private ArrayList<Employee> employees;

    /**
     * Конструктор для створення компанії з порожнім списком працівників.
     *
     * @param companyName назва компанії
     * @throws IllegalArgumentException якщо назва компанії порожня або null
     */
    public Company(String companyName) {
        setCompanyName(companyName);
        this.employees = new ArrayList<>();
    }

    /**
     * Конструктор для створення компанії на основі вже існуючого списку працівників (агрегація).
     *
     * @param companyName назва компанії
     * @param employees   зовнішній список працівників
     * @throws IllegalArgumentException якщо назва або список дорівнюють null
     */
    public Company(String companyName, ArrayList<Employee> employees) {
        setCompanyName(companyName);
        setEmployees(employees);
    }

    /**
     * Повертає назву компанії.
     *
     * @return назва компанії
     */
    public String getCompanyName() {
        return companyName;
    }

    /**
     * Встановлює назву компанії.
     *
     * @param companyName назва компанії
     * @throws IllegalArgumentException якщо назва порожня або null
     */
    public void setCompanyName(String companyName) {
        if (companyName == null || companyName.trim().isEmpty()) {
            throw new IllegalArgumentException("Назва компанії не може бути порожньою.");
        }
        this.companyName = companyName.trim();
    }

    /**
     * Повертає список працівників компанії.
     *
     * @return список об'єктів {@link Employee}
     */
    public ArrayList<Employee> getEmployees() {
        return employees;
    }

    /**
     * Встановлює список працівників компанії.
     *
     * @param employees список працівників
     * @throws IllegalArgumentException якщо список дорівнює null
     */
    public void setEmployees(ArrayList<Employee> employees) {
        if (employees == null) {
            throw new IllegalArgumentException("Список працівників не може дорівнювати null.");
        }
        this.employees = employees;
    }

    /**
     * Додає існуючого працівника до штату компанії.
     *
     * @param employee об'єкт працівника
     * @throws IllegalArgumentException якщо працівник дорівнює null
     */
    public void addEmployee(Employee employee) {
        if (employee == null) {
            throw new IllegalArgumentException("Неможливо додати null замість працівника.");
        }
        employees.add(employee);
    }

    /**
     * Повертає кількість працівників у цій компанії.
     *
     * @return кількість працівників у штаті
     */
    public int getStaffSize() {
        return employees.size();
    }

    /**
     * Обчислює загальний фонд заробітної плати компанії без використання Stream API.
     *
     * @return сумарна зарплата всіх працівників
     */
    public double calculateTotalSalary() {
        double total = 0.0;
        for (int i = 0; i < employees.size(); i++) {
            total += employees.get(i).getSalary();
        }
        return total;
    }

    @Override
    public String toString() {
        return "Company{" +
                "companyName='" + companyName + '\'' +
                ", staffSize=" + employees.size() +
                ", totalSalary=" + calculateTotalSalary() +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Company company = (Company) o;
        return Objects.equals(companyName, company.companyName)
                && Objects.equals(employees, company.employees);
    }

    @Override
    public int hashCode() {
        return Objects.hash(companyName, employees);
    }
}