package com.example.navigationproject;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.navigationproject.model.Course;
import java.util.List;

public class CourseEnrollmentAdapter extends RecyclerView.Adapter<CourseEnrollmentAdapter.CourseViewHolder> {

    private List<Course> courseList;
    private OnCourseEnrollmentClickListener listener;
    private boolean isEnrolledList; // true for enrolled courses, false for available courses

    public interface OnCourseEnrollmentClickListener {
        void onEnrollClick(Course course);
        void onUnenrollClick(Course course);
        void onUpdateGradeClick(Course course);
    }

    public CourseEnrollmentAdapter(List<Course> courseList, OnCourseEnrollmentClickListener listener, boolean isEnrolledList) {
        this.courseList = courseList;
        this.listener = listener;
        this.isEnrolledList = isEnrolledList;
    }

    @NonNull
    @Override
    public CourseViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_course_enrollment, parent, false);
        return new CourseViewHolder(view, isEnrolledList);
    }

    @Override
    public void onBindViewHolder(@NonNull CourseViewHolder holder, int position) {
        Course course = courseList.get(position);
        holder.bind(course, listener);
    }

    @Override
    public int getItemCount() {
        return courseList.size();
    }

    public void setCourseList(List<Course> courseList) {
        this.courseList = courseList;
        notifyDataSetChanged();
    }

    static class CourseViewHolder extends RecyclerView.ViewHolder {
        private TextView tvCourseName, tvCourseCode, tvCredits, tvEnrollmentDate, tvGrade;
        private Button btnAction, btnGrade;
        private boolean isEnrolledList;

        public CourseViewHolder(@NonNull View itemView, boolean isEnrolledList) {
            super(itemView);
            this.isEnrolledList = isEnrolledList;

            tvCourseName = itemView.findViewById(R.id.tv_course_name);
            tvCourseCode = itemView.findViewById(R.id.tv_course_code);
            tvCredits = itemView.findViewById(R.id.tv_credits);
            tvEnrollmentDate = itemView.findViewById(R.id.tv_enrollment_date);
            tvGrade = itemView.findViewById(R.id.tv_grade);
            btnAction = itemView.findViewById(R.id.btn_action);
            btnGrade = itemView.findViewById(R.id.btn_grade);
        }

        public void bind(Course course, OnCourseEnrollmentClickListener listener) {
            tvCourseName.setText(course.getCourseName());
            tvCourseCode.setText(course.getCourseCode());
            tvCredits.setText(course.getCredits() + " credits");

            if (isEnrolledList) {
                // For enrolled courses - show enrollment info
                if (course.getEnrollmentDate() != null) {
                    tvEnrollmentDate.setText("Enrolled: " + course.getEnrollmentDate());
                    tvEnrollmentDate.setVisibility(View.VISIBLE);
                } else {
                    tvEnrollmentDate.setVisibility(View.GONE);
                }

                if (course.getGrade() != null && !course.getGrade().equals("Not Graded")) {
                    tvGrade.setText("Grade: " + course.getGrade());
                    tvGrade.setVisibility(View.VISIBLE);
                } else {
                    tvGrade.setText("Grade: Not Graded");
                    tvGrade.setVisibility(View.VISIBLE);
                }

                btnAction.setText("Unenroll");
                btnAction.setBackgroundColor(itemView.getContext().getResources().getColor(android.R.color.holo_red_dark));
                btnAction.setOnClickListener(v -> {
                    if (listener != null) {
                        listener.onUnenrollClick(course);
                    }
                });

                btnGrade.setVisibility(View.VISIBLE);
                btnGrade.setOnClickListener(v -> {
                    if (listener != null) {
                        listener.onUpdateGradeClick(course);
                    }
                });

            } else {
                // For available courses - hide enrollment info
                tvEnrollmentDate.setVisibility(View.GONE);
                tvGrade.setVisibility(View.GONE);

                btnAction.setText("Enroll");
                btnAction.setBackgroundColor(itemView.getContext().getResources().getColor(android.R.color.holo_green_dark));
                btnAction.setOnClickListener(v -> {
                    if (listener != null) {
                        listener.onEnrollClick(course);
                    }
                });

                btnGrade.setVisibility(View.GONE);
            }

            // Course item click to view course details
            itemView.setOnClickListener(v -> {
                // You can implement course details view here
                // For now, show a toast
                android.widget.Toast.makeText(itemView.getContext(),
                        course.getCourseCode() + ": " + course.getCourseName(),
                        android.widget.Toast.LENGTH_SHORT).show();
            });
        }
    }
}