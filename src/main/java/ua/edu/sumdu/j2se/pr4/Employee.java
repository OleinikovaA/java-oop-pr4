package ua.edu.sumdu.j2se.pr4;

import java.util.Objects;

/**
 * Базовий клас предметної області, що описує працівника компанії.
 */
public class Employee {

    private String fullName;
    private String position;
    private Department department;
    private int age;
    private int experienceYears;
    private double salary;

    /**
     * Конструктор з параметрами для створення працівника з валідацією полів.
     *
     * @param fullName        ПІБ працівника
     * @param position        посада
     * @param department      відділ компанії
     * @param age             вік працівника (16–100 років)
     * @param experienceYears стаж роботи у роках
     * @param salary          місячна ставка / базова зарплата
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
    }

    /**
     * Конструктор копіювання.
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
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        if (fullName == null || fullName.trim().isEmpty()) {
            throw new IllegalArgumentException("ПІБ працівника не може бути порожнім.");
        }
        this.fullName = fullName.trim();
    }

    public String getPosition() {
        return position;
    }

    public void setPosition(String position) {
        if (position == null || position.trim().isEmpty()) {
            throw new IllegalArgumentException("Посада не може бути порожньою.");
        }
        this.position = position.trim();
    }

    public Department getDepartment() {
        return department;
    }

    public void setDepartment(Department department) {
        if (department == null) {
            throw new IllegalArgumentException("Відділ компанії не може дорівнювати null.");
        }
        this.department = department;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        if (age < 16 || age > 100) {
            throw new IllegalArgumentException("Вік працівника має бути в межах від 16 до 100 років.");
        }
        if (this.experienceYears > age - 14) {
            throw new IllegalArgumentException("Вік не може суперечити вказаному стажу роботи.");
        }
        this.age = age;
    }

    public int getExperienceYears() {
        return experienceYears;
    }

    public void setExperienceYears(int experienceYears) {
        if (experienceYears < 0) {
            throw new IllegalArgumentException("Стаж роботи не може бути від'ємним.");
        }
        if (this.age > 0 && experienceYears > this.age - 14) {
            throw new IllegalArgumentException("Стаж роботи не може перевищувати (вік - 14) років.");
        }
        this.experienceYears = experienceYears;
    }

    public double getSalary() {
        return salary;
    }

    public void setSalary(double salary) {
        if (Double.isNaN(salary) || Double.isInfinite(salary) || salary < 0) {
            throw new IllegalArgumentException("Заробітна плата не може бути від'ємною.");
        }
        this.salary = salary;
    }

    /**
     * Обчислює базовий річний дохід працівника (12 місячних окладів).
     *
     * @return річний дохід
     */
    public double calculateAnnualIncome() {
        return salary * 12;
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
                ", annualIncome=" + calculateAnnualIncome() +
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