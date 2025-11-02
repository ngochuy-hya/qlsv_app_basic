package com.example.qlsv.adapters;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.util.Base64;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.qlsv.R;
import com.example.qlsv.Entity.Teacher;
import com.google.android.material.imageview.ShapeableImageView;

import java.util.List;

public class TeacherCardAdapter extends RecyclerView.Adapter<TeacherCardAdapter.ViewHolder> {

    private final Context context;
    private final List<Teacher> dataList;
    private OnClickListener onClickListener;

    public TeacherCardAdapter(Context context, List<Teacher> dataList) {
        this.context = context;
        this.dataList = dataList;
    }

    public void setOnClickListener(OnClickListener listener) {
        this.onClickListener = listener;
    }

    public interface OnClickListener {
        void onItemClick(int position, Teacher teacher);
        void onHeartButtonClick(int position, Teacher teacher);
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView teacherName, teacherSpecialty, teacherLocation;
        ShapeableImageView teacherImage;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            teacherName = itemView.findViewById(R.id.txtDoctorName);
            teacherSpecialty = itemView.findViewById(R.id.txtDoctorSpeciality);
            teacherImage = itemView.findViewById(R.id.doctorImage);
        }
    }

    @NonNull
    @Override
    public TeacherCardAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.teacher_card_item, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TeacherCardAdapter.ViewHolder holder, int position) {
        Teacher teacher = dataList.get(position);
        holder.teacherName.setText(teacher.getFullName());
        holder.teacherSpecialty.setText(teacher.getSpecialization());

        Glide.with(context)
                .load(teacher.getImage())
                .into(holder.teacherImage);

        holder.itemView.setOnClickListener(v -> {
            if (onClickListener != null) {
                onClickListener.onItemClick(position, teacher);
            }
        });
    }

    @Override
    public int getItemCount() {
        return dataList.size();
    }

    private Bitmap stringToBitmap(String encodedString) {
        byte[] bytes = Base64.decode(encodedString, Base64.DEFAULT);
        return BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
    }
}
