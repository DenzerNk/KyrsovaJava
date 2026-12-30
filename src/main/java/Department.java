public class Department {
    private int id;
    private String name;
    public Department(int id, String name) {
        this.id = id;
        setName(name);
    }
    public int getId() {
        return id;
    }
    public void setId(int id) {
        this.id = id;
    }
    public String getName() {
        return name;
    }
    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Назва підрозділу не може бути порожньою");
        }
        this.name = name.trim();
    }
    public String toString() {
        return name;
    }
}