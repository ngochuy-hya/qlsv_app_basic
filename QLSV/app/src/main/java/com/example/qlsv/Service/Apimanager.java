package com.example.qlsv.Service;

import static com.cloudinary.AccessControlRule.AccessType.token;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.util.Log;
import android.widget.Toast;

import com.example.qlsv.Entity.AdminUser;
import com.example.qlsv.Entity.Schedule;
import com.example.qlsv.Entity.Student;
import com.example.qlsv.Entity.Teacher;
import com.example.qlsv.Entity.TrainingProgram;
import com.example.qlsv.MainActivity;
import com.example.qlsv.Service.DTO.Request.CreateClassRequest;
import com.example.qlsv.Service.DTO.Request.ForgotPasswordRequest;
import com.example.qlsv.Service.DTO.Request.LoginRequest;
import com.example.qlsv.Service.DTO.Request.ResetPasswordRequest;
import com.example.qlsv.Service.DTO.Response.EditScheduleResponse;
import com.example.qlsv.Service.DTO.Response.ListScheduleResponse;
import com.example.qlsv.Service.DTO.Response.LoginResponse;
import com.example.qlsv.Service.DTO.Response.ScheduleResponse;
import com.example.qlsv.Service.DTO.Response.SearchResponse;
import com.example.qlsv.Service.DTO.Response.StudentDetailResponse;
import com.example.qlsv.Service.DTO.Response.TeacherDetailResponse;
import com.example.qlsv.SignInActivity;
import com.example.qlsv.utils.FileUtils;
import com.example.qlsv.utils.SharedPreferencesManager;

import java.io.File;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import okhttp3.Interceptor;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Call;

public class Apimanager {

    private final ApiService apiService;
    private final SharedPreferencesManager preferencesManager;

    public Apimanager(Context context) {
        preferencesManager = new SharedPreferencesManager(context); // gán trước         // dùng token từ sharedPref

        OkHttpClient client = new OkHttpClient.Builder()
                .addInterceptor(chain -> {
                    Request original = chain.request();
                    Request.Builder requestBuilder = original.newBuilder();

                    // Chỉ thêm token nếu KHÔNG phải là request login
                    if (!original.url().encodedPath().contains("/login")) {
                        String token = preferencesManager.getToken();
                        if (token != null && !token.isEmpty()) {
                            requestBuilder.addHeader("Authorization", "Bearer " + token);
                        }
                    }

                    Request request = requestBuilder.build();
                    return chain.proceed(request);
                })
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .build();

        apiService = RetrofitClient.getInstance(client).create(ApiService.class);
    }

    // ===================== LOGIN =====================
    public void SignIn(String phone, String password, LoginCallback callback) {
        LoginRequest request = new LoginRequest();
        request.setUsername(phone);
        request.setPassword(password);
        Log.d("DEBUG_LOGIN", "Username: " + phone);
        Log.d("DEBUG_LOGIN", "Password: " + password);
        apiService.login(request).enqueue(new Callback<LoginResponse>() {
            @Override
            public void onResponse(Call<LoginResponse> call, Response<LoginResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    String token = response.body().getToken();
                    AdminUser admin = response.body().getAdmin();
                    preferencesManager.saveToken(token);
                    callback.onSuccess(token, admin);
                } else {
                    Log.e("LOGIN_FAIL", "Code: " + response.code());
                    try {
                        Log.e("LOGIN_FAIL", "Error body: " + response.errorBody().string());
                    } catch (Exception e) {
                        Log.e("LOGIN_FAIL", "Không đọc được error body");
                    }
                    callback.onFailure("Sai tài khoản hoặc mật khẩu!");
                }
            }

            @Override
            public void onFailure(Call<LoginResponse> call, Throwable t) {
                callback.onFailure("Lỗi kết nối: " + t.getMessage());
            }
        });
    }

    public interface LoginCallback {
        void onSuccess(String token, AdminUser admin);
        void onFailure(String message);
    }

    // ===================== LỊCH HỌC GẦN NHẤT =====================
    public void getNearestSchedule(final ScheduleCallback callback) {
        String token = "Bearer " + preferencesManager.getToken();
        apiService.getNearestSchedule(token).enqueue(new Callback<ScheduleResponse>() {
            @Override
            public void onResponse(Call<ScheduleResponse> call, Response<ScheduleResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onFailure("Không tìm thấy lịch học.");
                }
            }

            @Override
            public void onFailure(Call<ScheduleResponse> call, Throwable t) {
                callback.onFailure("Lỗi kết nối: " + t.getMessage());
            }
        });
    }

    public interface ScheduleCallback {
        void onSuccess(ScheduleResponse schedule);
        void onFailure(String message);
    }

    // ===================== QUÊN MẬT KHẨU =====================
    public void forgotPassword(String email, Context context, ForgotPasswordCallback callback) {
        ForgotPasswordRequest request = new ForgotPasswordRequest(email);

        apiService.forgotPassword(request).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    callback.onSuccess();
                } else {
                    callback.onFailure("Email không tồn tại hoặc không hợp lệ!");
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                callback.onFailure("Lỗi kết nối: " + t.getMessage());
            }
        });
    }

    public interface ForgotPasswordCallback {
        void onSuccess();
        void onFailure(String message);
    }

    // ===================== ĐẶT LẠI MẬT KHẨU =====================
    public void resetPassword(String email, String otp, String newPassword, Context context) {
        ResetPasswordRequest request = new ResetPasswordRequest(email, otp, newPassword);

        apiService.resetPassword(request).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(context, "Đổi mật khẩu thành công!", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(context, SignInActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    context.startActivity(intent);
                } else {
                    Toast.makeText(context, "OTP không hợp lệ hoặc đã hết hạn!", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                Toast.makeText(context, "Lỗi kết nối: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
    public void getAllTeachers(Callback<List<Teacher>> callback) {
        String token = "Bearer " + preferencesManager.getToken();
        apiService.getAllTeachers(token).enqueue(callback);
    }
    public void getAllStudents(Callback<List<Student>> callback) {
        String token = "Bearer " + preferencesManager.getToken();
        apiService.getAllStudents(token).enqueue(callback);
    }

    public void getAllSchedules(Callback<List<Schedule>> callback) {
        String token = "Bearer " + preferencesManager.getToken();
        apiService.getAllSchedules(token).enqueue(callback);
    }
    public void getAllTrainingPrograms(Callback<List<TrainingProgram>> callback) {
        String token = "Bearer " + preferencesManager.getToken();
        apiService.getAllTrainingPrograms(token).enqueue(callback);
    }
    public void createStudentWithUrl(
            String fullName, String email, String address, String dob, Integer classId,
            String imageUrl, Callback<Student> callback) {

        String token = "Bearer " + preferencesManager.getToken();

        // Gửi JSON request đơn giản
        Map<String, Object> body = new HashMap<>();
        body.put("fullName", fullName);
        body.put("email", email);
        body.put("address", address);
        body.put("dob", dob);
        body.put("classId", classId); // có thể null
        body.put("imageUrl", imageUrl); // chính là secure_url từ Cloudinary

        apiService.createStudentWithUrl(token, body).enqueue(callback);
    }
    public void getStudentById(int id, retrofit2.Callback<Student> callback) {
        Call<Student> call = apiService.getStudentById(id);
        call.enqueue(callback);
    }

    // Cập nhật sinh viên với imageUrl
    public void updateStudentWithUrl(int id, String fullName, String email, String address,
                                     String dob, String imageUrl,
                                     retrofit2.Callback<Student> callback) {
        Map<String, Object> body = new HashMap<>();
        body.put("fullName", fullName);
        body.put("email", email);
        body.put("address", address);
        body.put("dob", dob);
        body.put("imageUrl", imageUrl);

        Call<Student> call = apiService.updateStudentWithUrl(id, body);
        call.enqueue(callback);
    }

    // Xoá sinh viên
    public void deleteStudent(int id, retrofit2.Callback<Void> callback) {
        Call<Void> call = apiService.deleteStudent(id);
        call.enqueue(callback);
    }
// Teacher
// Lấy thông tin giáo viên theo ID
public void getTeacherById(int id, retrofit2.Callback<Teacher> callback) {
    Call<Teacher> call = apiService.getTeacherById(id);
    call.enqueue(callback);
}

    // Tạo giáo viên mới từ image URL (dạng Map)
    public void createTeacherWithUrl(String fullName, String specialization, String phone, String email,
                                     String imageUrl, retrofit2.Callback<Teacher> callback) {
        String token = "Bearer " + preferencesManager.getToken();

        Map<String, Object> body = new HashMap<>();
        body.put("fullName", fullName);
        body.put("specialization", specialization);
        body.put("phone", phone);
        body.put("email", email);
        body.put("image", imageUrl);// secure_url từ Cloudinary
        Log.d("DEBUG_TEACHER_BODY", "Sending body: " + body.toString());
        apiService.createTeacher(token, body).enqueue(callback);
    }

    // Cập nhật giáo viên
    public void updateTeacherWithUrl(int id, String fullName, String specialization,
                                     String phone, String email, String imageUrl,
                                     retrofit2.Callback<Teacher> callback) {
        Map<String, Object> body = new HashMap<>();
        body.put("fullName", fullName);
        body.put("specialization", specialization);
        body.put("phone", phone);
        body.put("email", email);
        body.put("image", imageUrl);

        apiService.updateTeacher(id, body).enqueue(callback);
    }

    // Xoá giáo viên
    public void deleteTeacher(int id, retrofit2.Callback<Void> callback) {
        Call<Void> call = apiService.deleteTeacher(id);
        call.enqueue(callback);
    }
    public void getTeacherDetail(int id, Callback<TeacherDetailResponse> callback) {
        apiService.getTeacherDetail(id).enqueue(callback);
    }
    public void getStudentDetail(int id, Callback<StudentDetailResponse> callback)
    {
        apiService.getStudentDetail(id).enqueue(callback);
    }
    public void search(String keyword, String type, Callback<SearchResponse> callback) {
        apiService.search(keyword, type).enqueue(callback);
    }
    public void getAllScheduleDetails(Callback<List<ListScheduleResponse>> callback) {
        String token = "Bearer " + preferencesManager.getToken();
        apiService.getAllScheduleDetails(token).enqueue(callback);
    }
    public void getAllEditScheduleDetail(Callback<List<EditScheduleResponse>> callback) {
        apiService.getAllEditScheduleDetails().enqueue(callback);
    }
    public void getUnassignedStudents(Callback<List<Student>> callback) {
        String token = "Bearer " + preferencesManager.getToken();
        apiService.getUnassignedStudents(token).enqueue(callback);
    }
    public void createClassWithFullDetails(
            String programName, String programDescription, String programDuration,
            String className, Integer teacherId,
            List<Integer> studentIds,
            String startDate,
            Callback<Void> callback
    ) {
        Map<String, Object> body = new HashMap<>();
        body.put("programName", programName);
        body.put("programDescription", programDescription);
        body.put("programDuration", programDuration);
        body.put("className", className);
        body.put("teacherId", teacherId);
        body.put("studentIds", studentIds);
        body.put("startDate", startDate);

        apiService.createClassWithFullDetails(body).enqueue(callback);
    }
    public void getTeachersWithoutClass(Callback<List<Teacher>> callback) {
        apiService.getTeachersWithoutClass().enqueue(callback);
    }
    public void updateClass(int id, CreateClassRequest request, Callback<Void> callback) {
        apiService.updateClass(id, request).enqueue(callback);
    }
    public void deleteClass(int id, Callback<Void> callback) {
        apiService.deleteClass(id).enqueue(callback);
    }
    public void getStudentsInClass(int classId, Callback<List<Student>> callback) {
        apiService.getStudentsInClass(classId).enqueue(callback);
    }
}
