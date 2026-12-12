# Student Grade Management System

A Java-based Student Grade Management System built using **Java Swing**. It provides a user-friendly graphical interface to manage student records and monitor academic performance.

## Features

- Add new student records.
- Edit existing student details and marks.
- Delete student records.
- Search students by name or roll number.
- Automatically calculate total marks and average.
- Assign grades based on student performance.
- Display class statistics, including highest and lowest averages.
- Save student records automatically using CSV file storage.
- Load previously saved records when the application starts.

## Technologies Used

- Java
- Java Swing (GUI)
- Object-Oriented Programming
- CSV File Handling

## Project Structure

```text
CodeOrbit_StudentGradeManagement/
│
├── Student.java
├── StudentGradeManagement.java
├── students.csv
└── README.md
```

## Grade Calculation

| Average Marks | Grade |
|---|---|
| 90–100 | A |
| 80–89 | B |
| 70–79 | C |
| 60–69 | D |
| Below 60 | F |

## How to Run

1. Install the Java Development Kit (JDK).
2. Open the project folder in VS Code.
3. Open the terminal.
4. Compile the Java files:

```bash
javac Student.java StudentGradeManagement.java
```

5. Run the application:

```bash
java StudentGradeManagement
```

## Data Storage

Student records are stored in a CSV file named `students.csv`. The application automatically saves records when changes are made and loads them when reopened.

## Learning Outcomes

- Understanding Java classes and objects.
- Applying encapsulation.
- Developing graphical user interfaces using Swing.
- Implementing CRUD operations.
- Working with file handling and data persistence.

---

**Developed as part of the CodeOrbit Tech Java Programming Internship.**