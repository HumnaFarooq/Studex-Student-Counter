package com.example.studex;

import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.progressindicator.CircularProgressIndicator;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;
import java.util.List;

public class ViewStudentsActivity extends AppCompatActivity {

    private MaterialToolbar toolbarViewStudents;
    private RecyclerView recyclerViewStudents;
    private CircularProgressIndicator progressBarView;
    private LinearLayout layoutEmptyState;

    private StudentAdapter adapter;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_view_students);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.view_students_root), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Initialize Firestore
        db = FirebaseFirestore.getInstance();

        // Initialize UI components
        toolbarViewStudents = findViewById(R.id.toolbarViewStudents);
        recyclerViewStudents = findViewById(R.id.recyclerViewStudents);
        progressBarView = findViewById(R.id.progressBarView);
        layoutEmptyState = findViewById(R.id.layoutEmptyState);

        // Setup Toolbar back navigation
        toolbarViewStudents.setNavigationOnClickListener(v -> finish());

        // Setup RecyclerView
        recyclerViewStudents.setLayoutManager(new LinearLayoutManager(this));
        adapter = new StudentAdapter();
        recyclerViewStudents.setAdapter(adapter);

        // Fetch student records from Firestore
        loadStudentsFromFirestore();
    }

    /**
     * Connects real-time snapshot listener to Firestore students collection
     * ordered by document ID sequentially.
     */
    private void loadStudentsFromFirestore() {
        progressBarView.setVisibility(View.VISIBLE);
        recyclerViewStudents.setVisibility(View.GONE);
        layoutEmptyState.setVisibility(View.GONE);

        db.collection("students")
                .orderBy("documentId", Query.Direction.ASCENDING)
                .addSnapshotListener((value, error) -> {
                    progressBarView.setVisibility(View.GONE);

                    if (error != null) {
                        Toast.makeText(ViewStudentsActivity.this,
                                "Failed to load student directory: " + error.getLocalizedMessage(),
                                Toast.LENGTH_LONG).show();
                        return;
                    }

                    if (value != null && !value.isEmpty()) {
                        List<Student> students = new ArrayList<>();
                        for (DocumentSnapshot doc : value.getDocuments()) {
                            Student student = doc.toObject(Student.class);
                            if (student != null) {
                                students.add(student);
                            }
                        }

                        adapter.setStudents(students);
                        recyclerViewStudents.setVisibility(View.VISIBLE);
                        layoutEmptyState.setVisibility(View.GONE);
                    } else {
                        adapter.setStudents(new ArrayList<>());
                        recyclerViewStudents.setVisibility(View.GONE);
                        layoutEmptyState.setVisibility(View.VISIBLE);
                    }
                });
    }
}