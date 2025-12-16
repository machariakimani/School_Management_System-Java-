package com.chuka.gradesystem.gui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

import com.chuka.gradesystem.model.Student;
import com.chuka.gradesystem.model.Course;
import com.chuka.gradesystem.model.Grade;
import com.chuka.gradesystem.service.DataManager;
import com.chuka.gradesystem.service.GradeService;

/**
 * GradePanel - GUI panel for managing grades
 *
 * This version is adapted to work with the existing:
 * - com.chuka.gradesystem.service.DataManager (interface)
 * - com.chuka.gradesystem.service.GradeService
 * - com.chuka.gradesystem.model.{Student,Course,Grade}
 *
 * It uses the method names declared in those files (loadAllStudents, loadAllCourses,
 * loadAllGrades, saveGrade, deleteGrade, getGradesByStudent, calculateCGPA, etc).
 */
public class GradePanel extends JPanel {

    private DataManager dataManager;
    private GradeService gradeService;

    private JComboBox<Student> studentCombo;
    private JComboBox<Course> courseCombo;
    private JTextField scoreField;
    private JTextField semesterField;
    private JTable gradeTable;

    private JButton addBtn, updateBtn, deleteBtn, refreshBtn, gpaBtn;

    public GradePanel(DataManager dataManager, GradeService gradeService) {
        this.dataManager = dataManager;
        this.gradeService = gradeService;

        setLayout(new BorderLayout());
        setBackground(new Color(245, 245, 245));

        add(buildFormPanel(), BorderLayout.NORTH);
        add(buildTablePanel(), BorderLayout.CENTER);
        add(buildActionPanel(), BorderLayout.SOUTH);

        // initial load
        refreshData();
    }

    private JPanel buildFormPanel() {
        JPanel form = new JPanel(new GridLayout(2, 4, 10, 10));
        form.setBorder(BorderFactory.createTitledBorder("Grade Entry"));
        form.setBackground(new Color(245, 245, 245));

        studentCombo = new JComboBox<>();
        courseCombo = new JComboBox<>();
        scoreField = new JTextField();
        semesterField = new JTextField();

        form.add(new JLabel("Student:"));
        form.add(studentCombo);

        form.add(new JLabel("Course:"));
        form.add(courseCombo);

        form.add(new JLabel("Score:"));
        form.add(scoreField);

        form.add(new JLabel("Semester:"));
        form.add(semesterField);

        return form;
    }

    private JScrollPane buildTablePanel() {
        String[] columns = {"Student", "Course", "Score", "Letter Grade", "Grade Point", "Semester"};
        gradeTable = new JTable(new DefaultTableModel(columns, 0));
        gradeTable.setRowHeight(25);
        gradeTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // clicking a row loads values into the form
        gradeTable.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                int row = gradeTable.getSelectedRow();
                if (row >= 0) {
                    scoreField.setText(String.valueOf(gradeTable.getValueAt(row, 2)));
                    semesterField.setText(String.valueOf(gradeTable.getValueAt(row, 5)));

                    // select matching student & course in combos if possible
                    String studentName = String.valueOf(gradeTable.getValueAt(row, 0));
                    for (int i = 0; i < studentCombo.getItemCount(); i++) {
                        Student s = studentCombo.getItemAt(i);
                        if (s != null && s.toString().equals(studentName)) {
                            studentCombo.setSelectedIndex(i);
                            break;
                        }
                    }
                    String courseName = String.valueOf(gradeTable.getValueAt(row, 1));
                    for (int i = 0; i < courseCombo.getItemCount(); i++) {
                        Course c = courseCombo.getItemAt(i);
                        if (c != null && c.toString().equals(courseName)) {
                            courseCombo.setSelectedIndex(i);
                            break;
                        }
                    }
                }
            }
        });

        return new JScrollPane(gradeTable);
    }

    private JPanel buildActionPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));

        addBtn = new JButton("Add Grade");
        updateBtn = new JButton("Update Grade");
        deleteBtn = new JButton("Delete Grade");
        refreshBtn = new JButton("Refresh");
        gpaBtn = new JButton("Calculate GPA");

        addBtn.addActionListener(e -> addGrade());
        updateBtn.addActionListener(e -> updateGrade());
        deleteBtn.addActionListener(e -> deleteGrade());
        refreshBtn.addActionListener(e -> refreshData());
        gpaBtn.addActionListener(e -> showGPA());

        panel.add(addBtn);
        panel.add(updateBtn);
        panel.add(deleteBtn);
        panel.add(refreshBtn);
        panel.add(gpaBtn);

        return panel;
    }

    /**
     * Public refresh method (MainFrame called this)
     */
    public void refreshData() {
        loadStudents();
        loadCourses();
        loadGradesToTable();
    }

    private void loadStudents() {
        studentCombo.removeAllItems();
        try {
            List<Student> students = dataManager.loadAllStudents();
            if (students != null) {
                for (Student s : students) {
                    studentCombo.addItem(s);
                }
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error loading students: " + ex.getMessage());
        }
    }

    private void loadCourses() {
        courseCombo.removeAllItems();
        try {
            List<Course> courses = dataManager.loadAllCourses();
            if (courses != null) {
                for (Course c : courses) {
                    courseCombo.addItem(c);
                }
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error loading courses: " + ex.getMessage());
        }
    }

    private void loadGradesToTable() {
        DefaultTableModel model = (DefaultTableModel) gradeTable.getModel();
        model.setRowCount(0);
        try {
            List<Grade> grades = dataManager.loadAllGrades();
            if (grades != null) {
                for (Grade g : grades) {
                    // Defensive: some Grade implementations might store student/course differently
                    String studentDisplay = (g.getStudent() != null) ? g.getStudent().toString() : "[unknown student]";
                    String courseDisplay = (g.getCourse() != null) ? g.getCourse().toString() : "[unknown course]";

                    model.addRow(new Object[]{
                            studentDisplay,
                            courseDisplay,
                            g.getScore(),
                            g.getLetterGrade(),
                            g.getGradePoint(),
                            g.getSemester()
                    });
                }
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error loading grades: " + ex.getMessage());
        }
    }

    private void addGrade() {
        try {
            Student student = (Student) studentCombo.getSelectedItem();
            Course course = (Course) courseCombo.getSelectedItem();
            if (student == null || course == null) {
                JOptionPane.showMessageDialog(this, "Select a student and a course.");
                return;
            }

            double score = Double.parseDouble(scoreField.getText().trim());
            String semester = semesterField.getText().trim();

            Grade grade = new Grade(student, course, score, semester);

            // Use DataManager.saveGrade (interface provides saveGrade)
            boolean ok = dataManager.saveGrade(grade);
            if (!ok) {
                JOptionPane.showMessageDialog(this, "Failed to save grade (DataManager returned false).");
            } else {
                refreshData();
                JOptionPane.showMessageDialog(this, "Grade added successfully!");
            }

        } catch (NumberFormatException nfe) {
            JOptionPane.showMessageDialog(this, "Invalid score. Enter a numeric value.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error adding grade: " + ex.getMessage());
        }
    }

    private void updateGrade() {
        int row = gradeTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a grade to update!");
            return;
        }

        try {
            Student student = (Student) studentCombo.getSelectedItem();
            Course course = (Course) courseCombo.getSelectedItem();
            if (student == null || course == null) {
                JOptionPane.showMessageDialog(this, "Select a student and a course.");
                return;
            }

            double score = Double.parseDouble(scoreField.getText().trim());
            String semester = semesterField.getText().trim();

            Grade newGrade = new Grade(student, course, score, semester);

            // DataManager doesn't have updateGrade in the interface you posted.
            // Implement update by deleting existing record (if any) then saving new.
            boolean deleted = dataManager.deleteGrade(student, course);
            boolean saved = dataManager.saveGrade(newGrade);

            if (!saved) {
                JOptionPane.showMessageDialog(this, "Failed to save updated grade.");
            } else {
                refreshData();
                JOptionPane.showMessageDialog(this, "Grade updated successfully!");
            }

        } catch (NumberFormatException nfe) {
            JOptionPane.showMessageDialog(this, "Invalid score. Enter a numeric value.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error updating grade: " + ex.getMessage());
        }
    }

    private void deleteGrade() {
        int row = gradeTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a grade to delete!");
            return;
        }

        try {
            // Find student and course objects based on selection
            Student student = (Student) studentCombo.getSelectedItem();
            Course course = (Course) courseCombo.getSelectedItem();
            if (student == null || course == null) {
                JOptionPane.showMessageDialog(this, "Select a student and a course.");
                return;
            }

            boolean ok = dataManager.deleteGrade(student, course);
            if (!ok) {
                JOptionPane.showMessageDialog(this, "Failed to delete grade (DataManager returned false).");
            } else {
                refreshData();
                JOptionPane.showMessageDialog(this, "Grade deleted successfully!");
            }

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error deleting grade: " + ex.getMessage());
        }
    }

    private void showGPA() {
        try {
            Student student = (Student) studentCombo.getSelectedItem();
            if (student == null) {
                JOptionPane.showMessageDialog(this, "Select a student first.");
                return;
            }

            // Your GradeService has calculateCGPA(Student) (per the file you pasted).
            double gpa = gradeService.calculateCGPA(student);

            JOptionPane.showMessageDialog(this,
                    "GPA for " + (student.toString()) + " : " + String.format("%.2f", gpa));

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error calculating GPA: " + ex.getMessage());
        }
    }
}
