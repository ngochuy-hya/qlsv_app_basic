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

import java.util.HashMap;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AddTeacherFragment extends Fragment {

    private ImageView imageViewTeacher, btnBack;
    private TextView textSelectImage;
    private EditText editFullName, editSpecialization, editPhone, editEmail;
    private Button btnSubmit;

    private Uri imageUri;
    private String uploadedImageUrl;
    private static final int PICK_IMAGE_REQUEST = 1;

    public AddTeacherFragment() {}

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_add_teacher, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view,
                              @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        initCloudinary();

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

        btnSubmit.setOnClickListener(v -> {
            String name = editFullName.getText().toString().trim();
            String spec = editSpecialization.getText().toString().trim();
            String phone = editPhone.getText().toString().trim();
            String email = editEmail.getText().toString().trim();

            if (name.isEmpty() || spec.isEmpty() || phone.isEmpty() || email.isEmpty()) {
                Toast.makeText(getContext(), "Vui lòng điền đầy đủ thông tin", Toast.LENGTH_SHORT).show();
                return;
            }

            if (uploadedImageUrl == null) {
                Toast.makeText(getContext(), "Vui lòng chờ ảnh tải lên xong", Toast.LENGTH_SHORT).show();
                return;
            }

            Apimanager apiManager = new Apimanager(requireContext());
            apiManager.createTeacherWithUrl(name, spec, phone, email, uploadedImageUrl, new Callback<Teacher>() {
                @Override
                public void onResponse(@NonNull Call<Teacher> call, @NonNull Response<Teacher> response) {
                    if (response.isSuccessful()) {
                        Toast.makeText(getContext(), "Thêm giáo viên thành công", Toast.LENGTH_SHORT).show();
                        requireActivity().onBackPressed();
                    } else {
                        Toast.makeText(getContext(), "Thêm thất bại", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(@NonNull Call<Teacher> call, @NonNull Throwable t) {
                    Toast.makeText(getContext(), "Lỗi kết nối: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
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

        MediaManager.get().upload(uri)
                .callback(new com.cloudinary.android.callback.UploadCallback() {
                    @Override
                    public void onStart(String requestId) {
                        Toast.makeText(getContext(), "Đang tải ảnh...", Toast.LENGTH_SHORT).show();
                    }

                    @Override
                    public void onProgress(String requestId, long bytes, long totalBytes) {}

                    @Override
                    public void onSuccess(String requestId, Map resultData) {
                        uploadedImageUrl = resultData.get("secure_url").toString();
                        Toast.makeText(getContext(), "Tải ảnh thành công", Toast.LENGTH_SHORT).show();
                    }

                    @Override
                    public void onError(String requestId, ErrorInfo error) {
                        Toast.makeText(getContext(), "Lỗi tải ảnh: " + error.getDescription(), Toast.LENGTH_SHORT).show();
                    }

                    @Override
                    public void onReschedule(String requestId, ErrorInfo error) {}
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
