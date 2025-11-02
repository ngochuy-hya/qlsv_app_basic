package com.example.qlsv.fragments;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.text.TextUtils;
import android.text.format.DateFormat;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.bumptech.glide.Glide;
import com.cloudinary.android.MediaManager;
import com.example.qlsv.Entity.Student;
import com.example.qlsv.R;
import com.example.qlsv.Service.Apimanager;

import java.io.IOException;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class EditStudentFragment extends Fragment {

    private EditText editFullName, editEmail, editDob, editAddress;
    private Button btnUpdate;
    private ImageView imageViewStudent;
    private TextView textSelectImage;

    private boolean isUploadingImage = false;
    private int studentId;
    private String currentImageUrl;     // Ảnh hiện tại từ server
    private String uploadedImageUrl;    // Ảnh mới nếu có
    private static final int PICK_IMAGE_REQUEST = 101;
    private Uri imageUri;

    public EditStudentFragment() {
        // Bắt buộc constructor rỗng
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_edit_student, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view,
                              @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        editFullName = view.findViewById(R.id.editFullName);
        editEmail = view.findViewById(R.id.editEmail);
        editDob = view.findViewById(R.id.editDob);
        editAddress = view.findViewById(R.id.editAddress);
        btnUpdate = view.findViewById(R.id.btnUpdate);
        imageViewStudent = view.findViewById(R.id.imageViewStudent);
        textSelectImage = view.findViewById(R.id.textSelectImage);

        initCloudinary();

        studentId = getArguments() != null ? getArguments().getInt("studentId", -1) : -1;

        if (studentId == -1) {
            Toast.makeText(getContext(), "Không tìm thấy ID sinh viên", Toast.LENGTH_SHORT).show();
            requireActivity().onBackPressed();
            return;
        }

        editDob.setOnClickListener(v -> showDatePicker());
        imageViewStudent.setOnClickListener(v -> chooseImage());
        textSelectImage.setOnClickListener(v -> chooseImage());

        btnUpdate.setOnClickListener(v -> updateStudent());

        loadStudentInfo();
    }

    private void chooseImage() {
        Intent intent = new Intent(Intent.ACTION_PICK,
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        startActivityForResult(intent, PICK_IMAGE_REQUEST);
    }

    private void showDatePicker() {
        Calendar calendar = Calendar.getInstance();
        new DatePickerDialog(requireContext(), (view, year, month, dayOfMonth) -> {
            calendar.set(year, month, dayOfMonth);
            editDob.setText(DateFormat.format("yyyy-MM-dd", calendar));
        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void loadStudentInfo() {
        Apimanager apiManager = new Apimanager(requireContext());
        apiManager.getStudentById(studentId, new Callback<Student>() {
            @Override
            public void onResponse(Call<Student> call, Response<Student> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Student student = response.body();
                    editFullName.setText(student.getFullName());
                    editEmail.setText(student.getEmail());
                    editDob.setText(student.getDob());
                    editAddress.setText(student.getAddress());
                    currentImageUrl = student.getImage(); // Lưu ảnh hiện tại

                    // Load ảnh lên ImageView (dùng Glide nếu muốn)
                    Glide.with(requireContext())
                            .load(currentImageUrl)
                            .placeholder(R.drawable.ic_launcher_background)
                            .into(imageViewStudent);
                } else {
                    Toast.makeText(getContext(), "Không tìm thấy sinh viên", Toast.LENGTH_SHORT).show();
                    requireActivity().onBackPressed();
                }
            }

            @Override
            public void onFailure(Call<Student> call, Throwable t) {
                Toast.makeText(getContext(), "Lỗi: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void updateStudent() {
        if (isUploadingImage) {
            Toast.makeText(getContext(), "Vui lòng đợi ảnh tải lên hoàn tất", Toast.LENGTH_SHORT).show();
            return;
        }

        String name = editFullName.getText().toString().trim();
        String email = editEmail.getText().toString().trim();
        String dob = editDob.getText().toString().trim();
        String address = editAddress.getText().toString().trim();

        if (TextUtils.isEmpty(name) || TextUtils.isEmpty(email) || TextUtils.isEmpty(dob) || TextUtils.isEmpty(address)) {
            Toast.makeText(getContext(), "Vui lòng điền đầy đủ thông tin", Toast.LENGTH_SHORT).show();
            return;
        }

        String finalImageUrl = uploadedImageUrl != null ? uploadedImageUrl : currentImageUrl;

        Apimanager apiManager = new Apimanager(requireContext());
        apiManager.updateStudentWithUrl(studentId, name, email, address, dob, finalImageUrl, new Callback<Student>() {
            @Override
            public void onResponse(Call<Student> call, Response<Student> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(getContext(), "Cập nhật thành công", Toast.LENGTH_SHORT).show();
                    requireActivity().onBackPressed();
                } else {
                    Toast.makeText(getContext(), "Cập nhật thất bại", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Student> call, Throwable t) {
                Toast.makeText(getContext(), "Lỗi kết nối: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }


    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_IMAGE_REQUEST && data != null && data.getData() != null) {
            imageUri = data.getData();
            try {
                Bitmap bitmap = MediaStore.Images.Media.getBitmap(requireActivity().getContentResolver(), imageUri);
                imageViewStudent.setImageBitmap(bitmap);
                uploadToCloudinary(imageUri);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    private void uploadToCloudinary(Uri uri) {
        MediaManager.get().upload(uri)
                .callback(new com.cloudinary.android.callback.UploadCallback() {
                    @Override
                    public void onStart(String requestId) {
                        isUploadingImage = true;
                        btnUpdate.setEnabled(false);
                        Toast.makeText(getContext(), "Đang tải ảnh lên...", Toast.LENGTH_SHORT).show();
                    }

                    @Override
                    public void onSuccess(String requestId, Map resultData) {
                        uploadedImageUrl = (String) resultData.get("secure_url");
                        isUploadingImage = false;
                        btnUpdate.setEnabled(true);
                        Toast.makeText(getContext(), "Tải ảnh lên thành công!", Toast.LENGTH_SHORT).show();
                    }

                    @Override
                    public void onError(String requestId, com.cloudinary.android.callback.ErrorInfo error) {
                        isUploadingImage = false;
                        btnUpdate.setEnabled(true);
                        Toast.makeText(getContext(), "Lỗi khi tải ảnh: " + error.getDescription(), Toast.LENGTH_LONG).show();
                    }


                    @Override
                    public void onProgress(String requestId, long bytes, long totalBytes) {}



                    @Override
                    public void onReschedule(String requestId, com.cloudinary.android.callback.ErrorInfo error) {}
                }).dispatch();
    }

    private void initCloudinary() {
        try {
            MediaManager.get();
        } catch (IllegalStateException e) {
            Map<String, String> config = new HashMap<>();
            config.put("cloud_name", "dn4l1otfz");
            config.put("api_key", "473799745296454");
            config.put("api_secret", "PlNyuFd5Dk0qn53vCcFdW7nqyo0");
            MediaManager.init(requireContext().getApplicationContext(), config);
        }
    }
}
