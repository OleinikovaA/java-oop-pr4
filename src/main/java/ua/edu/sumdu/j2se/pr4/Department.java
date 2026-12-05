package ua.edu.sumdu.j2se.pr4;

/**
 * Перерахування можливих відділів компанії.
 */
public enum Department {
    IT("Інформаційні технології"),
    HR("Відділ кадрів"),
    FINANCE("Фінансовий відділ"),
    MARKETING("Маркетинг"),
    SALES("Відділ продажу"),
    ADMINISTRATION("Адміністрація");

    private final String title;

    /**
     * Конструктор елемента перерахування.
     *
     * @param title українська назва відділу
     */
    Department(String title) {
        this.title = title;
    }

    /**
     * Повертає людиночитану назву відділу.
     *
     * @return назва відділу
     */
    public String getTitle() {
        return title;
    }

    @Override
    public String toString() {
        return name() + " (" + title + ")";
    }
}