import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
public class MainApp extends Application {
    public void start(Stage stage) {
        TextField idField = new TextField();
        idField.setPromptText("ID (для ред./вид.)");
        idField.setPrefWidth(120);
        TextField fullNameField = new TextField();
        fullNameField.setPromptText("ПІБ працівника");
        TextField positionField = new TextField();
        positionField.setPromptText("Посада");
        TextField salaryField = new TextField();
        salaryField.setPromptText("Зарплата");
        salaryField.setPrefWidth(110);
        ComboBox<Department> departmentBox = new ComboBox<>();
        departmentBox.setPromptText("Підрозділ");
        HBox formRow = new HBox(8, idField, fullNameField, positionField, salaryField, departmentBox);
        HBox.setHgrow(fullNameField, Priority.ALWAYS);
        HBox.setHgrow(positionField, Priority.ALWAYS);
        Button addButton = new Button("Додати");
        Button updateButton = new Button("Оновити");
        Button deleteButton = new Button("Видалити");
        Button sortButton = new Button("Сортувати за ПІБ");
        Button refreshButton = new Button("Оновити список");
        HBox crudRow = new HBox(8, addButton, updateButton, deleteButton, sortButton, refreshButton);
        TextField searchField = new TextField();
        searchField.setPromptText("Пошук за прізвищем або фрагментом");
        Button searchButton = new Button("Знайти");
        HBox searchRow = new HBox(8, searchField, searchButton);
        HBox.setHgrow(searchField, Priority.ALWAYS);
        TextField bonusPercentField = new TextField();
        bonusPercentField.setPromptText("Премія, %");
        bonusPercentField.setPrefWidth(100);
        Button bonusButton = new Button("Нарахувати премію");
        Button avgButton = new Button("Середня зарплата");
        Button exportJsonButton = new Button("Експорт JSON");
        Button importJsonButton = new Button("Імпорт JSON");
        HBox actionsRow = new HBox(8, bonusPercentField, bonusButton, avgButton, exportJsonButton, importJsonButton);
        TextArea listArea = new TextArea();
        listArea.setEditable(false);
        listArea.setWrapText(false);
        listArea.setPrefRowCount(10);

        TextArea statusArea = new TextArea();
        statusArea.setEditable(false);
        statusArea.setWrapText(true);
        statusArea.setPrefRowCount(5);

        VBox root = new VBox(
                8,
                new Label("Працівник(CRUD)"),
                formRow,
                crudRow,
                new Label("Пошук за прізвищем"),
                searchRow,
                new Label("Підрозділ/Премія/JSON"),
                actionsRow,
                new Label("Список працівників"),
                listArea,
                new Label("Результат/Статус"),
                statusArea
        );
        root.setPadding(new Insets(12));
        VBox.setVgrow(listArea, Priority.ALWAYS);

        AppController controller = new AppController(
                idField,
                fullNameField,
                positionField,
                salaryField,
                departmentBox,
                addButton,
                updateButton,
                deleteButton,
                sortButton,
                refreshButton,
                searchField,
                searchButton,
                bonusPercentField,
                bonusButton,
                avgButton,
                exportJsonButton,
                importJsonButton,
                listArea,
                statusArea
        );
        controller.init();
        Scene scene = new Scene(root, 960, 600);
        stage.setTitle("Курсова HR-система(PostgreSQL+JavaFX+JSON)");
        stage.setScene(scene);
        stage.show();
    }
    public static void main(String[] args) {
        launch(args);
    }
}