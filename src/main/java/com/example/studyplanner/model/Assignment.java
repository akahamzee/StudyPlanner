package com.example.studyplanner.model;

import java.io.Serializable;
import java.time.LocalDateTime;

public class Assignment implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String id;
    private String name;
    private String description;
    private LocalDateTime deadline;
    private double weight;
    private double score;
    private boolean completed;
    private AssignmentType type;
    
    public enum AssignmentType {
        QUIZ, 
        HOMEWORK, 
        PROJECT, 
        EXAM, 
        OTHER
    }

    public Assignment(String id, String name, String description, LocalDateTime deadline, 
                     double weight, AssignmentType type) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.deadline = deadline;
        this.weight = weight;
        this.type = type;
        this.completed = false;
        this.score = 0.0;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDateTime getDeadline() {
        return deadline;
    }

    public void setDeadline(LocalDateTime deadline) {
        this.deadline = deadline;
    }

    public double getWeight() {
        return weight;
    }

    public void setWeight(double weight) {
        this.weight = weight;
    }

    public double getScore() {
        return score;
    }

    public void setScore(double score) {
        this.score = score;
        this.completed = true;
    }

    public boolean isCompleted() {
        return completed;
    }

    public void setCompleted(boolean completed) {
        this.completed = completed;
    }

    public AssignmentType getType() {
        return type;
    }

    public void setType(AssignmentType type) {
        this.type = type;
    }
    
    public boolean isUpcoming() {
        return !completed && LocalDateTime.now().isBefore(deadline);
    }
    
    public boolean isOverdue() {
        return !completed && LocalDateTime.now().isAfter(deadline);
    }
    
    public long getDaysUntilDeadline() {
        if (isCompleted()) {
            return 0;
        }
        return java.time.temporal.ChronoUnit.DAYS.between(LocalDateTime.now(), deadline);
    }

    @Override
    public String toString() {
        return name + " - Due: " + deadline.toString();
    }
} 