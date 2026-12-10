package com.ruet.covergen.ui;

import com.ruet.covergen.model.Course;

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
 * Modal dialog allowing students to add a new course to the local catalog.
 */
public class AddCourseDialog extends JDialog {
    private final JTextField codeField = new JTextField(16);
    private final JTextField titleField = new JTextField(28);
    private final JComboBox<String> semesterCombo = new JComboBox<>(new String[]{
            "1st Year Odd", "1st Year Even",
            "2nd Year Odd", "2nd Year Even",
            "3rd Year Odd", "3rd Year Even",
            "4th Year Odd", "4th Year Even",
            "Custom"
    });
    private final JComboBox<String> typeCombo = new JComboBox<>(new String[]{
            "Sessional", "Theory", "Project/Thesis"
    });

    private Course createdCourse;

    public AddCourseDialog(JFrame owner) {
        super(owner, "Add New Course", true);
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

        addRow(form, gbc, 0, "Course Code (e.g. CSE 3102):", codeField);
        addRow(form, gbc, 1, "Course Title:", titleField);
        addRow(form, gbc, 2, "Semester:", semesterCombo);
        addRow(form, gbc, 3, "Course Type:", typeCombo);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        JButton cancelBtn = new JButton("Cancel");
        JButton saveBtn = new JButton("Add Course");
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
        String code = codeField.getText().trim();
        String title = titleField.getText().trim();
        if (code.isEmpty() || title.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please enter both Course Code and Course Title.",
                    "Missing Information",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        createdCourse = new Course(
                code,
                title,
                String.valueOf(semesterCombo.getSelectedItem()),
                String.valueOf(typeCombo.getSelectedItem())
        );
        dispose();
    }

    public Course getCreatedCourse() {
        return createdCourse;
    }
}
