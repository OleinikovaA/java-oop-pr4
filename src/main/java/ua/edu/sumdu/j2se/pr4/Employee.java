package ua.edu.sumdu.j2se.pr4;

import java.util.Objects;

/**
 * Клас предметної області, що описує працівника.
 */
public class Employee {

    private String fullName;
    private String position;
    private int age;
    private double salary;

    /**
     * Конструктор з параметрами для ініціалізації об'єкта працівника.
     *
     * @param fullName ПІБ працівника
     * @param position посада
     * @param age      вік
     * @param salary   заробітна плата
     */
    public Employee(String fullName, String position, int age, double salary) {
        this.fullName = fullName;
        this.position = position;
        this.age = age;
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

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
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
                ", age=" + age +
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
                && Double.compare(salary, employee.salary) == 0
                && Objects.equals(fullName, employee.fullName)
                && Objects.equals(position, employee.position);
    }

    @Override
    public int hashCode() {
        return Objects.hash(fullName, position, age, salary);
    }
}