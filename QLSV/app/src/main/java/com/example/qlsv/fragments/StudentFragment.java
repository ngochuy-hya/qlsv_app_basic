package com.example.qlsv.fragments;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.qlsv.Entity.Student;
import com.example.qlsv.R;
import com.example.qlsv.SearchBarView;
import com.example.qlsv.Service.Apimanager;
import com.example.qlsv.adapters.ListStudentCardAdapter;
import com.google.android.material.chip.ChipGroup;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class StudentFragment extends Fragment {

    private RecyclerView recyclerViewStudents;
    private ChipGroup chipGroup;

    public StudentFragment() {
        // Bắt buộc constructor rỗng
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_student, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view,
                              @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        recyclerViewStudents = view.findViewById(R.id.recyclerViewStudents);
        recyclerViewStudents.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerViewStudents.setHasFixedSize(true);
        SearchBarView searchBarView = view.findViewById(R.id.searchBar);

        // Lấy EditText bên trong SearchBarView
        EditText editText = searchBarView.findViewById(R.id.edtSearch);

        editText.setFocusable(false); // Không hiện bàn phím
        editText.setOnClickListener(v -> {
            Navigation.findNavController(v).navigate(R.id.fragment_search);
        });
        View btnAdd = view.findViewById(R.id.btnAdd);
        btnAdd.setOnClickListener(v -> {
            NavController navController = Navigation.findNavController(v);
            navController.navigate(R.id.fragment_add_student); // ID đã khai báo trong nav_graph
        });

        ImageView btnBack = view.findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> requireActivity().onBackPressed());

        loadStudents();
    }

    private void loadStudents() {
        Apimanager apiManager = new Apimanager(requireContext());
        apiManager.getAllStudents(new Callback<List<Student>>() {
            @Override
            public void onResponse(Call<List<Student>> call, Response<List<Student>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<Student> students = response.body();

                    ListStudentCardAdapter adapter = new ListStudentCardAdapter(requireContext(), students,
                            new ListStudentCardAdapter.OnStudentActionListener() {
                                @Override
                                public void onEdit(Student student) {
                                    // Điều hướng sang EditStudentFragment và truyền studentId
                                    Bundle bundle = new Bundle();
                                    bundle.putInt("studentId", student.getId());
                                    NavController navController = Navigation.findNavController(requireView());
                                    navController.navigate(R.id.fragment_edit_student, bundle);
                                }

                                @Override
                                public void onDelete(Student student) {
                                    new AlertDialog.Builder(requireContext())
                                            .setTitle("Xác nhận xoá")
                                            .setMessage("Bạn có chắc muốn xoá sinh viên \"" + student.getFullName() + "\"?")
                                            .setPositiveButton("Xoá", (dialog, which) -> {
                                                Apimanager api = new Apimanager(requireContext());
                                                api.deleteStudent(student.getId(), new Callback<Void>() {
                                                    @Override
                                                    public void onResponse(Call<Void> call, Response<Void> response) {
                                                        if (response.isSuccessful()) {
                                                            Toast.makeText(getContext(), "Đã xoá: " + student.getFullName(), Toast.LENGTH_SHORT).show();
                                                            loadStudents(); // load lại danh sách
                                                        } else {
                                                            Toast.makeText(getContext(), "Không thể xoá sinh viên", Toast.LENGTH_SHORT).show();
                                                        }
                                                    }

                                                    @Override
                                                    public void onFailure(Call<Void> call, Throwable t) {
                                                        Toast.makeText(getContext(), "Lỗi khi xoá: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                                                    }
                                                });
                                            })
                                            .setNegativeButton("Huỷ", null)
                                            .show();
                                }
                                @Override
                                public void onItemClick(int position, Student student) {
                                    Bundle bundle = new Bundle();
                                    bundle.putInt("student_id", student.getId());
                                    NavController navController = Navigation.findNavController(requireView());
                                    navController.navigate(R.id.fragment_detail_student, bundle);
                                }
                            });

                    recyclerViewStudents.setAdapter(adapter);
                } else {
                    Toast.makeText(getContext(), "Không tải được danh sách sinh viên", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<Student>> call, Throwable t) {
                Toast.makeText(getContext(), "Lỗi kết nối: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
