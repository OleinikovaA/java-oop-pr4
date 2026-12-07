package ua.edu.sumdu.j2se.pr4;

import java.util.Objects;

/**
 * Клас ієрархії, що описує керівника (менеджера) відділу —
 * штатного працівника з підлеглою командою та управлінською надбавкою.
 */
public class Manager extends FullTimeEmployee {

    private int teamSize;
    private double managementAllowance;

    /**
     * Конструктор з параметрами для створення керівника.
     *
     * @param fullName            ПІБ керівника
     * @param position            посада
     * @param department          відділ компанії
     * @param age                 вік
     * @param experienceYears     стаж роботи у роках
     * @param salary              місячний оклад
     * @param annualBonusPercent  відсоток річної премії (0–100%)
     * @param hasMedicalInsurance наявність медичного страхування
     * @param teamSize            кількість підлеглих у команді (1–500)
     * @param managementAllowance щомісячна надбавка за керівництво (>= 0)
     * @throws IllegalArgumentException якщо параметри некоректні
     */
    public Manager(String fullName, String position, Department department,
                   int age, int experienceYears, double salary,
                   double annualBonusPercent, boolean hasMedicalInsurance,
                   int teamSize, double managementAllowance) {
        super(fullName, position, department, age, experienceYears, salary,
                annualBonusPercent, hasMedicalInsurance);
        setTeamSize(teamSize);
        setManagementAllowance(managementAllowance);
    }

    public int getTeamSize() {
        return teamSize;
    }

    public void setTeamSize(int teamSize) {
        if (teamSize < 1 || teamSize > 500) {
            throw new IllegalArgumentException("Розмір команди має бути в межах від 1 до 500 осіб.");
        }
        this.teamSize = teamSize;
    }

    public double getManagementAllowance() {
        return managementAllowance;
    }

    public void setManagementAllowance(double managementAllowance) {
        if (Double.isNaN(managementAllowance) || Double.isInfinite(managementAllowance)
                || managementAllowance < 0) {
            throw new IllegalArgumentException("Управлінська надбавка не може бути від'ємною.");
        }
        this.managementAllowance = managementAllowance;
    }

    /**
     * Обчислює річний дохід керівника з урахуванням окладу, премії та річної надбавки за керівництво.
     *
     * @return сумарний річний дохід керівника
     */
    @Override
    public double calculateAnnualIncome() {
        return super.calculateAnnualIncome() + (managementAllowance * 12);
    }

    @Override
    public String toString() {
        return "Manager{" +
                "fullName='" + getFullName() + '\'' +
                ", position='" + getPosition() + '\'' +
                ", department=" + getDepartment() +
                ", age=" + getAge() +
                ", experienceYears=" + getExperienceYears() +
                ", salary=" + getSalary() +
                ", annualBonusPercent=" + getAnnualBonusPercent() + "%" +
                ", hasMedicalInsurance=" + isHasMedicalInsurance() +
                ", teamSize=" + teamSize +
                ", managementAllowance=" + managementAllowance +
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
        Manager manager = (Manager) o;
        return teamSize == manager.teamSize
                && Double.compare(managementAllowance, manager.managementAllowance) == 0;
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), teamSize, managementAllowance);
    }

    @Override
    public String getEmployeeCategory() {
        return "Керівник відділу";
    }
}