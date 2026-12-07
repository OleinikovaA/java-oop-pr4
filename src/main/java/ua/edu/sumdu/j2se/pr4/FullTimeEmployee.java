package ua.edu.sumdu.j2se.pr4;

import java.util.Objects;

/**
 * Похідний клас, що описує штатного працівника компанії на повну ставку.
 */
public class FullTimeEmployee extends Employee {

    private double annualBonusPercent;
    private boolean hasMedicalInsurance;

    /**
     * Конструктор з параметрами для штатного працівника.
     *
     * @param fullName            ПІБ працівника
     * @param position            посада
     * @param department          відділ компанії
     * @param age                 вік
     * @param experienceYears     стаж роботи у роках
     * @param salary              місячний оклад
     * @param annualBonusPercent  відсоток річної премії (0–100%)
     * @param hasMedicalInsurance наявність медичного страхування
     * @throws IllegalArgumentException якщо параметри некоректні
     */
    public FullTimeEmployee(String fullName, String position, Department department,
                            int age, int experienceYears, double salary,
                            double annualBonusPercent, boolean hasMedicalInsurance) {
        super(fullName, position, department, age, experienceYears, salary);
        setAnnualBonusPercent(annualBonusPercent);
        this.hasMedicalInsurance = hasMedicalInsurance;
    }

    public double getAnnualBonusPercent() {
        return annualBonusPercent;
    }

    public void setAnnualBonusPercent(double annualBonusPercent) {
        if (Double.isNaN(annualBonusPercent) || Double.isInfinite(annualBonusPercent)
                || annualBonusPercent < 0 || annualBonusPercent > 100) {
            throw new IllegalArgumentException("Відсоток річної премії має бути в межах від 0 до 100.");
        }
        this.annualBonusPercent = annualBonusPercent;
    }

    public boolean isHasMedicalInsurance() {
        return hasMedicalInsurance;
    }

    public void setHasMedicalInsurance(boolean hasMedicalInsurance) {
        this.hasMedicalInsurance = hasMedicalInsurance;
    }

    /**
     * Обчислює річний дохід штатного працівника з урахуванням річної премії.
     *
     * @return річний дохід із премією
     */
    @Override
    public double calculateAnnualIncome() {
        double baseAnnual = super.calculateAnnualIncome();
        return baseAnnual + (baseAnnual * annualBonusPercent / 100.0);
    }

    @Override
    public String toString() {
        return "FullTimeEmployee{" +
                "fullName='" + getFullName() + '\'' +
                ", position='" + getPosition() + '\'' +
                ", department=" + getDepartment() +
                ", age=" + getAge() +
                ", experienceYears=" + getExperienceYears() +
                ", salary=" + getSalary() +
                ", annualBonusPercent=" + annualBonusPercent + "%" +
                ", hasMedicalInsurance=" + hasMedicalInsurance +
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
        if (!super.equals(o)) {
            return false;
        }
        FullTimeEmployee that = (FullTimeEmployee) o;
        return Double.compare(annualBonusPercent, that.annualBonusPercent) == 0
                && hasMedicalInsurance == that.hasMedicalInsurance;
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), annualBonusPercent, hasMedicalInsurance);
    }

    @Override
    public String getEmployeeCategory() {
        return "Штатний працівник";
    }
}