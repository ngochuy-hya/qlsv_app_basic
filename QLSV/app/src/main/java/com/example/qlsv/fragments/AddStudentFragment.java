package com.example.qlsv.fragments;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.text.format.DateFormat;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.cloudinary.android.MediaManager;
import com.example.qlsv.Entity.Student;
import com.example.qlsv.R;
import com.example.qlsv.Service.Apimanager;

import java.io.IOException;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Response;

public class AddStudentFragment extends Fragment {

    private ImageView imageViewStudent;
    private TextView textSelectImage;
    private EditText editFullName, editEmail, editDob, editAddress;
    private Button btnSubmit;

    private Uri imageUri;
    private String uploadedImageUrl;

    private static final int PICK_IMAGE_REQUEST = 1;

    public AddStudentFragment() {
        // Required empty constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_add_student, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        initCloudinary();
        ImageView btnBack = view.findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> requireActivity().onBackPressed());
        imageViewStudent = view.findViewById(R.id.imageViewStudent);
        textSelectImage = view.findViewById(R.id.textSelectImage);
        editFullName = view.findViewById(R.id.editFullName);
        editEmail = view.findViewById(R.id.editEmail);
        editDob = view.findViewById(R.id.editDob);
        editAddress = view.findViewById(R.id.editAddress);
        btnSubmit = view.findViewById(R.id.btnSubmit);
        imageViewStudent.setOnClickListener(v -> chooseImage());
        textSelectImage.setOnClickListener(v -> chooseImage());

        editDob.setOnClickListener(v -> showDatePicker());

        btnSubmit.setOnClickListener(v -> submitForm());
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
                        Toast.makeText(getContext(), "Đang tải ảnh lên...", Toast.LENGTH_SHORT).show();
                    }

                    @Override
                    public void onProgress(String requestId, long bytes, long totalBytes) {}

                    @Override
                    public void onSuccess(String requestId, Map resultData) {
                        uploadedImageUrl = (String) resultData.get("secure_url");
                        Toast.makeText(getContext(), "Tải ảnh lên thành công!", Toast.LENGTH_SHORT).show();
                    }

                    @Override
                    public void onError(String requestId, com.cloudinary.android.callback.ErrorInfo error) {
                        Toast.makeText(getContext(), "Lỗi khi tải ảnh lên: " + error.getDescription(), Toast.LENGTH_LONG).show();
                    }

                    @Override
                    public void onReschedule(String requestId, com.cloudinary.android.callback.ErrorInfo error) {}
                }).dispatch();
    }

    private void submitForm() {
        String name = editFullName.getText().toString().trim();
        String email = editEmail.getText().toString().trim();
        String dob = editDob.getText().toString().trim();
        String address = editAddress.getText().toString().trim();

        if (name.isEmpty() || email.isEmpty() || dob.isEmpty() || address.isEmpty() || uploadedImageUrl == null) {
            Toast.makeText(getContext(), "Vui lòng điền đầy đủ thông tin và tải ảnh!", Toast.LENGTH_SHORT).show();
            return;
        }

        Apimanager apimanager = new Apimanager(requireContext());
        apimanager.createStudentWithUrl(
                name,
                email,
                address,
                dob,
                null, // classId nếu có
                uploadedImageUrl,
                new retrofit2.Callback<Student>() {
                    @Override
                    public void onResponse(Call<Student> call, Response<Student> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            Toast.makeText(getContext(), "Đã thêm sinh viên thành công!", Toast.LENGTH_SHORT).show();
                            requireActivity().onBackPressed();
                        } else {
                            Toast.makeText(getContext(), "Thêm sinh viên thất bại!", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<Student> call, Throwable t) {
                        Toast.makeText(getContext(), "Lỗi kết nối: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                }
        );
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
