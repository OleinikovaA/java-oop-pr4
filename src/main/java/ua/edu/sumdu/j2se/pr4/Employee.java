package ua.edu.sumdu.j2se.pr4;

import java.util.Objects;

/**
 * Клас предметної області, що описує працівника компанії
 * із перевіркою вхідних даних, підрахунком створених екземплярів
 * та підтримкою копіювання.
 */
public class Employee {

    private static int createdEmployeesCount = 0;

    private String fullName;
    private String position;
    private Department department;
    private int age;
    private int experienceYears;
    private double salary;

    /**
     * Конструктор з параметрами для створення працівника з валідацією полів.
     *
     * @param fullName        ПІБ працівника (не може бути порожнім або null)
     * @param position        посада (не може бути порожньою або null)
     * @param department      відділ компанії (не може бути null)
     * @param age             вік працівника (від 16 до 100 років)
     * @param experienceYears стаж роботи у роках (від 0 і менше за вік)
     * @param salary          заробітна плата (не може бути від'ємною)
     * @throws IllegalArgumentException якщо будь-який із параметрів є некоректним
     */
    public Employee(String fullName, String position, Department department,
                    int age, int experienceYears, double salary) {
        setFullName(fullName);
        setPosition(position);
        setDepartment(department);
        setAge(age);
        setExperienceYears(experienceYears);
        setSalary(salary);
        createdEmployeesCount++;
    }

    /**
     * Конструктор копіювання, що створює глибоку копію існуючого працівника.
     *
     * @param other об'єкт працівника для копіювання
     * @throws IllegalArgumentException якщо переданий об'єкт дорівнює null
     */
    public Employee(Employee other) {
        if (other == null) {
            throw new IllegalArgumentException("Об'єкт для копіювання не може дорівнювати null.");
        }
        this.fullName = other.fullName;
        this.position = other.position;
        this.department = other.department;
        this.age = other.age;
        this.experienceYears = other.experienceYears;
        this.salary = other.salary;
        createdEmployeesCount++;
    }

    /**
     * Повертає загальну кількість створених об'єктів класу Employee.
     *
     * @return кількість створених працівників
     */
    public static int getCreatedEmployeesCount() {
        return createdEmployeesCount;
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
     * Повертає відділ працівника.
     *
     * @return елемент перерахування {@link Department}
     */
    public Department getDepartment() {
        return department;
    }

    /**
     * Встановлює відділ працівника.
     *
     * @param department відділ компанії
     * @throws IllegalArgumentException якщо відділ дорівнює null
     */
    public void setDepartment(Department department) {
        if (department == null) {
            throw new IllegalArgumentException("Відділ компанії не може дорівнювати null.");
        }
        this.department = department;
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
                ", department=" + department +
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
                && department == employee.department;
    }

    @Override
    public int hashCode() {
        return Objects.hash(fullName, position, department, age, experienceYears, salary);
    }
}