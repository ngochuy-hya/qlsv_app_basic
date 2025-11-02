package com.example.qlsv.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.qlsv.R;
import com.example.qlsv.Service.Apimanager;
import com.example.qlsv.Service.DTO.Response.TeacherDetailResponse;
import com.example.qlsv.adapters.ClassInfoTeacherAdapter;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class DetailTeacherFragment extends Fragment {

    private ImageView imgTeacher;
    private TextView txtTeacherName, txtSpecialization, txtPhone, txtEmail;
    private RecyclerView recyclerViewClasses;
    private ImageButton btnBack;

    public DetailTeacherFragment() {
        // Required empty public constructor
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_detail_teacher, container, false);

        imgTeacher = view.findViewById(R.id.imgTeacher);
        txtTeacherName = view.findViewById(R.id.txtTeacherName);
        txtSpecialization = view.findViewById(R.id.txtSpecialization);
        txtPhone = view.findViewById(R.id.txtPhone);
        txtEmail = view.findViewById(R.id.txtEmail);
        recyclerViewClasses = view.findViewById(R.id.recyclerViewClasses);
        btnBack = view.findViewById(R.id.btnBack);

        recyclerViewClasses.setLayoutManager(new LinearLayoutManager(getContext()));

        // Nhận teacherId từ arguments
        int teacherId = getArguments() != null ? getArguments().getInt("teacherId", -1) : -1;
        if (teacherId != -1) {
            loadTeacherDetail(teacherId);
        } else {
            Toast.makeText(getContext(), "Không tìm thấy giáo viên", Toast.LENGTH_SHORT).show();
        }

        btnBack.setOnClickListener(v -> requireActivity().onBackPressed());

        return view;
    }

    private void loadTeacherDetail(int teacherId) {
        Apimanager apiManager = new Apimanager(requireContext());
        apiManager.getTeacherDetail(teacherId, new Callback<TeacherDetailResponse>() {
            @Override
            public void onResponse(Call<TeacherDetailResponse> call, Response<TeacherDetailResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    TeacherDetailResponse teacher = response.body();

                    txtTeacherName.setText(teacher.getFullName());
                    txtSpecialization.setText("Chuyên môn: " + teacher.getSpecialization());
                    txtPhone.setText("SĐT: " + teacher.getPhone());
                    txtEmail.setText("Email: " + teacher.getEmail());

                    Glide.with(requireContext())
                            .load(teacher.getImage())
                            .placeholder(R.drawable.ic_launcher_background)
                            .into(imgTeacher);

                    ClassInfoTeacherAdapter adapter = new ClassInfoTeacherAdapter(teacher.getClasses());
                    recyclerViewClasses.setAdapter(adapter);
                } else {
                    Toast.makeText(getContext(), "Không tải được dữ liệu", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<TeacherDetailResponse> call, Throwable t) {
                Toast.makeText(getContext(), "Lỗi kết nối server: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

}
