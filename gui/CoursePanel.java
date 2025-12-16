package com.chuka.gradesystem.gui;

import com.chuka.gradesystem.service.DataManager;
import com.chuka.gradesystem.model.Course;
import com.chuka.gradesystem.util.ValidationUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

/**
 * CoursePanel - Course Management Interface
 *
 * This panel allows viewing, adding, updating, deleting, and searching courses.
 *
 * Features implemented:
 * - JTable to display courses
 * - Form to add/edit courses (Course Code, Name, Credits, Instructor)
 * - Buttons: Add, Update, Delete, Clear
 * - Search functionality
 * - Input validation using ValidationUtil
 *
 * Instructions are commented for students and do not appear in the GUI
 */
public class CoursePanel extends JPanel {

    private DataManager dataManager;

    // GUI components
    private JTable courseTable;
    private DefaultTableModel tableModel;
    private JTextField txtCode, txtName, txtCredits, txtInstructor, txtSearch;
    private JButton btnAdd, btnUpdate, btnDelete, btnClear;

    public CoursePanel(DataManager dataManager) {
        this.dataManager = dataManager;

        setLayout(new BorderLayout());

        // ===== Top Panel: Form Inputs =====
        JPanel formPanel = new JPanel(new GridLayout(5, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createTitledBorder("Course Details"));

        txtCode = new JTextField();
        txtName = new JTextField();
        txtCredits = new JTextField();
        txtInstructor = new JTextField();

        formPanel.add(new JLabel("Course Code:"));
        formPanel.add(txtCode);
        formPanel.add(new JLabel("Course Name:"));
        formPanel.add(txtName);
        formPanel.add(new JLabel("Credits:"));
        formPanel.add(txtCredits);
        formPanel.add(new JLabel("Instructor:"));
        formPanel.add(txtInstructor);

        btnAdd = new JButton("Add Course");
        btnUpdate = new JButton("Update Course");
        btnDelete = new JButton("Delete Course");
        btnClear = new JButton("Clear Form");

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        buttonPanel.add(btnAdd);
        buttonPanel.add(btnUpdate);
        buttonPanel.add(btnDelete);
        buttonPanel.add(btnClear);

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(formPanel, BorderLayout.CENTER);
        topPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(topPanel, BorderLayout.NORTH);

        // ===== Center Panel: Course Table =====
        tableModel = new DefaultTableModel(new Object[]{"Code", "Name", "Credits", "Instructor"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Table is read-only
            }
        };
        courseTable = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(courseTable);

        add(scrollPane, BorderLayout.CENTER);

        // ===== Bottom Panel: Search =====
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        searchPanel.add(new JLabel("Search:"));
        txtSearch = new JTextField(20);
        searchPanel.add(txtSearch);

        add(searchPanel, BorderLayout.SOUTH);

        // ===== Load initial data =====
        refreshData();

        // ===== Event Listeners =====

        // Add Course
        btnAdd.addActionListener(e -> addCourse());

        // Update Course
        btnUpdate.addActionListener(e -> updateCourse());

        // Delete Course
        btnDelete.addActionListener(e -> deleteCourse());

        // Clear Form
        btnClear.addActionListener(e -> clearForm());

        // Table row click: populate form
        courseTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int selectedRow = courseTable.getSelectedRow();
                if (selectedRow >= 0) {
                    txtCode.setText(tableModel.getValueAt(selectedRow, 0).toString());
                    txtName.setText(tableModel.getValueAt(selectedRow, 1).toString());
                    txtCredits.setText(tableModel.getValueAt(selectedRow, 2).toString());
                    txtInstructor.setText(tableModel.getValueAt(selectedRow, 3).toString());
                }
            }
        });

        // Search functionality
        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(tableModel);
        courseTable.setRowSorter(sorter);

        txtSearch.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                String text = txtSearch.getText().trim();
                if (text.length() == 0) {
                    sorter.setRowFilter(null);
                } else {
                    sorter.setRowFilter(RowFilter.regexFilter("(?i)" + text));
                }
            }
        });
    }

    /**
     * Refresh course table from DataManager
     */
    public void refreshData() {
        tableModel.setRowCount(0); // Clear table
        List<Course> courses = dataManager.loadAllCourses();
        for (Course c : courses) {
            tableModel.addRow(new Object[]{
                    c.getCourseCode(),       // course code
                    c.getCourseName(),       // course name
                    c.getCredits(),          // credits
                    c.getInstructor()        // instructor
            });
        }
    }

    // ===== Helper Methods =====

    /**
     * Add new course
     */
    private void addCourse() {
        String code = txtCode.getText().trim();
        String name = txtName.getText().trim();
        String creditsStr = txtCredits.getText().trim();
        String instructor = txtInstructor.getText().trim();

        // ===== Validation =====
        if (!ValidationUtil.isValidCourseCode(code)) {
            JOptionPane.showMessageDialog(this, "Invalid Course Code!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (!ValidationUtil.isValidName(name)) {
            JOptionPane.showMessageDialog(this, "Invalid Course Name!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        int credits;
        try {
            credits = Integer.parseInt(creditsStr);
            if (!ValidationUtil.isValidCredits(credits)) {
                JOptionPane.showMessageDialog(this, "Credits must be 1-10!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Credits must be numeric!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Course course = new Course(code, name, credits, instructor);

        boolean success = dataManager.saveCourse(course);
        if (success) {
            refreshData();
            clearForm();
            JOptionPane.showMessageDialog(this, "Course added successfully!");
        } else {
            JOptionPane.showMessageDialog(this, "Failed to add course. Course code may already exist.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Update selected course
     */
    private void updateCourse() {
        String code = txtCode.getText().trim();
        String name = txtName.getText().trim();
        String creditsStr = txtCredits.getText().trim();
        String instructor = txtInstructor.getText().trim();

        if (!ValidationUtil.isValidCourseCode(code)) {
            JOptionPane.showMessageDialog(this, "Invalid Course Code!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (!ValidationUtil.isValidName(name)) {
            JOptionPane.showMessageDialog(this, "Invalid Course Name!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int credits;
        try {
            credits = Integer.parseInt(creditsStr);
            if (!ValidationUtil.isValidCredits(credits)) {
                JOptionPane.showMessageDialog(this, "Credits must be 1-10!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Credits must be numeric!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Course updated = new Course(code, name, credits, instructor);
        boolean success = dataManager.updateCourse(updated);
        if (success) {
            refreshData();
            clearForm();
            JOptionPane.showMessageDialog(this, "Course updated successfully!");
        } else {
            JOptionPane.showMessageDialog(this, "Failed to update course. Make sure it exists.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Delete selected course
     */
    private void deleteCourse() {
        int selectedRow = courseTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Select a course to delete.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        String code = tableModel.getValueAt(selectedRow, 0).toString();
        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete course " + code + "?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            boolean success = dataManager.deleteCourse(code);
            if (success) {
                refreshData();
                clearForm();
                JOptionPane.showMessageDialog(this, "Course deleted successfully!");
            } else {
                JOptionPane.showMessageDialog(this, "Failed to delete course.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    /**
     * Clear input form
     */
    private void clearForm() {
        txtCode.setText("");
        txtName.setText("");
        txtCredits.setText("");
        txtInstructor.setText("");
        courseTable.clearSelection();
    }
}
