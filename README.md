# Student Record System

A Java desktop application for managing student records with a Graphical User Interface (GUI) and an embedded SQLite database.

## Features

- **Add Student Records:** Enter and save new student details into the database.
- **View & Search Records:** Browse and retrieve stored student information through the GUI.
- **Update & Delete Records:** Modify existing student details or remove outdated entries.
- **Persistent Storage:** Uses SQLite (`students.db`) via JDBC for local database storage.

## Tech Stack

- **Language:** Java (JDK 8 or higher)
- **GUI Framework:** Java Swing / AWT (`StudentGUI.java`)
- **Database:** SQLite (`students.db`)
- **Database Connectivity:** JDBC (`sqlite-jdbc`)

## Project Structure

```text
StudentRecordSystem/
├── Main.java          # Entry point of the application
├── Student.java       # Model class representing student attributes
├── StudentDAO.java    # Data Access Object handling CRUD database operations
├── DBConnection.java  # Manages the JDBC connection to students.db
├── StudentGUI.java    # Graphical User Interface for user interaction
└── students.db        # SQLite database file

## Folder Structure

```text
Student-Record-System/
├── bin/          # Compiled Java (.class) files
├── lib/          # External libraries (SQLite JDBC driver JAR)
├── src/          # Java source code (Main, Student, StudentDAO, DBConnection, StudentGUI)
├── Command.txt   # Reference commands for compiling and running
└── students.db   # SQLite database storing student records
