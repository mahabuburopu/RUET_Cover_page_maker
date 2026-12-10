package com.ruet.covergen.ui;

import com.ruet.covergen.generator.DocumentGenerator;
import com.ruet.covergen.model.Course;
import com.ruet.covergen.model.CoverPageData;
import com.ruet.covergen.model.StudentInfo;
import com.ruet.covergen.model.Teacher;
import com.ruet.covergen.repository.CourseRepository;
import com.ruet.covergen.repository.ProfileStore;
import com.ruet.covergen.repository.TeacherRepository;

import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.border.TitledBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.plaf.basic.BasicButtonUI;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Desktop;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Image;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Main Swing GUI window for creating RUET Lab Report / Assignment cover pages.
 */
public class CoverPageFrame extends JFrame {
    private static final DateTimeFormatter DEFAULT_DATE_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter[] PARSE_FORMATS = new DateTimeFormatter[]{
            DateTimeFormatter.ofPattern("dd/MM/yyyy"),
            DateTimeFormatter.ofPattern("d/M/yyyy"),
            DateTimeFormatter.ofPattern("dd-MM-yyyy"),
            DateTimeFormatter.ofPattern("d-M-yyyy"),
            DateTimeFormatter.ISO_LOCAL_DATE
    };

    private final CourseRepository courseRepository;
    private final TeacherRepository teacherRepository;
    private final ProfileStore profileStore;
    private final DocumentGenerator docxGenerator;
    private final DocumentGenerator pdfGenerator;

    // Document type (editable dropdown with presets + single-line custom text) & Course fields
    private final JComboBox<String> docTypeCombo = new JComboBox<>(new String[]{
            "LAB REPORT", "ASSIGNMENT", "PROJECT REPORT", "SEMINAR REPORT", "TERM PAPER"
    });
    private final JComboBox<String> semesterFilterCombo = new JComboBox<>();
    private final JComboBox<Course> courseCombo = new JComboBox<>();
    private final JTextField courseNoField = new JTextField(16);
    private final JTextField courseTitleField = new JTextField(24);
    private final JTextField itemLabelField = new JTextField("Experiment no", 12);
    private final JTextField itemNumberField = new JTextField("01", 8);
    private final JTextField topicLabelField = new JTextField("Experiment name", 12);
    private final JTextField topicValueField = new JTextField("", 20);

    // Teacher fields
    private final JComboBox<String> teacherDeptFilterCombo = new JComboBox<>();
    private final JTextField teacherSearchField = new JTextField(18);
    private final JComboBox<Teacher> teacherCombo = new JComboBox<>();
    private final JTextField teacherNameField = new JTextField(22);
    private final JTextField teacherDesignationField = new JTextField(22);
    private final JTextField teacherDeptField = new JTextField(22);

    // Student fields
    private final JTextField studentDeptField = new JTextField("COMPUTER SCIENCE & ENGINEERING", 24);
    private final JTextField studentNameField = new JTextField(24);
    private final JTextField studentRollField = new JTextField(14);
    private final JComboBox<String> studentSectionCombo = new JComboBox<>(new String[]{"", "A", "B", "C"});
    private final JTextField studentSessionField = new JTextField("2024-25", 14);

    // Date fields
    private final JTextField dateOfExperimentField = new JTextField(12);
    private final JTextField dateOfSubmissionField = new JTextField(12);

    // Live preview & state
    private final CoverPreviewPanel previewPanel;
    private boolean updatingFieldsProgrammatically = false;
    private boolean itemLabelUserEdited = false;
    private File lastSaveDirectory = new File(System.getProperty("user.home"), "Documents");

    public CoverPageFrame(Path baseDir,
                          CourseRepository courseRepository,
                          TeacherRepository teacherRepository,
                          ProfileStore profileStore,
                          DocumentGenerator docxGenerator,
                          DocumentGenerator pdfGenerator) {
        super("RUET Cover Page Generator — Word (.docx) & PDF (.pdf)");
        this.courseRepository = courseRepository;
        this.teacherRepository = teacherRepository;
        this.profileStore = profileStore;
        this.docxGenerator = docxGenerator;
        this.pdfGenerator = pdfGenerator;
        this.previewPanel = new CoverPreviewPanel(baseDir);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1160, 760));
        setPreferredSize(new Dimension(1300, 840));
        applyAppIcon(baseDir);

        buildUi();
        loadInitialData();
        wireEvents();
        refreshPreview();

        pack();
        setLocationRelativeTo(null);
    }

    private void applyAppIcon(Path baseDir) {
        BufferedImage raw = null;
        try (InputStream stream = CoverPageFrame.class.getResourceAsStream("/app_icon.png")) {
            if (stream != null) {
                raw = ImageIO.read(stream);
            }
        } catch (IOException ignored) {
            // Fall through
        }
        if (raw == null) {
            Path fallback = baseDir.resolve("resources").resolve("app_icon.png");
            if (Files.exists(fallback)) {
                try {
                    raw = ImageIO.read(fallback.toFile());
                } catch (IOException ignored) {
                    return;
                }
            }
        }
        if (raw == null) {
            return;
        }
        List<Image> icons = new ArrayList<>();
        for (int sz : new int[]{16, 32, 48, 64, 128, 256}) {
            icons.add(raw.getScaledInstance(sz, sz, Image.SCALE_SMOOTH));
        }
        setIconImages(icons);
    }

    private void buildUi() {
        JPanel formContainer = new JPanel(new GridBagLayout());
        formContainer.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        GridBagConstraints outerGbc = new GridBagConstraints();
        outerGbc.gridx = 0;
        outerGbc.weightx = 1.0;
        outerGbc.fill = GridBagConstraints.HORIZONTAL;
        outerGbc.insets = new Insets(0, 0, 10, 0);

        outerGbc.gridy = 0;
        formContainer.add(buildDocumentAndCourseSection(), outerGbc);

        outerGbc.gridy = 1;
        formContainer.add(buildTeacherSection(), outerGbc);

        outerGbc.gridy = 2;
        formContainer.add(buildStudentSection(), outerGbc);

        outerGbc.gridy = 3;
        formContainer.add(buildDatesSection(), outerGbc);

        outerGbc.gridy = 4;
        outerGbc.weighty = 1.0;
        outerGbc.fill = GridBagConstraints.BOTH;
        formContainer.add(new JPanel(), outerGbc);

        JScrollPane formScroll = new JScrollPane(formContainer);
        formScroll.getVerticalScrollBar().setUnitIncrement(16);
        formScroll.setBorder(BorderFactory.createEmptyBorder());

        // Bottom save bar
        JPanel actionBar = new JPanel(new BorderLayout(0, 6));
        actionBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(210, 214, 220)),
                BorderFactory.createEmptyBorder(10, 14, 10, 14)
        ));

        JLabel hintLabel = new JLabel("Export single-page A4 cover as Word (.docx) or PDF (.pdf).");
        hintLabel.setForeground(new Color(95, 102, 112));
        actionBar.add(hintLabel, BorderLayout.NORTH);

        JPanel exportButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));

        JButton savePdfBtn = createSolidButton("Save as PDF (.pdf)...", new Color(186, 44, 44));
        savePdfBtn.addActionListener(e -> onSaveDocument("pdf"));

        JButton saveDocxBtn = createSolidButton("Save as Word (.docx)...", new Color(22, 102, 196));
        saveDocxBtn.addActionListener(e -> onSaveDocument("docx"));

        exportButtons.add(savePdfBtn);
        exportButtons.add(saveDocxBtn);
        actionBar.add(exportButtons, BorderLayout.CENTER);

        JPanel leftSide = new JPanel(new BorderLayout());
        leftSide.add(formScroll, BorderLayout.CENTER);
        leftSide.add(actionBar, BorderLayout.SOUTH);

        JPanel rightSide = new JPanel(new BorderLayout());
        JLabel previewHeader = new JLabel("  Live A4 Cover Page Preview");
        previewHeader.setFont(previewHeader.getFont().deriveFont(Font.BOLD, 12f));
        previewHeader.setBorder(BorderFactory.createEmptyBorder(8, 8, 6, 8));
        rightSide.add(previewHeader, BorderLayout.NORTH);
        rightSide.add(previewPanel, BorderLayout.CENTER);

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, leftSide, rightSide);
        splitPane.setDividerLocation(660);
        splitPane.setResizeWeight(0.55);

        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(splitPane, BorderLayout.CENTER);
    }

    private JPanel buildDocumentAndCourseSection() {
        JPanel panel = createSectionPanel("1. Document Type & Course Details");
        GridBagConstraints gbc = baseGbc();

        docTypeCombo.setEditable(true);
        docTypeCombo.setToolTipText("Choose a preset or type any custom single-line document title");
        addLabeledRow(panel, gbc, 0, "Document Type:", docTypeCombo);

        addLabeledRow(panel, gbc, 1, "Semester Filter:", semesterFilterCombo);

        JPanel courseSelectRow = new JPanel(new BorderLayout(6, 0));
        courseCombo.setPreferredSize(new Dimension(280, 26));
        JButton addCourseBtn = new JButton("+ Add");
        addCourseBtn.setToolTipText("Add a custom course to catalog");
        addCourseBtn.addActionListener(e -> onAddCourse());
        courseSelectRow.add(courseCombo, BorderLayout.CENTER);
        courseSelectRow.add(addCourseBtn, BorderLayout.EAST);
        addLabeledRow(panel, gbc, 2, "Select Course:", courseSelectRow);

        courseNoField.setToolTipText("Type or pick a course code (e.g. CSE 2206) to auto-fill title");
        addLabeledRow(panel, gbc, 3, "Course No:", courseNoField);
        addLabeledRow(panel, gbc, 4, "Course Title:", courseTitleField);

        JPanel itemRow = new JPanel(new BorderLayout(6, 0));
        itemRow.add(itemLabelField, BorderLayout.WEST);
        itemRow.add(itemNumberField, BorderLayout.CENTER);
        addLabeledRow(panel, gbc, 5, "Number Label & Value:", itemRow);

        JPanel topicRow = new JPanel(new BorderLayout(6, 0));
        topicRow.add(topicLabelField, BorderLayout.WEST);
        topicRow.add(topicValueField, BorderLayout.CENTER);
        addLabeledRow(panel, gbc, 6, "Optional Title / Topic:", topicRow);

        return panel;
    }

    private JPanel buildTeacherSection() {
        JPanel panel = createSectionPanel("2. Submitted To (RUET Teacher)");
        GridBagConstraints gbc = baseGbc();

        addLabeledRow(panel, gbc, 0, "Teacher Department:", teacherDeptFilterCombo);
        addLabeledRow(panel, gbc, 1, "Quick Search:", teacherSearchField);

        JPanel teacherSelectRow = new JPanel(new BorderLayout(6, 0));
        teacherCombo.setPreferredSize(new Dimension(280, 26));
        JButton addTeacherBtn = new JButton("+ Add");
        addTeacherBtn.setToolTipText("Add another teacher to directory");
        addTeacherBtn.addActionListener(e -> onAddTeacher());
        teacherSelectRow.add(teacherCombo, BorderLayout.CENTER);
        teacherSelectRow.add(addTeacherBtn, BorderLayout.EAST);
        addLabeledRow(panel, gbc, 2, "Select Teacher:", teacherSelectRow);

        addLabeledRow(panel, gbc, 3, "Teacher Name:", teacherNameField);
        addLabeledRow(panel, gbc, 4, "Designation:", teacherDesignationField);
        addLabeledRow(panel, gbc, 5, "Dept (on Cover):", teacherDeptField);

        return panel;
    }

    private JPanel buildStudentSection() {
        JPanel panel = createSectionPanel("3. Submitted By (Student Info)");
        GridBagConstraints gbc = baseGbc();

        addLabeledRow(panel, gbc, 0, "Department Header:", studentDeptField);
        addLabeledRow(panel, gbc, 1, "Student Name:", studentNameField);
        addLabeledRow(panel, gbc, 2, "Student Roll:", studentRollField);

        studentSectionCombo.setEditable(true);
        studentSectionCombo.setToolTipText("Choose A, B, C, leave blank to omit, or type any custom section");
        addLabeledRow(panel, gbc, 3, "Section:", studentSectionCombo);

        JPanel sessionRow = new JPanel(new BorderLayout(6, 0));
        studentSessionField.setToolTipText("e.g. 2024-25");
        sessionRow.add(studentSessionField, BorderLayout.CENTER);
        JButton saveProfileBtn = new JButton("Save Default");
        saveProfileBtn.setToolTipText("Remember my Name, Roll, Section, Session, and Department for future launches");
        saveProfileBtn.addActionListener(e -> onSaveProfile());
        sessionRow.add(saveProfileBtn, BorderLayout.EAST);
        addLabeledRow(panel, gbc, 4, "Session:", sessionRow);

        return panel;
    }

    private JPanel buildDatesSection() {
        JPanel panel = createSectionPanel("4. Dates (Bottom of Page)");
        GridBagConstraints gbc = baseGbc();

        addLabeledRow(panel, gbc, 0, "Date of Experiment:", buildDateRow(dateOfExperimentField, "Date of Experiment"));
        addLabeledRow(panel, gbc, 1, "Date of Submission:", buildDateRow(dateOfSubmissionField, "Date of Submission"));

        return panel;
    }

    private JPanel buildDateRow(JTextField field, String labelName) {
        JPanel row = new JPanel(new BorderLayout(6, 0));
        row.add(field, BorderLayout.CENTER);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0));
        JButton todayBtn = new JButton("Today");
        todayBtn.setToolTipText("Set " + labelName + " to today");
        todayBtn.addActionListener(e -> field.setText(LocalDate.now().format(DEFAULT_DATE_FMT)));

        JButton oneWeekBeforeBtn = new JButton("1 Wk Before");
        oneWeekBeforeBtn.setToolTipText("Decrease " + labelName + " by 1 week (press repeatedly for 2, 3+ weeks)");
        oneWeekBeforeBtn.addActionListener(e -> {
            LocalDate current = parseDateOrToday(field.getText());
            field.setText(current.minusWeeks(1).format(DEFAULT_DATE_FMT));
        });

        JButton oneWeekAfterBtn = new JButton("1 Wk After");
        oneWeekAfterBtn.setToolTipText("Increase " + labelName + " by 1 week (press repeatedly for 2, 3+ weeks)");
        oneWeekAfterBtn.addActionListener(e -> {
            LocalDate current = parseDateOrToday(field.getText());
            field.setText(current.plusWeeks(1).format(DEFAULT_DATE_FMT));
        });

        JButton clearBtn = new JButton("Clear");
        clearBtn.addActionListener(e -> field.setText(""));

        btns.add(todayBtn);
        btns.add(oneWeekBeforeBtn);
        btns.add(oneWeekAfterBtn);
        btns.add(clearBtn);
        row.add(btns, BorderLayout.EAST);
        return row;
    }

    private static LocalDate parseDateOrToday(String text) {
        if (text != null && !text.isBlank()) {
            String trimmed = text.trim();
            for (DateTimeFormatter fmt : PARSE_FORMATS) {
                try {
                    return LocalDate.parse(trimmed, fmt);
                } catch (DateTimeParseException ignored) {
                    // Try next format
                }
            }
        }
        return LocalDate.now();
    }

    private static JButton createSolidButton(String text, Color bg) {
        JButton btn = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color fill = getModel().isPressed() ? bg.darker()
                        : getModel().isRollover() ? bg.brighter() : bg;
                g2.setColor(fill);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 6, 6);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setUI(new BasicButtonUI());
        btn.setOpaque(false);
        btn.setContentAreaFilled(false);
        btn.setForeground(Color.WHITE);
        btn.setFont(btn.getFont().deriveFont(Font.BOLD, 13f));
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        return btn;
    }

    private static JPanel createSectionPanel(String title) {
        JPanel panel = new JPanel(new GridBagLayout());
        TitledBorder border = BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(205, 210, 218)),
                title
        );
        border.setTitleFont(border.getTitleFont().deriveFont(Font.BOLD, 12f));
        panel.setBorder(BorderFactory.createCompoundBorder(
                border,
                BorderFactory.createEmptyBorder(6, 10, 10, 10)
        ));
        return panel;
    }

    private static GridBagConstraints baseGbc() {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        return gbc;
    }

    private static void addLabeledRow(JPanel panel, GridBagConstraints gbc, int row, String labelText, java.awt.Component comp) {
        gbc.gridy = row;
        gbc.gridx = 0;
        gbc.weightx = 0.0;
        JLabel label = new JLabel(labelText);
        label.setPreferredSize(new Dimension(135, 24));
        panel.add(label, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        panel.add(comp, gbc);
    }

    private void loadInitialData() {
        updatingFieldsProgrammatically = true;
        try {
            // Semesters
            DefaultComboBoxModel<String> semModel = new DefaultComboBoxModel<>();
            semModel.addElement("All Semesters");
            for (String sem : courseRepository.findAllSemesters()) {
                semModel.addElement(sem);
            }
            semesterFilterCombo.setModel(semModel);
            reloadCourseCombo("All Semesters");

            // Select default example course CSE 2206 if available, else first
            Optional<Course> defaultCourse = courseRepository.findByCode("CSE 2206");
            if (defaultCourse.isPresent()) {
                courseCombo.setSelectedItem(defaultCourse.get());
                applySelectedCourse(defaultCourse.get());
            } else if (courseCombo.getItemCount() > 0) {
                courseCombo.setSelectedIndex(0);
                applySelectedCourse((Course) courseCombo.getSelectedItem());
            }

            // Teacher Departments
            DefaultComboBoxModel<String> deptModel = new DefaultComboBoxModel<>();
            deptModel.addElement("All Departments");
            for (String dept : teacherRepository.findAllDepartments()) {
                deptModel.addElement(dept);
            }
            teacherDeptFilterCombo.setModel(deptModel);
            teacherDeptFilterCombo.setSelectedItem("Computer Science & Engineering");
            reloadTeacherCombo();

            // Select default teacher if available
            selectDefaultTeacher("Sadia Zaman Mishu");

            // Load saved student profile
            StudentInfo saved = profileStore.load();
            if (!saved.getDepartment().isEmpty()) {
                studentDeptField.setText(saved.getDepartment());
            }
            studentNameField.setText(saved.getName());
            studentRollField.setText(saved.getRoll());
            studentSectionCombo.setSelectedItem(saved.getSection());
            studentSessionField.setText(saved.getSession());

            // Default dates
            String today = LocalDate.now().format(DEFAULT_DATE_FMT);
            dateOfExperimentField.setText(today);
            dateOfSubmissionField.setText(today);
        } finally {
            updatingFieldsProgrammatically = false;
        }
    }

    private void selectDefaultTeacher(String preferredName) {
        for (int i = 0; i < teacherCombo.getItemCount(); i++) {
            Teacher t = teacherCombo.getItemAt(i);
            if (t.getName().equalsIgnoreCase(preferredName)) {
                teacherCombo.setSelectedIndex(i);
                applySelectedTeacher(t);
                return;
            }
        }
        if (teacherCombo.getItemCount() > 0) {
            teacherCombo.setSelectedIndex(0);
            applySelectedTeacher(teacherCombo.getItemAt(0));
        }
    }

    private void reloadCourseCombo(String semester) {
        List<Course> filtered = courseRepository.findBySemester(semester);
        DefaultComboBoxModel<Course> model = new DefaultComboBoxModel<>();
        for (Course c : filtered) {
            model.addElement(c);
        }
        courseCombo.setModel(model);
    }

    private void reloadTeacherCombo() {
        String selectedDept = String.valueOf(teacherDeptFilterCombo.getSelectedItem());
        String query = teacherSearchField.getText().trim().toLowerCase();

        List<Teacher> deptTeachers = teacherRepository.findByDepartment(selectedDept);
        DefaultComboBoxModel<Teacher> model = new DefaultComboBoxModel<>();
        for (Teacher t : deptTeachers) {
            if (query.isEmpty()
                    || t.getName().toLowerCase().contains(query)
                    || t.getDesignation().toLowerCase().contains(query)) {
                model.addElement(t);
            }
        }
        teacherCombo.setModel(model);
        if (model.getSize() > 0) {
            teacherCombo.setSelectedIndex(0);
            applySelectedTeacher(model.getElementAt(0));
        }
    }

    private void applySelectedCourse(Course course) {
        if (course == null) {
            return;
        }
        updatingFieldsProgrammatically = true;
        try {
            courseNoField.setText(course.getPrintedCode());
            courseTitleField.setText(course.getTitle());
        } finally {
            updatingFieldsProgrammatically = false;
        }
    }

    private void applySelectedTeacher(Teacher teacher) {
        if (teacher == null) {
            return;
        }
        updatingFieldsProgrammatically = true;
        try {
            teacherNameField.setText(teacher.getName());
            teacherDesignationField.setText(teacher.getDesignation());
            teacherDeptField.setText(teacher.getDepartment());
        } finally {
            updatingFieldsProgrammatically = false;
        }
    }

    private void wireEvents() {
        semesterFilterCombo.addActionListener(e -> {
            if (updatingFieldsProgrammatically) return;
            reloadCourseCombo(String.valueOf(semesterFilterCombo.getSelectedItem()));
            if (courseCombo.getItemCount() > 0) {
                courseCombo.setSelectedIndex(0);
                applySelectedCourse((Course) courseCombo.getSelectedItem());
            }
            refreshPreview();
        });

        courseCombo.addActionListener(e -> {
            if (updatingFieldsProgrammatically) return;
            applySelectedCourse((Course) courseCombo.getSelectedItem());
            refreshPreview();
        });

        // Auto-fill Course Title when user types a known Course Code
        courseNoField.getDocument().addDocumentListener(new SimpleDocumentListener(() -> {
            if (!updatingFieldsProgrammatically) {
                Optional<Course> match = courseRepository.findByCode(courseNoField.getText());
                if (match.isPresent()) {
                    updatingFieldsProgrammatically = true;
                    try {
                        courseTitleField.setText(match.get().getTitle());
                        courseCombo.setSelectedItem(match.get());
                    } finally {
                        updatingFieldsProgrammatically = false;
                    }
                }
            }
            refreshPreview();
        }));

        // Smart label update when selecting or typing Document Type
        Runnable syncDocTypeLabels = () -> {
            if (!updatingFieldsProgrammatically && !itemLabelUserEdited) {
                String type = getDocTypeText().toUpperCase();
                updatingFieldsProgrammatically = true;
                try {
                    if (type.contains("ASSIGNMENT")) {
                        itemLabelField.setText("Assignment no");
                        topicLabelField.setText("Assignment topic");
                    } else if (type.contains("PROJECT")) {
                        itemLabelField.setText("Project no");
                        topicLabelField.setText("Project title");
                    } else {
                        itemLabelField.setText("Experiment no");
                        topicLabelField.setText("Experiment name");
                    }
                } finally {
                    updatingFieldsProgrammatically = false;
                }
            }
            refreshPreview();
        };

        docTypeCombo.addActionListener(e -> syncDocTypeLabels.run());
        JTextField docTypeEditor = (JTextField) docTypeCombo.getEditor().getEditorComponent();
        docTypeEditor.getDocument().addDocumentListener(new SimpleDocumentListener(syncDocTypeLabels));

        itemLabelField.getDocument().addDocumentListener(new SimpleDocumentListener(() -> {
            if (!updatingFieldsProgrammatically) {
                itemLabelUserEdited = true;
            }
            refreshPreview();
        }));

        teacherDeptFilterCombo.addActionListener(e -> {
            if (updatingFieldsProgrammatically) return;
            reloadTeacherCombo();
            refreshPreview();
        });

        teacherSearchField.getDocument().addDocumentListener(new SimpleDocumentListener(() -> {
            if (updatingFieldsProgrammatically) return;
            reloadTeacherCombo();
            refreshPreview();
        }));

        teacherCombo.addActionListener(e -> {
            if (updatingFieldsProgrammatically) return;
            applySelectedTeacher((Teacher) teacherCombo.getSelectedItem());
            refreshPreview();
        });

        SimpleDocumentListener previewUpdater = new SimpleDocumentListener(this::refreshPreview);
        for (JTextField field : new JTextField[]{
                courseTitleField, itemNumberField, topicLabelField, topicValueField,
                teacherNameField, teacherDesignationField, teacherDeptField,
                studentDeptField, studentNameField, studentRollField, studentSessionField,
                dateOfExperimentField, dateOfSubmissionField
        }) {
            field.getDocument().addDocumentListener(previewUpdater);
        }

        studentSectionCombo.addActionListener(e -> refreshPreview());
        JTextField sectionEditor = (JTextField) studentSectionCombo.getEditor().getEditorComponent();
        sectionEditor.getDocument().addDocumentListener(previewUpdater);
    }

    private String getSectionText() {
        Object editorItem = studentSectionCombo.getEditor().getItem();
        String raw = editorItem != null ? editorItem.toString() : String.valueOf(studentSectionCombo.getSelectedItem());
        return raw == null ? "" : raw.trim();
    }

    private String getDocTypeText() {
        Object editorItem = docTypeCombo.getEditor().getItem();
        String raw = editorItem != null ? editorItem.toString() : String.valueOf(docTypeCombo.getSelectedItem());
        return raw == null ? "LAB REPORT" : raw.replaceAll("[\\r\\n]+", " ").trim();
    }

    private CoverPageData buildCoverPageData() {
        String deptRaw = studentDeptField.getText().trim();
        String deptHeader = deptRaw.toUpperCase().startsWith("DEPARTMENT OF")
                ? deptRaw.toUpperCase()
                : "DEPARTMENT OF " + deptRaw.toUpperCase();

        StudentInfo student = new StudentInfo(
                studentNameField.getText(),
                studentRollField.getText(),
                getSectionText(),
                studentSessionField.getText(),
                studentDeptField.getText()
        );

        Teacher teacher = new Teacher(
                teacherNameField.getText(),
                teacherDesignationField.getText(),
                teacherDeptField.getText()
        );

        return CoverPageData.builder()
                .universityHeader("RAJSHAHI UNIVERSITY OF ENGINEERING & TECHNOLOGY")
                .departmentHeader(deptHeader)
                .documentType(getDocTypeText())
                .courseNo(courseNoField.getText())
                .courseTitle(courseTitleField.getText())
                .itemLabel(itemLabelField.getText())
                .itemNumber(itemNumberField.getText())
                .topicLabel(topicLabelField.getText())
                .topicValue(topicValueField.getText())
                .studentInfo(student)
                .teacher(teacher)
                .dateOfExperiment(dateOfExperimentField.getText())
                .dateOfSubmission(dateOfSubmissionField.getText())
                .build();
    }

    private void refreshPreview() {
        SwingUtilities.invokeLater(() -> previewPanel.setCoverPageData(buildCoverPageData()));
    }

    private void onAddCourse() {
        AddCourseDialog dialog = new AddCourseDialog(this);
        dialog.setVisible(true);
        Course created = dialog.getCreatedCourse();
        if (created != null) {
            courseRepository.add(created);
            updatingFieldsProgrammatically = true;
            try {
                if (((DefaultComboBoxModel<String>) semesterFilterCombo.getModel()).getIndexOf(created.getSemester()) < 0
                        && !created.getSemester().isEmpty()) {
                    semesterFilterCombo.addItem(created.getSemester());
                }
                semesterFilterCombo.setSelectedItem("All Semesters");
                reloadCourseCombo("All Semesters");
                courseCombo.setSelectedItem(created);
                applySelectedCourse(created);
            } finally {
                updatingFieldsProgrammatically = false;
            }
            refreshPreview();
        }
    }

    private void onAddTeacher() {
        AddTeacherDialog dialog = new AddTeacherDialog(this);
        dialog.setVisible(true);
        Teacher created = dialog.getCreatedTeacher();
        if (created != null) {
            teacherRepository.add(created);
            updatingFieldsProgrammatically = true;
            try {
                if (((DefaultComboBoxModel<String>) teacherDeptFilterCombo.getModel()).getIndexOf(created.getDepartment()) < 0) {
                    teacherDeptFilterCombo.addItem(created.getDepartment());
                }
                teacherDeptFilterCombo.setSelectedItem(created.getDepartment());
                teacherSearchField.setText("");
                reloadTeacherCombo();
                teacherCombo.setSelectedItem(created);
                applySelectedTeacher(created);
            } finally {
                updatingFieldsProgrammatically = false;
            }
            refreshPreview();
        }
    }

    private void onSaveProfile() {
        StudentInfo info = new StudentInfo(
                studentNameField.getText(),
                studentRollField.getText(),
                getSectionText(),
                studentSessionField.getText(),
                studentDeptField.getText()
        );
        try {
            profileStore.save(info);
            JOptionPane.showMessageDialog(this,
                    "Student defaults saved! They will auto-load next time you open the app.",
                    "Profile Saved",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this,
                    "Could not save profile: " + ex.getMessage(),
                    "Save Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void onSaveDocument(String defaultExt) {
        CoverPageData data = buildCoverPageData();
        List<String> missing = new ArrayList<>();
        if (data.getCourseNo().isEmpty()) missing.add("Course No");
        if (data.getCourseTitle().isEmpty()) missing.add("Course Title");
        if (data.getStudentInfo().getName().isEmpty()) missing.add("Student Name");
        if (data.getStudentInfo().getRoll().isEmpty()) missing.add("Student Roll");
        if (data.getTeacher().getName().isEmpty()) missing.add("Teacher Name");

        if (!missing.isEmpty()) {
            int choice = JOptionPane.showConfirmDialog(this,
                    "The following fields are empty: " + String.join(", ", missing)
                            + ".\nDo you still want to generate the cover page?",
                    "Incomplete Fields",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE);
            if (choice != JOptionPane.YES_OPTION) {
                return;
            }
        }

        boolean isPdfDefault = "pdf".equalsIgnoreCase(defaultExt);
        JFileChooser chooser = new JFileChooser(lastSaveDirectory.exists() ? lastSaveDirectory : new File("."));
        chooser.setDialogTitle(isPdfDefault
                ? "Save Cover Page as PDF (.pdf)"
                : "Save Cover Page as Word Document (.docx)");
        FileNameExtensionFilter docxFilter = new FileNameExtensionFilter("Word Document (*.docx)", "docx");
        FileNameExtensionFilter pdfFilter = new FileNameExtensionFilter("PDF Document (*.pdf)", "pdf");
        chooser.addChoosableFileFilter(docxFilter);
        chooser.addChoosableFileFilter(pdfFilter);
        chooser.setFileFilter(isPdfDefault ? pdfFilter : docxFilter);
        chooser.setSelectedFile(new File(suggestFileName(data, defaultExt)));

        int result = chooser.showSaveDialog(this);
        if (result != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File target = chooser.getSelectedFile();
        String lowerName = target.getName().toLowerCase();
        boolean saveAsPdf;
        if (lowerName.endsWith(".pdf")) {
            saveAsPdf = true;
        } else if (lowerName.endsWith(".docx")) {
            saveAsPdf = false;
        } else {
            saveAsPdf = chooser.getFileFilter() == pdfFilter || (chooser.getFileFilter() != docxFilter && isPdfDefault);
            target = new File(target.getParentFile(), target.getName() + (saveAsPdf ? ".pdf" : ".docx"));
        }
        lastSaveDirectory = target.getParentFile();

        if (target.exists()) {
            int overwrite = JOptionPane.showConfirmDialog(this,
                    "File \"" + target.getName() + "\" already exists. Overwrite?",
                    "Confirm Overwrite",
                    JOptionPane.YES_NO_OPTION);
            if (overwrite != JOptionPane.YES_OPTION) {
                return;
            }
        }

        DocumentGenerator generator = saveAsPdf ? pdfGenerator : docxGenerator;
        String formatLabel = saveAsPdf ? "PDF" : "Word";

        try {
            generator.generate(data, target.toPath());
            Object[] options = {"Open " + formatLabel + " File", "Open Folder", "Done"};
            int action = JOptionPane.showOptionDialog(this,
                    formatLabel + " cover page saved successfully to:\n" + target.getAbsolutePath(),
                    formatLabel + " File Created",
                    JOptionPane.YES_NO_CANCEL_OPTION,
                    JOptionPane.INFORMATION_MESSAGE,
                    null,
                    options,
                    options[0]);
            if (action == 0 && Desktop.isDesktopSupported()) {
                Desktop.getDesktop().open(target);
            } else if (action == 1 && Desktop.isDesktopSupported()) {
                Desktop.getDesktop().open(target.getParentFile());
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this,
                    "Failed to generate " + formatLabel + " file:\n" + ex.getMessage(),
                    "Generation Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private static String suggestFileName(CoverPageData data, String ext) {
        String code = data.getCourseNo().isEmpty() ? "CoverPage" : data.getCourseNo().replaceAll("[^A-Za-z0-9]+", "_");
        String type = data.getDocumentType().isEmpty() ? "Report" : data.getDocumentType().replaceAll("[^A-Za-z0-9]+", "_");
        String num = data.getItemNumber().isEmpty() ? "" : "_" + data.getItemNumber().replaceAll("[^A-Za-z0-9]+", "_");
        return (code + "_" + type + num + "." + ext.toLowerCase()).replaceAll("_+", "_");
    }

    private static final class SimpleDocumentListener implements DocumentListener {
        private final Runnable callback;

        private SimpleDocumentListener(Runnable callback) {
            this.callback = callback;
        }

        @Override
        public void insertUpdate(DocumentEvent e) {
            callback.run();
        }

        @Override
        public void removeUpdate(DocumentEvent e) {
            callback.run();
        }

        @Override
        public void changedUpdate(DocumentEvent e) {
            callback.run();
        }
    }
}
