package ua.edu.sumdu.j2se.pr4.gui;

import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.Separator;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import ua.edu.sumdu.j2se.pr4.Company;
import ua.edu.sumdu.j2se.pr4.ContractEmployee;
import ua.edu.sumdu.j2se.pr4.Department;
import ua.edu.sumdu.j2se.pr4.Employee;
import ua.edu.sumdu.j2se.pr4.EmployeeFileStorage;
import ua.edu.sumdu.j2se.pr4.FullTimeEmployee;
import ua.edu.sumdu.j2se.pr4.Intern;
import ua.edu.sumdu.j2se.pr4.Manager;
import ua.edu.sumdu.j2se.pr4.StandardEmployee;

import java.util.ArrayList;

/**
 * Графічний інтерфейс JavaFX для перегляду колекції працівників компанії у стислому форматі,
 * додавання нових об'єктів з автоматичним UUID та пошуку повної інформації за UUID.
 */
public class MainApp extends Application {

    private static final String DATA_FILE = "input.txt";

    private Company company;
    private ListView<String> shortListView;
    private Label statusLabel;
    private TextArea detailsArea;

    @Override
    public void start(Stage primaryStage) {
        EmployeeFileStorage storage = new EmployeeFileStorage();
        company = storage.loadCompanyFromFile(DATA_FILE);

        Label titleLabel = new Label("Облік працівників компанії — UUID та пошук (Варіант 4)");
        titleLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        // --- Блок 1: Форма додавання об'єкта ---
        Label addSectionLabel = new Label("1. Додати новий об'єкт до колекції:");
        addSectionLabel.setStyle("-fx-font-weight: bold;");

        ComboBox<String> typeBox = new ComboBox<>(FXCollections.observableArrayList(
                "StandardEmployee",
                "ContractEmployee",
                "FullTimeEmployee",
                "Manager",
                "Intern"
        ));
        typeBox.getSelectionModel().selectFirst();

        TextField fullNameField = new TextField();
        fullNameField.setPromptText("ПІБ працівника");

        TextField positionField = new TextField();
        positionField.setPromptText("Посада");

        ComboBox<Department> departmentBox = new ComboBox<>(
                FXCollections.observableArrayList(Department.values())
        );
        departmentBox.getSelectionModel().selectFirst();

        TextField salaryField = new TextField();
        salaryField.setPromptText("Зарплата (напр. 35000)");

        Button addButton = new Button("Додати");
        addButton.setDefaultButton(true);

        GridPane addGrid = new GridPane();
        addGrid.setHgap(10);
        addGrid.setVgap(8);
        addGrid.add(new Label("Тип об'єкта:"), 0, 0);
        addGrid.add(typeBox, 1, 0);
        addGrid.add(new Label("Відділ:"), 2, 0);
        addGrid.add(departmentBox, 3, 0);

        addGrid.add(new Label("ПІБ:"), 0, 1);
        addGrid.add(fullNameField, 1, 1);
        addGrid.add(new Label("Посада:"), 2, 1);
        addGrid.add(positionField, 3, 1);

        addGrid.add(new Label("Зарплата:"), 0, 2);
        addGrid.add(salaryField, 1, 2);
        addGrid.add(addButton, 3, 2);

        statusLabel = new Label("Завантажено об'єктів: " + company.getUniqueRecordsCount());

        addButton.setOnAction(event -> handleAddEmployee(
                typeBox.getValue(),
                fullNameField,
                positionField,
                departmentBox.getValue(),
                salaryField
        ));

        // --- Блок 2: Короткий список колекції (Тип: ПІБ | UUID) ---
        Label listSectionLabel = new Label("2. Колекція об'єктів (скорочений формат: Тип + ПІБ + UUID):");
        listSectionLabel.setStyle("-fx-font-weight: bold;");

        shortListView = new ListView<>();
        shortListView.setPrefHeight(200);
        refreshShortList();

        // --- Блок 3: Пошук за UUID ---
        Label searchSectionLabel = new Label("3. Пошук повної інформації за UUID:");
        searchSectionLabel.setStyle("-fx-font-weight: bold;");

        TextField uuidSearchField = new TextField();
        uuidSearchField.setPromptText("Введіть або вставте UUID (наприклад, xxxxxxxx-xxxx-xxxx-xxxx-xxxxxxxxxxxx)");
        HBox.setHgrow(uuidSearchField, Priority.ALWAYS);

        Button findButton = new Button("Знайти");
        HBox searchRow = new HBox(10, uuidSearchField, findButton);

        detailsArea = new TextArea();
        detailsArea.setEditable(false);
        detailsArea.setWrapText(true);
        detailsArea.setPrefHeight(130);
        detailsArea.setPromptText("Тут відобразиться повна інформація про знайдений об'єкт...");

        // Підстановка UUID у поле пошуку при подвійному кліку на рядок списку
        shortListView.setOnMouseClicked(event -> {
            String selected = shortListView.getSelectionModel().getSelectedItem();
            if (selected != null && selected.contains("UUID: ")) {
                String extractedUuid = selected.substring(selected.indexOf("UUID: ") + 6).trim();
                uuidSearchField.setText(extractedUuid);
            }
        });

        findButton.setOnAction(event -> handleSearchByUuid(uuidSearchField.getText()));

        VBox root = new VBox(10,
                titleLabel,
                new Separator(),
                addSectionLabel,
                addGrid,
                statusLabel,
                new Separator(),
                listSectionLabel,
                shortListView,
                new Separator(),
                searchSectionLabel,
                searchRow,
                detailsArea
        );
        root.setPadding(new Insets(15));

        Scene scene = new Scene(root, 780, 680);
        primaryStage.setTitle("JavaFX — Управління колекцією та пошук за UUID");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private void handleAddEmployee(String type,
                                   TextField fullNameField,
                                   TextField positionField,
                                   Department department,
                                   TextField salaryField) {
        try {
            String fullName = fullNameField.getText().trim();
            String position = positionField.getText().trim();
            double salary = Double.parseDouble(salaryField.getText().trim().replace(',', '.'));

            Employee created;
            switch (type) {
                case "ContractEmployee":
                    created = new ContractEmployee(fullName, position, department, 28, 3, salary, 12, 250.0);
                    break;
                case "FullTimeEmployee":
                    created = new FullTimeEmployee(fullName, position, department, 30, 5, salary, 15.0, true);
                    break;
                case "Manager":
                    created = new Manager(fullName, position, department, 35, 10, salary, 20.0, true, 8, 4000.0);
                    break;
                case "Intern":
                    created = new Intern(fullName, position, department, 21, 0, salary, 3, 120.0, "Ментор відділу", "СумДУ");
                    break;
                default:
                    created = new StandardEmployee(fullName, position, department, 27, 2, salary);
                    break;
            }

            company.addNewEmployee(created, 1);
            refreshShortList();
            statusLabel.setText("Додано: " + created.toShortString());

            fullNameField.clear();
            positionField.clear();
            salaryField.clear();
        } catch (NumberFormatException e) {
            statusLabel.setText("Помилка! Введіть коректне числове значення для зарплати.");
        } catch (IllegalArgumentException e) {
            statusLabel.setText("Помилка валідації: " + e.getMessage());
        }
    }

    private void handleSearchByUuid(String rawUuid) {
        try {
            Employee found = company.searchByUuid(rawUuid);
            if (found == null) {
                detailsArea.setText("Об'єкт із вказаним UUID не знайдено.");
                return;
            }
            String fullInfo = "Клас об'єкта: " + found.getClass().getSimpleName()
                    + " (" + found.getEmployeeCategory() + ")\n"
                    + "UUID: " + found.getUuid() + "\n"
                    + "ПІБ: " + found.getFullName() + "\n"
                    + "Посада: " + found.getPosition() + "\n"
                    + "Відділ: " + found.getDepartment() + "\n"
                    + "Вік: " + found.getAge() + " років | Стаж: " + found.getExperienceYears() + " років\n"
                    + "Місячна оплата: " + found.getSalary() + " грн | Річний дохід: " + found.calculateAnnualIncome() + " грн\n"
                    + "Повні технічні дані: " + found.toString();
            detailsArea.setText(fullInfo);
        } catch (IllegalArgumentException e) {
            detailsArea.setText("Помилка! Некоректний формат UUID: " + e.getMessage());
        }
    }

    private void refreshShortList() {
        ArrayList<Employee> list = company.getEmployees();
        ArrayList<String> items = new ArrayList<>();
        for (int i = 0; i < list.size(); i++) {
            items.add(list.get(i).toShortString());
        }
        shortListView.setItems(FXCollections.observableArrayList(items));
    }

    /**
     * Точка входу для запуску JavaFX-додатку.
     *
     * @param args аргументи командного рядка
     */
    public static void main(String[] args) {
        launch(args);
    }
}