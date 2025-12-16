package com.chuka.gradesystem.gui;

import com.chuka.gradesystem.service.DataManager;
import com.chuka.gradesystem.model.*;
import com.chuka.gradesystem.service.GradeService;

import javax.swing.*;
import java.awt.*;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;

/**
 * ReportPanel - Transcript Generation Panel
 *
 * This version is corrected to use the actual method names from:
 * - com.chuka.gradesystem.service.DataManager
 * - com.chuka.gradesystem.service.GradeService
 *
 * The original student instructions were removed from the visible UI and kept only
 * as comments at the bottom of the file.
 */
public class ReportPanel extends JPanel {

    private DataManager dataManager;
    private GradeService gradeService;

    private JComboBox<Student> studentCombo;
    private JTextArea reportArea;
    private JButton generateBtn;
    private JButton exportBtn;

    public ReportPanel(DataManager dataManager, GradeService gradeService) {
        this.dataManager = dataManager;
        this.gradeService = gradeService;

        setLayout(new BorderLayout(10, 10));

        // Top panel: student selector and buttons
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        studentCombo = new JComboBox<>();
        studentCombo.setPreferredSize(new Dimension(300, 30));
        generateBtn = new JButton("Generate Transcript");
        exportBtn = new JButton("Export to File");

        topPanel.add(new JLabel("Select Student:"));
        topPanel.add(studentCombo);
        topPanel.add(generateBtn);
        topPanel.add(exportBtn);

        add(topPanel, BorderLayout.NORTH);

        // Report text area
        reportArea = new JTextArea();
        reportArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        reportArea.setEditable(false);
        reportArea.setMargin(new Insets(10, 10, 10, 10));
        add(new JScrollPane(reportArea), BorderLayout.CENTER);

        // Wire actions
        generateBtn.addActionListener(e -> generateTranscript());
        exportBtn.addActionListener(e -> exportTranscript());

        // Initial load
        refreshData();
    }

    /**
     * Refresh student list from DataManager
     */
    public void refreshData() {
        studentCombo.removeAllItems();
        try {
            List<Student> students = dataManager.loadAllStudents();
            if (students != null) {
                for (Student s : students) {
                    studentCombo.addItem(s);
                }
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Failed to load students: " + ex.getMessage());
        }
    }

    /**
     * Generate the transcript for the selected student and show in the text area
     */
    private void generateTranscript() {
        Student student = (Student) studentCombo.getSelectedItem();
        if (student == null) {
            reportArea.setText("No student selected.");
            return;
        }

        String studentId = student.getStudentId();
        if (studentId == null || studentId.trim().isEmpty()) {
            reportArea.setText("Selected student has no ID; cannot load grades.");
            return;
        }

        StringBuilder sb = new StringBuilder();
        sb.append("=========== STUDENT TRANSCRIPT ===========\n\n");

        // Student details (uses student.getDetails())
        sb.append(student.getDetails()).append("\n");

        // Fetch grades for student using DataManager
        List<Grade> grades;
        try {
            grades = dataManager.getGradesByStudent(studentId);
        } catch (Exception ex) {
            reportArea.setText("Error loading grades for student: " + ex.getMessage());
            return;
        }

        // Courses table header
        sb.append("COURSE RESULTS:\n");
        sb.append(String.format("%-10s %-30s %-8s %-6s %-8s\n",
                "CODE", "COURSE NAME", "SCORE", "GRADE", "POINT"));
        sb.append("-----------------------------------------------------------------\n");

        if (grades == null || grades.isEmpty()) {
            sb.append("No grades available for this student.\n\n");
        } else {
            for (Grade g : grades) {
                Course c = g.getCourse();
                String code = (c != null) ? c.getCourseCode() : "[no-code]";
                String name = (c != null) ? c.getCourseName() : "[no-name]";
                sb.append(String.format("%-10s %-30s %-8.2f %-6s %-8.1f\n",
                        code,
                        name,
                        g.getScore(),
                        g.getLetterGrade(),
                        g.getGradePoint()));
            }
            sb.append("\n");
        }

        // CGPA & class standing
        double cgpa = gradeService.calculateCGPA(student);
        sb.append("CGPA: ").append(String.format("%.2f", cgpa)).append("\n");
        sb.append("Class Standing: ").append(gradeService.getClassStanding(cgpa)).append("\n\n");

        // Grade statistics (pass list of grades to GradeService)
        sb.append("GRADE STATISTICS:\n");
        sb.append(gradeService.getGradeStatistics(grades)).append("\n");

        reportArea.setText(sb.toString());
    }

    /**
     * Prompt user to save the current transcript to a .txt file
     */
    private void exportTranscript() {
        if (reportArea.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nothing to export. Generate a transcript first.");
            return;
        }

        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Save Transcript As");
        int sel = chooser.showSaveDialog(this);
        if (sel == JFileChooser.APPROVE_OPTION) {
            String path = chooser.getSelectedFile().getAbsolutePath();
            if (!path.toLowerCase().endsWith(".txt")) {
                path = path + ".txt";
            }
            try (FileWriter fw = new FileWriter(path)) {
                fw.write(reportArea.getText());
                JOptionPane.showMessageDialog(this, "Transcript exported to: " + path);
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Error writing file: " + ex.getMessage());
            }
        }
    }
}

/*
  NOTES (commented out, not shown in UI):

  - This panel expects DataManager.loadAllStudents() and DataManager.getGradesByStudent(String studentId).
  - GradeService.calculateCGPA(Student), GradeService.getClassStanding(double),
    and GradeService.getGradeStatistics(List<Grade>) are used.
  - Student.getStudentId() is used as the key for fetching grades.
*/
