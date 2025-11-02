package com.example.qlsv.fragments;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.qlsv.Entity.Student;
import com.example.qlsv.R;
import com.example.qlsv.Service.Apimanager;
import com.example.qlsv.adapters.StudentCheckAdapter;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class StudentSelectFragment extends Fragment {

    private RecyclerView recyclerView;
    private Button btnConfirm;
    private ImageView btnBack;
    private StudentCheckAdapter studentCheckAdapter;
    private List<Integer> preselectedIds = new ArrayList<>();
    private int classId = -1;

    public StudentSelectFragment() {}

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_select_student, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        recyclerView = view.findViewById(R.id.recyclerViewStudents);
        btnConfirm = view.findViewById(R.id.btnConfirm);
        btnBack = view.findViewById(R.id.btnBack);

        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        Apimanager api = new Apimanager(requireContext());

        if (getArguments() != null && getArguments().containsKey("classId")) {
            classId = getArguments().getInt("classId", -1);

            // Lấy học sinh trong lớp hiện tại
            api.getStudentsInClass(classId, new Callback<List<Student>>() {
                @Override
                public void onResponse(Call<List<Student>> call, Response<List<Student>> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        List<Student> inClassStudents = response.body();
                        for (Student s : inClassStudents) {
                            preselectedIds.add(s.getId());
                        }

                        // Lấy học sinh chưa có lớp
                        api.getUnassignedStudents(new Callback<List<Student>>() {
                            @Override
                            public void onResponse(Call<List<Student>> call, Response<List<Student>> response) {
                                if (response.isSuccessful() && response.body() != null) {
                                    List<Student> unassignedStudents = response.body();

                                    // Gộp danh sách học sinh: trong lớp + chưa có lớp
                                    List<Student> totalStudents = new ArrayList<>(inClassStudents);
                                    totalStudents.addAll(unassignedStudents);

                                    studentCheckAdapter = new StudentCheckAdapter(requireContext(), totalStudents, preselectedIds);
                                    recyclerView.setAdapter(studentCheckAdapter);
                                } else {
                                    Toast.makeText(getContext(), "Không có học sinh chưa có lớp.", Toast.LENGTH_SHORT).show();
                                }
                            }

                            @Override
                            public void onFailure(Call<List<Student>> call, Throwable t) {
                                Toast.makeText(getContext(), "Lỗi khi tải học sinh chưa có lớp: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                            }
                        });

                    } else {
                        Toast.makeText(getContext(), "Không tìm thấy học sinh trong lớp.", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<List<Student>> call, Throwable t) {
                    Toast.makeText(getContext(), "Lỗi khi tải học sinh trong lớp: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });

        } else {
            // Thêm lớp mới → chỉ lấy học sinh chưa có lớp
            api.getUnassignedStudents(new Callback<List<Student>>() {
                @Override
                public void onResponse(Call<List<Student>> call, Response<List<Student>> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        List<Student> studentList = response.body();
                        studentCheckAdapter = new StudentCheckAdapter(requireContext(), studentList, new ArrayList<>());
                        recyclerView.setAdapter(studentCheckAdapter);
                    } else {
                        Toast.makeText(getContext(), "Không có dữ liệu học sinh.", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<List<Student>> call, Throwable t) {
                    Toast.makeText(getContext(), "Lỗi kết nối: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        }

        btnBack.setOnClickListener(v -> requireActivity().onBackPressed());

        btnConfirm.setOnClickListener(v -> {
            if (studentCheckAdapter == null) return;

            Set<Integer> selectedIds = studentCheckAdapter.getSelectedStudentIds();
            if (selectedIds.isEmpty()) {
                Toast.makeText(getContext(), "Vui lòng chọn ít nhất 1 học sinh", Toast.LENGTH_SHORT).show();
                return;
            }

            Bundle result = new Bundle();
            result.putIntegerArrayList("selectedStudentIds", new ArrayList<>(selectedIds));
            getParentFragmentManager().setFragmentResult("student_select_result", result);
            requireActivity().onBackPressed();
        });
    }
}
