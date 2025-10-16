import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.File;

public class ProjectPlanningApp extends JFrame {
    private Project project;
    private ProjectTableModel tableModel;
    private JTable projectTable;
    private JTextField projectNameField;

    public ProjectPlanningApp() {
        setTitle("Project Planning Application");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1100, 600);
        setLocationRelativeTo(null);

        project = new Project();
        tableModel = new ProjectTableModel(project);
        projectTable = new JTable(tableModel);

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton newBtn = new JButton("New");
        JButton saveBtn = new JButton("Save");
        JButton closeBtn = new JButton("Close");
        JButton uploadTasksBtn = new JButton("Upload Tasks");
        JButton uploadResBtn = new JButton("Upload Resources");
        JButton analyzeBtn = new JButton("Analyze");
        JButton visualizeBtn = new JButton("Visualize");
        projectNameField = new JTextField(20);

        topPanel.add(newBtn);
        topPanel.add(saveBtn);
        topPanel.add(closeBtn);
        topPanel.add(uploadTasksBtn);
        topPanel.add(uploadResBtn);
        topPanel.add(analyzeBtn);
        topPanel.add(visualizeBtn);
        topPanel.add(new JLabel("Project:"));
        topPanel.add(projectNameField);

        JScrollPane scrollPane = new JScrollPane(projectTable);

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton addTaskBtn = new JButton("Add Task");
        JButton addResBtn = new JButton("Add Resource");
        bottomPanel.add(addTaskBtn);
        bottomPanel.add(addResBtn);

        setLayout(new BorderLayout());
        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        // --- Button Listeners ---
        newBtn.addActionListener(e -> {
            project = new Project();
            tableModel.setProject(project);
            projectNameField.setText("");
        });

        saveBtn.addActionListener(e -> {
            JOptionPane.showMessageDialog(this, "Save option not implemented (requires DB or file design).");
        });

        closeBtn.addActionListener(e -> dispose());

        uploadTasksBtn.addActionListener(e -> {
            JFileChooser fc = new JFileChooser();
            int ret = fc.showOpenDialog(this);
            if (ret == JFileChooser.APPROVE_OPTION) {
                File file = fc.getSelectedFile();
                try {
                    project.loadTasks(file.getAbsolutePath());
                    tableModel.fireTableDataChanged();
                    tableModel.setProject(project);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Error uploading tasks: " + ex.getMessage());
                }
            }
        });

        uploadResBtn.addActionListener(e -> {
            JFileChooser fc = new JFileChooser();
            int ret = fc.showOpenDialog(this);
            if (ret == JFileChooser.APPROVE_OPTION) {
                File file = fc.getSelectedFile();
                try {
                    project.loadResources(file.getAbsolutePath());
                    tableModel.fireTableDataChanged();
                    tableModel.setProject(project);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Error uploading resources: " + ex.getMessage());
                }
            }
        });

        addTaskBtn.addActionListener(e -> {
            TaskDialog dialog = new TaskDialog(this, project);
            dialog.setVisible(true);
            if (dialog.isSucceeded()) {
                tableModel.fireTableDataChanged();
            }
        });

        addResBtn.addActionListener(e -> {
            ResourceDialog dialog = new ResourceDialog(this, project);
            dialog.setVisible(true);
            if (dialog.isSucceeded()) {
                tableModel.fireTableDataChanged();
            }
        });

        analyzeBtn.addActionListener(e -> {
            AnalysisDialog dialog = new AnalysisDialog(this, project);
            dialog.setVisible(true);
        });

        visualizeBtn.addActionListener(e -> {
            JDialog dialog = new JDialog(this, "Gantt Chart", true);
            dialog.setSize(900, 400);
            dialog.setLocationRelativeTo(this);
            dialog.add(new GanttChartPanel(project));
            dialog.setVisible(true);
        });
    }
}