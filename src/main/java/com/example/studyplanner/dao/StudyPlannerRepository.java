package com.example.studyplanner.dao;

import com.example.studyplanner.model.*;
import java.io.*;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class StudyPlannerRepository {
    private static final String DATA_FILE = "studyplanner.dat";
    
    public StudyPlannerModel loadData() {
        File file = new File(DATA_FILE);
        if (!file.exists()) {
            return createSampleData();
        }
        
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(file))) {
            return (StudyPlannerModel) in.readObject();
        } catch (IOException | ClassNotFoundException e) {
            e.printStackTrace();
            return createSampleData();
        }
    }
    
    public void saveData(StudyPlannerModel model) {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(DATA_FILE))) {
            out.writeObject(model);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    // -------------------------sample data-----------------------------
    private StudyPlannerModel createSampleData() {
        StudyPlannerModel model = new StudyPlannerModel();
        

        Course math = model.addCourse("Linear Algebra", "Ms. Atifa Kanwal", 3);
        Course programming = model.addCourse("Digital Logic Design", "Engr. Arshad Nazir", 3);
        Course database = model.addCourse("Database Systems", "Ms. Hirra Anwar", 4);
        

        LocalDateTime now = LocalDateTime.now();
        

        model.addAssignment(math, "Midterm Exam", "Covers chapters 1-5", 
                now.plusDays(10), 0.25, Assignment.AssignmentType.EXAM);
        model.addAssignment(math, "Homework 3", "Problems from chapter 3", 
                now.plusDays(3), 0.05, Assignment.AssignmentType.HOMEWORK);
        

        model.addAssignment(programming, "Project Phase 1", "Flip Flops",
                now.plusDays(7), 0.15, Assignment.AssignmentType.PROJECT);
        model.addAssignment(programming, "Quiz 2", "Sequential Circuits",
                now.plusDays(2), 0.1, Assignment.AssignmentType.QUIZ);
        

        model.addAssignment(database, "ER Diagram", "Design a database schema", 
                now.plusDays(5), 0.15, Assignment.AssignmentType.PROJECT);
        model.addAssignment(database, "SQL Assignment", "Practice SQL queries", 
                now.plusDays(4), 0.1, Assignment.AssignmentType.HOMEWORK);
        

        model.generateStudySchedule(now, 7, 4);
        
        return model;
    }
} 