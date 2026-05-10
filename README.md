# Study Planner Application

A Java-based application to help students manage their courses, assignments, deadlines, and study schedule.

## Features

- **Course Management**: Add, edit, and delete courses with instructor information and credit hours
- **Assignment Tracking**: Manage quizzes, homework, projects, and exams with deadlines 
- **Grade Monitoring**: Record and track your grades for each course
- **Dynamic Study Schedule**: Automatically generates a study schedule based on:
  - Current grades (lower grades get more study time)
  - Upcoming deadlines (closer deadlines receive priority)
  - Course credit hours (higher credit courses get more time)
- **Dashboard**: Overview of upcoming deadlines and today's study sessions

## Technical Details

This application is built using:

- **Language**: Java 23
- **GUI Framework**: JavaFX 17
- **Architecture**: Model-View-Controller (MVC) pattern
- **Persistence**: Java Serialization for data storage

## How to Run

### Prerequisites

- Java 17+ (preferably Java 23)
- Maven

### Running the Application

1. Clone this repository
2. Navigate to the project directory
3. Build and run the application using Maven:

```
mvn clean javafx:run
```

Alternatively, you can build an executable JAR:

```
mvn clean package
java -jar target/StudyPlanner-1.0-SNAPSHOT.jar
```

## Using the Application

### Courses Tab

1. Add courses with their names, instructors, and credit hours
2. Select courses to edit or delete them

### Assignments Tab

1. Select a course from the dropdown menu
2. Add assignments with details including name, type, description, deadline, and weight
3. Enter scores for completed assignments to calculate your current grade

### Schedule Tab

1. Select a start date for your study schedule
2. Enter the number of days ahead to schedule and hours per day to study
3. Click "Generate Schedule" to create a personalized study plan
4. View your generated study sessions in the list below

### Dashboard

- See all upcoming assignment deadlines
- View today's study sessions at a glance

## Data Persistence

All data (courses, assignments, grades, study sessions) is automatically saved when changes are made. The data is stored in a file named `studyplanner.dat` in the application directory.

## License

This application is provided as open-source software. 