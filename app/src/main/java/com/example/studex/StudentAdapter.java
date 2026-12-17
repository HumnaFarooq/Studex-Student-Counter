package com.example.studex;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.Timestamp;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class StudentAdapter extends RecyclerView.Adapter<StudentAdapter.StudentViewHolder> {

    private final List<Student> studentList = new ArrayList<>();

    private final SimpleDateFormat dateFormat =
            new SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault());

    public void setStudents(List<Student> newStudents) {
        studentList.clear();

        if (newStudents != null) {
            studentList.addAll(newStudents);
        }

        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public StudentViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_student, parent, false);

        return new StudentViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull StudentViewHolder holder, int position) {

        Student student = studentList.get(position);
        holder.bind(student);
    }

    @Override
    public int getItemCount() {
        return studentList.size();
    }

    class StudentViewHolder extends RecyclerView.ViewHolder {

        private final TextView tvStudentName;
        private final TextView tvStudentId;
        private final TextView tvStudentSection;
        private final TextView tvCreatedAt;

        public StudentViewHolder(@NonNull View itemView) {
            super(itemView);

            tvStudentName = itemView.findViewById(R.id.tvStudentName);
            tvStudentId = itemView.findViewById(R.id.tvStudentId);
            tvStudentSection = itemView.findViewById(R.id.tvStudentSection);
            tvCreatedAt = itemView.findViewById(R.id.tvCreatedAt);
        }

        public void bind(Student student) {

            tvStudentName.setText(student.getName());

            tvStudentId.setText(student.getDocumentId());

            tvStudentSection.setText("Section: " + student.getSection());

            Timestamp timestamp = student.getCreatedAt();

            if (timestamp != null) {
                String formattedDate = dateFormat.format(timestamp.toDate());

                tvCreatedAt.setText(
                        itemView.getContext().getString(
                                R.string.label_created_at,
                                formattedDate
                        )
                );
            } else {
                tvCreatedAt.setText("");
            }
        }
    }
}
