import java.io.File;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.FileChooser;
public class AppController {
    private static final String DEFAULT_DB_CONFIG = "db.properties";
    private final TextField idField;
    private final TextField fullNameField;
    private final TextField positionField;
    private final TextField salaryField;
    private final ComboBox<Department> departmentBox;
    private final Button addButton;
    private final Button updateButton;
    private final Button deleteButton;
    private final Button sortButton;
    private final Button refreshButton;
    private final TextField searchField;
    private final Button searchButton;
    private final TextField bonusPercentField;
    private final Button bonusButton;
    private final Button avgButton;
    private final Button exportJsonButton;
    private final Button importJsonButton;
    private final TextArea listArea;
    private final TextArea statusArea;
    private DatabaseManager dbManager;
    private final JsonService jsonService;
    private String currentSort = "employee_id";
    private String currentFilter = "";
    public AppController(
            TextField idField,
            TextField fullNameField,
            TextField positionField,
            TextField salaryField,
            ComboBox<Department> departmentBox,
            Button addButton,
            Button updateButton,
            Button deleteButton,
            Button sortButton,
            Button refreshButton,
            TextField searchField,
            Button searchButton,
            TextField bonusPercentField,
            Button bonusButton,
            Button avgButton,
            Button exportJsonButton,
            Button importJsonButton,
            TextArea listArea,
            TextArea statusArea
    ) {
        this.idField = idField;
        this.fullNameField = fullNameField;
        this.positionField = positionField;
        this.salaryField = salaryField;
        this.departmentBox = departmentBox;
        this.addButton = addButton;
        this.updateButton = updateButton;
        this.deleteButton = deleteButton;
        this.sortButton = sortButton;
        this.refreshButton = refreshButton;
        this.searchField = searchField;
        this.searchButton = searchButton;
        this.bonusPercentField = bonusPercentField;
        this.bonusButton = bonusButton;
        this.avgButton = avgButton;
        this.exportJsonButton = exportJsonButton;
        this.importJsonButton = importJsonButton;
        this.listArea = listArea;
        this.statusArea = statusArea;
        this.jsonService = new JsonService();
    }
    public void init() {
        addButton.setOnAction(event -> handleAdd());
        updateButton.setOnAction(event -> handleUpdate());
        deleteButton.setOnAction(event -> handleDelete());
        sortButton.setOnAction(event -> handleSort());
        refreshButton.setOnAction(event -> handleRefresh());
        searchButton.setOnAction(event -> handleSearch());
        bonusButton.setOnAction(event -> handleBonus());
        avgButton.setOnAction(event -> handleAverageSalary());
        exportJsonButton.setOnAction(event -> handleExportJson());
        importJsonButton.setOnAction(event -> handleImportJson());
        try {
            dbManager = new DatabaseManager(DEFAULT_DB_CONFIG);
            reloadDepartments();
            reloadEmployees();
            statusArea.setText("Підключено до БД (" + DEFAULT_DB_CONFIG + ").");
        } catch (IOException | IllegalArgumentException | SQLException ex) {
            statusArea.setText("Помилка підключення до БД: " + ex.getMessage());
        }
    }
    private void reloadDepartments() throws SQLException {
        Department selected = departmentBox.getValue();
        List<Department> departments = dbManager.getAllDepartments();
        departmentBox.getItems().setAll(departments);
        if (selected != null) {
            for (int i = 0; i < departments.size(); i++) {
                if (departments.get(i).getId() == selected.getId()) {
                    departmentBox.setValue(departments.get(i));
                    return;
                }
            }
        }
        if (!departments.isEmpty()) {
            departmentBox.setValue(departments.get(0));
        }
    }
    private void reloadEmployees() throws SQLException {
        List<Employee> employees = dbManager.getEmployees(currentFilter, currentSort);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < employees.size(); i++) {
            Employee emp = employees.get(i);
            if (i > 0) {
                sb.append(System.lineSeparator());
            }
            sb.append("ID: ").append(emp.getId())
                    .append(" | ").append(emp.getFullName())
                    .append(" | Посада: ").append(emp.getPosition())
                    .append(" | Зарплата: ").append(emp.getSalary())
                    .append(" | Підрозділ: ").append(emp.getDepartmentName());
        }
        listArea.setText(sb.toString());
    }
    private boolean ensureDbReady() {
        if (dbManager == null) {
            statusArea.setText("Немає активного підключення до БД. Перевірте db.properties.");
            return false;
        }
        return true;
    }
    private void handleAdd() {
        if (!ensureDbReady()) {
            return;
        }
        String fullName = fullNameField.getText().trim();
        String position = positionField.getText().trim();
        Department dept = departmentBox.getValue();
        if (fullName.isEmpty() || position.isEmpty()) {
            statusArea.setText("Помилка: заповніть ПІБ та посаду.");
            return;
        }
        double salary;
        try {
            salary = Double.parseDouble(salaryField.getText().trim().replace(',', '.'));
            if (salary <= 0) {
                statusArea.setText("Помилка: зарплата має бути більшою за 0.");
                return;
            }
        } catch (NumberFormatException ex) {
            statusArea.setText("Помилка: некоректне значення зарплати.");
            return;
        }
        Integer deptId = dept == null ? null : dept.getId();
        try {
            dbManager.addEmployee(fullName, position, salary, deptId);
            reloadEmployees();
            clearForm();
            statusArea.setText("Працівника додано.");
        } catch (SQLException ex) {
            statusArea.setText("Помилка додавання: " + ex.getMessage());
        }
    }
    private void handleUpdate() {
        if (!ensureDbReady()) {
            return;
        }
        int id;
        try {
            id = Integer.parseInt(idField.getText().trim());
        } catch (NumberFormatException ex) {
            statusArea.setText("Помилка: вкажіть коректний числовий ID для оновлення.");
            return;
        }
        String fullName = fullNameField.getText().trim();
        String position = positionField.getText().trim();
        Department dept = departmentBox.getValue();
        if (fullName.isEmpty() || position.isEmpty()) {
            statusArea.setText("Помилка: заповніть ПІБ та посаду.");
            return;
        }
        double salary;
        try {
            salary = Double.parseDouble(salaryField.getText().trim().replace(',', '.'));
            if (salary <= 0) {
                statusArea.setText("Помилка: зарплата має бути більшою за 0.");
                return;
            }
        } catch (NumberFormatException ex) {
            statusArea.setText("Помилка: некоректне значення зарплати.");
            return;
        }
        Integer deptId = dept == null ? null : dept.getId();
        try {
            dbManager.updateEmployee(id, fullName, position, salary, deptId);
            reloadEmployees();
            statusArea.setText("Дані працівника #" + id + " оновлено.");
        } catch (SQLException ex) {
            statusArea.setText("Помилка оновлення: " + ex.getMessage());
        }
    }
    private void handleDelete() {
        if (!ensureDbReady()) {
            return;
        }
        int id;
        try {
            id = Integer.parseInt(idField.getText().trim());
        } catch (NumberFormatException ex) {
            statusArea.setText("Помилка: вкажіть коректний числовий ID для видалення.");
            return;
        }
        try {
            dbManager.deleteEmployee(id);
            reloadEmployees();
            idField.clear();
            statusArea.setText("Працівника #" + id + " видалено.");
        } catch (SQLException ex) {
            statusArea.setText("Помилка видалення: " + ex.getMessage());
        }
    }
    private void handleSearch() {
        if (!ensureDbReady()) {
            return;
        }
        currentFilter = searchField.getText().trim();
        try {
            reloadEmployees();
            if (currentFilter.isEmpty()) {
                statusArea.setText("Фільтр очищено, показано всіх працівників.");
            } else {
                statusArea.setText("Пошук за запитом: \"" + currentFilter + "\".");
            }
        } catch (SQLException ex) {
            statusArea.setText("Помилка пошуку: " + ex.getMessage());
        }
    }
    private void handleSort() {
        if (!ensureDbReady()) {
            return;
        }
        currentSort = "full_name";
        try {
            reloadEmployees();
            statusArea.setText("Список відсортовано за ПІБ.");
        } catch (SQLException ex) {
            statusArea.setText("Помилка сортування: " + ex.getMessage());
        }
    }
    private void handleRefresh() {
        if (!ensureDbReady()) {
            return;
        }
        currentFilter = "";
        currentSort = "employee_id";
        searchField.clear();
        try {
            reloadDepartments();
            reloadEmployees();
            statusArea.setText("Дані оновлено з БД.");
        } catch (SQLException ex) {
            statusArea.setText("Помилка оновлення списку: " + ex.getMessage());
        }
    }
    private void handleBonus() {
        if (!ensureDbReady()) {
            return;
        }
        Department dept = departmentBox.getValue();
        if (dept == null) {
            statusArea.setText("Оберіть підрозділ для нарахування премії.");
            return;
        }
        double percent;
        try {
            percent = Double.parseDouble(bonusPercentField.getText().trim().replace(',', '.'));
            if (percent <= 0) {
                statusArea.setText("Відсоток премії має бути більшим за 0.");
                return;
            }
        } catch (NumberFormatException ex) {
            statusArea.setText("Некоректний відсоток премії.");
            return;
        }
        try {
            int updatedCount = dbManager.applyBonusToDepartment(dept.getId(), percent);
            reloadEmployees();
            statusArea.setText("Нараховано премію " + percent + "% для підрозділу \""
                    + dept.getName() + "\". Оновлено записів: " + updatedCount + ".");
        } catch (SQLException ex) {
            statusArea.setText("Помилка нарахування премії: " + ex.getMessage());
        }
    }
    private void handleAverageSalary() {
        if (!ensureDbReady()) {
            return;
        }
        Department dept = departmentBox.getValue();
        if (dept == null) {
            statusArea.setText("Оберіть підрозділ для розрахунку середньої зарплати.");
            return;
        }
        try {
            double avg = dbManager.getAverageSalaryByDepartment(dept.getId());
            statusArea.setText("Середня зарплата у підрозділі \"" + dept.getName()
                    + "\": " + String.format("%.2f", avg));
        } catch (SQLException ex) {
            statusArea.setText("Помилка розрахунку середньої зарплати: " + ex.getMessage());
        }
    }
    private void handleExportJson() {
        if (!ensureDbReady()) {
            return;
        }
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Експорт у JSON");
        chooser.setInitialFileName("hr_export.json");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("JSON files (*.json)", "*.json"));
        File file = chooser.showSaveDialog(listArea.getScene().getWindow());
        if (file == null) {
            return;
        }
        try {
            List<Department> departments = dbManager.getAllDepartments();
            List<Employee> employees = dbManager.getEmployees("", "employee_id");
            jsonService.exportToFile(file.getAbsolutePath(), departments, employees);
            statusArea.setText("Експортовано у JSON: " + file.getAbsolutePath());
        } catch (SQLException | IOException ex) {
            statusArea.setText("Помилка експорту JSON: " + ex.getMessage());
        }
    }
    private void handleImportJson() {
        if (!ensureDbReady()) {
            return;
        }
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Імпорт з JSON");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("JSON files (*.json)", "*.json"));
        File file = chooser.showOpenDialog(listArea.getScene().getWindow());
        if (file == null) {
            return;
        }
        try {
            JsonService.HrSnapshot snapshot = jsonService.importFromFile(file.getAbsolutePath());
            List<Department> existingDepts = dbManager.getAllDepartments();
            int addedDepts = 0;
            for (int i = 0; i < snapshot.departments.size(); i++) {
                Department d = snapshot.departments.get(i);
                if (d == null || d.getName() == null || d.getName().trim().isEmpty()) {
                    continue;
                }
                if (findDepartmentByName(existingDepts, d.getName().trim()) == null) {
                    dbManager.addDepartment(d.getName().trim());
                    addedDepts++;
                }
            }
            existingDepts = dbManager.getAllDepartments();
            int addedEmployees = 0;
            for (int i = 0; i < snapshot.employees.size(); i++) {
                Employee emp = snapshot.employees.get(i);
                if (emp == null || emp.getFullName() == null || emp.getPosition() == null) {
                    continue;
                }
                Integer deptId = null;
                Department matched = findDepartmentByName(existingDepts, emp.getDepartmentName());
                if (matched != null) {
                    deptId = matched.getId();
                } else if (emp.getDepartmentId() > 0) {
                    deptId = emp.getDepartmentId();
                }
                dbManager.addEmployee(emp.getFullName(), emp.getPosition(), emp.getSalary(), deptId);
                addedEmployees++;
            }
            reloadDepartments();
            reloadEmployees();
            statusArea.setText("Імпортовано з JSON: підрозділів додано " + addedDepts
                    + ", працівників додано " + addedEmployees + ".");
        } catch (SQLException | IOException ex) {
            statusArea.setText("Помилка імпорту JSON: " + ex.getMessage());
        }
    }
    private Department findDepartmentByName(List<Department> departments, String name) {
        if (name == null) {
            return null;
        }
        String target = name.trim();
        for (int i = 0; i < departments.size(); i++) {
            Department d = departments.get(i);
            if (target.equalsIgnoreCase(d.getName())) {
                return d;
            }
        }
        return null;
    }
    private void clearForm() {
        idField.clear();
        fullNameField.clear();
        positionField.clear();
        salaryField.clear();
    }
}