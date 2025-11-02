package com.example.qlsv.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.qlsv.Entity.Student;
import com.example.qlsv.R;

import java.util.List;

public class ListStudentCardAdapter extends RecyclerView.Adapter<ListStudentCardAdapter.ViewHolder> {

    private Context context;
    private List<Student> studentList;
    private OnStudentActionListener listener;

    public ListStudentCardAdapter(Context context, List<Student> studentList, OnStudentActionListener listener) {
        this.context = context;
        this.studentList = studentList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.list_student_item, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Student student = studentList.get(position);
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onItemClick(position, student);;
            }
        });
        holder.txtStudentCode.setText(student.getStudentCode());
        holder.txtFullName.setText(student.getFullName());
        holder.txtDob.setText(student.getDob());
        holder.txtAddress.setText(student.getAddress());
        holder.txtEmail.setText(student.getEmail());

        Glide.with(context)
                .load(student.getImage())
                .placeholder(R.drawable.ic_launcher_background)
                .error(R.drawable.ic_launcher_background)
                .into(holder.imgStudent);

        // Xử lý nút ba chấm
        holder.menuButton.setOnClickListener(v -> {
            PopupMenu popup = new PopupMenu(context, holder.menuButton);
            MenuInflater inflater = popup.getMenuInflater();
            inflater.inflate(R.menu.popupmenu, popup.getMenu());
            popup.setOnMenuItemClickListener(item -> {
                if (item.getItemId() == R.id.menu_edit) {
                    listener.onEdit(student);
                    return true;
                } else if (item.getItemId() == R.id.menu_delete) {
                    listener.onDelete(student);
                    return true;
                }
                return false;
            });
            popup.show();
        });
    }

    @Override
    public int getItemCount() {
        return studentList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imgStudent, menuButton;
        TextView txtStudentCode, txtFullName, txtDob, txtAddress, txtEmail;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            imgStudent = itemView.findViewById(R.id.image);
            txtStudentCode = itemView.findViewById(R.id.student_code);
            txtFullName = itemView.findViewById(R.id.full_name);
            txtDob = itemView.findViewById(R.id.dob);
            txtAddress = itemView.findViewById(R.id.address);
            txtEmail = itemView.findViewById(R.id.email);
            menuButton = itemView.findViewById(R.id.menuButton);
        }
    }

    public interface OnStudentActionListener {
        void onEdit(Student student);
        void onDelete(Student student);
        void onItemClick(int position,Student student);
    }
}
