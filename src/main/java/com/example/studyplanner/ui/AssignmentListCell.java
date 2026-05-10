package com.example.studyplanner.ui;

import com.example.studyplanner.model.Assignment;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

public class AssignmentListCell extends ListCell<Assignment> {
    
    private final HBox content;
    private final VBox mainContent;
    private final Label nameLabel;
    private final Label typeLabel;
    private final Label deadlineLabel;
    private final StackPane iconContainer;
    private final Circle iconBackground;
    private final Text iconText;
    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMM dd, yyyy HH:mm");
    
    public AssignmentListCell() {
        super();
        
        // Create icon components
        iconBackground = new Circle(12);
        iconText = new Text();
        iconText.setFill(Color.WHITE);
        iconText.setTextAlignment(TextAlignment.CENTER);
        
        iconContainer = new StackPane();
        iconContainer.getChildren().addAll(iconBackground, iconText);
        iconContainer.setMinSize(30, 30);
        iconContainer.setPrefSize(30, 30);
        
        nameLabel = new Label();
        nameLabel.getStyleClass().add("label-heading");
        
        typeLabel = new Label();
        typeLabel.getStyleClass().add("badge");
        typeLabel.getStyleClass().add("badge-primary");
        typeLabel.setPadding(new Insets(2, 8, 2, 8));
        
        deadlineLabel = new Label();
        
        // Set up layout
        mainContent = new VBox(5);
        mainContent.getChildren().addAll(nameLabel, typeLabel, deadlineLabel);
        HBox.setHgrow(mainContent, Priority.ALWAYS);
        
        content = new HBox(15);
        content.setAlignment(Pos.CENTER_LEFT);
        content.getChildren().addAll(iconContainer, mainContent);
        content.setPadding(new Insets(10));
    }
    
    @Override
    protected void updateItem(Assignment assignment, boolean empty) {
        super.updateItem(assignment, empty);
        
        if (empty || assignment == null) {
            setText(null);
            setGraphic(null);
            setStyle(null);
        } else {
            // Set assignment name
            nameLabel.setText(assignment.getName());
            
            // Set assignment type badge
            typeLabel.setText(assignment.getType().toString());
            
            // Set deadline text
            String deadlineText = "Due: " + assignment.getDeadline().format(formatter);
            deadlineLabel.setText(deadlineText);
            
            // Set appropriate styling based on status
            if (assignment.isCompleted()) {
                getStyleClass().removeAll("priority-high", "priority-medium", "priority-low");
                getStyleClass().add("priority-low");
                iconBackground.setFill(Color.web("#4caf50"));
                iconText.setText("✓");
                deadlineLabel.setText("Completed");
            } else {
                // Calculate days until deadline
                long daysUntilDeadline = ChronoUnit.DAYS.between(LocalDateTime.now(), assignment.getDeadline());
                
                // Set priority styling and icon based on deadline proximity
                getStyleClass().removeAll("priority-high", "priority-medium", "priority-low");
                
                if (daysUntilDeadline < 0) {
                    // Overdue
                    getStyleClass().add("priority-high");
                    iconBackground.setFill(Color.web("#f44336"));
                    iconText.setText("!");
                    deadlineLabel.setText("OVERDUE: " + deadlineText);
                } else if (daysUntilDeadline <= 3) {
                    // Due soon (high priority)
                    getStyleClass().add("priority-high");
                    iconBackground.setFill(Color.web("#ff9800"));
                    iconText.setText("!");
                } else if (daysUntilDeadline <= 7) {
                    // Medium priority
                    getStyleClass().add("priority-medium");
                    iconBackground.setFill(Color.web("#ff9800"));
                    iconText.setText("⏱");
                } else {
                    // Low priority
                    getStyleClass().add("priority-low");
                    iconBackground.setFill(Color.web("#4caf50"));
                    iconText.setText("⏱");
                }
            }
            
            // Set the HBox as the graphic
            setText(null);
            setGraphic(content);
        }
    }
} 