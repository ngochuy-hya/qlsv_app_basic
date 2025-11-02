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

import com.example.qlsv.R;
import com.example.qlsv.Service.DTO.Response.EditScheduleResponse;

import java.util.List;

public class ListScheduleAdapter extends RecyclerView.Adapter<ListScheduleAdapter.ViewHolder> {

    private final Context context;
    private final List<EditScheduleResponse> scheduleList;

    public interface OnMenuClickListener {
        void onEditClick(EditScheduleResponse item);
        void onDeleteClick(EditScheduleResponse item);
    }

    private OnMenuClickListener menuClickListener;

    public void setOnMenuClickListener(OnMenuClickListener listener) {
        this.menuClickListener = listener;
    }

    public ListScheduleAdapter(Context context, List<EditScheduleResponse> scheduleList) {
        this.context = context;
        this.scheduleList = scheduleList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.list_schedule_item, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        EditScheduleResponse item = scheduleList.get(position);

        holder.programName.setText(item.getProgramName());
        holder.className.setText("Lớp: " + item.getClassName());
        holder.teacherName.setText("Giảng viên: " + item.getTeacherName());
        holder.studentCount.setText("Số sinh viên: " + item.getStudentIds().size());
        holder.startDate.setText(item.getStartDate());
        holder.time.setText("18:30 - 21:30"); // hardcoded giờ học

        holder.btnMenu.setOnClickListener(v -> {
            PopupMenu popup = new PopupMenu(context, holder.btnMenu);
            MenuInflater inflater = popup.getMenuInflater();
            inflater.inflate(R.menu.popupmenu, popup.getMenu());
            popup.setOnMenuItemClickListener(menuItem -> {
                if (menuClickListener == null) return false;
                int itemId = menuItem.getItemId();
                if (itemId == R.id.menu_edit) {
                    menuClickListener.onEditClick(item);
                    return true;
                } else if (itemId == R.id.menu_delete) {
                    menuClickListener.onDeleteClick(item);
                    return true;
                }
                return false;
            });
            popup.show();
        });
    }

    @Override
    public int getItemCount() {
        return scheduleList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView programName, className, teacherName, studentCount, startDate, time;
        ImageView btnMenu;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            programName = itemView.findViewById(R.id.textViewProgram);
            className = itemView.findViewById(R.id.txtClassName);
            teacherName = itemView.findViewById(R.id.txtTeacherName);
            studentCount = itemView.findViewById(R.id.txtStudentCount);
            startDate = itemView.findViewById(R.id.txtAppointmentDate);
            time = itemView.findViewById(R.id.txtAppointmentTime);
            btnMenu = itemView.findViewById(R.id.btnMenu);
        }
    }
}
