package com.example.studyplanner.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Course implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String id;
    private String name;
    private String instructor;
    private double grade;
    private List<Assignment> assignments;
    private int creditHours;

    public Course(String id, String name, String instructor, int creditHours) {
        this.id = id;
        this.name = name;
        this.instructor = instructor;
        this.creditHours = creditHours;
        this.grade = 0.0;
        this.assignments = new ArrayList<>();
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

    public String getInstructor() {
        return instructor;
    }

    public void setInstructor(String instructor) {
        this.instructor = instructor;
    }

    public double getGrade() {
        return grade;
    }

    public void setGrade(double grade) {
        this.grade = grade;
    }

    public List<Assignment> getAssignments() {
        return assignments;
    }

    public void addAssignment(Assignment assignment) {
        this.assignments.add(assignment);
    }

    public void removeAssignment(Assignment assignment) {
        this.assignments.remove(assignment);
    }

    public int getCreditHours() {
        return creditHours;
    }

    public void setCreditHours(int creditHours) {
        this.creditHours = creditHours;
    }

    public void calculateGrade() {
        if (assignments.isEmpty()) {
            return;
        }

        double totalPoints = 0;
        double totalWeight = 0;

        for (Assignment assignment : assignments) {
            if (assignment.isCompleted()) {
                totalPoints += assignment.getScore() * assignment.getWeight();
                totalWeight += assignment.getWeight();
            }
        }

        if (totalWeight > 0) {
            this.grade = totalPoints / totalWeight;
        }
    }

    @Override
    public String toString() {
        return name + " (" + id + ")";
    }
} 