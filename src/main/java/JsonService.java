import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
public class JsonService {
    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();
    public static class HrSnapshot {
        public List<Department> departments = new ArrayList<>();
        public List<Employee> employees = new ArrayList<>();
    }
    public void exportToFile(String filePath, List<Department> departments, List<Employee> employees) throws IOException {
        HrSnapshot snapshot = new HrSnapshot();
        snapshot.departments = departments;
        snapshot.employees = employees;
        try (Writer writer = new FileWriter(filePath, StandardCharsets.UTF_8)) {
            gson.toJson(snapshot, writer);
        }
    }
    public HrSnapshot importFromFile(String filePath) throws IOException {
        try (Reader reader = new FileReader(filePath, StandardCharsets.UTF_8)) {
            HrSnapshot snapshot = gson.fromJson(reader, HrSnapshot.class);
            if (snapshot == null) {
                return new HrSnapshot();
            }
            if (snapshot.departments == null) {
                snapshot.departments = new ArrayList<>();
            }
            if (snapshot.employees == null) {
                snapshot.employees = new ArrayList<>();
            }
            return snapshot;
        }
    }
}