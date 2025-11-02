package com.example.qlsv.fragments;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.*;
import android.widget.*;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.bumptech.glide.Glide;
import com.cloudinary.android.MediaManager;
import com.cloudinary.android.callback.ErrorInfo;
import com.example.qlsv.Entity.Teacher;
import com.example.qlsv.R;
import com.example.qlsv.Service.Apimanager;
import com.example.qlsv.utils.FileUtils;

import java.io.File;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class EditTeacherFragment extends Fragment {

    private ImageView imageViewTeacher, btnBack;
    private TextView textSelectImage;
    private EditText editFullName, editSpecialization, editPhone, editEmail;
    private Button btnSubmit;
    private boolean isUploadingImage = false;
    private Uri imageUri;
    private String uploadedImageUrl;
    private static final int PICK_IMAGE_REQUEST = 1;
    private int teacherId = -1;

    public EditTeacherFragment() {}

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_add_teacher, container, false); // dùng lại layout thêm giáo viên
    }

    @Override
    public void onViewCreated(@NonNull View view,
                              @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        imageViewTeacher = view.findViewById(R.id.imageViewTeacher);
        textSelectImage = view.findViewById(R.id.textSelectImage);
        editFullName = view.findViewById(R.id.editFullName);
        editSpecialization = view.findViewById(R.id.editSpecialization);
        editPhone = view.findViewById(R.id.editPhone);
        editEmail = view.findViewById(R.id.editEmail);
        btnSubmit = view.findViewById(R.id.btnSubmit);
        btnBack = view.findViewById(R.id.btnBack);

        btnBack.setOnClickListener(v -> requireActivity().onBackPressed());

        imageViewTeacher.setOnClickListener(v -> chooseImage());
        textSelectImage.setOnClickListener(v -> chooseImage());

        // Lấy ID từ Bundle
        if (getArguments() != null) {
            teacherId = getArguments().getInt("teacherId", -1);
            if (teacherId != -1) {
                loadTeacherInfo(teacherId);
            }
        }

        btnSubmit.setText("Update Teacher");
        btnSubmit.setOnClickListener(v -> updateTeacher());
    }

    private void loadTeacherInfo(int id) {
        Apimanager apiManager = new Apimanager(requireContext());
        apiManager.getTeacherById(id, new Callback<Teacher>() {
            @Override
            public void onResponse(@NonNull Call<Teacher> call, @NonNull Response<Teacher> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Teacher teacher = response.body();
                    editFullName.setText(teacher.getFullName());
                    editSpecialization.setText(teacher.getSpecialization());
                    editPhone.setText(teacher.getPhone());
                    editEmail.setText(teacher.getEmail());
                    uploadedImageUrl = teacher.getImage();

                    Glide.with(requireContext())
                            .load(uploadedImageUrl)
                            .placeholder(R.drawable.ic_launcher_background)
                            .into(imageViewTeacher);
                }
            }

            @Override
            public void onFailure(@NonNull Call<Teacher> call, @NonNull Throwable t) {
                Toast.makeText(getContext(), "Load failed: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void updateTeacher() {
        if (isUploadingImage) {
            Toast.makeText(getContext(), "Vui lòng đợi ảnh tải lên hoàn tất", Toast.LENGTH_SHORT).show();
            return;
        }

        String name = editFullName.getText().toString().trim();
        String spec = editSpecialization.getText().toString().trim();
        String phone = editPhone.getText().toString().trim();
        String email = editEmail.getText().toString().trim();

        if (name.isEmpty() || spec.isEmpty() || phone.isEmpty() || email.isEmpty()) {
            Toast.makeText(getContext(), "Vui lòng điền đầy đủ thông tin", Toast.LENGTH_SHORT).show();
            return;
        }

        Apimanager apiManager = new Apimanager(requireContext());
        apiManager.updateTeacherWithUrl(teacherId, name, spec, phone, email, uploadedImageUrl, new Callback<Teacher>() {
            @Override
            public void onResponse(@NonNull Call<Teacher> call, @NonNull Response<Teacher> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(getContext(), "Cập nhật thành công", Toast.LENGTH_SHORT).show();
                    requireActivity().onBackPressed();
                } else {
                    Toast.makeText(getContext(), "Cập nhật thất bại", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<Teacher> call, @NonNull Throwable t) {
                Toast.makeText(getContext(), "Lỗi kết nối: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }


    private void chooseImage() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        startActivityForResult(intent, PICK_IMAGE_REQUEST);
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == PICK_IMAGE_REQUEST && resultCode == Activity.RESULT_OK && data != null) {
            imageUri = data.getData();
            Glide.with(this).load(imageUri).into(imageViewTeacher);
            uploadImageToCloudinary(imageUri);
        }
    }

    private void uploadImageToCloudinary(Uri uri) {
        if (uri == null) return;

        String filePath = FileUtils.getPathFromUri(requireContext(), uri);
        if (filePath == null) return;

        File file = new File(filePath);

        isUploadingImage = true;
        btnSubmit.setEnabled(false); // Tạm thời vô hiệu hóa

        MediaManager.get().upload(filePath)
                .callback(new com.cloudinary.android.callback.UploadCallback() {
                    @Override
                    public void onStart(String requestId) {
                        Toast.makeText(getContext(), "Đang tải ảnh lên...", Toast.LENGTH_SHORT).show();
                    }

                    @Override
                    public void onProgress(String requestId, long bytes, long totalBytes) {}

                    @Override
                    public void onSuccess(String requestId, Map resultData) {
                        uploadedImageUrl = resultData.get("secure_url").toString();
                        isUploadingImage = false;
                        btnSubmit.setEnabled(true); // Cho phép cập nhật lại
                        Toast.makeText(getContext(), "Tải ảnh thành công", Toast.LENGTH_SHORT).show();
                    }

                    @Override
                    public void onError(String requestId, ErrorInfo error) {
                        isUploadingImage = false;
                        btnSubmit.setEnabled(true);
                        Toast.makeText(getContext(), "Lỗi tải ảnh: " + error.getDescription(), Toast.LENGTH_SHORT).show();
                    }

                    @Override
                    public void onReschedule(String requestId, ErrorInfo error) {}
                }).dispatch();
    }

}
