package com.example.studyplanner.ui;

import com.example.studyplanner.model.StudySession;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class StudySessionListCell extends ListCell<StudySession> {
    
    private final HBox content;
    private final VBox mainContent;
    private final Label courseLabel;
    private final Label timeLabel;
    private final Label durationLabel;
    private final Circle statusIndicator;
    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("EEE, MMM dd");
    private final DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");
    
    public StudySessionListCell() {
        super();
        
        courseLabel = new Label();
        courseLabel.getStyleClass().add("label-heading");
        
        timeLabel = new Label();
        
        durationLabel = new Label();
        durationLabel.getStyleClass().add("badge");
        durationLabel.getStyleClass().add("badge-primary");
        
        statusIndicator = new Circle(8);
        
        // Set up layout
        mainContent = new VBox(5);
        mainContent.getChildren().addAll(courseLabel, timeLabel);
        HBox.setHgrow(mainContent, Priority.ALWAYS);
        
        HBox rightContent = new HBox(10);
        rightContent.setAlignment(Pos.CENTER);
        rightContent.getChildren().addAll(durationLabel, statusIndicator);
        
        content = new HBox(15);
        content.setAlignment(Pos.CENTER_LEFT);
        content.getChildren().addAll(mainContent, rightContent);
        content.setPadding(new Insets(10));
    }
    
    @Override
    protected void updateItem(StudySession session, boolean empty) {
        super.updateItem(session, empty);
        
        if (empty || session == null) {
            setText(null);
            setGraphic(null);
            setStyle(null);
        } else {
            // Set course name
            courseLabel.setText(session.getCourse().getName());
            
            // Format date and time info
            LocalDateTime startTime = session.getStartTime();
            LocalDateTime endTime = session.getEndTime();
            
            String timeText = String.format("%s at %s - %s", 
                    startTime.format(dateFormatter),
                    startTime.format(timeFormatter),
                    endTime.format(timeFormatter));
            timeLabel.setText(timeText);
            
            // Set duration badge
            long durationMinutes = session.getDuration().toMinutes();
            durationLabel.setText(String.format("%d min", durationMinutes));
            
            // Set status indicator color
            if (session.isCompleted()) {
                statusIndicator.setFill(Color.web("#4caf50")); // Green for completed
                getStyleClass().removeAll("priority-high", "priority-medium", "priority-low");
                getStyleClass().add("priority-low");
            } else if (session.isHappeningNow()) {
                statusIndicator.setFill(Color.web("#2979ff")); // Blue for in progress
                getStyleClass().removeAll("priority-high", "priority-medium", "priority-low");
                getStyleClass().add("priority-medium");
            } else if (session.isUpcoming()) {
                statusIndicator.setFill(Color.web("#ff9800")); // Orange for upcoming
                
                // Check how soon the session is
                long hoursUntilSession = java.time.temporal.ChronoUnit.HOURS.between(
                        LocalDateTime.now(), session.getStartTime());
                
                if (hoursUntilSession < 24) {
                    getStyleClass().removeAll("priority-high", "priority-medium", "priority-low");
                    getStyleClass().add("priority-high");
                } else {
                    getStyleClass().removeAll("priority-high", "priority-medium", "priority-low");
                    getStyleClass().add("priority-medium");
                }
            } else {
                statusIndicator.setFill(Color.web("#9e9e9e")); // Grey for past sessions
                getStyleClass().removeAll("priority-high", "priority-medium", "priority-low");
            }
            
            // Set the HBox as the graphic
            setText(null);
            setGraphic(content);
        }
    }
} 