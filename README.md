# Document Management System (Java)

[![Java CI](https://github.com/UzairAliSheikh786/Document-Management-System/actions/workflows/java-ci.yml/badge.svg)](https://github.com/UzairAliSheikh786/Document-Management-System/actions/workflows/java-ci.yml)

A Java-based document management application that lets a user select, upload, view, download, and delete documents. It demonstrates basic Object-Oriented Programming (OOP), file handling, and a simple static Factory pattern.

## Features

- Select a local file and copy it into the `DMS_Uploads` folder
- View documents uploaded during the current application session
- Download an uploaded document to a user-selected location
- Delete an uploaded document
- Reject invalid menu input and non-positive document IDs
- Prevent accidental overwrite of existing upload and download files

## Technologies

- Java (JDK 8 or later)
- Swing `JFileChooser` for file selection
- Java NIO file operations
- OOP concepts: classes, objects, and encapsulation basics
- Simple Factory pattern for creating `Document` objects

## Project Structure

```text
Document-Management-System/
├── DMSMain.java
├── README.md
└── .gitignore
```

## Requirements

- JDK 8 or later
- A desktop environment that supports Swing dialogs

> Note: The menu runs in the terminal, while file selection and save dialogs use Swing. This application is therefore a console-driven desktop program, not a fully terminal-only application.

## Run Locally

Clone the repository:

```bash
git clone https://github.com/UzairAliSheikh786/Document-Management-System.git
cd Document-Management-System
```

Compile and run:

```bash
javac DMSMain.java
java DMSMain
```

Uploaded files are stored in the `DMS_Uploads` directory created beside the application.

## Design Pattern

The `DocumentFactory` class centralizes the creation of `Document` objects through a static factory method. This is a simple/static factory approach; it should not be confused with the GoF Factory Method pattern, which relies on subclassing or polymorphic factory methods.

## Current Limitations

- The document list is kept in memory and is cleared when the application exits.
- Previously uploaded files remain in `DMS_Uploads`, but the application does not reload their metadata on startup.
- The welcome message is not a real login or authentication system.
- There are no automated unit tests yet.

## Author

**Uzair Ali Sheikh**

[GitHub Profile](https://github.com/UzairAliSheikh786)

---

This project was developed for Software Engineering coursework and learning purposes.
