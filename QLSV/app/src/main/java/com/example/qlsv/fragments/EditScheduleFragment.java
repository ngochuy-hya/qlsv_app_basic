package com.example.qlsv.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import com.example.qlsv.Entity.Teacher;
import com.example.qlsv.R;
import com.example.qlsv.Service.Apimanager;
import com.example.qlsv.Service.DTO.Request.CreateClassRequest;
import com.example.qlsv.Service.DTO.Response.EditScheduleResponse;

import java.util.*;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class EditScheduleFragment extends Fragment {

    private EditText editProgramName, editProgramDescription, editProgramDuration;
    private EditText editClassName, editStartDate;
    private Spinner spinnerTeacher;
    private TextView tvSelectedStudentCount;
    private ImageView btnBack;
    private Button btnAssignStudents, btnUpdateSchedule;
    private List<Teacher> teacherList = new ArrayList<>();
    private Integer selectedTeacherId;
    private List<Integer> selectedStudentIds = new ArrayList<>();
    private EditScheduleResponse currentSchedule;
    private int classId = -1;

    public EditScheduleFragment() {}

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_edit_schedule, container, false);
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
        btnUpdateSchedule = view.findViewById(R.id.btnUpdateSchedule);
        btnBack = view.findViewById(R.id.btnBack);

        if (getArguments() != null) {
            currentSchedule = (EditScheduleResponse) getArguments().getSerializable("editSchedule");
            classId = currentSchedule.getClassId();

            editProgramName.setText(currentSchedule.getProgramName());
            editProgramDescription.setText(currentSchedule.getProgramDescription());
            editProgramDuration.setText(currentSchedule.getProgramDuration());
            editClassName.setText(currentSchedule.getClassName());
            editStartDate.setText(currentSchedule.getStartDate());
            editStartDate.setEnabled(false); // không chỉnh ngày bắt đầu

            selectedStudentIds = new ArrayList<>(currentSchedule.getStudentIds());
            tvSelectedStudentCount.setText("Đã chọn: " + selectedStudentIds.size() + " học sinh");

            loadTeachers(currentSchedule.getTeacherId());
        }
        btnBack.setOnClickListener(v -> requireActivity().onBackPressed());
        btnAssignStudents.setOnClickListener(v -> {
            Bundle bundle = new Bundle();
            bundle.putIntegerArrayList("selectedStudentIds", new ArrayList<>(selectedStudentIds));
            bundle.putInt("classId", classId);
            Navigation.findNavController(v).navigate(R.id.fragment_select_student, bundle);
        });

        getParentFragmentManager().setFragmentResultListener("student_select_result", this, (requestKey, result) -> {
            selectedStudentIds = result.getIntegerArrayList("selectedStudentIds");
            tvSelectedStudentCount.setText("Đã chọn: " + selectedStudentIds.size() + " học sinh");
        });

        btnUpdateSchedule.setOnClickListener(v -> {
            String programName = editProgramName.getText().toString().trim();
            String programDescription = editProgramDescription.getText().toString().trim();
            String programDuration = editProgramDuration.getText().toString().trim();
            String className = editClassName.getText().toString().trim();

            if (programName.isEmpty() || className.isEmpty()) {
                Toast.makeText(requireContext(), "Vui lòng nhập đủ thông tin", Toast.LENGTH_SHORT).show();
                return;
            }

            CreateClassRequest request = new CreateClassRequest();
            request.setClassName(className);
            request.setProgramName(programName);
            request.setProgramDescription(programDescription);
            request.setProgramDuration(programDuration);
            request.setTeacherId(selectedTeacherId);
            request.setStudentIds(selectedStudentIds);

            Apimanager apimanager = new Apimanager(requireContext());

            apimanager.updateClass(classId, request, new Callback<Void>() {
                @Override
                public void onResponse(Call<Void> call, Response<Void> response) {
                    if (response.isSuccessful()) {
                        Toast.makeText(requireContext(), "Cập nhật thành công", Toast.LENGTH_SHORT).show();
                        Navigation.findNavController(view).popBackStack(); // hoặc requireActivity().onBackPressed();
                    } else {
                        Toast.makeText(requireContext(), "Lỗi cập nhật", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<Void> call, Throwable t) {
                    Toast.makeText(requireContext(), "Lỗi kết nối: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });

        });
    }

    private void loadTeachers(Integer teacherIdInClass) {
        Apimanager api = new Apimanager(requireContext());
        api.getTeachersWithoutClass(new Callback<List<Teacher>>() {
            @Override
            public void onResponse(@NonNull Call<List<Teacher>> call, @NonNull Response<List<Teacher>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    teacherList = response.body();
                    boolean found = false;
                    for (Teacher t : teacherList) {
                        if (t.getId().equals(teacherIdInClass)) {
                            found = true;
                            break;
                        }
                    }
                    if (!found && teacherIdInClass != null) {
                        teacherList.add(0, new Teacher(teacherIdInClass, currentSchedule.getTeacherName()));
                    }

                    List<String> names = new ArrayList<>();
                    for (Teacher t : teacherList) {
                        names.add(t.getFullName());
                    }

                    ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, names);
                    adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                    spinnerTeacher.setAdapter(adapter);

                    for (int i = 0; i < teacherList.size(); i++) {
                        if (teacherList.get(i).getId().equals(teacherIdInClass)) {
                            spinnerTeacher.setSelection(i);
                            selectedTeacherId = teacherList.get(i).getId();
                            break;
                        }
                    }

                    spinnerTeacher.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                        @Override
                        public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                            selectedTeacherId = teacherList.get(position).getId();
                        }

                        @Override
                        public void onNothingSelected(AdapterView<?> parent) {
                            selectedTeacherId = null;
                        }
                    });
                }
            }

            @Override
            public void onFailure(@NonNull Call<List<Teacher>> call, @NonNull Throwable t) {
                Toast.makeText(getContext(), "Không tải được danh sách giáo viên", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
