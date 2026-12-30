import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
public class DatabaseManager {
    private final String url;
    private final String user;
    private final String password;
    public DatabaseManager(String configPath) throws IOException {
        Properties props = new Properties();
        try (FileInputStream fis = new FileInputStream(configPath)) {
            props.load(fis);
        }
        this.url = props.getProperty("db.url");
        this.user = props.getProperty("db.user");
        this.password = props.getProperty("db.password");
        if (url == null || user == null || password == null) {
            throw new IllegalArgumentException("У db.properties мають бути db.url, db.user, db.password");
        }
    }
    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }
    public List<Department> getAllDepartments() throws SQLException {
        String sql = "SELECT department_id, name FROM kyrsjava.departments ORDER BY name";
        List<Department> list = new ArrayList<>();
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Department(rs.getInt("department_id"), rs.getString("name")));
            }
        }
        return list;
    }
    public int addDepartment(String name) throws SQLException {
        String sql = "INSERT INTO kyrsjava.departments (name) VALUES (?) RETURNING department_id";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, name.trim());
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }
    public List<Employee> getEmployees(String lastNameFilter, String sortBy) throws SQLException {
        String orderBy = "full_name".equals(sortBy)
                ? "e.full_name ASC, e.employee_id ASC"
                : "e.employee_id ASC";

        StringBuilder sql = new StringBuilder(
                "SELECT e.employee_id, e.full_name, e.position_name, e.salary, e.department_id, d.name AS dept_name " +
                "FROM kyrsjava.employees e " +
                "LEFT JOIN kyrsjava.departments d ON e.department_id = d.department_id "
        );
        boolean hasFilter = lastNameFilter != null && !lastNameFilter.trim().isEmpty();
        if (hasFilter) {
            sql.append("WHERE e.full_name ILIKE ? ");
        }
        sql.append("ORDER BY ").append(orderBy);
        List<Employee> list = new ArrayList<>();
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            if (hasFilter) {
                ps.setString(1, "%" + lastNameFilter.trim() + "%");
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int deptId = rs.getInt("department_id");
                    Integer deptObj = rs.wasNull() ? null : deptId;
                    String deptName = rs.getString("dept_name");
                    list.add(new Employee(
                            rs.getInt("employee_id"),
                            rs.getString("full_name"),
                            rs.getString("position_name"),
                            rs.getDouble("salary"),
                            deptObj == null ? 0 : deptObj,
                            deptName == null ? "Без підрозділу" : deptName
                    ));
                }
            }
        }
        return list;
    }
    public void addEmployee(String fullName, String positionName, double salary, Integer departmentId) throws SQLException {
        String sql = "INSERT INTO kyrsjava.employees (full_name, position_name, salary, department_id) VALUES (?, ?, ?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, fullName.trim());
            ps.setString(2, positionName.trim());
            ps.setDouble(3, salary);
            if (departmentId == null || departmentId <= 0) {
                ps.setNull(4, java.sql.Types.INTEGER);
            } else {
                ps.setInt(4, departmentId);
            }
            ps.executeUpdate();
        }
    }
    public void updateEmployee(int id, String fullName, String positionName, double salary, Integer departmentId) throws SQLException {
        String sql = "UPDATE kyrsjava.employees " +
                "SET full_name = ?, position_name = ?, salary = ?, department_id = ? " +
                "WHERE employee_id = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, fullName.trim());
            ps.setString(2, positionName.trim());
            ps.setDouble(3, salary);
            if (departmentId == null || departmentId <= 0) {
                ps.setNull(4, java.sql.Types.INTEGER);
            } else {
                ps.setInt(4, departmentId);
            }
            ps.setInt(5, id);
            ps.executeUpdate();
        }
    }
    public void deleteEmployee(int id) throws SQLException {
        String sql = "DELETE FROM kyrsjava.employees WHERE employee_id = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
    public int applyBonusToDepartment(int departmentId, double percent) throws SQLException {
        String sql = "UPDATE kyrsjava.employees " +
                "SET salary = ROUND((salary * (1.0 + ? / 100.0))::numeric, 2) " +
                "WHERE department_id = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDouble(1, percent);
            ps.setInt(2, departmentId);
            return ps.executeUpdate();
        }
    }
    public double getAverageSalaryByDepartment(int departmentId) throws SQLException {
        String sql = "SELECT COALESCE(AVG(salary), 0) FROM kyrsjava.employees WHERE department_id = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, departmentId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getDouble(1);
            }
        }
    }
}