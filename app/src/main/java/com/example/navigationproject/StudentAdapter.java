package com.example.navigationproject;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.PopupMenu;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.navigationproject.model.Student;
import java.util.List;

public class StudentAdapter extends RecyclerView.Adapter<StudentAdapter.StudentViewHolder> {

    private List<Student> studentList;
    private OnStudentClickListener listener;

    public interface OnStudentClickListener {
        void onStudentClick(Student student);
        void onStudentLongClick(Student student, View view);
    }

    public StudentAdapter(List<Student> studentList, OnStudentClickListener listener) {
        this.studentList = studentList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public StudentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_student, parent, false);
        return new StudentViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull StudentViewHolder holder, int position) {
        Student student = studentList.get(position);
        holder.bind(student, listener);
    }

    @Override
    public int getItemCount() {
        return studentList.size();
    }

    public void setStudentList(List<Student> studentList) {
        this.studentList = studentList;
        notifyDataSetChanged();
    }

    static class StudentViewHolder extends RecyclerView.ViewHolder {
        private TextView tvStudentName, tvStudentId;
        private Context context; // Context is needed to start activities and show menus

        public StudentViewHolder(@NonNull View itemView) {
            super(itemView);
            context = itemView.getContext(); // Initialize context from the item view
            tvStudentName = itemView.findViewById(R.id.tv_item_student_name);
            tvStudentId = itemView.findViewById(R.id.tv_item_student_id);
        }

        public void bind(final Student student, final OnStudentClickListener listener) {
            tvStudentName.setText(student.getUsername());
            tvStudentId.setText("ID: " + student.getId());

            // Regular click still triggers the original listener interface
            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onStudentClick(student);
                }
            });

            // Long click now shows our new popup menu
            itemView.setOnLongClickListener(v -> {
                showPopupMenu(student, v);
                // Also call the interface listener in case the Activity wants to do something too
                if (listener != null) {
                    listener.onStudentLongClick(student, v);
                }
                return true; // Consume the long click
            });
        }

        private void showPopupMenu(Student student, View view) {
            PopupMenu popup = new PopupMenu(context, view);
            // Inflate the menu resource we created
            popup.getMenuInflater().inflate(R.menu.student_context_menu, popup.getMenu());

            popup.setOnMenuItemClickListener(item -> {
                int itemId = item.getItemId();
                if (itemId == R.id.menu_view_details) {
                    // Logic to navigate to Student Details
                    Intent detailIntent = new Intent(context, StudentDetailActivity.class);
                    detailIntent.putExtra("STUDENT_ID", student.getId());
                    context.startActivity(detailIntent);
                    return true;
                } else if (itemId == R.id.menu_manage_enrollment) {
                    // Logic to navigate to Student Enrollment
                    Intent enrollmentIntent = new Intent(context, StudentEnrollmentActivity.class);
                    enrollmentIntent.putExtra("STUDENT_ID", student.getId());
                    enrollmentIntent.putExtra("STUDENT_USERNAME", student.getUsername());
                    enrollmentIntent.putExtra("STUDENT_FACULTY_ID", student.getFacultyId());
                    context.startActivity(enrollmentIntent);
                    return true;
                }
                return false;
            });
            popup.show();
        }
    }
}
