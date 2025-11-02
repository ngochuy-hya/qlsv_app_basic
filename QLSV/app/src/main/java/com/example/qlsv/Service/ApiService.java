package com.example.qlsv.Service;

import com.example.qlsv.Entity.AdminUser;
import com.example.qlsv.Entity.Schedule;
import com.example.qlsv.Entity.Student;
import com.example.qlsv.Entity.Teacher;
import com.example.qlsv.Entity.TrainingProgram;
import com.example.qlsv.Service.DTO.Request.ChangePasswordRequest;
import com.example.qlsv.Service.DTO.Request.CreateClassRequest;
import com.example.qlsv.Service.DTO.Request.ForgotPasswordRequest;
import com.example.qlsv.Service.DTO.Request.LoginRequest;
import com.example.qlsv.Service.DTO.Request.ResetPasswordRequest;
import com.example.qlsv.Service.DTO.Response.EditScheduleResponse;
import com.example.qlsv.Service.DTO.Response.ListScheduleResponse;
import com.example.qlsv.Service.DTO.Response.LoginResponse;
import com.example.qlsv.Service.DTO.Response.MessageReponse;
import com.example.qlsv.Service.DTO.Response.ScheduleResponse;
import com.example.qlsv.Service.DTO.Response.SearchResponse;
import com.example.qlsv.Service.DTO.Response.StudentDetailResponse;
import com.example.qlsv.Service.DTO.Response.TeacherDetailResponse;

import java.util.List;
import java.util.Map;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface ApiService {

    // ===== Bảo mật =====
    @POST("auth/login")
    Call<LoginResponse> login(@Body LoginRequest request);

    @POST("auth/forgot-password")
    Call<Void> forgotPassword(@Body ForgotPasswordRequest request);

    @POST("auth/reset-password")
    Call<Void> resetPassword(@Body ResetPasswordRequest request);

    // ===== Homepage =====
    @GET("schedules/nearest")
    Call<ScheduleResponse> getNearestSchedule(@Header("Authorization") String token);

    // ===== Students =====
    @GET("students")
    Call<List<Student>> getAllStudents(@Header("Authorization") String token);

    @GET("students/{id}")
    Call<Student> getStudentById(@Path("id") int id);

    @POST("students/create-by-url")
    Call<Student> createStudentWithUrl(@Header("Authorization") String token, @Body Map<String, Object> body);

    @PUT("students/{id}/update-by-url")
    Call<Student> updateStudentWithUrl(@Path("id") int id, @Body Map<String, Object> body);

    @DELETE("students/{id}")
    Call<Void> deleteStudent(@Path("id") int id);

    @GET("students/unassigned")
    Call<List<Student>> getUnassignedStudents(@Header("Authorization") String token);

    @GET("students/class/{id}")
    Call<List<Student>> getStudentsByClassId(@Path("id") int classId);

    // ===== Teachers =====
    @GET("teachers")
    Call<List<Teacher>> getAllTeachers(@Header("Authorization") String token);

    @GET("teachers/{id}")
    Call<Teacher> getTeacherById(@Path("id") int id);

    @POST("teachers/create-by-url")
    Call<Teacher> createTeacher(@Header("Authorization") String token, @Body Map<String, Object> body);

    @PUT("teachers/{id}/update-by-url")
    Call<Teacher> updateTeacher(@Path("id") int id, @Body Map<String, Object> body);

    @DELETE("teachers/{id}")
    Call<Void> deleteTeacher(@Path("id") int id);

    @GET("teachers/without-class")
    Call<List<Teacher>> getTeachersWithoutClass();

    // ===== Schedule, Class, Training Program =====
    @GET("schedules")
    Call<List<Schedule>> getAllSchedules(@Header("Authorization") String token);

    @GET("schedules/details")
    Call<List<ListScheduleResponse>> getAllScheduleDetails(@Header("Authorization") String token);

    @GET("training-programs")
    Call<List<TrainingProgram>> getAllTrainingPrograms(@Header("Authorization") String token);

    @POST("classes/create-full")
    Call<Void> createClassWithFullDetails(@Body Map<String, Object> body);

    // Cập nhật lớp
    @PUT("classes/{id}")
    Call<Void> updateClass(@Path("id") int id, @Body CreateClassRequest request);

    // Xóa lớp
    @DELETE("classes/full/{id}")
    Call<Void> deleteClass(@Path("id") int id);

    // Lấy danh sách sinh viên của lớp
    @GET("students/{id}/students")
    Call<List<Student>> getStudentsByClass(@Path("id") int id);

    @GET("classes/details")
    Call<List<EditScheduleResponse>> getAllEditScheduleDetails();

    // ===== Chi tiết =====
    @GET("teachers/{id}/detail")
    Call<TeacherDetailResponse> getTeacherDetail(@Path("id") int teacherId);

    @GET("students/{id}/detail")
    Call<StudentDetailResponse> getStudentDetail(@Path("id") int id);

    // ===== Search =====
    @GET("search")
    Call<SearchResponse> search(@Query("keyword") String keyword, @Query("type") String type);

    @GET("students/class/{classId}")
    Call<List<Student>> getStudentsInClass(@Path("classId") int classId);

    @GET("admin-users/{id}")
    Call<AdminUser> getAdminUserById(@Path("id") int id);

    @PUT("admin-users/{id}")
    Call<AdminUser> updateAdminUser(@Path("id") int id, @Body AdminUser adminUser, @Header("Authorization") String token);

    @POST("admin-users/{id}/change-password")
    Call<MessageReponse> changePassword(@Path("id") int id, @Body ChangePasswordRequest request, @Header("Authorization") String token);
}
