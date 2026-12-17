package com.example.studex;

import com.google.firebase.Timestamp;

/**
 * Model class representing a Student record stored in Firebase Cloud Firestore.
 */
public class Student {
    private String documentId;
    private String name;
    private String section;
    private Timestamp createdAt;

    // Required default empty constructor for Firestore deserialization
    public Student() {
    }

    public Student(String documentId, String name, String section, Timestamp createdAt) {
        this.documentId = documentId;
        this.name = name;
        this.section = section;
        this.createdAt = createdAt;
    }

    public String getDocumentId() {
        return documentId;
    }

    public void setDocumentId(String documentId) {
        this.documentId = documentId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getSection() {
        return section;
    }

    public void setSection(String section) {
        this.section = section;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }
}