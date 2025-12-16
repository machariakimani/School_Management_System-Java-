package com.chuka.gradesystem.gui;

import com.chuka.gradesystem.service.*;
import com.chuka.gradesystem.model.*;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.stream.Collectors;

/**
 * DashboardPanel - Dashboard with Statistics
 *
 * Fully Implemented by Student
 */
public class DashboardPanel extends JPanel {

    private final DataManager dataManager;
    private final GradeService gradeService;

    // UI components for refreshing
    private JLabel totalStudentsLabel;
    private JLabel totalCoursesLabel;
    private JLabel totalGradesLabel;
    private JLabel avgGpaLabel;
    private JList<String> honorRollList;

    public DashboardPanel(DataManager dataManager, GradeService gradeService) {
        this.dataManager = dataManager;
        this.gradeService = gradeService;

        setLayout(new BorderLayout());
        setBackground(Color.WHITE);

        // Main Layout
        add(createTopStatsPanel(), BorderLayout.NORTH);
        add(createCenterPanel(), BorderLayout.CENTER);
        //add(createInstructions(), BorderLayout.SOUTH);

        refreshData();
    }

    /** ------------------------ TOP STATISTICS GRID ------------------------ **/
    private JPanel createTopStatsPanel() {
        JPanel statsPanel = new JPanel(new GridLayout(1, 4, 15, 15));
        statsPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        statsPanel.setBackground(Color.WHITE);

        totalStudentsLabel = makeStatCard("Total Students", "0");
        totalCoursesLabel = makeStatCard("Total Courses", "0");
        totalGradesLabel = makeStatCard("Total Grades", "0");
        avgGpaLabel = makeStatCard("Average GPA", "0.00");

        statsPanel.add(totalStudentsLabel);
        statsPanel.add(totalCoursesLabel);
        statsPanel.add(totalGradesLabel);
        statsPanel.add(avgGpaLabel);

        return statsPanel;
    }

    /** Card-style label */
    private JLabel makeStatCard(String title, String value) {
        JLabel label = new JLabel("<html><center>" + title + "<br><b>" + value + "</b></center></html>", SwingConstants.CENTER);
        label.setOpaque(true);
        label.setBackground(new Color(230, 230, 250));
        label.setFont(new Font("Arial", Font.PLAIN, 16));
        label.setBorder(BorderFactory.createLineBorder(new Color(180, 180, 220), 1));
        return label;
    }

    /** ------------------------ CENTER AREA: HONOR ROLL + CHART ------------------------ **/
    private JPanel createCenterPanel() {
        JPanel center = new JPanel(new GridLayout(1, 2));
        center.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Honor Roll Section
        JPanel honorPanel = new JPanel(new BorderLayout());
        honorPanel.setBorder(BorderFactory.createTitledBorder("Honor Roll Students (GPA ≥ 3.5)"));

        honorRollList = new JList<>();
        honorPanel.add(new JScrollPane(honorRollList), BorderLayout.CENTER);

        // Refresh Button
        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.addActionListener(e -> refreshData());
        honorPanel.add(refreshBtn, BorderLayout.SOUTH);

        // Chart Section (Custom painted)
        JPanel chartPanel = new GradeDistributionChart(dataManager);
        chartPanel.setBorder(BorderFactory.createTitledBorder("Grade Distribution Chart"));

        center.add(honorPanel);
        center.add(chartPanel);

        return center;
    }

   /** ------------------------ INSTRUCTIONS TEXT ------------------------ **/
    /**private JScrollPane createInstructions() {
           JTextArea instructions = new JTextArea(
         "INSTRUCTIONS FOR STUDENTS:\n\n" +
            "1. Displays statistics using a GridLayout:\n" +
            "   - Total Students\n" +
            "   - Total Courses\n" +
            "   - Total Grades\n" +
            "   - Average GPA across students\n" +
            "2. Shows a list of Honor Roll (GPA >= 3.5).\n" +
            "3. Demonstrates custom painting using Graphics2D.\n" +
            "4. Refresh button updates all values.\n"
        );  
        instructions.setEditable(false);
        instructions.setFont(new Font("Monospaced", Font.PLAIN, 12));
        instructions.setMargin(new Insets(10, 10, 10, 10));

        return new JScrollPane(instructions);
    } **/

    /** ------------------------ REFRESH LOGIC ------------------------ **/
    public void refreshData() {
        List<Student> students = dataManager.loadAllStudents();
        List<Course> courses = dataManager.loadAllCourses();
        List<Grade> grades = dataManager.loadAllGrades();

        // Compute average GPA
        double totalGpa = students.stream()
        .mapToDouble(gradeService::calculateCGPA)
        .sum();

double avgGpa = students.isEmpty() ? 0 : totalGpa / students.size();

        // Update UI
        totalStudentsLabel.setText("<html><center>Total Students<br><b>" + students.size() + "</b></center></html>");
        totalCoursesLabel.setText("<html><center>Total Courses<br><b>" + courses.size() + "</b></center></html>");
        totalGradesLabel.setText("<html><center>Total Grades<br><b>" + grades.size() + "</b></center></html>");
        avgGpaLabel.setText("<html><center>Average GPA<br><b>" + String.format("%.2f", avgGpa) + "</b></center></html>");

        // Honor Roll
        List<String> honors = students.stream()
                .filter(s -> gradeService.isHonorRoll(s))
                .map(s -> s.getId() + " - " + s.getName())
                .collect(Collectors.toList());

        honorRollList.setListData(honors.toArray(new String[0]));

        revalidate();
        repaint();
    }

    /** ------------------------ CUSTOM CHART PANEL ------------------------ **/
    private static class GradeDistributionChart extends JPanel {

        private final DataManager dataManager;

        public GradeDistributionChart(DataManager dm) {
            this.dataManager = dm;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);

            List<Grade> grades = dataManager.loadAllGrades();

            // Count occurrences by letter grade
            int[] counts = new int[5]; // A, B, C, D, F

            for (Grade gr : grades) {
                switch (gr.getLetterGrade()) {
                    case "A" -> counts[0]++;
                    case "B" -> counts[1]++;
                    case "C" -> counts[2]++;
                    case "D" -> counts[3]++;
                    default -> counts[4]++;
                }
            }

            Graphics2D g2 = (Graphics2D) g;
            g2.setStroke(new BasicStroke(2));
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int width = getWidth() - 40;
            int height = getHeight() - 60;

            int barWidth = width / 5;
            int max = 1;

            for (int c : counts) max = Math.max(max, c);

            int x = 20;

            for (int i = 0; i < counts.length; i++) {
                int barHeight = (int) ((counts[i] / (double) max) * height);

                g2.setColor(new Color(150, 180, 255));
                g2.fillRect(x, height - barHeight + 20, barWidth - 10, barHeight);

                g2.setColor(Color.BLACK);
                g2.drawRect(x, height - barHeight + 20, barWidth - 10, barHeight);

                g2.drawString("ABCDF".charAt(i) + " = " + counts[i], x + 5, height + 35);
                x += barWidth;
            }
        }
    }
}
