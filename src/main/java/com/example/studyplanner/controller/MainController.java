package com.example.studyplanner.controller;

import com.example.studyplanner.dao.StudyPlannerRepository;
import com.example.studyplanner.model.*;
import com.example.studyplanner.ui.AssignmentListCell;
import com.example.studyplanner.ui.CourseListCell;
import com.example.studyplanner.ui.DashboardComponent;
import com.example.studyplanner.ui.StudySessionListCell;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.util.Callback;

import java.net.URL;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.ResourceBundle;

public class MainController implements Initializable {

    @FXML private BorderPane mainPane;
    @FXML private TabPane tabPane;
    
    // -----------------------Dashboard components---------------------
    @FXML private VBox dashboardContainer;
    private DashboardComponent dashboard;
    @FXML private ListView<Assignment> upcomingAssignmentsList;
    @FXML private ListView<StudySession> todayStudySessionsList;
    
    // --------------------------Course components---------------------
    @FXML private ListView<Course> courseListView;
    @FXML private TextField courseNameField;
    @FXML private TextField instructorField;
    @FXML private TextField creditHoursField;
    @FXML private Button addCourseButton;
    @FXML private Button editCourseButton;
    @FXML private Button deleteCourseButton;
    
    // ----------------------Assignment components---------------------
    @FXML private ComboBox<Course> assignmentCourseComboBox;
    @FXML private ListView<Assignment> assignmentListView;
    @FXML private TextField assignmentNameField;
    @FXML private TextArea assignmentDescriptionArea;
    @FXML private DatePicker assignmentDatePicker;
    @FXML private ComboBox<String> assignmentTypeComboBox;
    @FXML private TextField assignmentWeightField;
    @FXML private TextField assignmentScoreField;
    @FXML private CheckBox assignmentCompletedCheckBox;
    @FXML private Button addAssignmentButton;
    @FXML private Button editAssignmentButton;
    @FXML private Button deleteAssignmentButton;
    
    // Schedule components
    @FXML private DatePicker scheduleStartDatePicker;
    @FXML private TextField scheduleHoursPerDayField;
    @FXML private TextField scheduleDaysAheadField;
    @FXML private Button generateScheduleButton;
    @FXML private ListView<StudySession> studySessionListView;
    
    // Model
    private StudyPlannerModel model;
    private StudyPlannerRepository repository;
    
    // Observable lists
    private ObservableList<Course> courses;
    private ObservableList<Assignment> assignments;
    private ObservableList<StudySession> studySessions;
    private ObservableList<Assignment> upcomingAssignments;
    private ObservableList<StudySession> todayStudySessions;
    
    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        repository = new StudyPlannerRepository();
        model = repository.loadData();
        
        // Load CSS stylesheet
        mainPane.getStylesheets().add(getClass().getResource("/com/example/studyplanner/styles/modern-style.css").toExternalForm());
        
        // Initialize observable lists
        courses = FXCollections.observableArrayList(model.getCourses());
        assignments = FXCollections.observableArrayList();
        studySessions = FXCollections.observableArrayList(model.getStudySessions());
        upcomingAssignments = FXCollections.observableArrayList(model.getUpcomingAssignments());
        
        // Today's study sessions
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime endOfDay = now.toLocalDate().atTime(23, 59, 59);
        todayStudySessions = FXCollections.observableArrayList(
            model.getStudySessions().stream()
                 .filter(session -> session.getStartTime().isAfter(now) && 
                                   session.getStartTime().isBefore(endOfDay))
                 .toList()
        );
        
        // Create and set up the dashboard
        dashboard = new DashboardComponent(model);
        dashboardContainer.getChildren().add(dashboard);
        
        // Set up custom cell factories for all list views
        setupCustomCellFactories();
        
        // Set up lists
        courseListView.setItems(courses);
        assignmentCourseComboBox.setItems(courses);
        studySessionListView.setItems(studySessions);
        upcomingAssignmentsList.setItems(upcomingAssignments);
        todayStudySessionsList.setItems(todayStudySessions);
        
        // Set up assignment type combo box
        assignmentTypeComboBox.getItems().addAll(
            "QUIZ", "HOMEWORK", "PROJECT", "EXAM", "OTHER"
        );
        
        // Set default date for schedule generation
        scheduleStartDatePicker.setValue(LocalDate.now());
        
        // Style buttons
        styleButtons();
        
        // Set up listeners
        setupListeners();
    }
    
    private void setupCustomCellFactories() {
        // Set custom cell factory for course list
        courseListView.setCellFactory(new Callback<ListView<Course>, ListCell<Course>>() {
            @Override
            public ListCell<Course> call(ListView<Course> listView) {
                return new CourseListCell();
            }
        });
        
        // Set custom cell factory for assignment lists
        Callback<ListView<Assignment>, ListCell<Assignment>> assignmentCellFactory = 
            listView -> new AssignmentListCell();
            
        assignmentListView.setCellFactory(assignmentCellFactory);
        upcomingAssignmentsList.setCellFactory(assignmentCellFactory);
        
        // Set custom cell factory for study session lists
        Callback<ListView<StudySession>, ListCell<StudySession>> sessionCellFactory = 
            listView -> new StudySessionListCell();
            
        studySessionListView.setCellFactory(sessionCellFactory);
        todayStudySessionsList.setCellFactory(sessionCellFactory);
    }
    
    private void styleButtons() {
        // Add button styling
        addCourseButton.getStyleClass().add("button");
        editCourseButton.getStyleClass().add("button");
        deleteCourseButton.getStyleClass().add("button-danger");
        
        addAssignmentButton.getStyleClass().add("button");
        editAssignmentButton.getStyleClass().add("button");
        deleteAssignmentButton.getStyleClass().add("button-danger");
        
        generateScheduleButton.getStyleClass().add("button");
    }
    
    private void setupListeners() {
        // Course selection listener
        courseListView.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                showCourseDetails(newVal);
                updateAssignmentsForCourse(newVal);
            }
        });
        
        // Assignment course combo box listener
        assignmentCourseComboBox.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                updateAssignmentsForCourse(newVal);
            }
        });
        
        // Assignment selection listener
        assignmentListView.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                showAssignmentDetails(newVal);
            }
        });
        
        // Tab selection listener for refreshing dashboard
        tabPane.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null && newVal.getText().equals("Dashboard")) {
                dashboard.refresh();
            }
        });
    }
    
    private void showCourseDetails(Course course) {
        courseNameField.setText(course.getName());
        instructorField.setText(course.getInstructor());
        creditHoursField.setText(String.valueOf(course.getCreditHours()));
    }
    
    private void updateAssignmentsForCourse(Course course) {
        assignmentListView.setItems(FXCollections.observableArrayList(course.getAssignments()));
    }
    
    private void showAssignmentDetails(Assignment assignment) {
        assignmentNameField.setText(assignment.getName());
        assignmentDescriptionArea.setText(assignment.getDescription());
        assignmentWeightField.setText(String.valueOf(assignment.getWeight()));
        assignmentScoreField.setText(String.valueOf(assignment.getScore()));
        assignmentCompletedCheckBox.setSelected(assignment.isCompleted());
        assignmentTypeComboBox.setValue(assignment.getType().toString());
        assignmentDatePicker.setValue(assignment.getDeadline().toLocalDate());
    }
    
    @FXML
    private void handleAddCourse() {
        try {
            String name = courseNameField.getText();
            String instructor = instructorField.getText();
            int creditHours = Integer.parseInt(creditHoursField.getText());
            
            // Validate data
            if (name.isEmpty() || instructor.isEmpty() || creditHours <= 0) {
                showAlert("Invalid Input", "Please fill all fields with valid data.");
                return;
            }
            
            // Add to model
            Course course = model.addCourse(name, instructor, creditHours);
            
            // Update UI
            courses.add(course);
            clearCourseFields();
            
            // Refresh dashboard
            dashboard.refresh();
            
            // Save data
            repository.saveData(model);
            
        } catch (NumberFormatException e) {
            showAlert("Invalid Input", "Credit hours must be a valid number.");
        }
    }
    
    @FXML
    private void handleEditCourse() {
        Course selectedCourse = courseListView.getSelectionModel().getSelectedItem();
        if (selectedCourse == null) {
            showAlert("No Selection", "Please select a course to edit.");
            return;
        }
        
        try {
            String name = courseNameField.getText();
            String instructor = instructorField.getText();
            int creditHours = Integer.parseInt(creditHoursField.getText());
            
            // Validate data
            if (name.isEmpty() || instructor.isEmpty() || creditHours <= 0) {
                showAlert("Invalid Input", "Please fill all fields with valid data.");
                return;
            }
            
            // Update model
            selectedCourse.setName(name);
            selectedCourse.setInstructor(instructor);
            selectedCourse.setCreditHours(creditHours);
            model.updateCourse(selectedCourse);
            
            // Update UI
            int index = courses.indexOf(selectedCourse);
            courses.set(index, selectedCourse);
            
            // Refresh dashboard
            dashboard.refresh();
            
            // Save data
            repository.saveData(model);
            
        } catch (NumberFormatException e) {
            showAlert("Invalid Input", "Credit hours must be a valid number.");
        }
    }
    
    @FXML
    private void handleDeleteCourse() {
        Course selectedCourse = courseListView.getSelectionModel().getSelectedItem();
        if (selectedCourse == null) {
            showAlert("No Selection", "Please select a course to delete.");
            return;
        }
        
        // Confirm deletion
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Delete Course");
        alert.setHeaderText("Delete " + selectedCourse.getName());
        alert.setContentText("Are you sure you want to delete this course? This will also remove all associated assignments.");
        
        // Apply styling to confirmation dialog
        DialogPane dialogPane = alert.getDialogPane();
        dialogPane.getStylesheets().add(getClass().getResource("/com/example/studyplanner/styles/modern-style.css").toExternalForm());
        dialogPane.getStyleClass().add("dialog-pane");
        
        // Style buttons
        dialogPane.lookupButton(ButtonType.OK).getStyleClass().addAll("button", "button-danger");
        dialogPane.lookupButton(ButtonType.CANCEL).getStyleClass().add("button");
        
        if (alert.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            // Delete from model
            model.removeCourse(selectedCourse);
            
            // Update UI
            courses.remove(selectedCourse);
            clearCourseFields();
            
            // Refresh assignments
            assignmentListView.setItems(FXCollections.observableArrayList());
            
            // Refresh dashboard
            dashboard.refresh();
            
            // Save data
            repository.saveData(model);
        }
    }
    
    @FXML
    private void handleAddAssignment() {
        Course selectedCourse = assignmentCourseComboBox.getValue();
        if (selectedCourse == null) {
            showAlert("No Course Selected", "Please select a course for this assignment.");
            return;
        }
        
        try {
            String name = assignmentNameField.getText();
            String description = assignmentDescriptionArea.getText();
            double weight = Double.parseDouble(assignmentWeightField.getText());
            String typeString = assignmentTypeComboBox.getValue();
            
            if (name.isEmpty() || typeString == null || assignmentDatePicker.getValue() == null) {
                showAlert("Invalid Input", "Please provide a name, type, and deadline for the assignment.");
                return;
            }
            
            // Convert picker date to LocalDateTime
            LocalDateTime deadline = assignmentDatePicker.getValue().atTime(23, 59);
            
            // Convert type string to enum
            Assignment.AssignmentType type = Assignment.AssignmentType.valueOf(typeString);
            
            // Add to model
            Assignment assignment = model.addAssignment(selectedCourse, name, description, deadline, weight, type);
            
            // Update UI
            updateAssignmentsForCourse(selectedCourse);
            clearAssignmentFields();
            
            // Update upcoming assignments
            refreshUpcomingAssignments();
            
            // Refresh dashboard
            dashboard.refresh();
            
            // Save data
            repository.saveData(model);
            
        } catch (NumberFormatException e) {
            showAlert("Invalid Input", "Weight must be a valid number.");
        } catch (Exception e) {
            showAlert("Error", "Failed to create assignment: " + e.getMessage());
        }
    }
    
    @FXML
    private void handleEditAssignment() {
        Course selectedCourse = assignmentCourseComboBox.getValue();
        Assignment selectedAssignment = assignmentListView.getSelectionModel().getSelectedItem();
        
        if (selectedCourse == null || selectedAssignment == null) {
            showAlert("No Selection", "Please select a course and an assignment to edit.");
            return;
        }
        
        try {
            String name = assignmentNameField.getText();
            String description = assignmentDescriptionArea.getText();
            double weight = Double.parseDouble(assignmentWeightField.getText());
            double score = Double.parseDouble(assignmentScoreField.getText());
            boolean completed = assignmentCompletedCheckBox.isSelected();
            String typeString = assignmentTypeComboBox.getValue();
            
            if (name.isEmpty() || typeString == null || assignmentDatePicker.getValue() == null) {
                showAlert("Invalid Input", "Please provide a name, type, and deadline for the assignment.");
                return;
            }
            
            // Convert picker date to LocalDateTime
            LocalDateTime deadline = assignmentDatePicker.getValue().atTime(23, 59);
            
            // Convert type string to enum
            Assignment.AssignmentType type = Assignment.AssignmentType.valueOf(typeString);
            
            // Update assignment
            selectedAssignment.setName(name);
            selectedAssignment.setDescription(description);
            selectedAssignment.setDeadline(deadline);
            selectedAssignment.setWeight(weight);
            selectedAssignment.setType(type);
            selectedAssignment.setScore(score);
            selectedAssignment.setCompleted(completed);
            
            // Update grade
            model.updateGrade(selectedCourse);
            
            // Update UI
            updateAssignmentsForCourse(selectedCourse);
            
            // Update upcoming assignments
            refreshUpcomingAssignments();
            
            // Refresh dashboard
            dashboard.refresh();
            
            // Save data
            repository.saveData(model);
            
        } catch (NumberFormatException e) {
            showAlert("Invalid Input", "Weight and score must be valid numbers.");
        } catch (Exception e) {
            showAlert("Error", "Failed to update assignment: " + e.getMessage());
        }
    }
    
    @FXML
    private void handleDeleteAssignment() {
        Course selectedCourse = assignmentCourseComboBox.getValue();
        Assignment selectedAssignment = assignmentListView.getSelectionModel().getSelectedItem();
        
        if (selectedCourse == null || selectedAssignment == null) {
            showAlert("No Selection", "Please select a course and an assignment to delete.");
            return;
        }
        
        // Confirm deletion
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Delete Assignment");
        alert.setHeaderText("Delete " + selectedAssignment.getName());
        alert.setContentText("Are you sure you want to delete this assignment?");
        
        // Apply styling to confirmation dialog
        DialogPane dialogPane = alert.getDialogPane();
        dialogPane.getStylesheets().add(getClass().getResource("/com/example/studyplanner/styles/modern-style.css").toExternalForm());
        dialogPane.getStyleClass().add("dialog-pane");
        
        // Style buttons
        dialogPane.lookupButton(ButtonType.OK).getStyleClass().addAll("button", "button-danger");
        dialogPane.lookupButton(ButtonType.CANCEL).getStyleClass().add("button");
        
        if (alert.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            // Delete from model
            model.removeAssignment(selectedCourse, selectedAssignment);
            
            // Update UI
            updateAssignmentsForCourse(selectedCourse);
            clearAssignmentFields();
            
            // Update upcoming assignments
            refreshUpcomingAssignments();
            
            // Update grade
            model.updateGrade(selectedCourse);
            
            // Refresh dashboard
            dashboard.refresh();
            
            // Save data
            repository.saveData(model);
        }
    }
    
    @FXML
    private void handleGenerateSchedule() {
        try {
            LocalDate startDate = scheduleStartDatePicker.getValue();
            if (startDate == null) {
                scheduleStartDatePicker.setValue(LocalDate.now());
                startDate = LocalDate.now();
            }
            
            int daysAhead = Integer.parseInt(scheduleDaysAheadField.getText());
            int hoursPerDay = Integer.parseInt(scheduleHoursPerDayField.getText());
            
            if (daysAhead <= 0 || hoursPerDay <= 0) {
                showAlert("Invalid Input", "Please enter positive values for days ahead and hours per day.");
                return;
            }
            
            // Generate schedule
            List<StudySession> newSessions = model.generateStudySchedule(startDate.atStartOfDay(), daysAhead, hoursPerDay);
            
            // Clear existing model study sessions and add new ones
            model.getStudySessions().clear();
            model.getStudySessions().addAll(newSessions);
            
            // Update UI
            studySessions.clear();
            studySessions.addAll(newSessions);
            
            // Update today's sessions
            refreshTodaySessions();
            
            // Refresh dashboard
            dashboard.refresh();
            
            // Save data
            repository.saveData(model);
            
            showAlert("Schedule Generated", "Successfully generated " + newSessions.size() + " study sessions.");
            
        } catch (NumberFormatException e) {
            showAlert("Invalid Input", "Days ahead and hours per day must be valid numbers.");
        } catch (Exception e) {
            showAlert("Error", "Failed to generate schedule: " + e.getMessage());
        }
    }
    
    private void clearCourseFields() {
        courseNameField.clear();
        instructorField.clear();
        creditHoursField.clear();
    }
    
    private void clearAssignmentFields() {
        assignmentNameField.clear();
        assignmentDescriptionArea.clear();
        assignmentWeightField.clear();
        assignmentScoreField.clear();
        assignmentCompletedCheckBox.setSelected(false);
        assignmentTypeComboBox.getSelectionModel().clearSelection();
        assignmentDatePicker.setValue(null);
    }
    
    private void refreshUpcomingAssignments() {
        upcomingAssignments.setAll(model.getUpcomingAssignments());
    }
    
    private void refreshTodaySessions() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime endOfDay = now.toLocalDate().atTime(23, 59, 59);
        
        todayStudySessions.setAll(
            model.getStudySessions().stream()
                 .filter(session -> session.getStartTime().isAfter(now) && 
                                   session.getStartTime().isBefore(endOfDay))
                 .toList()
        );
    }
    
    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        
        // Add styling to match app theme
        DialogPane dialogPane = alert.getDialogPane();
        dialogPane.getStylesheets().add(getClass().getResource("/com/example/studyplanner/styles/modern-style.css").toExternalForm());
        dialogPane.getStyleClass().add("dialog-pane");
        
        // Make buttons consistent with app styling
        dialogPane.lookupButton(ButtonType.OK).getStyleClass().add("button");
        
        alert.showAndWait();
    }
} 