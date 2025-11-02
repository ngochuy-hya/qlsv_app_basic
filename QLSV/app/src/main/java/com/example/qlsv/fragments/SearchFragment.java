package com.example.qlsv.fragments;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.qlsv.Entity.Student;
import com.example.qlsv.Entity.Teacher;
import com.example.qlsv.R;
import com.example.qlsv.Service.Apimanager;
import com.example.qlsv.Service.DTO.Response.ListScheduleResponse;
import com.example.qlsv.Service.DTO.Response.SearchResponse;
import com.example.qlsv.adapters.SearchResultAdapter;
import com.example.qlsv.utils.SearchResultItem;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SearchFragment extends Fragment {

    private EditText edtSearch;
    private ImageView btnBack;
    private RecyclerView recyclerView;
    private LinearLayout layoutLastSearch;
    private TextView txtClearAll;

    private Apimanager apimanager;
    private SearchResultAdapter adapter;
    private List<SearchResultItem> resultList = new ArrayList<>();

    public SearchFragment() {}

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_search, container, false);

        edtSearch = view.findViewById(R.id.edtSearch);
        btnBack = view.findViewById(R.id.btnBack);
        recyclerView = view.findViewById(R.id.recyclerRecentlyViewed);
        layoutLastSearch = view.findViewById(R.id.item_last_search);
        txtClearAll = view.findViewById(R.id.txtClearAll);
        apimanager = new Apimanager(requireContext());

        adapter = new SearchResultAdapter(requireContext(), resultList, new SearchResultAdapter.OnClickListener() {
            @Override
            public void onClickTeacher(Teacher teacher) {

                saveToLastSearch(teacher.getFullName());
                Bundle bundle = new Bundle();
                bundle.putInt("teacherId", teacher.getId());
                Navigation.findNavController(requireView()).navigate(R.id.fragment_detail_teacher, bundle);
            }

            @Override
            public void onClickStudent(Student student) {
                saveToLastSearch(student.getFullName());
                Bundle bundle = new Bundle();
                bundle.putInt("student_id", student.getId());
                Navigation.findNavController(requireView()).navigate(R.id.fragment_detail_student, bundle);
            }

            @Override
            public void onClickSchedule(ListScheduleResponse scheduleResponse) {
                saveToLastSearch(scheduleResponse.getProgramName()); // lưu từ khoá tìm kiếm
            }
        });

        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        recyclerView.setAdapter(adapter);

        btnBack.setOnClickListener(v -> requireActivity().onBackPressed());

        txtClearAll.setOnClickListener(v -> {
            clearAllLastSearch();
            loadLastSearch();
        });

        edtSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void afterTextChanged(Editable s) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (!TextUtils.isEmpty(s)) {
                    search(s.toString());
                } else {
                    resultList.clear();
                    adapter.notifyDataSetChanged();
                }
            }
        });

        loadLastSearch();

        return view;
    }

    private void search(String keyword) {
        apimanager.search(keyword, "all", new Callback<SearchResponse>() {
            @Override
            public void onResponse(Call<SearchResponse> call, Response<SearchResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<Teacher> teachers = response.body().getTeachers();
                    List<Student> students = response.body().getStudents();
                    List<ListScheduleResponse> schedules = response.body().getSchedules(); // thêm dòng này

                    resultList.clear();

                    for (Teacher t : teachers) {
                        resultList.add(new SearchResultItem(t));
                    }
                    for (Student s : students) {
                        resultList.add(new SearchResultItem(s));
                    }
                    for (ListScheduleResponse sc : schedules) {
                        resultList.add(new SearchResultItem(sc)); // constructor cho schedule
                    }

                    adapter.notifyDataSetChanged();
                    loadLastSearch();
                } else {
                    Toast.makeText(getContext(), "Không tìm thấy kết quả.", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<SearchResponse> call, Throwable t) {
                Toast.makeText(getContext(), "Lỗi kết nối: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void saveToLastSearch(String keyword) {
        SharedPreferences prefs = requireContext().getSharedPreferences("search_prefs", Context.MODE_PRIVATE);
        Set<String> history = new LinkedHashSet<>(prefs.getStringSet("last_search", new LinkedHashSet<>()));
        history.remove(keyword);
        history.add(keyword);
        prefs.edit().putStringSet("last_search", history).apply();
    }

    private void loadLastSearch() {
        SharedPreferences prefs = requireContext().getSharedPreferences("search_prefs", Context.MODE_PRIVATE);
        Set<String> history = prefs.getStringSet("last_search", new LinkedHashSet<>());

        layoutLastSearch.removeAllViews();

        for (String keyword : history) {
            View item = LayoutInflater.from(getContext()).inflate(R.layout.item_last_search, layoutLastSearch, false);
            TextView txtSearchTerm = item.findViewById(R.id.txtSearchTerm);
            ImageView btnDelete = item.findViewById(R.id.btnDelete);

            txtSearchTerm.setText(keyword);
            txtSearchTerm.setOnClickListener(v -> {
                edtSearch.setText(keyword);
                search(keyword);
            });

            btnDelete.setOnClickListener(v -> {
                deleteFromLastSearch(keyword);
                loadLastSearch();
            });

            layoutLastSearch.addView(item);
        }
    }

    private void deleteFromLastSearch(String keyword) {
        SharedPreferences prefs = requireContext().getSharedPreferences("search_prefs", Context.MODE_PRIVATE);
        Set<String> history = new LinkedHashSet<>(prefs.getStringSet("last_search", new LinkedHashSet<>()));
        history.remove(keyword);
        prefs.edit().putStringSet("last_search", history).apply();
    }

    private void clearAllLastSearch() {
        SharedPreferences prefs = requireContext().getSharedPreferences("search_prefs", Context.MODE_PRIVATE);
        prefs.edit().remove("last_search").apply();
    }
}
