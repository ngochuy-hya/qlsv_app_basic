package com.example.qlsv.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.qlsv.R;
import com.example.qlsv.Service.DTO.Response.TeacherDetailResponse;

import java.util.List;

public class ClassInfoTeacherAdapter extends RecyclerView.Adapter<ClassInfoTeacherAdapter.ClassViewHolder> {

    private List<TeacherDetailResponse.ClassInfo> classList;

    public ClassInfoTeacherAdapter(List<TeacherDetailResponse.ClassInfo> classList) {
        this.classList = classList;
    }

    @NonNull
    @Override
    public ClassViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_class_info, parent, false);
        return new ClassViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ClassViewHolder holder, int position) {
        TeacherDetailResponse.ClassInfo classInfo = classList.get(position);

        holder.txtClassName.setText("Lớp: " + classInfo.getName());
        holder.txtProgramName.setText("Chương trình: " + classInfo.getTrainingProgram().getName());

        StringBuilder schedules = new StringBuilder();
        for (TeacherDetailResponse.ScheduleInfo s : classInfo.getSchedules()) {
            schedules.append("⏱ ").append(s.getStartDate()).append(": ").append(s.getLessonPlan()).append("\n");
        }

        holder.txtSchedule.setText(schedules.toString().trim());
    }

    @Override
    public int getItemCount() {
        return classList != null ? classList.size() : 0;
    }

    public static class ClassViewHolder extends RecyclerView.ViewHolder {
        TextView txtClassName, txtProgramName, txtSchedule;

        public ClassViewHolder(@NonNull View itemView) {
            super(itemView);
            txtClassName = itemView.findViewById(R.id.txtClassName);
            txtProgramName = itemView.findViewById(R.id.txtProgramName);
            txtSchedule = itemView.findViewById(R.id.txtSchedule);
        }
    }
}
