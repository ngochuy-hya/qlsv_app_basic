package com.example.qlsv.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.qlsv.Entity.Schedule;
import com.example.qlsv.R;

import java.util.List;

public class ScheduleCardAdapter extends RecyclerView.Adapter<ScheduleCardAdapter.ViewHolder> {

    private final Context context;
    private final List<Schedule> scheduleList;
    private OnClickListener onClickListener;

    public ScheduleCardAdapter(Context context, List<Schedule> scheduleList) {
        this.context = context;
        this.scheduleList = scheduleList;
    }

    public void setOnClickListener(OnClickListener listener) {
        this.onClickListener = listener;
    }

    public interface OnClickListener {
        void onItemClick(int position, Schedule schedule);
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView txtScheduleName, txtScheduleDate, txtScheduleTime;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            txtScheduleName = itemView.findViewById(R.id.textView12);
            txtScheduleDate = itemView.findViewById(R.id.txtAppointmentDate);
            txtScheduleTime = itemView.findViewById(R.id.txtAppointmentTime);
        }
    }

    @NonNull
    @Override
    public ScheduleCardAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.schedule_card_item, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ScheduleCardAdapter.ViewHolder holder, int position) {
        Schedule schedule = scheduleList.get(position);
        holder.txtScheduleName.setText(schedule.getLessonPlan());
        holder.txtScheduleDate.setText(schedule.getStartDate().toString());
        holder.txtScheduleTime.setText("18h30 đến 21h30");

        holder.itemView.setOnClickListener(v -> {
            if (onClickListener != null) {
                onClickListener.onItemClick(position, schedule);
            }
        });
    }

    @Override
    public int getItemCount() {
        return scheduleList.size();
    }
}