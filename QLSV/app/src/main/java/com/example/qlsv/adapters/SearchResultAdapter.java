package com.example.qlsv.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.qlsv.Entity.Student;
import com.example.qlsv.Entity.Teacher;
import com.example.qlsv.R;
import com.example.qlsv.Service.DTO.Response.ListScheduleResponse;
import com.example.qlsv.utils.SearchResultItem;

import java.util.List;

public class SearchResultAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private Context context;
    private List<SearchResultItem> items;
    private OnClickListener listener;

    public SearchResultAdapter(Context context, List<SearchResultItem> items, OnClickListener listener) {
        this.context = context;
        this.items = items;
        this.listener = listener;
    }

    @Override
    public int getItemViewType(int position) {
        return items.get(position).getType();
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(context);

        if (viewType == SearchResultItem.TYPE_TEACHER) {
            View view = inflater.inflate(R.layout.list_teacher_item, parent, false);
            return new TeacherViewHolder(view);
        } else if (viewType == SearchResultItem.TYPE_STUDENT) {
            View view = inflater.inflate(R.layout.list_student_item, parent, false);
            return new StudentViewHolder(view);
        } else { // TYPE_SCHEDULE
            View view = inflater.inflate(R.layout.list_schedule_item, parent, false);
            return new ScheduleViewHolder(view);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        SearchResultItem item = items.get(position);

        switch (item.getType()) {
            case SearchResultItem.TYPE_TEACHER:
                ((TeacherViewHolder) holder).bind(item.getTeacher());
                break;
            case SearchResultItem.TYPE_STUDENT:
                ((StudentViewHolder) holder).bind(item.getStudent());
                break;
            case SearchResultItem.TYPE_SCHEDULE:
                ((ScheduleViewHolder) holder).bind(item.getSchedule());
                break;
        }
    }

    class TeacherViewHolder extends RecyclerView.ViewHolder {
        ImageView image, menuButton;
        TextView name, specialist, phone, email;

        TeacherViewHolder(View view) {
            super(view);
            image = view.findViewById(R.id.image);
            menuButton = view.findViewById(R.id.menuButton);
            name = view.findViewById(R.id.name);
            specialist = view.findViewById(R.id.specialist);
            phone = view.findViewById(R.id.phone);
            email = view.findViewById(R.id.email);
        }

        void bind(Teacher t) {
            name.setText(t.getFullName());
            specialist.setText(t.getSpecialization());
            phone.setText(t.getPhone());
            email.setText(t.getEmail());

            Glide.with(itemView.getContext()).load(t.getImage())
                    .placeholder(R.drawable.ic_launcher_background)
                    .into(image);

            itemView.setOnClickListener(v -> {
                if (listener != null) listener.onClickTeacher(t);
            });
        }
    }

    class StudentViewHolder extends RecyclerView.ViewHolder {
        ImageView image, menuButton;
        TextView code, name, dob, address, email;

        StudentViewHolder(View view) {
            super(view);
            image = view.findViewById(R.id.image);
            menuButton = view.findViewById(R.id.menuButton);
            code = view.findViewById(R.id.student_code);
            name = view.findViewById(R.id.full_name);
            dob = view.findViewById(R.id.dob);
            address = view.findViewById(R.id.address);
            email = view.findViewById(R.id.email);
        }

        void bind(Student s) {
            code.setText(s.getStudentCode());
            name.setText(s.getFullName());
            dob.setText(s.getDob());
            address.setText(s.getAddress());
            email.setText(s.getEmail());

            Glide.with(itemView.getContext()).load(s.getImage())
                    .placeholder(R.drawable.ic_launcher_background)
                    .into(image);

            itemView.setOnClickListener(v -> {
                if (listener != null) listener.onClickStudent(s);
            });
        }
    }

    class ScheduleViewHolder extends RecyclerView.ViewHolder {
        TextView programName, className, studentCount, teacherName, date, time;

        ScheduleViewHolder(View view) {
            super(view);
            programName = view.findViewById(R.id.textViewProgram);
            className = view.findViewById(R.id.txtClassName);
            studentCount = view.findViewById(R.id.txtStudentCount);
            teacherName = view.findViewById(R.id.txtTeacherName);
            date = view.findViewById(R.id.txtAppointmentDate);
            time = view.findViewById(R.id.txtAppointmentTime);
        }

        void bind(ListScheduleResponse schedule) {
            programName.setText(schedule.getProgramName());
            className.setText("Lớp: " + schedule.getClassName());
            studentCount.setText("Số sinh viên: " + schedule.getStudentCount());
            teacherName.setText("Giảng viên: " + schedule.getTeacherName());
            date.setText(schedule.getStartDate());
            time.setText("18h30 - 21h30");

            itemView.setOnClickListener(v -> {
                if (listener != null) listener.onClickSchedule(schedule);
            });
        }
    }


    public interface OnClickListener {
        void onClickTeacher(Teacher teacher);
        void onClickStudent(Student student);
        void onClickSchedule(ListScheduleResponse schedule);
    }
}
