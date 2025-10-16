import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.List;

public class TaskDialog extends JDialog {
    private boolean succeeded = false;

    public TaskDialog(Frame parent, Project project) {
        super(parent, "Add Task", true);
        setSize(400, 400);
        setLocationRelativeTo(parent);

        JPanel panel = new JPanel(new GridLayout(8,2));
        JTextField idField = new JTextField();
        JTextField titleField = new JTextField();
        JTextField startField = new JTextField("yyyyMMdd+HHmm");
        JTextField endField = new JTextField("yyyyMMdd+HHmm");
        JTextField depField = new JTextField();

        panel.add(new JLabel("ID:")); panel.add(idField);
        panel.add(new JLabel("Title:")); panel.add(titleField);
        panel.add(new JLabel("Start (yyyyMMdd+HHmm):")); panel.add(startField);
        panel.add(new JLabel("End (yyyyMMdd+HHmm):")); panel.add(endField);
        panel.add(new JLabel("Dependencies (comma IDs):")); panel.add(depField);

        JButton okBtn = new JButton("OK");
        JButton cancelBtn = new JButton("Cancel");
        panel.add(okBtn); panel.add(cancelBtn);

        add(panel);

        okBtn.addActionListener(e -> {
            try {
                int id = Integer.parseInt(idField.getText().trim());
                String title = titleField.getText().trim();
                LocalDateTime start = LocalDateTime.parse(startField.getText().trim(), DateTimeFormatter.ofPattern("yyyyMMdd+HHmm"));
                LocalDateTime end = LocalDateTime.parse(endField.getText().trim(), DateTimeFormatter.ofPattern("yyyyMMdd+HHmm"));
                List<Integer> depIds = new ArrayList<>();
                String depTxt = depField.getText().trim();
                if (!depTxt.isEmpty()) {
                    for (String dep : depTxt.split(",")) {
                        depIds.add(Integer.parseInt(dep.trim()));
                    }
                }
                Task t = new Task(id, title, start, end, depIds);
                project.addTask(t);
                succeeded = true;
                dispose();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        });

        cancelBtn.addActionListener(e -> dispose());
    }

    public boolean isSucceeded() { return succeeded; }
}