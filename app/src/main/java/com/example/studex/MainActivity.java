package com.example.studex;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.progressindicator.CircularProgressIndicator;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.Timestamp;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class MainActivity extends AppCompatActivity {

    private TextInputLayout tilStudentName;
    private TextInputLayout tilStudentSection;
    private TextInputEditText etStudentName;
    private TextInputEditText etStudentSection;
    private MaterialButton btnSaveStudent;
    private MaterialButton btnViewStudents;
    private CircularProgressIndicator progressBarSave;

    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Initialize Firestore
        db = FirebaseFirestore.getInstance();

        // Initialize UI Views
        tilStudentName = findViewById(R.id.tilStudentName);
        tilStudentSection = findViewById(R.id.tilStudentSection);
        etStudentName = findViewById(R.id.etStudentName);
        etStudentSection = findViewById(R.id.etStudentSection);
        btnSaveStudent = findViewById(R.id.btnSaveStudent);
        btnViewStudents = findViewById(R.id.btnViewStudents);
        progressBarSave = findViewById(R.id.progressBarSave);

        // Save Student Button Click Listener
        btnSaveStudent.setOnClickListener(v -> saveStudentToFirestore());

        // View Students Button Click Listener
        btnViewStudents.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, ViewStudentsActivity.class);
            startActivity(intent);
        });
    }

    /**
     * Validates input fields and saves the student record to Cloud Firestore
     * using an atomic transaction to ensure sequential IDs (Student-01, Student-02, etc.).
     */
    private void saveStudentToFirestore() {
        // Clear previous error messages
        tilStudentName.setError(null);
        tilStudentSection.setError(null);

        String name = etStudentName.getText() != null ? etStudentName.getText().toString().trim() : "";
        String section = etStudentSection.getText() != null ? etStudentSection.getText().toString().trim() : "";

        // Perform Form Validation
        boolean isValid = true;

        if (TextUtils.isEmpty(name)) {
            tilStudentName.setError(getString(R.string.error_name_required));
            isValid = false;
        }

        if (TextUtils.isEmpty(section)) {
            tilStudentSection.setError(getString(R.string.error_section_required));
            isValid = false;
        }

        if (!isValid) {
            return;
        }

        // Set Loading UI state
        setLoadingState(true);

        // Document reference for persistent counter in metadata collection
        DocumentReference counterRef = db.collection("metadata").document("student_counter");

        // Execute atomic Firestore transaction
        db.runTransaction(transaction -> {
            // Read current counter value from metadata/student_counter
            DocumentSnapshot counterSnap = transaction.get(counterRef);

            long currentCount = 0;
            if (counterSnap.exists() && counterSnap.contains("currentCount")) {
                Long countVal = counterSnap.getLong("currentCount");
                if (countVal != null) {
                    currentCount = countVal;
                }
            }

            // Increment count for sequential ID
            long nextCount = currentCount + 1;
            String generatedDocId = String.format("Student-%02d", nextCount);

            // Document reference for new student document
            DocumentReference newStudentRef = db.collection("students").document(generatedDocId);

            // Build student data map
            Map<String, Object> studentData = new HashMap<>();
            studentData.put("documentId", generatedDocId);
            studentData.put("name", name);
            studentData.put("section", section);
            studentData.put("createdAt", Timestamp.now());

            // Build counter data map
            Map<String, Object> counterData = new HashMap<>();
            counterData.put("currentCount", nextCount);

            // Write both counter and student document atomically
            transaction.set(counterRef, counterData);
            transaction.set(newStudentRef, studentData);

            return generatedDocId;
        }).addOnSuccessListener(generatedDocId -> {
            setLoadingState(false);
            // Clear input fields
            etStudentName.setText("");
            etStudentSection.setText("");
            etStudentName.clearFocus();
            etStudentSection.clearFocus();

            Toast.makeText(MainActivity.this,
                    getString(R.string.success_student_saved, generatedDocId),
                    Toast.LENGTH_LONG).show();
        }).addOnFailureListener(e -> {
            setLoadingState(false);
            Toast.makeText(MainActivity.this,
                    getString(R.string.error_save_failed, e.getLocalizedMessage()),
                    Toast.LENGTH_LONG).show();
        });
    }

    /**
     * Helper method to toggle UI button enabling and progress bar visibility.
     */
    private void setLoadingState(boolean isLoading) {
        if (isLoading) {
            progressBarSave.setVisibility(View.VISIBLE);
            btnSaveStudent.setEnabled(false);
            btnViewStudents.setEnabled(false);
        } else {
            progressBarSave.setVisibility(View.GONE);
            btnSaveStudent.setEnabled(true);
            btnViewStudents.setEnabled(true);
        }
    }
}