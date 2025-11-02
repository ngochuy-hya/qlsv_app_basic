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
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.qlsv.R;
import com.example.qlsv.SearchBarView;
import com.example.qlsv.Service.Apimanager;
import com.example.qlsv.Service.DTO.Response.EditScheduleResponse;
import com.example.qlsv.adapters.ListScheduleAdapter;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ScheduleFragment extends Fragment {

    private RecyclerView recyclerView;
    private ListScheduleAdapter adapter;
    private FloatingActionButton fab;
    private ImageView btnBack;

    public ScheduleFragment() {}

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_schedule, container, false);
        recyclerView = view.findViewById(R.id.recyclerViewSchedules);
        fab = view.findViewById(R.id.fabAdd);

        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        btnBack = view.findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> requireActivity().onBackPressed());
        SearchBarView searchView = view.findViewById(R.id.searchBar);
        EditText searchEditText = searchView.findViewById(R.id.edtSearch);
        searchEditText.setFocusable(false);
        searchEditText.setOnClickListener(v -> {
            Navigation.findNavController(v).navigate(R.id.fragment_search);
        });

        fab.setOnClickListener(v -> {
            Navigation.findNavController(v).navigate(R.id.fragment_add_schedule);
        });

        loadSchedules(); // gọi khi đã gán giao diện xong
        return view;
    }

    private void loadSchedules() {
        Apimanager apimanager = new Apimanager(requireContext());
        apimanager.getAllEditScheduleDetail(new Callback<List<EditScheduleResponse>>() {
            @Override
            public void onResponse(Call<List<EditScheduleResponse>> call, Response<List<EditScheduleResponse>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<EditScheduleResponse> data = response.body();
                    adapter = new ListScheduleAdapter(getContext(), data);

                    adapter.setOnMenuClickListener(new ListScheduleAdapter.OnMenuClickListener() {
                        @Override
                        public void onEditClick(EditScheduleResponse item) {
                            Bundle bundle = new Bundle();
                            bundle.putSerializable("editSchedule", item);
                            Navigation.findNavController(requireView()).navigate(R.id.fragment_edit_schedule, bundle);
                        }

                        @Override
                        public void onDeleteClick(EditScheduleResponse item) {
                            apimanager.deleteClass(item.getClassId(), new Callback<Void>() {
                                @Override
                                public void onResponse(Call<Void> call, Response<Void> response) {
                                    if (response.isSuccessful()) {
                                        Toast.makeText(getContext(), "Xoá thành công", Toast.LENGTH_SHORT).show();
                                        loadSchedules(); // refresh
                                    } else {
                                        Toast.makeText(getContext(), "Xoá thất bại", Toast.LENGTH_SHORT).show();
                                    }
                                }

                                @Override
                                public void onFailure(Call<Void> call, Throwable t) {
                                    Toast.makeText(getContext(), "Lỗi: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                                }
                            });
                        }
                    });

                    recyclerView.setAdapter(adapter);
                }
            }

            @Override
            public void onFailure(Call<List<EditScheduleResponse>> call, Throwable t) {
                Log.e("API_ERROR", "Lỗi khi tải lịch học: " + t.getMessage());
            }
        });
    }
}
