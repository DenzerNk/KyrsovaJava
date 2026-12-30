public class Employee {
    private int id;
    private String fullName;
    private String position;
    private double salary;
    private int departmentId;
    private String departmentName;
    public Employee(int id, String fullName, String position, double salary, int departmentId, String departmentName) {
        this.id = id;
        setFullName(fullName);
        setPosition(position);
        setSalary(salary);
        setDepartmentId(departmentId);
        this.departmentName = departmentName == null ? "Без підрозділу" : departmentName.trim();
    }
    public int getId() {
        return id;
    }
    public void setId(int id) {
        this.id = id;
    }
    public String getFullName() {
        return fullName;
    }
    public void setFullName(String fullName) {
        if (fullName == null || fullName.trim().isEmpty()) {
            throw new IllegalArgumentException("ПІБ працівника не може бути порожнім");
        }
        this.fullName = fullName.trim();
    }
    public String getPosition() {
        return position;
    }
    public void setPosition(String position) {
        if (position == null || position.trim().isEmpty()) {
            throw new IllegalArgumentException("Посада не може бути порожньою");
        }
        this.position = position.trim();
    }
    public double getSalary() {
        return salary;
    }
    public void setSalary(double salary) {
        if (salary <= 0) {
            throw new IllegalArgumentException("Зарплата повинна бути більшою за нуль");
        }
        this.salary = salary;
    }
    public int getDepartmentId() {
        return departmentId;
    }
    public void setDepartmentId(int departmentId) {
        this.departmentId = departmentId;
    }
    public String getDepartmentName() {
        return departmentName;
    }
    public void setDepartmentName(String departmentName) {
        this.departmentName = departmentName == null ? "Без підрозділу" : departmentName.trim();
    }
}