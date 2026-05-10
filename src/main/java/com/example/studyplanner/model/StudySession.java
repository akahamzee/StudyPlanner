package com.example.studyplanner.model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.Duration;

public class StudySession implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String id;
    private Course course;
    private LocalDateTime startTime;
    private Duration duration;
    private String notes;
    private boolean completed;

    public StudySession(String id, Course course, LocalDateTime startTime, Duration duration) {
        this.id = id;
        this.course = course;
        this.startTime = startTime;
        this.duration = duration;
        this.notes = "";
        this.completed = false;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public Course getCourse() {
        return course;
    }

    public void setCourse(Course course) {
        this.course = course;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }

    public Duration getDuration() {
        return duration;
    }

    public void setDuration(Duration duration) {
        this.duration = duration;
    }

    public LocalDateTime getEndTime() {
        return startTime.plus(duration);
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public boolean isCompleted() {
        return completed;
    }

    public void setCompleted(boolean completed) {
        this.completed = completed;
    }
    
    public boolean isHappeningNow() {
        LocalDateTime now = LocalDateTime.now();
        return now.isAfter(startTime) && now.isBefore(getEndTime());
    }
    
    public boolean isUpcoming() {
        return LocalDateTime.now().isBefore(startTime);
    }
    
    @Override
    public String toString() {
        return course.getName() + " - " + startTime.toLocalDate() + " " 
               + startTime.toLocalTime() + " (" + duration.toMinutes() + " min)";
    }
} 