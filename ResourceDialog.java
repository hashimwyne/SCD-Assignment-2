import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;

public class ResourceDialog extends JDialog {
    private boolean succeeded = false;

    public ResourceDialog(Frame parent, Project project) {
        super(parent, "Add Resource", true);
        setSize(400, 400);
        setLocationRelativeTo(parent);

        JPanel panel = new JPanel(new GridLayout(6,2));
        JTextField nameField = new JTextField();
        JTextField allocField = new JTextField("taskId:percent, ...");

        panel.add(new JLabel("Resource Name:")); panel.add(nameField);
        panel.add(new JLabel("Allocations (taskId:percent, ...):")); panel.add(allocField);

        JButton okBtn = new JButton("OK");
        JButton cancelBtn = new JButton("Cancel");
        panel.add(okBtn); panel.add(cancelBtn);

        add(panel);

        okBtn.addActionListener(e -> {
            try {
                String name = nameField.getText().trim();
                Resource res = new Resource(name);
                String allocTxt = allocField.getText().trim();
                if (!allocTxt.isEmpty()) {
                    for (String alloc : allocTxt.split(",")) {
                        String[] parts = alloc.trim().split(":");
                        if (parts.length == 2) {
                            int taskId = Integer.parseInt(parts[0].trim());
                            int percent = Integer.parseInt(parts[1].trim());
                            Task t = project.getTaskById(taskId);
                            if (t != null) res.addAllocation(new Allocation(t, percent));
                        }
                    }
                }
                project.getResources().add(res);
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