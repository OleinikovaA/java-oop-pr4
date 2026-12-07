package ua.edu.sumdu.j2se.pr4;

/**
 * Конкретна реалізація штатного спеціаліста загального профілю,
 * що успадковує абстрактний базовий клас {@link Employee}.
 */
public class StandardEmployee extends Employee {

    public StandardEmployee(String fullName, String position, Department department,
                            int age, int experienceYears, double salary) {
        super(fullName, position, department, age, experienceYears, salary);
    }

    @Override
    public String getEmployeeCategory() {
        return "Загальний спеціаліст";
    }

    @Override
    public String toString() {
        return "StandardEmployee{" + super.toString() + "}";
    }
}