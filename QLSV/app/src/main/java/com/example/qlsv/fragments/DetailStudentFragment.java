package com.example.qlsv.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.bumptech.glide.Glide;
import com.example.qlsv.R;
import com.example.qlsv.Service.Apimanager;
import com.example.qlsv.Service.DTO.Response.StudentDetailResponse;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class DetailStudentFragment extends Fragment {

    private ImageView imageViewAvatar;
    private TextView textViewFullName, textViewEmail, textViewDob, textViewAddress;
    private TextView txtClassName, txtDescription, txtStartDate, txtTeacher;
    private ImageView btnBack;

    private int studentId = -1;

    public DetailStudentFragment() {
        // Required empty public constructor
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_detail_student, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view,
                              @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Ánh xạ View
        btnBack = view.findViewById(R.id.btnBack);
        imageViewAvatar = view.findViewById(R.id.imageViewAvatar);
        textViewFullName = view.findViewById(R.id.textViewFullName);
        textViewEmail = view.findViewById(R.id.textViewEmail);
        textViewDob = view.findViewById(R.id.textViewDob);
        textViewAddress = view.findViewById(R.id.textViewAddress);
        txtClassName = view.findViewById(R.id.txtClassName);
        txtDescription = view.findViewById(R.id.txtDescription);
        txtStartDate = view.findViewById(R.id.txtStartDate);
        txtTeacher = view.findViewById(R.id.txtTeacher);

        // Xử lý quay lại
        btnBack.setOnClickListener(v -> requireActivity().getSupportFragmentManager().popBackStack());

        // Nhận studentId từ Bundle
        Bundle args = getArguments();
        if (args != null) {
            studentId = args.getInt("student_id", -1);
        }

        if (studentId == -1) {
            Toast.makeText(getContext(), "Không tìm thấy ID sinh viên", Toast.LENGTH_SHORT).show();
            return;
        }
        Apimanager apiManager = new Apimanager(requireContext());
        // Gọi API lấy chi tiết sinh viên
        apiManager.getStudentDetail(studentId, new Callback<StudentDetailResponse>() {
            @Override
            public void onResponse(Call<StudentDetailResponse> call, Response<StudentDetailResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    StudentDetailResponse data = response.body();

                    textViewFullName.setText("Họ tên: " + data.fullName);
                    textViewEmail.setText("Email: " + data.email);
                    textViewDob.setText("Ngày sinh: " + data.dob);
                    textViewAddress.setText("Địa chỉ: " + data.address);

                    Glide.with(requireContext())
                            .load(data.image)
                            .placeholder(R.drawable.ic_launcher_background)
                            .error(R.drawable.ic_launcher_background)
                            .into(imageViewAvatar);

                    if (data.classInfo != null) {
                        txtClassName.setText("Lớp: " + data.classInfo.className);
                        txtDescription.setText("Mô tả: " + data.classInfo.description);
                        txtStartDate.setText("⏱ Ngày bắt đầu: " + data.classInfo.startDate);
                        txtTeacher.setText("Giáo viên: " + data.classInfo.teacherName);
                    }
                } else {
                    Toast.makeText(getContext(), "Không lấy được dữ liệu sinh viên", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<StudentDetailResponse> call, Throwable t) {
                Toast.makeText(getContext(), "Lỗi kết nối: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
