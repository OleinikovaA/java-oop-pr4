package ua.edu.sumdu.j2se.pr4;

import java.util.Objects;

/**
 * Клас предметної області, що описує працівника компанії.
 */
public class Employee {

    private String fullName;
    private String position;
    private String department;
    private int age;
    private int experienceYears;
    private double salary;

    /**
     * Конструктор з параметрами для ініціалізації об'єкта працівника.
     *
     * @param fullName        ПІБ працівника
     * @param position        посада
     * @param department      відділ
     * @param age             вік
     * @param experienceYears стаж роботи у роках
     * @param salary          заробітна плата
     */
    public Employee(String fullName, String position, String department,
                    int age, int experienceYears, double salary) {
        this.fullName = fullName;
        this.position = position;
        this.department = department;
        this.age = age;
        this.experienceYears = experienceYears;
        this.salary = salary;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getPosition() {
        return position;
    }

    public void setPosition(String position) {
        this.position = position;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public int getExperienceYears() {
        return experienceYears;
    }

    public void setExperienceYears(int experienceYears) {
        this.experienceYears = experienceYears;
    }

    public double getSalary() {
        return salary;
    }

    public void setSalary(double salary) {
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