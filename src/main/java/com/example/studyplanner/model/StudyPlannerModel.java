package com.example.studyplanner.model;

import java.io.Serializable;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

public class StudyPlannerModel implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private final List<Course> courses;
    private final List<StudySession> studySessions;

    public StudyPlannerModel() {
        this.courses = new ArrayList<>();
        this.studySessions = new ArrayList<>();
    }

    // Course management
    public List<Course> getCourses() {
        return new ArrayList<>(courses);
    }

    public Course addCourse(String name, String instructor, int creditHours) {
        String id = UUID.randomUUID().toString();
        Course course = new Course(id, name, instructor, creditHours);
        courses.add(course);
        return course;
    }

    public void removeCourse(Course course) {
        // Remove all study sessions for this course
        studySessions.removeIf(session -> session.getCourse().equals(course));
        courses.remove(course);
    }

    public void updateCourse(Course course) {
        int index = courses.indexOf(course);
        if (index >= 0) {
            courses.set(index, course);
        }
    }

    // Assignment management
    public Assignment addAssignment(Course course, String name, String description, 
                                   LocalDateTime deadline, double weight, 
                                   Assignment.AssignmentType type) {
        String id = UUID.randomUUID().toString();
        Assignment assignment = new Assignment(id, name, description, deadline, weight, type);
        course.addAssignment(assignment);
        return assignment;
    }

    public void removeAssignment(Course course, Assignment assignment) {
        course.removeAssignment(assignment);
    }

    // Grade management
    public void updateGrade(Course course) {
        course.calculateGrade();
    }

    // Study session management
    public List<StudySession> getStudySessions() {
        return new ArrayList<>(studySessions);
    }

    public StudySession addStudySession(Course course, LocalDateTime startTime, Duration duration) {
        String id = UUID.randomUUID().toString();
        StudySession session = new StudySession(id, course, startTime, duration);
        studySessions.add(session);
        return session;
    }

    public void removeStudySession(StudySession session) {
        studySessions.remove(session);
    }

    // Helper methods for analytics
    public List<Assignment> getUpcomingAssignments() {
        return courses.stream()
                .flatMap(course -> course.getAssignments().stream())
                .filter(Assignment::isUpcoming)
                .sorted(Comparator.comparing(Assignment::getDeadline))
                .collect(Collectors.toList());
    }

    public List<Assignment> getOverdueAssignments() {
        return courses.stream()
                .flatMap(course -> course.getAssignments().stream())
                .filter(Assignment::isOverdue)
                .sorted(Comparator.comparing(Assignment::getDeadline))
                .collect(Collectors.toList());
    }

    public List<StudySession> getUpcomingStudySessions() {
        return studySessions.stream()
                .filter(StudySession::isUpcoming)
                .sorted(Comparator.comparing(StudySession::getStartTime))
                .collect(Collectors.toList());
    }
    
    // Method to dynamically allocate study time based on grades and deadlines
    public List<StudySession> generateStudySchedule(LocalDateTime startDate, int daysAhead, 
                                                  int hoursPerDay) {
        List<StudySession> generatedSessions = new ArrayList<>();
        if (courses.isEmpty()) {
            return generatedSessions;
        }

        // Calculate priority for each course based on grade and upcoming assignments
        List<CoursePriority> coursePriorities = calculateCoursePriorities();
        
        // Generate study sessions for the next 'daysAhead' days
        for (int day = 0; day < daysAhead; day++) {
            LocalDateTime currentDate = startDate.plusDays(day);
            
            // Check if it's a weekday (Monday = 1, Friday = 5)
            boolean isWeekday = currentDate.getDayOfWeek().getValue() <= 5;
            
            // Set the start time based on whether it's a weekday or weekend
            LocalDateTime dayStart;
            if (isWeekday) {
                // For weekdays, start at 5:00 PM
                dayStart = currentDate.withHour(17).withMinute(0);
            } else {
                // For weekends, start at 9:00 AM
                dayStart = currentDate.withHour(9).withMinute(0);
            }
            
            // Distribute study hours based on priorities
            int totalMinutes = hoursPerDay * 60;
            int assignedMinutes = 0;
            
            for (CoursePriority cp : coursePriorities) {
                // Skip if all minutes are allocated
                if (assignedMinutes >= totalMinutes) break;
                
                // Calculate minutes for this course based on its priority
                int courseMinutes = (int) Math.round((cp.priority / getTotalPriority(coursePriorities)) 
                                                    * totalMinutes);
                
                // Ensure we don't exceed total available minutes
                courseMinutes = Math.min(courseMinutes, totalMinutes - assignedMinutes);
                
                if (courseMinutes > 0) {
                    // Create a study session starting from the appropriate time
                    LocalDateTime sessionStart = dayStart.plusMinutes(assignedMinutes);
                    Duration sessionDuration = Duration.ofMinutes(courseMinutes);
                    
                    StudySession session = new StudySession(
                        UUID.randomUUID().toString(),
                        cp.course,
                        sessionStart,
                        sessionDuration
                    );
                    
                    generatedSessions.add(session);
                    assignedMinutes += courseMinutes;
                }
            }
        }
        
        return generatedSessions;
    }
    
    private List<CoursePriority> calculateCoursePriorities() {
        List<CoursePriority> priorities = new ArrayList<>();
        
        for (Course course : courses) {
            double priority = 0;
            
            // Factor 1: Lower grade = higher priority (inverse relationship)
            double gradeComponent = course.getGrade() > 0 ? (100 - course.getGrade()) : 50;
            priority += gradeComponent * 0.6; // 60% weight to grades
            
            // Factor 2: Upcoming assignments
            double deadlineComponent = 0;
            List<Assignment> upcomingAssignments = course.getAssignments().stream()
                    .filter(Assignment::isUpcoming)
                    .collect(Collectors.toList());
            
            if (!upcomingAssignments.isEmpty()) {
                // Calculate days until the closest deadline
                long minDays = upcomingAssignments.stream()
                        .mapToLong(Assignment::getDaysUntilDeadline)
                        .min()
                        .orElse(14); // Default to 2 weeks if no deadline
                
                // Closer deadlines = higher priority (inverse relationship)
                deadlineComponent = minDays < 14 ? (14 - minDays) * 10 : 0;
            }
            
            priority += deadlineComponent * 0.4; // 40% weight to deadlines
            
            // Factor 3: Credit hours as a multiplier
            priority *= (course.getCreditHours() / 3.0);
            
            priorities.add(new CoursePriority(course, priority));
        }
        
        // Sort by priority (descending)
        priorities.sort(Comparator.comparing(CoursePriority::getPriority).reversed());
        
        return priorities;
    }
    
    private double getTotalPriority(List<CoursePriority> priorities) {
        return priorities.stream().mapToDouble(CoursePriority::getPriority).sum();
    }
    
    // Inner class to track course priorities
    private static class CoursePriority implements Serializable {
        private static final long serialVersionUID = 1L;
        private final Course course;
        private final double priority;
        
        public CoursePriority(Course course, double priority) {
            this.course = course;
            this.priority = priority;
        }
        
        public Course getCourse() {
            return course;
        }
        
        public double getPriority() {
            return priority;
        }
    }
} 