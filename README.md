# Studex - Student Counter App

Studex is an Android application developed using Java, XML, and Firebase Cloud Firestore. It allows users to add student records and view saved student information.

## Features

- Add student name and section.
- Automatically generate sequential student IDs (Student-01, Student-02, etc.).
- Store student records in Firebase Cloud Firestore.
- Maintain the student counter after app restarts.
- View all saved student records.
- Validate empty input fields.
- Display success and error messages.

## Technologies Used

- Java
- XML
- Android Studio
- Firebase Cloud Firestore
- Gradle

## Firebase Database Structure

### Collection: students

Each student document contains:
- documentId
- name
- section
- createdAt

### Collection: metadata

The student counter is stored in the `student_counter` document to maintain sequential IDs.

## Setup Instructions

1. Clone or download this repository.
2. Open the project in Android Studio.
3. Create a Firebase project in Firebase Console.
4. Register an Android app using package name `com.example.studex`.
5. Enable Cloud Firestore.
6. Download `google-services.json` and place it inside the `app` folder.
7. Sync Gradle and run the application.

## Developer

Developed as an Android Mobile Application Development assignment.