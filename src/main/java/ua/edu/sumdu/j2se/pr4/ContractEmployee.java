package ua.edu.sumdu.j2se.pr4;

import java.util.Objects;

/**
 * Похідний клас, що описує працівника за строковим контрактом.
 */
public class ContractEmployee extends Employee {

    private int contractMonths;
    private double hourlyRate;

    /**
     * Конструктор з параметрами для працівника за контрактом.
     *
     * @param fullName        ПІБ працівника
     * @param position        посада
     * @param department      відділ компанії
     * @param age             вік
     * @param experienceYears стаж роботи у роках
     * @param salary          місячна оплата за контрактом
     * @param contractMonths  тривалість контракту в місяцях (1–60)
     * @param hourlyRate      погодинна ставка для понаднормових робіт
     * @throws IllegalArgumentException якщо параметри некоректні
     */
    public ContractEmployee(String fullName, String position, Department department,
                            int age, int experienceYears, double salary,
                            int contractMonths, double hourlyRate) {
        super(fullName, position, department, age, experienceYears, salary);
        setContractMonths(contractMonths);
        setHourlyRate(hourlyRate);
    }

    public int getContractMonths() {
        return contractMonths;
    }

    public void setContractMonths(int contractMonths) {
        if (contractMonths < 1 || contractMonths > 60) {
            throw new IllegalArgumentException("Тривалість контракту має бути від 1 до 60 місяців.");
        }
        this.contractMonths = contractMonths;
    }

    public double getHourlyRate() {
        return hourlyRate;
    }

    public void setHourlyRate(double hourlyRate) {
        if (Double.isNaN(hourlyRate) || Double.isInfinite(hourlyRate) || hourlyRate <= 0) {
            throw new IllegalArgumentException("Погодинна ставка має бути більшою за 0.");
        }
        this.hourlyRate = hourlyRate;
    }

    /**
     * Обчислює дохід за період дії контракту (не більше 12 місяців на рік).
     *
     * @return дохід за контрактом у межах року
     */
    @Override
    public double calculateAnnualIncome() {
        int effectiveMonths = Math.min(contractMonths, 12);
        return getSalary() * effectiveMonths;
    }

    @Override
    public String toString() {
        return "ContractEmployee{" +
                "fullName='" + getFullName() + '\'' +
                ", position='" + getPosition() + '\'' +
                ", department=" + getDepartment() +
                ", age=" + getAge() +
                ", experienceYears=" + getExperienceYears() +
                ", salary=" + getSalary() +
                ", contractMonths=" + contractMonths +
                ", hourlyRate=" + hourlyRate +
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
        ContractEmployee that = (ContractEmployee) o;
        return contractMonths == that.contractMonths
                && Double.compare(hourlyRate, that.hourlyRate) == 0;
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), contractMonths, hourlyRate);
    }

    @Override
    public String getEmployeeCategory() {
        return "Контрактний працівник";
    }
}