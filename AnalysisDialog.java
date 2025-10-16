import javax.swing.*;
import java.awt.*;
import java.util.*;
import java.util.List;

public class AnalysisDialog extends JDialog {
    public AnalysisDialog(Frame parent, Project project) {
        super(parent, "Analysis", true);
        setSize(600, 400);
        setLocationRelativeTo(parent);

        JPanel radioPanel = new JPanel(new GridLayout(4,1));
        ButtonGroup bg = new ButtonGroup();
        JRadioButton rb1 = new JRadioButton("Project completion time and duration", true);
        JRadioButton rb2 = new JRadioButton("Overlapping tasks");
        JRadioButton rb3 = new JRadioButton("Resources and teams");
        JRadioButton rb4 = new JRadioButton("Effort breakdown: Resource-wise");
        bg.add(rb1); bg.add(rb2); bg.add(rb3); bg.add(rb4);
        radioPanel.add(rb1); radioPanel.add(rb2); radioPanel.add(rb3); radioPanel.add(rb4);

        JTextArea resultArea = new JTextArea(10, 50);
        resultArea.setEditable(false);

        JButton analyzeBtn = new JButton("Analyze");

        analyzeBtn.addActionListener(e -> {
            StringBuilder sb = new StringBuilder();
            if (rb1.isSelected()) {
                sb.append("Project Start: ").append(project.getProjectStartTime()).append("\n");
                sb.append("Project End:   ").append(project.getProjectEndTime()).append("\n");
                sb.append("Total Duration (hours): ").append(project.getProjectDurationInHours()).append("\n");
            } else if (rb2.isSelected()) {
                List<Task> overlaps = project.getOverlappingTasks();
                if (overlaps.isEmpty()) sb.append("No overlapping tasks found.\n");
                else for (Task t : overlaps) {
                    sb.append("Task ").append(t.getId()).append(" (").append(t.getTitle()).append(") overlaps with: ");
                    for (Task d : t.getOverlappingDependencies())
                        sb.append("Task ").append(d.getId()).append("; ");
                    sb.append("\n");
                }
            } else if (rb3.isSelected()) {
                for (Task t : project.getTasks()) {
                    List<Resource> team = project.getTeamForTask(t.getId());
                    sb.append("Task ").append(t.getId()).append(" (").append(t.getTitle()).append("): ");
                    if (team.isEmpty()) sb.append("No resources assigned.\n");
                    else for (Resource r : team) sb.append(r.getName()).append(" ");
                    sb.append("\n");
                }
            } else if (rb4.isSelected()) {
                Map<Resource, Double> effortMap = project.getEffortByResource();
                for (Map.Entry<Resource, Double> entry : effortMap.entrySet()) {
                    sb.append(entry.getKey().getName()).append(": ").append(String.format("%.2f", entry.getValue())).append(" hours\n");
                }
            }
            resultArea.setText(sb.toString());
        });

        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.add(analyzeBtn, BorderLayout.WEST);
        bottomPanel.add(new JScrollPane(resultArea), BorderLayout.CENTER);

        setLayout(new BorderLayout());
        add(radioPanel, BorderLayout.NORTH);
        add(bottomPanel, BorderLayout.CENTER);
    }
}