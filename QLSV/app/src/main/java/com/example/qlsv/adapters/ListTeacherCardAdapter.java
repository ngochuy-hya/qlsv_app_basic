package com.example.qlsv.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.MenuInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.qlsv.Entity.Student;
import com.example.qlsv.Entity.Teacher;
import com.example.qlsv.R;

import java.util.List;

public class ListTeacherCardAdapter extends RecyclerView.Adapter<ListTeacherCardAdapter.ViewHolder> {

    private Context context;
    private List<Teacher> teacherList;
    private OnTeacherActionListener listener;

    public ListTeacherCardAdapter(Context context, List<Teacher> teacherList, OnTeacherActionListener listener) {
        this.context = context;
        this.teacherList = teacherList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.list_teacher_item, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Teacher teacher = teacherList.get(position);
        holder.txtName.setText(teacher.getFullName());
        holder.txtSpecialist.setText(teacher.getSpecialization());
        holder.txtPhone.setText(teacher.getPhone());
        holder.txtEmail.setText(teacher.getEmail());
        holder.itemView.setOnClickListener(v -> {
            listener.onView(teacher); // khi click cả item
        });

        Glide.with(context)
                .load(teacher.getImage())
                .placeholder(R.drawable.ic_launcher_background)
                .error(R.drawable.ic_launcher_background)
                .into(holder.imgTeacher);

        // Hiện menu khi bấm nút ba chấm
        holder.menuButton.setOnClickListener(v -> {
            PopupMenu popup = new PopupMenu(context, holder.menuButton);
            MenuInflater inflater = popup.getMenuInflater();
            inflater.inflate(R.menu.popupmenu, popup.getMenu()); // dùng chung menu với student

            popup.setOnMenuItemClickListener(item -> {
                if (item.getItemId() == R.id.menu_edit) {
                    listener.onEdit(teacher);
                    return true;
                } else if (item.getItemId() == R.id.menu_delete) {
                    listener.onDelete(teacher);
                    return true;
                }
                return false;
            });

            popup.show();
        });
    }

    @Override
    public int getItemCount() {
        return teacherList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imgTeacher, menuButton;
        TextView txtName, txtSpecialist, txtPhone, txtEmail;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            imgTeacher = itemView.findViewById(R.id.image);
            menuButton = itemView.findViewById(R.id.menuButton); // nút ba chấm
            txtName = itemView.findViewById(R.id.name);
            txtSpecialist = itemView.findViewById(R.id.specialist);
            txtPhone = itemView.findViewById(R.id.phone);
            txtEmail = itemView.findViewById(R.id.email);
        }
    }

    public interface OnTeacherActionListener {
        void onEdit(Teacher teacher);
        void onDelete(Teacher teacher);
        void onView(Teacher teacher);
    }
}
