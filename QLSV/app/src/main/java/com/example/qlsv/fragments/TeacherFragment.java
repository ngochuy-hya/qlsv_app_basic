package com.example.qlsv.fragments;

import android.os.Bundle;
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

import com.example.qlsv.Entity.Teacher;
import com.example.qlsv.R;
import com.example.qlsv.SearchBarView;
import com.example.qlsv.Service.Apimanager;
import com.example.qlsv.adapters.ListTeacherCardAdapter;
import com.google.android.material.chip.ChipGroup;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class TeacherFragment extends Fragment {

    private RecyclerView recyclerViewTeachers;
    private ChipGroup chipGroup;

    public TeacherFragment() {
        // Bắt buộc constructor rỗng
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_teacher, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view,
                              @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        recyclerViewTeachers = view.findViewById(R.id.recyclerViewTeachers);
        recyclerViewTeachers.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerViewTeachers.setHasFixedSize(true);

        SearchBarView searchBarView = view.findViewById(R.id.searchBar);
        EditText editText = searchBarView.findViewById(R.id.edtSearch);

        editText.setFocusable(false); // Không hiện bàn phím
        editText.setOnClickListener(v -> {
            Navigation.findNavController(v).navigate(R.id.fragment_search);
        });
        View btnAdd = view.findViewById(R.id.btnAdd);
        btnAdd.setOnClickListener(v -> {
            NavController navController = Navigation.findNavController(v);
            navController.navigate(R.id.fragment_add_teacher); // ID đúng trong nav_graph
        });

        ImageView btnBack = view.findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> requireActivity().onBackPressed());

        loadTeachers();
    }

    private void loadTeachers() {
        Apimanager apiManager = new Apimanager(requireContext());
        apiManager.getAllTeachers(new Callback<List<Teacher>>() {
            @Override
            public void onResponse(Call<List<Teacher>> call, Response<List<Teacher>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<Teacher> teachers = response.body();

                    ListTeacherCardAdapter adapter = new ListTeacherCardAdapter(requireContext(), teachers, new ListTeacherCardAdapter.OnTeacherActionListener() {
                        @Override
                        public void onEdit(Teacher teacher) {
                            Bundle bundle = new Bundle();
                            bundle.putInt("teacherId", teacher.getId());
                            NavController navController = Navigation.findNavController(requireView());
                            navController.navigate(R.id.fragment_edit_teacher, bundle);
                        }

                        @Override
                        public void onDelete(Teacher teacher) {
                            new AlertDialog.Builder(requireContext())
                                    .setTitle("Xác nhận xoá")
                                    .setMessage("Bạn có chắc muốn xoá giáo viên \"" + teacher.getFullName() + "\"?")
                                    .setPositiveButton("Xoá", (dialog, which) -> {
                                        Apimanager api = new Apimanager(requireContext());
                                        api.deleteTeacher(teacher.getId(), new Callback<Void>() {
                                            @Override
                                            public void onResponse(Call<Void> call, Response<Void> response) {
                                                if (response.isSuccessful()) {
                                                    Toast.makeText(getContext(), "Đã xoá: " + teacher.getFullName(), Toast.LENGTH_SHORT).show();
                                                    loadTeachers(); // refresh lại danh sách
                                                } else {
                                                    Toast.makeText(getContext(), "Không thể xoá giáo viên", Toast.LENGTH_SHORT).show();
                                                }
                                            }

                                            @Override
                                            public void onFailure(Call<Void> call, Throwable t) {
                                                Toast.makeText(getContext(), "Lỗi xoá: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                                            }
                                        });
                                    })
                                    .setNegativeButton("Huỷ", null)
                                    .show();
                        }

                        @Override
                        public void onView(Teacher teacher) {
                            Bundle bundle = new Bundle();
                            bundle.putInt("teacherId", teacher.getId());
                            NavController navController = Navigation.findNavController(requireView());
                            navController.navigate(R.id.fragment_detail_teacher, bundle);
                        }
                    });

                    recyclerViewTeachers.setAdapter(adapter);
                } else {
                    Toast.makeText(getContext(), "Không tải được danh sách giáo viên", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<Teacher>> call, Throwable t) {
                Toast.makeText(getContext(), "Lỗi kết nối: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

}
