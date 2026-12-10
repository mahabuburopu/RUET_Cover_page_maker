package com.ruet.covergen.ui;

import com.ruet.covergen.model.Teacher;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

/**
 * Modal dialog allowing students to add a RUET faculty member to the local directory.
 */
public class AddTeacherDialog extends JDialog {
    private final JTextField nameField = new JTextField(26);
    private final JComboBox<String> designationCombo = new JComboBox<>(new String[]{
            "Professor",
            "Professor & Head",
            "Associate Professor",
            "Assistant Professor",
            "Lecturer"
    });
    private final JComboBox<String> departmentCombo = new JComboBox<>(new String[]{
            "Computer Science & Engineering",
            "Electrical & Electronic Engineering",
            "Mathematics",
            "Physics",
            "Chemistry",
            "Humanities"
    });

    private Teacher createdTeacher;

    public AddTeacherDialog(JFrame owner) {
        super(owner, "Add RUET Faculty Member", true);
        designationCombo.setEditable(true);
        departmentCombo.setEditable(true);
        buildUi();
        pack();
        setLocationRelativeTo(owner);
    }

    private void buildUi() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(14, 16, 10, 16));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        addRow(form, gbc, 0, "Teacher Name:", nameField);
        addRow(form, gbc, 1, "Designation:", designationCombo);
        addRow(form, gbc, 2, "Department:", departmentCombo);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        JButton cancelBtn = new JButton("Cancel");
        JButton saveBtn = new JButton("Add Teacher");
        cancelBtn.addActionListener(e -> dispose());
        saveBtn.addActionListener(e -> onSave());
        buttons.add(cancelBtn);
        buttons.add(saveBtn);

        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(form, BorderLayout.CENTER);
        getContentPane().add(buttons, BorderLayout.SOUTH);
        getRootPane().setDefaultButton(saveBtn);
    }

    private static void addRow(JPanel panel, GridBagConstraints gbc, int row, String label, java.awt.Component field) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0;
        panel.add(new JLabel(label), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        panel.add(field, gbc);
    }

    private void onSave() {
        String name = nameField.getText().trim();
        String designation = String.valueOf(designationCombo.getSelectedItem()).trim();
        String department = String.valueOf(departmentCombo.getSelectedItem()).trim();
        if (name.isEmpty() || designation.isEmpty() || department.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please enter Teacher Name, Designation, and Department.",
                    "Missing Information",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        createdTeacher = new Teacher(name, designation, department);
        dispose();
    }

    public Teacher getCreatedTeacher() {
        return createdTeacher;
    }
}
