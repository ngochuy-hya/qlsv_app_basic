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
import com.example.qlsv.Entity.Student;
import com.example.qlsv.Entity.Teacher;
import com.example.qlsv.R;
import com.google.android.material.imageview.ShapeableImageView;

import java.util.List;

public class StudentCardAdapter extends RecyclerView.Adapter<StudentCardAdapter.ViewHolder> {

    private final Context context;
    private final List<Student> dataList;
    private OnClickListener onClickListener;

    public StudentCardAdapter(Context context, List<Student> dataList) {
        this.context = context;
        this.dataList = dataList;
    }

    public void setOnClickListener(OnClickListener listener) {
        this.onClickListener = listener;
    }

    public interface OnClickListener {
        void onItemClick(int position, Student doctor);
        void onHeartButtonClick(int position, Student student);
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView doctorName, doctorSpecialty, doctorLocation;
        ShapeableImageView doctorImage;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            doctorName = itemView.findViewById(R.id.txtDoctorName);
            doctorLocation = itemView.findViewById(R.id.txtDoctorLocation);
            doctorImage = itemView.findViewById(R.id.doctorImage);
        }
    }

    @NonNull
    @Override
    public StudentCardAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.student_card_item, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull StudentCardAdapter.ViewHolder holder, int position) {
        Student doctor = dataList.get(position);
        holder.doctorName.setText(doctor.getFullName());
        holder.doctorLocation.setText(doctor.getAddress());

        Glide.with(context)
                .load(doctor.getImage())
                .into(holder.doctorImage);

        holder.itemView.setOnClickListener(v -> {
            if (onClickListener != null) {
                onClickListener.onItemClick(position, doctor);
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