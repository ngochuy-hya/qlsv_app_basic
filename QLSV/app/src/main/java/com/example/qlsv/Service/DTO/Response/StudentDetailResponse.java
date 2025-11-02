package com.example.qlsv.Service.DTO.Response;
public class StudentDetailResponse {
    public Integer id;
    public String studentCode;
    public String fullName;
    public String dob;
    public String address;
    public String email;
    public String image;
    public ClassInfo classInfo;

    public static class ClassInfo {
        public int id;
        public String className;
        public String description;
        public String startDate;
        public String teacherName;
    }
}
