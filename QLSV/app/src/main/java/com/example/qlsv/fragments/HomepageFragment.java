package com.example.qlsv.fragments;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.qlsv.Entity.Schedule;
import com.example.qlsv.Entity.Student;
import com.example.qlsv.Entity.TrainingProgram;
import com.example.qlsv.R;
import com.example.qlsv.Service.Apimanager;
import com.example.qlsv.Service.DTO.Response.ScheduleResponse;
import com.example.qlsv.adapters.ScheduleCardAdapter;
import com.example.qlsv.adapters.StudentCardAdapter;
import com.example.qlsv.adapters.TeacherCardAdapter;
import com.example.qlsv.Entity.Teacher;
import com.example.qlsv.adapters.TrainingProgramCardAdapter;
import com.example.qlsv.utils.SharedPreferencesManager;
import com.facebook.shimmer.ShimmerFrameLayout;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class HomepageFragment extends Fragment {

    public HomepageFragment() {
        // Bắt buộc constructor rỗng
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_homepage, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view,
                              @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Hiển thị lời chào + avatar
        TextView textViewName = view.findViewById(R.id.textViewName);
        ImageView imageViewAvatar = view.findViewById(R.id.imageViewAvatar);

        SharedPreferencesManager prefs = new SharedPreferencesManager(requireContext());
        String name = prefs.getAdminName();
        String avatarUrl = prefs.getAdminAvatar();

        textViewName.setText("Hi, " + name);
        Glide.with(requireContext())
                .load(avatarUrl)
                .placeholder(R.drawable.girlface)
                .error(R.drawable.girlface)
                .into(imageViewAvatar);

        // Hiển thị lịch học gần nhất
        TextView txtProgramName = view.findViewById(R.id.textView12);
        TextView txtStartDate = view.findViewById(R.id.txtAppointmentDate);
        TextView txtTime = view.findViewById(R.id.txtAppointmentTime);
        TextView txtTeacherSpec = view.findViewById(R.id.txtAppointmentExpertise);
        TextView txtTeacherName = view.findViewById(R.id.txtAppointmentName);
        ImageView imgTeacher = view.findViewById(R.id.appointmentImage);

        Apimanager apiManager = new Apimanager(requireContext());
        apiManager.getNearestSchedule(new Apimanager.ScheduleCallback() {
            @Override
            public void onSuccess(ScheduleResponse s) {
                txtProgramName.setText(s.getProgramName());
                txtStartDate.setText(s.getStartDate());
                txtTeacherSpec.setText(s.getTeacherSpecialization());
                txtTeacherName.setText(s.getTeacherName());
                txtTime.setText("18h30 đến 21h30");

                Glide.with(requireContext())
                        .load(s.getTeacherImage())
                        .placeholder(R.drawable.girlface)
                        .error(R.drawable.girlface)
                        .into(imgTeacher);
            }

            @Override
            public void onFailure(String message) {
                Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show();
            }
        });

        // Hiển thị danh sách giáo viên
        ShimmerFrameLayout doctorShimmerLayout = view.findViewById(R.id.doctorShimmerLayout);
        RecyclerView recyclerViewDoctors = view.findViewById(R.id.recyclerViewDoctors);

        recyclerViewDoctors.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));
        recyclerViewDoctors.setHasFixedSize(true);
        doctorShimmerLayout.startShimmer();
        recyclerViewDoctors.setVisibility(View.VISIBLE);

        // Gọi API lấy danh sách giáo viên
        apiManager.getAllTeachers(new Callback<List<Teacher>>() {
            @Override
            public void onResponse(Call<List<Teacher>> call, Response<List<Teacher>> response) {
                Log.d("API_RESPONSE", "Status: " + response.code());

                if (!response.isSuccessful()) {
                    Log.e("API_RESPONSE", "Không thành công: " + response.code());
                    return;
                }

                if (response.body() == null) {
                    Log.e("API_RESPONSE", "Body rỗng");
                    return;
                }

                List<Teacher> teachers = response.body();
                Log.d("TeacherList", "Tổng số giáo viên: " + teachers.size());

                TeacherCardAdapter adapter = new TeacherCardAdapter(getContext(), teachers);
                adapter.setOnClickListener(new TeacherCardAdapter.OnClickListener() {
                    @Override
                    public void onItemClick(int position, Teacher teacher) {
                        Bundle bundle = new Bundle();
                        bundle.putInt("teacherId", teacher.getId());
                        Navigation.findNavController(requireView())
                                .navigate(R.id.fragment_detail_teacher, bundle);
                    }

                    @Override
                    public void onHeartButtonClick(int position, Teacher teacher) {
                        Toast.makeText(getContext(), "Đã yêu thích: " + teacher.getFullName(), Toast.LENGTH_SHORT).show();
                    }
                });

                recyclerViewDoctors.setAdapter(adapter);
                recyclerViewDoctors.setVisibility(View.VISIBLE);
                doctorShimmerLayout.stopShimmer();
                doctorShimmerLayout.setVisibility(View.GONE);
            }

            @Override
            public void onFailure(Call<List<Teacher>> call, Throwable t) {
                Toast.makeText(getContext(), "Lỗi kết nối: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });

        // Hiển thị danh sách học sinh
        ShimmerFrameLayout studentShimmerLayout = view.findViewById(R.id.clinicShimmerLayout);
        RecyclerView recyclerViewStudents = view.findViewById(R.id.recyclerViewClinics);

        recyclerViewStudents.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));
        recyclerViewStudents.setHasFixedSize(true);
        studentShimmerLayout.startShimmer();
        recyclerViewStudents.setVisibility(View.VISIBLE);
        apiManager.getAllStudents(new Callback<List<Student>>() {
            @Override
            public void onResponse(Call<List<Student>> call, Response<List<Student>> response) {
                Log.d("API_RESPONSE", "Status: " + response.code());

                if (!response.isSuccessful()) {
                    Log.e("API_RESPONSE", "Không thành công: " + response.code());
                    return;
                }

                if (response.body() == null) {
                    Log.e("API_RESPONSE", "Body rỗng");
                    return;
                }

                List<Student> students = response.body(); // Sửa tên biến
                Log.d("StudentList", "Tổng số học sinh: " + students.size());
                StudentCardAdapter adapter = new StudentCardAdapter(getContext(), students);
                adapter.setOnClickListener(new StudentCardAdapter.OnClickListener() {
                    @Override
                    public void onItemClick(int position, Student student) {
                        Bundle bundle = new Bundle();
                        bundle.putInt("student_id", student.getId());
                        Navigation.findNavController(requireView()).navigate(R.id.fragment_detail_student, bundle);
                    }

                    @Override
                    public void onHeartButtonClick(int position, Student student) {
                        Toast.makeText(getContext(), "Đã yêu thích: " + student.getFullName(), Toast.LENGTH_SHORT).show();
                    }
                });

                recyclerViewStudents.setAdapter(adapter);
                recyclerViewStudents.setVisibility(View.VISIBLE);
                studentShimmerLayout.stopShimmer();
                studentShimmerLayout.setVisibility(View.GONE);
            }

            @Override
            public void onFailure(Call<List<Student>> call, Throwable t) {
                Log.e("API_ERROR", "Lỗi kết nối: ", t);
                if (getContext() != null) {
                    Toast.makeText(getContext(), "Lỗi kết nối: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            }
        });
        // Hiển thị danh sách lịch
        ShimmerFrameLayout schedulesShimmerLayout = view.findViewById(R.id.shimmerLayout);
        RecyclerView recyclerViewSchedules = view.findViewById(R.id.recyclerViewHealthServices);

        recyclerViewSchedules.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));
        recyclerViewSchedules.setHasFixedSize(true);
        schedulesShimmerLayout.startShimmer();
        recyclerViewSchedules.setVisibility(View.VISIBLE);

        apiManager.getAllSchedules(new Callback<List<Schedule>>() {
            @Override
            public void onResponse(Call<List<Schedule>> call, Response<List<Schedule>> response) {
                Log.d("API_RESPONSE", "Status: " + response.code());

                if (!response.isSuccessful()) {
                    Log.e("API_RESPONSE", "Không thành công: " + response.code());
                    return;
                }

                if (response.body() == null) {
                    Log.e("API_RESPONSE", "Body rỗng");
                    return;
                }

                List<Schedule> schedules = response.body();
                Log.d("ScheduleList", "Tổng số lịch: " + schedules.size());

                ScheduleCardAdapter adapter = new ScheduleCardAdapter(getContext(), schedules);
                adapter.setOnClickListener(new ScheduleCardAdapter.OnClickListener() {
                    @Override
                    public void onItemClick(int position, Schedule schedule) {
                        Toast.makeText(getContext(), "Chọn: " + schedule.getLessonPlan(), Toast.LENGTH_SHORT).show();
                    }
                });

                recyclerViewSchedules.setAdapter(adapter);
                recyclerViewSchedules.setVisibility(View.VISIBLE);
                schedulesShimmerLayout.stopShimmer();
                schedulesShimmerLayout.setVisibility(View.GONE);
            }

            @Override
            public void onFailure(Call<List<Schedule>> call, Throwable t) {
                Log.e("API_ERROR", "Lỗi kết nối: ", t);
                if (getContext() != null) {
                    Toast.makeText(getContext(), "Lỗi kết nối: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            }
        });
        // Hiển thị danh sách chương trình đào tạo (TrainingProgram)
        ShimmerFrameLayout programsShimmerLayout = view.findViewById(R.id.blogsShimmerLayout);
        RecyclerView recyclerViewPrograms = view.findViewById(R.id.recyclerViewBlogs);

        recyclerViewPrograms.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));
        recyclerViewPrograms.setHasFixedSize(true);
        programsShimmerLayout.startShimmer();
        recyclerViewPrograms.setVisibility(View.VISIBLE);

        apiManager.getAllTrainingPrograms(new Callback<List<TrainingProgram>>() {
            @Override
            public void onResponse(Call<List<TrainingProgram>> call, Response<List<TrainingProgram>> response) {
                Log.d("API_RESPONSE", "Status: " + response.code());

                if (!response.isSuccessful() || response.body() == null) {
                    Log.e("API_RESPONSE", "Lỗi khi lấy training programs");
                    return;
                }

                List<TrainingProgram> programs = response.body();
                Log.d("ProgramList", "Tổng số chương trình: " + programs.size());

                TrainingProgramCardAdapter adapter = new TrainingProgramCardAdapter(getContext(), programs);
                recyclerViewPrograms.setAdapter(adapter);
                recyclerViewPrograms.setVisibility(View.VISIBLE);
                programsShimmerLayout.stopShimmer();
                programsShimmerLayout.setVisibility(View.GONE);
            }

            @Override
            public void onFailure(Call<List<TrainingProgram>> call, Throwable t) {
                Log.e("API_ERROR", "Lỗi kết nối: ", t);
                Toast.makeText(getContext(), "Lỗi kết nối: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
        TextView seeAllTeachers = view.findViewById(R.id.seeAllTeachers);
        TextView seeAllStudents = view.findViewById(R.id.seeAllStudents);
        TextView SeeAllSchedules = view.findViewById(R.id.txtSeeAllBlogs);
        TextView seeAllTrainingProgram = view.findViewById(R.id.txtSeeAllHealthServices);
        seeAllTeachers.setOnClickListener(v -> {
            requireActivity()
                    .getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.nav_host_fragment, new TeacherFragment()) // hoặc đúng ID container nếu khác
                    .addToBackStack(null)
                    .commit();
        });

        seeAllStudents.setOnClickListener(v -> {
            requireActivity()
                    .getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.nav_host_fragment, new StudentFragment()) // hoặc đúng ID container nếu khác
                    .addToBackStack(null)
                    .commit();
        });
        SeeAllSchedules.setOnClickListener(v -> {
            requireActivity()
                    .getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.nav_host_fragment, new ScheduleFragment()) // hoặc đúng ID container nếu khác
                    .addToBackStack(null)
                    .commit();
        });
        seeAllTrainingProgram.setOnClickListener(v -> {
            requireActivity()
                    .getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.nav_host_fragment, new ScheduleFragment()) // hoặc đúng ID container nếu khác
                    .addToBackStack(null)
                    .commit();
        });
    }
}