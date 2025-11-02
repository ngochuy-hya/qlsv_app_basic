package com.example.API.DTO.Reponse;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class StudentDetailResponse {
    private Integer id;
    private String studentCode;
    private String fullName;
    private String dob;
    private String address;
    private String email;
    private String image;

    private ClassInfo classInfo;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class ClassInfo {
        private int id;
        private String className;
        private String description;
        private String startDate;
        private String teacherName;// mới thêm
    }
}
