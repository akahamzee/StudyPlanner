package com.example.studyplanner.ui;

import com.example.studyplanner.model.Assignment;
import com.example.studyplanner.model.Course;
import com.example.studyplanner.model.StudyPlannerModel;
import com.example.studyplanner.model.StudySession;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.chart.PieChart;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class DashboardComponent extends VBox {

    private final StudyPlannerModel model;
    private final Label welcomeLabel;
    private final GridPane statsGrid;
    private final VBox coursesSummary;
    private final VBox upcomingAssignments;
    private final VBox todaySessions;
    private final PieChart courseDistributionChart;
    
    public DashboardComponent(StudyPlannerModel model) {
        super(20);
        this.model = model;
        this.setPadding(new Insets(20));
        this.setPrefWidth(1000); 
        this.setMinHeight(600);  
        
        // Welcome section
        welcomeLabel = new Label("Welcome to Your Study Planner");
        welcomeLabel.getStyleClass().add("dashboard-title");
        
        // Stats Grid - quick overview of key numbers
        statsGrid = createStatsGrid();
        
        // Create the chart 
        courseDistributionChart = createCourseDistributionChart();
        
        // Create courses summary section
        coursesSummary = createCoursesSummarySection();
        
        // Create upcoming assignments section
        upcomingAssignments = createUpcomingAssignmentsSection();
        
        // Create today's study sessions section
        todaySessions = createTodaySessionsSection();
        
        // Layout the dashboard
        HBox topRow = new HBox(20);
        topRow.setMinHeight(300);
        VBox.setVgrow(topRow, Priority.ALWAYS);
        topRow.getChildren().addAll(statsGrid, courseDistributionChart);
        
        HBox bottomRow = new HBox(20);
        bottomRow.setMinHeight(300);
        VBox.setVgrow(bottomRow, Priority.ALWAYS);
        bottomRow.getChildren().addAll(coursesSummary, upcomingAssignments, todaySessions);
        
        this.getChildren().addAll(welcomeLabel, topRow, bottomRow);
    }
    
    private GridPane createStatsGrid() {
        GridPane grid = new GridPane();
        grid.setHgap(20);
        grid.setVgap(10);
        grid.setPadding(new Insets(15));
        grid.getStyleClass().add("card");
        
        // Get the data
        int totalCourses = model.getCourses().size();
        int totalAssignments = getAssignmentCount();
        int completedAssignments = getCompletedAssignmentCount();
        double averageGrade = calculateAverageGrade();
        int upcomingDeadlines = model.getUpcomingAssignments().size();
        
        // Create stat cards
        addStatCard(grid, "Total Courses", String.valueOf(totalCourses), 0, 0);
        addStatCard(grid, "Assignments", completedAssignments + "/" + totalAssignments, 0, 1);
        addStatCard(grid, "Average Grade", String.format("%.1f%%", averageGrade), 1, 0);
        addStatCard(grid, "Upcoming Deadlines", String.valueOf(upcomingDeadlines), 1, 1);
        
        return grid;
    }
    
    private void addStatCard(GridPane grid, String title, String value, int row, int col) {
        VBox card = new VBox(5);
        card.setPadding(new Insets(10));
        card.setAlignment(Pos.CENTER);
        card.getStyleClass().add("dashboard-card");
        card.setPrefWidth(150);
        card.setPrefHeight(100);
        
        Label titleLabel = new Label(title);
        titleLabel.getStyleClass().add("label-subheading");
        
        Label valueLabel = new Label(value);
        valueLabel.getStyleClass().add("stat-value");
        
        card.getChildren().addAll(titleLabel, valueLabel);
        grid.add(card, col, row);
    }
    
    private PieChart createCourseDistributionChart() {
        PieChart chart = new PieChart();
        chart.setTitle("Study Time Distribution");
        chart.setTitleSide(javafx.geometry.Side.TOP);
        chart.getStyleClass().add("card");
        chart.setPadding(new Insets(15));
        chart.setMinWidth(400);
        chart.setMinHeight(300);
        chart.setLabelsVisible(true);
        chart.setLegendVisible(true);
        chart.setLegendSide(javafx.geometry.Side.RIGHT);
        chart.setAnimated(true);
        
        // Add data based on course credit hours
        for (Course course : model.getCourses()) {
            PieChart.Data slice = new PieChart.Data(course.getName(), course.getCreditHours());
            chart.getData().add(slice);
        }
        
        // Add some default data if no courses exist
        if (model.getCourses().isEmpty()) {
            chart.getData().add(new PieChart.Data("No courses yet", 1));
            chart.setTitle("Add courses to see time distribution");
        }
        
        return chart;
    }
    
    private VBox createCoursesSummarySection() {
        VBox section = new VBox(10);
        section.getStyleClass().add("card");
        section.setPadding(new Insets(15));
        HBox.setHgrow(section, Priority.ALWAYS);
        
        Label titleLabel = new Label("Course Progress");
        titleLabel.getStyleClass().add("card-title");
        
        section.getChildren().add(titleLabel);
        
        // Add a progress bar for each course
        for (Course course : model.getCourses()) {
            HBox courseRow = new HBox(10);
            courseRow.setAlignment(Pos.CENTER_LEFT);
            
            Label nameLabel = new Label(course.getName());
            nameLabel.setPrefWidth(150);
            
            double grade = course.getGrade();
            ProgressBar progressBar = new ProgressBar(grade / 100.0);
            progressBar.setPrefWidth(150);
            HBox.setHgrow(progressBar, Priority.ALWAYS);
            
            Label gradeLabel = new Label(String.format("%.1f%%", grade));
            
            // Style based on grade
            if (grade >= 90) {
                progressBar.getStyleClass().add("progress-bar-success");
                gradeLabel.getStyleClass().add("grade-a");
            } else if (grade >= 80) {
                progressBar.getStyleClass().add("progress-bar-success");
                gradeLabel.getStyleClass().add("grade-b");
            } else if (grade >= 70) {
                progressBar.getStyleClass().add("progress-bar-warning");
                gradeLabel.getStyleClass().add("grade-c");
            } else if (grade >= 60) {
                progressBar.getStyleClass().add("progress-bar-danger");
                gradeLabel.getStyleClass().add("grade-d");
            } else {
                progressBar.getStyleClass().add("progress-bar-danger");
                gradeLabel.getStyleClass().add("grade-f");
            }
            
            courseRow.getChildren().addAll(nameLabel, progressBar, gradeLabel);
            section.getChildren().add(courseRow);
        }
        
        return section;
    }
    
    private VBox createUpcomingAssignmentsSection() {
        VBox section = new VBox(10);
        section.getStyleClass().add("card");
        section.setPadding(new Insets(15));
        HBox.setHgrow(section, Priority.ALWAYS);
        
        Label titleLabel = new Label("Upcoming Deadlines");
        titleLabel.getStyleClass().add("card-title");
        
        section.getChildren().add(titleLabel);
        
        // Get and sort upcoming assignments
        List<Assignment> assignments = model.getUpcomingAssignments();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMM dd, HH:mm");
        
        if (assignments.isEmpty()) {
            section.getChildren().add(new Label("No upcoming deadlines"));
        } else {
            // Show top 5 upcoming assignments
            for (int i = 0; i < Math.min(5, assignments.size()); i++) {
                Assignment assignment = assignments.get(i);
                
                HBox assignmentRow = new HBox(10);
                assignmentRow.setAlignment(Pos.CENTER_LEFT);
                
                // Priority indicator based on days until deadline
                Node priorityIndicator = createPriorityIndicator(assignment);
                
                VBox details = new VBox(2);
                Label nameLabel = new Label(assignment.getName());
                nameLabel.getStyleClass().add("label-subheading");
                
                Label courseLabel = new Label(findCourseName(assignment));
                
                Label deadlineLabel = new Label("Due: " + assignment.getDeadline().format(formatter));
                
                details.getChildren().addAll(nameLabel, courseLabel, deadlineLabel);
                
                assignmentRow.getChildren().addAll(priorityIndicator, details);
                section.getChildren().add(assignmentRow);
            }
        }
        
        return section;
    }
    
    private Node createPriorityIndicator(Assignment assignment) {
        VBox indicator = new VBox();
        indicator.setPrefWidth(5);
        indicator.setPrefHeight(50);
        
        long daysUntilDeadline = assignment.getDaysUntilDeadline();
        
        if (daysUntilDeadline < 0) {
            indicator.getStyleClass().add("priority-high");
        } else if (daysUntilDeadline <= 3) {
            indicator.getStyleClass().add("priority-high");
        } else if (daysUntilDeadline <= 7) {
            indicator.getStyleClass().add("priority-medium");
        } else {
            indicator.getStyleClass().add("priority-low");
        }
        
        return indicator;
    }
    
    private VBox createTodaySessionsSection() {
        VBox section = new VBox(10);
        section.getStyleClass().add("card");
        section.setPadding(new Insets(15));
        HBox.setHgrow(section, Priority.ALWAYS);
        
        Label titleLabel = new Label("Today's Study Sessions");
        titleLabel.getStyleClass().add("card-title");
        
        section.getChildren().add(titleLabel);
        
        // Get today's study sessions
        List<StudySession> todaySessions = getTodaySessions();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm");
        
        if (todaySessions.isEmpty()) {
            section.getChildren().add(new Label("No study sessions scheduled for today"));
        } else {
            for (StudySession session : todaySessions) {
                HBox sessionRow = new HBox(10);
                sessionRow.setAlignment(Pos.CENTER_LEFT);
                
                Label timeLabel = new Label(session.getStartTime().format(formatter));
                timeLabel.setPrefWidth(60);
                
                Label courseLabel = new Label(session.getCourse().getName());
                courseLabel.getStyleClass().add("label-subheading");
                HBox.setHgrow(courseLabel, Priority.ALWAYS);
                
                Label durationLabel = new Label(session.getDuration().toMinutes() + " min");
                durationLabel.getStyleClass().add("badge");
                durationLabel.getStyleClass().add("badge-primary");
                
                sessionRow.getChildren().addAll(timeLabel, courseLabel, durationLabel);
                section.getChildren().add(sessionRow);
            }
        }
        
        return section;
    }
    
    // Helper methods
    private int getAssignmentCount() {
        int count = 0;
        for (Course course : model.getCourses()) {
            count += course.getAssignments().size();
        }
        return count;
    }
    
    private int getCompletedAssignmentCount() {
        int count = 0;
        for (Course course : model.getCourses()) {
            for (Assignment assignment : course.getAssignments()) {
                if (assignment.isCompleted()) {
                    count++;
                }
            }
        }
        return count;
    }
    
    private double calculateAverageGrade() {
        List<Course> courses = model.getCourses();
        if (courses.isEmpty()) {
            return 0.0;
        }
        
        double sum = 0.0;
        for (Course course : courses) {
            sum += course.getGrade();
        }
        
        return sum / courses.size();
    }
    
    private List<StudySession> getTodaySessions() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime endOfDay = now.toLocalDate().atTime(23, 59, 59);
        
        return model.getStudySessions().stream()
                .filter(session -> session.getStartTime().isAfter(now) && 
                                   session.getStartTime().isBefore(endOfDay))
                .toList();
    }
    
    private String findCourseName(Assignment assignment) {
        for (Course course : model.getCourses()) {
            if (course.getAssignments().contains(assignment)) {
                return course.getName();
            }
        }
        return "";
    }
    
    // Public method to refresh the dashboard when data changes
    public void refresh() {
        this.getChildren().clear();
        
        // Recreate components with updated data
        GridPane updatedStatsGrid = createStatsGrid();
        PieChart updatedChart = createCourseDistributionChart();
        VBox updatedCoursesSummary = createCoursesSummarySection();
        VBox updatedUpcomingAssignments = createUpcomingAssignmentsSection();
        VBox updatedTodaySessions = createTodaySessionsSection();
        
        // Layout the dashboard
        HBox topRow = new HBox(20);
        topRow.setMinHeight(300);
        VBox.setVgrow(topRow, Priority.ALWAYS);
        topRow.getChildren().addAll(updatedStatsGrid, updatedChart);
        
        HBox bottomRow = new HBox(20);
        bottomRow.setMinHeight(300);
        VBox.setVgrow(bottomRow, Priority.ALWAYS);
        bottomRow.getChildren().addAll(updatedCoursesSummary, updatedUpcomingAssignments, updatedTodaySessions);
        
        this.getChildren().addAll(welcomeLabel, topRow, bottomRow);
    }
} 