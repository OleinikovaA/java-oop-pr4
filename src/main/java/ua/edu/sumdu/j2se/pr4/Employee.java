package ua.edu.sumdu.j2se.pr4;

import java.util.Objects;

/**
 * Клас предметної області, що описує працівника компанії
 * із перевіркою коректності вхідних даних.
 */
public class Employee {

    private String fullName;
    private String position;
    private String department;
    private int age;
    private int experienceYears;
    private double salary;

    /**
     * Конструктор з параметрами для створення працівника з валідацією полів.
     *
     * @param fullName        ПІБ працівника (не може бути порожнім або null)
     * @param position        посада (не може бути порожньою або null)
     * @param department      відділ (не може бути порожнім або null)
     * @param age             вік працівника (від 16 до 100 років)
     * @param experienceYears стаж роботи у роках (від 0 і менше за вік)
     * @param salary          заробітна плата (не може бути від'ємною)
     * @throws IllegalArgumentException якщо будь-який із параметрів є некоректним
     */
    public Employee(String fullName, String position, String department,
                    int age, int experienceYears, double salary) {
        setFullName(fullName);
        setPosition(position);
        setDepartment(department);
        setAge(age);
        setExperienceYears(experienceYears);
        setSalary(salary);
    }

    /**
     * Повертає ПІБ працівника.
     *
     * @return ПІБ працівника
     */
    public String getFullName() {
        return fullName;
    }

    /**
     * Встановлює ПІБ працівника.
     *
     * @param fullName ПІБ працівника
     * @throws IllegalArgumentException якщо ПІБ дорівнює null або є порожнім рядком
     */
    public void setFullName(String fullName) {
        if (fullName == null || fullName.trim().isEmpty()) {
            throw new IllegalArgumentException("ПІБ працівника не може бути порожнім.");
        }
        this.fullName = fullName.trim();
    }

    /**
     * Повертає посаду працівника.
     *
     * @return назва посади
     */
    public String getPosition() {
        return position;
    }

    /**
     * Встановлює посаду працівника.
     *
     * @param position назва посади
     * @throws IllegalArgumentException якщо посада дорівнює null або є порожнім рядком
     */
    public void setPosition(String position) {
        if (position == null || position.trim().isEmpty()) {
            throw new IllegalArgumentException("Посада не може бути порожньою.");
        }
        this.position = position.trim();
    }

    /**
     * Повертає назву відділу.
     *
     * @return назва відділу
     */
    public String getDepartment() {
        return department;
    }

    /**
     * Встановлює назву відділу.
     *
     * @param department назва відділу
     * @throws IllegalArgumentException якщо відділ дорівнює null або є порожнім рядком
     */
    public void setDepartment(String department) {
        if (department == null || department.trim().isEmpty()) {
            throw new IllegalArgumentException("Відділ не може бути порожнім.");
        }
        this.department = department.trim();
    }

    /**
     * Повертає вік працівника.
     *
     * @return вік у роках
     */
    public int getAge() {
        return age;
    }

    /**
     * Встановлює вік працівника.
     *
     * @param age вік працівника
     * @throws IllegalArgumentException якщо вік менший за 16 або більший за 100
     */
    public void setAge(int age) {
        if (age < 16 || age > 100) {
            throw new IllegalArgumentException("Вік працівника має бути в межах від 16 до 100 років.");
        }
        if (this.experienceYears > age - 14) {
            throw new IllegalArgumentException("Вік не може суперечити вказаному стажу роботи.");
        }
        this.age = age;
    }

    /**
     * Повертає стаж роботи працівника.
     *
     * @return стаж у роках
     */
    public int getExperienceYears() {
        return experienceYears;
    }

    /**
     * Встановлює стаж роботи працівника.
     *
     * @param experienceYears стаж у роках
     * @throws IllegalArgumentException якщо стаж від'ємний або перевищує допустимий для даного віку
     */
    public void setExperienceYears(int experienceYears) {
        if (experienceYears < 0) {
            throw new IllegalArgumentException("Стаж роботи не може бути від'ємним.");
        }
        if (this.age > 0 && experienceYears > this.age - 14) {
            throw new IllegalArgumentException("Стаж роботи не може перевищувати (вік - 14) років.");
        }
        this.experienceYears = experienceYears;
    }

    /**
     * Повертає заробітну плату працівника.
     *
     * @return розмір зарплати
     */
    public double getSalary() {
        return salary;
    }

    /**
     * Встановлює заробітну плату працівника.
     *
     * @param salary розмір зарплати
     * @throws IllegalArgumentException якщо зарплата від'ємна або не є коректним числом
     */
    public void setSalary(double salary) {
        if (Double.isNaN(salary) || Double.isInfinite(salary) || salary < 0) {
            throw new IllegalArgumentException("Заробітна плата не може бути від'ємною.");
        }
        this.salary = salary;
    }

    @Override
    public String toString() {
        return "Employee{" +
                "fullName='" + fullName + '\'' +
                ", position='" + position + '\'' +
                ", department='" + department + '\'' +
                ", age=" + age +
                ", experienceYears=" + experienceYears +
                ", salary=" + salary +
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
        Employee employee = (Employee) o;
        return age == employee.age
                && experienceYears == employee.experienceYears
                && Double.compare(salary, employee.salary) == 0
                && Objects.equals(fullName, employee.fullName)
                && Objects.equals(position, employee.position)
                && Objects.equals(department, employee.department);
    }

    @Override
    public int hashCode() {
        return Objects.hash(fullName, position, department, age, experienceYears, salary);
    }
}