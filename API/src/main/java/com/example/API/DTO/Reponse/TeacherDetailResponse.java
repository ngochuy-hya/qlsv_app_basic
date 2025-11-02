package com.example.API.DTO.Reponse;

import lombok.Data;

import java.util.List;

@Data
public class TeacherDetailResponse {
    private Integer id;
    private String fullName;
    private String specialization;
    private String phone;
    private String email;
    private String image;
    private List<ClassInfo> classes;

    @Data
    public static class ClassInfo {
        private Integer id;
        private String name;
        private TrainingProgramInfo trainingProgram;
        private List<ScheduleInfo> schedules;
    }

    @Data
    public static class TrainingProgramInfo {
        private Integer id;
        private String name;
    }

    @Data
    public static class ScheduleInfo {
        private Integer id;
        private String startDate;
        private String lessonPlan;
    }
}
