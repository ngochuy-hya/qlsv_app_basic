package com.example.qlsv.fragments;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentResultListener;
import androidx.navigation.Navigation;

import com.example.qlsv.Entity.Teacher;
import com.example.qlsv.R;
import com.example.qlsv.Service.Apimanager;

import java.util.*;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AddScheduleFragment extends Fragment {

    private EditText editProgramName, editProgramDescription, editProgramDuration;
    private EditText editClassName, editStartDate;
    private Spinner spinnerTeacher;
    private TextView tvSelectedStudentCount;
    private Button btnAssignStudents, btnAddSchedule;
    private ImageView btnBack;

    private List<Teacher> teacherList = new ArrayList<>();
    private Integer selectedTeacherId = null;
    private List<Integer> selectedStudentIds = new ArrayList<>();

    public AddScheduleFragment() {
        // Required empty public constructor
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_add_schedule, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        editProgramName = view.findViewById(R.id.editProgramName);
        editProgramDescription = view.findViewById(R.id.editProgramDescription);
        editProgramDuration = view.findViewById(R.id.editProgramDuration);
        editClassName = view.findViewById(R.id.editClassName);
        editStartDate = view.findViewById(R.id.editStartDate);
        spinnerTeacher = view.findViewById(R.id.spinnerTeacher);
        tvSelectedStudentCount = view.findViewById(R.id.tvSelectedStudentCount);
        btnAssignStudents = view.findViewById(R.id.btnAssignStudents);
        btnAddSchedule = view.findViewById(R.id.btnAddSchedule);
        btnBack = view.findViewById(R.id.btnBack);

        Apimanager api = new Apimanager(requireContext());

        // Back
        btnBack.setOnClickListener(v -> requireActivity().onBackPressed());

        // Chọn ngày
        editStartDate.setOnClickListener(v -> {
            Calendar calendar = Calendar.getInstance();
            new DatePickerDialog(requireContext(), (view1, year, month, dayOfMonth) -> {
                String dateStr = String.format(Locale.getDefault(), "%04d-%02d-%02d", year, month + 1, dayOfMonth);
                editStartDate.setText(dateStr);
            }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show();
        });

        // Load giáo viên chưa có lớp
        api.getTeachersWithoutClass(new Callback<List<Teacher>>() {
            @Override
            public void onResponse(Call<List<Teacher>> call, Response<List<Teacher>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    teacherList = response.body();
                    List<String> names = new ArrayList<>();
                    names.add("Không chọn");
                    for (Teacher t : teacherList) {
                        names.add(t.getFullName());
                    }
                    ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, names);
                    adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                    spinnerTeacher.setAdapter(adapter);

                    spinnerTeacher.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                        @Override
                        public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                            if (position == 0) {
                                selectedTeacherId = null;
                            } else {
                                selectedTeacherId = teacherList.get(position - 1).getId();
                            }
                        }

                        @Override
                        public void onNothingSelected(AdapterView<?> parent) {
                            selectedTeacherId = null;
                        }
                    });
                }
            }

            @Override
            public void onFailure(Call<List<Teacher>> call, Throwable t) {
                Toast.makeText(requireContext(), "Không tải được giáo viên", Toast.LENGTH_SHORT).show();
            }
        });

        // Chọn học sinh
        btnAssignStudents.setOnClickListener(v -> {
            Navigation.findNavController(v).navigate(R.id.fragment_select_student);
        });

        // Nhận kết quả học sinh đã chọn
        getParentFragmentManager().setFragmentResultListener("student_select_result", this, new FragmentResultListener() {
            @Override
            public void onFragmentResult(@NonNull String requestKey, @NonNull Bundle result) {
                selectedStudentIds = result.getIntegerArrayList("selectedStudentIds");
                tvSelectedStudentCount.setText("Đã chọn: " + selectedStudentIds.size() + " học sinh");
            }
        });

        // Gửi API tạo lớp học + chương trình
        btnAddSchedule.setOnClickListener(v -> {
            String programName = editProgramName.getText().toString().trim();
            String programDesc = editProgramDescription.getText().toString().trim();
            String programDuration = editProgramDuration.getText().toString().trim();
            String className = editClassName.getText().toString().trim();
            String startDate = editStartDate.getText().toString().trim();

            if (programName.isEmpty() || className.isEmpty() || startDate.isEmpty()) {
                Toast.makeText(requireContext(), "Vui lòng nhập đầy đủ thông tin", Toast.LENGTH_SHORT).show();
                return;
            }

            api.createClassWithFullDetails(
                    programName, programDesc, programDuration,
                    className, selectedTeacherId,
                    selectedStudentIds, startDate,
                    new Callback<Void>() {
                        @Override
                        public void onResponse(Call<Void> call, Response<Void> response) {
                            if (response.isSuccessful()) {
                                Toast.makeText(requireContext(), "Tạo lớp thành công", Toast.LENGTH_SHORT).show();
                                requireActivity().onBackPressed();
                            } else {
                                Toast.makeText(requireContext(), "Tạo lớp thất bại", Toast.LENGTH_SHORT).show();
                            }
                        }

                        @Override
                        public void onFailure(Call<Void> call, Throwable t) {
                            Toast.makeText(requireContext(), "Lỗi: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    }
            );
        });
    }
}
