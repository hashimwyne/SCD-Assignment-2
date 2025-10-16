import javax.swing.*;
import java.awt.*;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;
import java.util.List;

public class GanttChartPanel extends JPanel {
    private Project project;
    private List<Task> tasks;
    private LocalDateTime projectStart;
    private LocalDateTime projectEnd;

    public GanttChartPanel(Project project) {
        this.project = project;
        this.tasks = new ArrayList<>(project.getTasks());
        this.projectStart = project.getProjectStartTime();
        this.projectEnd = project.getProjectEndTime();
        setPreferredSize(new Dimension(800, 300));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (projectStart == null || projectEnd == null) return;

        int margin = 80;
        int rowHeight = 30;
        int chartWidth = getWidth() - margin - 40;
        long totalHours = Duration.between(projectStart, projectEnd).toHours();
        if (totalHours == 0) totalHours = 1;
        int y = margin;

        g.setFont(new Font("Arial", Font.PLAIN, 12));
        g.drawString("Gantt Chart (Each row = Task, X axis = Time)", margin, 30);

        for (Task t : tasks) {
            long startOffset = Duration.between(projectStart, t.getStartTime()).toHours();
            long taskDuration = Duration.between(t.getStartTime(), t.getEndTime()).toHours();
            int xStart = margin + (int)((startOffset * chartWidth) / totalHours);
            int width = Math.max(5, (int)((taskDuration * chartWidth) / totalHours));

            g.setColor(Color.BLUE);
            g.fillRect(xStart, y, width, rowHeight - 6);
            g.setColor(Color.BLACK);
            g.drawRect(xStart, y, width, rowHeight - 6);
            g.drawString(t.getTitle(), 10, y + rowHeight / 2);
            g.drawString("ID: " + t.getId(), xStart, y - 3);

            y += rowHeight;
        }
    }
}