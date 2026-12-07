package ua.edu.sumdu.j2se.pr4;

import java.util.Objects;

/**
 * Клас ієрархії, що описує стажера (практиканта) —
 * контрактного працівника, закріпленого за наставником.
 */
public class Intern extends ContractEmployee {

    private String mentorName;
    private String university;

    /**
     * Конструктор з параметрами для створення стажера.
     *
     * @param fullName       ПІБ стажера
     * @param position       посада (напрям стажування)
     * @param department     відділ компанії
     * @param age            вік
     * @param experienceYears стаж роботи у роках
     * @param salary         місячна стипендія/оплата за контрактом
     * @param contractMonths тривалість стажування в місяцях (1–60)
     * @param hourlyRate     погодинна ставка
     * @param mentorName     ПІБ ментора (наставника)
     * @param university     назва закладу освіти
     * @throws IllegalArgumentException якщо параметри некоректні
     */
    public Intern(String fullName, String position, Department department,
                  int age, int experienceYears, double salary,
                  int contractMonths, double hourlyRate,
                  String mentorName, String university) {
        super(fullName, position, department, age, experienceYears, salary,
                contractMonths, hourlyRate);
        setMentorName(mentorName);
        setUniversity(university);
    }

    public String getMentorName() {
        return mentorName;
    }

    public void setMentorName(String mentorName) {
        if (mentorName == null || mentorName.trim().isEmpty()) {
            throw new IllegalArgumentException("ПІБ ментора не може бути порожнім.");
        }
        this.mentorName = mentorName.trim();
    }

    public String getUniversity() {
        return university;
    }

    public void setUniversity(String university) {
        if (university == null || university.trim().isEmpty()) {
            throw new IllegalArgumentException("Назва університету не може бути порожньою.");
        }
        this.university = university.trim();
    }

    @Override
    public String toString() {
        return "Intern{" +
                "fullName='" + getFullName() + '\'' +
                ", position='" + getPosition() + '\'' +
                ", department=" + getDepartment() +
                ", age=" + getAge() +
                ", experienceYears=" + getExperienceYears() +
                ", salary=" + getSalary() +
                ", contractMonths=" + getContractMonths() +
                ", hourlyRate=" + getHourlyRate() +
                ", mentorName='" + mentorName + '\'' +
                ", university='" + university + '\'' +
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
        Intern intern = (Intern) o;
        return Objects.equals(mentorName, intern.mentorName)
                && Objects.equals(university, intern.university);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), mentorName, university);
    }

    @Override
    public String getEmployeeCategory() {
        return "Стажер";
    }
}