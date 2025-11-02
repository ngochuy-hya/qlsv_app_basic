package com.example.qlsv.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.qlsv.Entity.Student;
import com.example.qlsv.R;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class StudentCheckAdapter extends RecyclerView.Adapter<StudentCheckAdapter.ViewHolder> {

    private final Context context;
    private final List<Student> studentList;
    private final Set<Integer> selectedIds;

    //  Truyền danh sách học sinh đã chọn vào constructor
    public StudentCheckAdapter(Context context, List<Student> studentList, List<Integer> preselectedIds) {
        this.context = context;
        this.studentList = studentList;
        this.selectedIds = new HashSet<>(preselectedIds);  // đánh dấu các học sinh đã thuộc lớp
    }

    public Set<Integer> getSelectedStudentIds() {
        return selectedIds;
    }

    @NonNull
    @Override
    public StudentCheckAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_student_checkbox, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull StudentCheckAdapter.ViewHolder holder, int position) {
        Student student = studentList.get(position);

        holder.tvFullName.setText(student.getFullName());
        holder.tvCode.setText(student.getStudentCode());
        holder.tvEmail.setText(student.getEmail());
        holder.tvDob.setText(student.getDob().toString());
        holder.tvAddress.setText(student.getAddress());

        // Load avatar
        Glide.with(context)
                .load(student.getImage())
                .placeholder(R.drawable.ic_launcher_background)
                .into(holder.imgAvatar);

        //  Đánh dấu nếu học sinh nằm trong danh sách đã chọn
        holder.checkBox.setOnCheckedChangeListener(null); // Ngắt lắng nghe tạm thời để tránh bug flicker
        holder.checkBox.setChecked(selectedIds.contains(student.getId()));

        // Lắng nghe checkbox
        holder.checkBox.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                selectedIds.add(student.getId());
            } else {
                selectedIds.remove(student.getId());
            }
        });

        // Cho phép bấm cả item để toggle checkbox
        holder.itemView.setOnClickListener(v -> {
            boolean checked = !holder.checkBox.isChecked();
            holder.checkBox.setChecked(checked);
        });
    }

    @Override
    public int getItemCount() {
        return studentList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imgAvatar;
        TextView tvFullName, tvCode, tvEmail, tvDob, tvAddress;
        CheckBox checkBox;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            imgAvatar = itemView.findViewById(R.id.image);
            tvFullName = itemView.findViewById(R.id.full_name);
            tvCode = itemView.findViewById(R.id.student_code);
            tvEmail = itemView.findViewById(R.id.email);
            tvDob = itemView.findViewById(R.id.dob);
            tvAddress = itemView.findViewById(R.id.address);
            checkBox = itemView.findViewById(R.id.checkbox);
        }
    }
}
