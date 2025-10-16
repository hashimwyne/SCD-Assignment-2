import javax.swing.table.AbstractTableModel;
import java.util.*;
import java.time.format.DateTimeFormatter;

public class ProjectTableModel extends AbstractTableModel {
    private Project project;
    private List<Task> tasks;
    private DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyyMMdd+HHmm");

    private String[] columns = {
            "Id", "Task", "Start", "End", "Dependencies", "Resources"
    };

    public ProjectTableModel(Project project) {
        setProject(project);
    }

    public void setProject(Project project) {
        this.project = project;
        this.tasks = new ArrayList<>(project.getTasks());
        fireTableDataChanged();
    }

    @Override
    public int getRowCount() {
        return tasks.size();
    }

    @Override
    public int getColumnCount() {
        return columns.length;
    }

    @Override
    public String getColumnName(int col) {
        return columns[col];
    }

    @Override
    public Object getValueAt(int row, int col) {
        Task t = tasks.get(row);
        switch (col) {
            case 0: return t.getId();
            case 1: return t.getTitle();
            case 2: return t.getStartTime().format(fmt);
            case 3: return t.getEndTime().format(fmt);
            case 4: return t.getDependencyIds().isEmpty() ? "" :
                    t.getDependencyIds().toString().replaceAll("[\\[\\]]", "");
            case 5:
                List<String> resStr = new ArrayList<>();
                for (Resource r : project.getResources()) {
                    for (Allocation alloc : r.getAllocations()) {
                        if (alloc.getTask().getId() == t.getId()) {
                            resStr.add(r.getName() + (alloc.getLoadPercentage() < 100 ? "*" : ""));
                        }
                    }
                }
                return String.join(", ", resStr);
            default: return "";
        }
    }
}