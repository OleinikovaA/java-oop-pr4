package ua.edu.sumdu.j2se.pr4;

import java.util.ArrayList;
import java.util.Objects;
import java.util.UUID;
import ua.edu.sumdu.j2se.pr4.exception.InvalidFieldValueException;
import ua.edu.sumdu.j2se.pr4.exception.ObjectNotFoundException;

/**
 * Клас-контейнер (агрегація), що представляє компанію та зберігає колекцію працівників
 * ієрархії {@link Employee} разом із кількістю штатних одиниць для кожної позиції.
 */
public class Company {

    private String name;
    private String industry;
    private String location;
    private final ArrayList<Employee> employees;
    private final ArrayList<Integer> quantities;

    /**
     * Конструктор із параметрами для створення компанії.
     *
     * @param name     назва компанії
     * @param industry галузь діяльності
     * @param location місто / локація головного офісу
     */
    public Company(String name, String industry, String location) {
        setName(name);
        setIndustry(industry);
        setLocation(location);
        this.employees = new ArrayList<>();
        this.quantities = new ArrayList<>();
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Назва компанії не може бути порожньою");
        }
        this.name = name.trim();
    }

    public String getIndustry() {
        return industry;
    }

    public void setIndustry(String industry) {
        if (industry == null || industry.trim().isEmpty()) {
            throw new IllegalArgumentException("Галузь компанії не може бути порожньою");
        }
        this.industry = industry.trim();
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        if (location == null || location.trim().isEmpty()) {
            throw new IllegalArgumentException("Локація компанії не може бути порожньою");
        }
        this.location = location.trim();
    }

    /**
     * Повертає копію списку унікальних записів працівників.
     *
     * @return список працівників
     */
    public ArrayList<Employee> getEmployees() {
        return new ArrayList<>(employees);
    }

    /**
     * Повертає копію списку кількостей (клас-обгортка {@link Integer}) для кожного запису.
     *
     * @return список кількостей
     */
    public ArrayList<Integer> getQuantities() {
        return new ArrayList<>(quantities);
    }

    /**
     * Повертає кількість унікальних записів у колекції компанії.
     *
     * @return розмір колекції
     */
    public int getUniqueRecordsCount() {
        return employees.size();
    }

    /**
     * Повертає загальну кількість працівників з урахуванням усіх штатних одиниць.
     *
     * @return сумарна кількість працівників
     */
    public int getTotalEmployeesCount() {
        int total = 0;
        for (int i = 0; i < quantities.size(); i++) {
            Integer qty = quantities.get(i);
            total += qty.intValue();
        }
        return total;
    }

    /**
     * Повертає кількість для конкретного запису за індексом.
     *
     * @param index індекс у колекції
     * @return кількість одиниць
     */
    public int getQuantityAt(int index) {
        return quantities.get(index).intValue();
    }

    /**
     * Додає працівника до компанії із зазначеною кількістю.
     * Якщо ідентичний об'єкт уже є в колекції, збільшує його кількість.
     *
     * @param employee      об'єкт ієрархії {@link Employee}
     * @param quantity кількість працівників (має бути додатною)
     */
    public void addNewEmployee(Employee employee, int quantity) {
        if (employee == null) {
            throw new InvalidFieldValueException("Об'єкт працівника не може бути null.");
        }
        if (quantity <= 0) {
            throw new InvalidFieldValueException("Кількість працівників має бути більшою за 0.");
        }
        for (int i = 0; i < employees.size(); i++) {
            if (employees.get(i).equals(employee)) {
                quantities.set(i, quantities.get(i) + quantity);
                return;
            }
        }
        employees.add(employee);
        quantities.add(quantity);
    }

    /**
     * Виконує пошук працівників за частковим збігом ПІБ без урахування регістру.
     * Не змінює внутрішні колекції компанії.
     *
     * @param query рядок для пошуку в ПІБ
     * @return новий список знайдених працівників
     */
    public ArrayList<Employee> searchByFullName(String query) {
        ArrayList<Employee> results = new ArrayList<>();
        if (query == null || query.trim().isEmpty()) {
            return results;
        }
        String normalizedQuery = query.trim().toLowerCase();
        for (int i = 0; i < employees.size(); i++) {
            Employee current = employees.get(i);
            if (current.getFullName().toLowerCase().contains(normalizedQuery)) {
                results.add(current);
            }
        }
        return results;
    }

    /**
     * Виконує пошук працівників за відділом.
     * Не змінює внутрішні колекції компанії.
     *
     * @param department цільовий відділ
     * @return новий список знайдених працівників
     */
    public ArrayList<Employee> searchByDepartment(Department department) {
        ArrayList<Employee> results = new ArrayList<>();
        if (department == null) {
            return results;
        }
        for (int i = 0; i < employees.size(); i++) {
            Employee current = employees.get(i);
            if (current.getDepartment() == department) {
                results.add(current);
            }
        }
        return results;
    }

    /**
     * Виконує пошук працівників у заданому діапазоні заробітної плати.
     * Не змінює внутрішні колекції компанії.
     *
     * @param minSalary мінімальна зарплата
     * @param maxSalary максимальна зарплата
     * @return новий список знайдених працівників
     */
    public ArrayList<Employee> searchBySalaryRange(double minSalary, double maxSalary) {
        ArrayList<Employee> results = new ArrayList<>();
        if (minSalary > maxSalary) {
            return results;
        }
        for (int i = 0; i < employees.size(); i++) {
            Employee current = employees.get(i);
            double salary = current.getSalary();
            if (salary >= minSalary && salary <= maxSalary) {
                results.add(current);
            }
        }
        return results;
    }

    /**
     * Виконує пошук працівників конкретного класу ієрархії.
     * Не змінює внутрішні колекції компанії.
     *
     * @param targetClass клас з ієрархії {@link Employee}
     * @return новий список знайдених працівників
     */
    public ArrayList<Employee> searchByClassType(Class<? extends Employee> targetClass) {
        ArrayList<Employee> results = new ArrayList<>();
        if (targetClass == null) {
            return results;
        }
        for (int i = 0; i < employees.size(); i++) {
            Employee current = employees.get(i);
            if (current.getClass() == targetClass) {
                results.add(current);
            }
        }
        return results;
    }

    /**
     * Обчислює сумарний річний бюджет фонду оплати праці з урахуванням кількості працівників.
     *
     * @return загальний річний бюджет компанії
     */
    public double calculateTotalAnnualBudget() {
        double totalBudget = 0.0;
        for (int i = 0; i < employees.size(); i++) {
            Employee emp = employees.get(i);
            int qty = quantities.get(i).intValue();
            totalBudget += emp.calculateAnnualIncome() * qty;
        }
        return totalBudget;
    }

    /**
     * Виводить у консоль інформацію про компанію та всіх її працівників із кількістю.
     */
    public void printCompanyReport() {
        System.out.println("\n=== Інформація про компанію ===");
        System.out.println("Назва: " + name + " | Галузь: " + industry + " | Локація: " + location);
        if (employees.isEmpty()) {
            System.out.println("У компанії ще немає зареєстрованих працівників.");
            return;
        }
        for (int i = 0; i < employees.size(); i++) {
            Employee emp = employees.get(i);
            int qty = quantities.get(i).intValue();
            System.out.println((i + 1) + ". [Кількість: " + qty + "] [" + emp.getClass().getSimpleName() + "] "
                    + emp.toString());
        }
        System.out.println("Унікальних позицій: " + getUniqueRecordsCount()
                + " | Всього працівників: " + getTotalEmployeesCount());
        System.out.println("Сумарний річний бюджет компанії: " + calculateTotalAnnualBudget());
    }

    /**
     * Повертає новий список працівників, відсортований у природному порядку
     * за допомогою {@link Comparable} ({@link java.util.Collections#sort}).
     *
     * @return відсортований список працівників
     */
    public ArrayList<Employee> getSortedEmployees() {
        ArrayList<Employee> sorted = new ArrayList<>(employees);
        java.util.Collections.sort(sorted);
        return sorted;
    }

    /**
     * Виводить у консоль відсортовану за ПІБ інформацію про всіх працівників компанії.
     */
    public void printSortedCompanyReport() {
        System.out.println("\n=== Відсортована інформація про всі об'єкти (за ПІБ) ===");
        ArrayList<Employee> sorted = getSortedEmployees();
        if (sorted.isEmpty()) {
            System.out.println("Колекція компанії порожня. Немає об'єктів для сортування.");
            return;
        }
        for (int i = 0; i < sorted.size(); i++) {
            Employee emp = sorted.get(i);
            System.out.println((i + 1) + ". [" + emp.getClass().getSimpleName()
                    + " | " + emp.getEmployeeCategory() + "] " + emp.toString());
        }
        System.out.println("Всього відсортовано унікальних позицій: " + sorted.size());
    }

    /**
     * Повертає список працівників, відсортований за допомогою переданого {@link Comparator},
     * не змінюючи внутрішні колекції компанії.
     *
     * @param comparator компаратор для порівняння об'єктів {@link Employee}
     * @return новий відсортований список працівників
     */
    public ArrayList<Employee> getSortedEmployeesBy(java.util.Comparator<Employee> comparator) {
        ArrayList<Employee> sorted = new ArrayList<>(employees);
        if (comparator != null) {
            java.util.Collections.sort(sorted, comparator);
        } else {
            java.util.Collections.sort(sorted);
        }
        return sorted;
    }

    /**
     * Повертає список працівників, відсортований за розміром зарплати (за зростанням)
     * з використанням лямбда-виразу {@link java.util.Comparator}.
     *
     * @return відсортований за зарплатою список
     */
    public ArrayList<Employee> getSortedBySalaryAsc() {
        java.util.Comparator<Employee> salaryComparator = (o1, o2) -> {
            int salaryCompare = Double.compare(o1.getSalary(), o2.getSalary());
            if (salaryCompare != 0) {
                return salaryCompare;
            }
            return o1.compareTo(o2);
        };
        return getSortedEmployeesBy(salaryComparator);
    }

    /**
     * Повертає список працівників, відсортований за віком (за зростанням)
     * з використанням лямбда-виразу {@link java.util.Comparator}.
     *
     * @return відсортований за віком список
     */
    public ArrayList<Employee> getSortedByAgeAsc() {
        java.util.Comparator<Employee> ageComparator = (o1, o2) -> {
            int ageCompare = Integer.compare(o1.getAge(), o2.getAge());
            if (ageCompare != 0) {
                return ageCompare;
            }
            return o1.compareTo(o2);
        };
        return getSortedEmployeesBy(ageComparator);
    }

    /**
     * Повертає список працівників, відсортований за стажем роботи (за спаданням)
     * з використанням лямбда-виразу {@link java.util.Comparator}.
     *
     * @return відсортований за стажем список
     */
    public ArrayList<Employee> getSortedByExperienceDesc() {
        java.util.Comparator<Employee> experienceComparator = (o1, o2) -> {
            int expCompare = Integer.compare(o2.getExperienceYears(), o1.getExperienceYears());
            if (expCompare != 0) {
                return expCompare;
            }
            return o1.compareTo(o2);
        };
        return getSortedEmployeesBy(experienceComparator);
    }

    /**
     * Виводить у консоль відсортовану за вказаним компаратором інформацію про всіх працівників.
     *
     * @param comparator    анонімний компаратор для сортування
     * @param criterionName назва обраного критерію сортування
     */
    public void printSortedCompanyReportBy(java.util.Comparator<Employee> comparator, String criterionName) {
        System.out.println("\n=== Відсортована інформація про всі об'єкти (" + criterionName + ") ===");
        ArrayList<Employee> sorted = getSortedEmployeesBy(comparator);
        if (sorted.isEmpty()) {
            System.out.println("Колекція компанії порожня. Немає об'єктів для сортування.");
            return;
        }
        for (int i = 0; i < sorted.size(); i++) {
            Employee emp = sorted.get(i);
            System.out.println((i + 1) + ". [" + emp.getClass().getSimpleName()
                    + " | " + emp.getEmployeeCategory() + "] " + emp.toString());
        }
        System.out.println("Всього відсортовано унікальних позицій: " + sorted.size());
    }

    /**
     * Виконує пошук працівника в компанії за рядковим поданням {@link UUID}.
     *
     * @param uuidString рядок із UUID
     * @return знайдений об'єкт {@link Employee} або {@code null}, якщо не знайдено
     * @throws IllegalArgumentException якщо рядок має некоректний формат UUID
     */
    public Employee searchByUuid(String uuidString) {
        if (uuidString == null || uuidString.trim().isEmpty()) {
            throw new IllegalArgumentException("Рядок UUID не може бути порожнім.");
        }
        UUID targetUuid = UUID.fromString(uuidString.trim());
        for (int i = 0; i < employees.size(); i++) {
            Employee emp = employees.get(i);
            if (targetUuid.equals(emp.getUuid())) {
                return emp;
            }
        }
        return null;
    }

    /**
     * Модифікує існуючий об'єкт працівника в колекції компанії, замінюючи його на новий екземпляр.
     *
     * @param existingObject поточний об'єкт працівника в колекції
     * @param newObject      новий об'єкт працівника з оновленими атрибутами
     * @return {@code true}, якщо об'єкт знайдено та оновлено
     * @throws InvalidFieldValueException якщо передано {@code null}
     * @throws ObjectNotFoundException    якщо об'єкт {@code existingObject} відсутній у колекції
     */
    public boolean update(Employee existingObject, Employee newObject) {
        if (existingObject == null || newObject == null) {
            throw new InvalidFieldValueException("Об'єкти для оновлення не можуть бути null.");
        }
        for (int i = 0; i < employees.size(); i++) {
            if (employees.get(i).equals(existingObject)) {
                employees.set(i, newObject);
                return true;
            }
        }
        throw new ObjectNotFoundException(
                "Неможливо оновити запис: об'єкт '" + existingObject.getFullName() + "' не знайдено в компанії."
        );
    }

    /**
     * Видаляє вказаний об'єкт працівника з колекції компанії (синхронно оновлюючи список кількостей).
     *
     * @param existingObject об'єкт працівника для видалення
     * @return {@code true}, якщо об'єкт знайдено та видалено
     * @throws InvalidFieldValueException якщо передано {@code null}
     * @throws ObjectNotFoundException    якщо об'єкт {@code existingObject} відсутній у колекції
     */
    public boolean delete(Employee existingObject) {
        if (existingObject == null) {
            throw new InvalidFieldValueException("Об'єкт для видалення не може бути null.");
        }
        for (int i = 0; i < employees.size(); i++) {
            if (employees.get(i).equals(existingObject)) {
                employees.remove(i);
                quantities.remove(i);
                return true;
            }
        }
        throw new ObjectNotFoundException(
                "Неможливо видалити запис: об'єкт '" + existingObject.getFullName() + "' не знайдено в компанії."
        );
    }

    /**
     * Створює копію об'єкта працівника зі збереженням його конкретного типу в ієрархії
     * для подальшого безпечного оновлення атрибутів через {@link #update(Employee, Employee)}.
     *
     * @param source вихідний об'єкт працівника
     * @return новий екземпляр того самого підкласу з ідентичними полями
     */
    public Employee copyEmployee(Employee source) {
        if (source == null) {
            throw new IllegalArgumentException("Вихідний об'єкт для копіювання не може бути null.");
        }
        if (source instanceof Manager) {
            Manager m = (Manager) source;
            return new Manager(
                    m.getFullName(), m.getPosition(), m.getDepartment(),
                    m.getAge(), m.getExperienceYears(), m.getSalary(),
                    m.getAnnualBonusPercent(), m.isHasMedicalInsurance(),
                    m.getTeamSize(), m.getManagementAllowance()
            );
        }
        if (source instanceof FullTimeEmployee) {
            FullTimeEmployee ft = (FullTimeEmployee) source;
            return new FullTimeEmployee(
                    ft.getFullName(), ft.getPosition(), ft.getDepartment(),
                    ft.getAge(), ft.getExperienceYears(), ft.getSalary(),
                    ft.getAnnualBonusPercent(), ft.isHasMedicalInsurance()
            );
        }
        if (source instanceof Intern) {
            Intern in = (Intern) source;
            return new Intern(
                    in.getFullName(), in.getPosition(), in.getDepartment(),
                    in.getAge(), in.getExperienceYears(), in.getSalary(),
                    in.getContractMonths(), in.getHourlyRate(),
                    in.getMentorName(), in.getUniversity()
            );
        }
        if (source instanceof ContractEmployee) {
            ContractEmployee ce = (ContractEmployee) source;
            return new ContractEmployee(
                    ce.getFullName(), ce.getPosition(), ce.getDepartment(),
                    ce.getAge(), ce.getExperienceYears(), ce.getSalary(),
                    ce.getContractMonths(), ce.getHourlyRate()
            );
        }
        return new StandardEmployee(
                source.getFullName(), source.getPosition(), source.getDepartment(),
                source.getAge(), source.getExperienceYears(), source.getSalary()
        );
    }

    @Override
    public String toString() {
        return "Company{name='" + name + '\''
                + ", industry='" + industry + '\''
                + ", location='" + location + '\''
                + ", uniqueRecords=" + employees.size()
                + ", totalEmployees=" + getTotalEmployeesCount()
                + '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Company company = (Company) o;
        return Objects.equals(name, company.name)
                && Objects.equals(industry, company.industry)
                && Objects.equals(location, company.location);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, industry, location);
    }
}