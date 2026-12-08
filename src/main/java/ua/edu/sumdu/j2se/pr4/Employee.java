package ua.edu.sumdu.j2se.pr4;

import java.util.Objects;
import java.util.UUID;
import ua.edu.sumdu.j2se.pr4.exception.InvalidFieldValueException;

/**
 * Абстрактний базовий клас, що описує загальні характеристики працівника компанії
 * та визначає природний порядок сортування за ПІБ ({@link Comparable}).
 */
public abstract class Employee implements Comparable<Employee>, Identifiable {

    private final UUID uuid;
    private String fullName;
    private String position;
    private Department department;
    private int age;
    private int experienceYears;
    private double salary;

    public Employee(String fullName, String position, Department department,
                    int age, int experienceYears, double salary) {
        this.uuid = UUID.randomUUID();
        setFullName(fullName);
        setPosition(position);
        setDepartment(department);
        setAge(age);
        setExperienceYears(experienceYears);
        setSalary(salary);
    }

    @Override
    public UUID getUuid() {
        return uuid;
    }

    /**
     * Повертає стисле подання об'єкта (тип, ПІБ та UUID) для списків.
     *
     * @return короткий рядок опису працівника
     */
    public String toShortString() {
        return getClass().getSimpleName() + ": " + fullName + " | UUID: " + uuid;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        if (fullName == null || fullName.trim().isEmpty()) {
            throw new InvalidFieldValueException("ПІБ працівника не може бути порожнім.");
        }
        this.fullName = fullName.trim();
    }

    public String getPosition() {
        return position;
    }

    public void setPosition(String position) {
        if (position == null || position.trim().isEmpty()) {
            throw new InvalidFieldValueException("Посада працівника не може бути порожньою.");
        }
        this.position = position.trim();
    }

    public Department getDepartment() {
        return department;
    }

    public void setDepartment(Department department) {
        if (department == null) {
            throw new InvalidFieldValueException("Відділ не може бути null.");
        }
        this.department = department;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        if (age < 16 || age > 100) {
            throw new InvalidFieldValueException("Вік працівника має бути в межах від 16 до 100 років.");
        }
        this.age = age;
    }

    public int getExperienceYears() {
        return experienceYears;
    }

    public void setExperienceYears(int experienceYears) {
        if (experienceYears < 0 || experienceYears > 80) {
            throw new InvalidFieldValueException("Стаж роботи має бути в межах від 0 до 80 років.");
        }
        this.experienceYears = experienceYears;
    }

    public double getSalary() {
        return salary;
    }

    public void setSalary(double salary) {
        if (salary < 0) {
            throw new InvalidFieldValueException("Зарплата не може бути від'ємною.");
        }
        this.salary = salary;
    }

    /**
     * Обчислює річний дохід працівника.
     *
     * @return річний дохід
     */
    public double calculateAnnualIncome() {
        return salary * 12.0;
    }

    /**
     * Повертає текстову назву категорії працівника в ієрархії.
     *
     * @return категорія працівника
     */
    public abstract String getEmployeeCategory();

    /**
     * Порівнює працівників за ПІБ без урахування регістру (основний критерій),
     * а у разі збігу ПІБ — за посадою та розміром зарплати для стабільності.
     *
     * @param other інший об'єкт ієрархії {@link Employee}
     * @return від'ємне число, нуль або додатне число згідно з контрактом {@link Comparable}
     */
    @Override
    public int compareTo(Employee other) {
        if (other == null) {
            throw new NullPointerException("Неможливо порівняти об'єкт Employee з null.");
        }
        int nameComparison = this.fullName.compareToIgnoreCase(other.fullName);
        if (nameComparison != 0) {
            return nameComparison;
        }
        int exactNameComparison = this.fullName.compareTo(other.fullName);
        if (exactNameComparison != 0) {
            return exactNameComparison;
        }
        int positionComparison = this.position.compareToIgnoreCase(other.position);
        if (positionComparison != 0) {
            return positionComparison;
        }
        return Double.compare(this.salary, other.salary);
    }

    @Override
    public String toString() {
        return "uuid=" + uuid
                + ", fullName='" + fullName + '\''
                + ", position='" + position + '\''
                + ", department=" + department
                + ", age=" + age
                + ", experienceYears=" + experienceYears
                + ", salary=" + salary;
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
                && Double.compare(employee.salary, salary) == 0
                && Objects.equals(fullName, employee.fullName)
                && Objects.equals(position, employee.position)
                && department == employee.department;
    }

    @Override
    public int hashCode() {
        return Objects.hash(fullName, position, department, age, experienceYears, salary);
    }
}