package com.example.studyplanner.ui;

import com.example.studyplanner.model.Course;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

public class CourseListCell extends ListCell<Course> {
    
    private final HBox content;
    private final VBox mainContent;
    private final Label nameLabel;
    private final Label instructorLabel;
    private final Label gradeLabel;
    private final Label creditHoursLabel;
    private final ProgressBar gradeProgressBar;
    
    public CourseListCell() {
        super();
        
        nameLabel = new Label();
        nameLabel.getStyleClass().add("label-heading");
        
        instructorLabel = new Label();
        
        gradeLabel = new Label();
        gradeLabel.getStyleClass().add("label-subheading");
        
        creditHoursLabel = new Label();
        creditHoursLabel.getStyleClass().add("badge");
        creditHoursLabel.getStyleClass().add("badge-primary");
        
        gradeProgressBar = new ProgressBar(0);
        gradeProgressBar.setPrefWidth(150);
        
        // Set up layout
        HBox gradeBox = new HBox(10);
        gradeBox.setAlignment(Pos.CENTER_LEFT);
        gradeBox.getChildren().addAll(gradeLabel, gradeProgressBar);
        
        mainContent = new VBox(5);
        mainContent.getChildren().addAll(nameLabel, instructorLabel, gradeBox);
        HBox.setHgrow(mainContent, Priority.ALWAYS);
        
        content = new HBox(15);
        content.setAlignment(Pos.CENTER_LEFT);
        content.getChildren().addAll(mainContent, creditHoursLabel);
        content.setPadding(new Insets(10));
    }
    
    @Override
    protected void updateItem(Course course, boolean empty) {
        super.updateItem(course, empty);
        
        if (empty || course == null) {
            setText(null);
            setGraphic(null);
            setStyle(null);
        } else {
            // Set course name and instructor
            nameLabel.setText(course.getName());
            instructorLabel.setText("Instructor: " + course.getInstructor());
            
            // Set grade information
            double grade = course.getGrade();
            gradeLabel.setText(String.format("Grade: %.1f%%", grade));
            
            // Set progress bar value (0-1 range)
            double progressValue = grade / 100.0;
            gradeProgressBar.setProgress(progressValue);
            
            // Style grade progress bar based on grade value
            gradeProgressBar.getStyleClass().removeAll(
                "progress-bar-success", 
                "progress-bar-warning", 
                "progress-bar-danger"
            );
            
            if (grade >= 90) {
                gradeProgressBar.getStyleClass().add("progress-bar-success");
                gradeLabel.getStyleClass().add("grade-a");
            } else if (grade >= 80) {
                gradeProgressBar.getStyleClass().add("progress-bar-success");
                gradeLabel.getStyleClass().add("grade-b");
            } else if (grade >= 70) {
                gradeProgressBar.getStyleClass().add("progress-bar-warning");
                gradeLabel.getStyleClass().add("grade-c");
            } else if (grade >= 60) {
                gradeProgressBar.getStyleClass().add("progress-bar-danger");
                gradeLabel.getStyleClass().add("grade-d");
            } else {
                gradeProgressBar.getStyleClass().add("progress-bar-danger");
                gradeLabel.getStyleClass().add("grade-f");
            }
            
            // Set credit hours badge
            creditHoursLabel.setText(course.getCreditHours() + " Credits");
            
            // Set the HBox as the graphic
            setText(null);
            setGraphic(content);
        }
    }
} 