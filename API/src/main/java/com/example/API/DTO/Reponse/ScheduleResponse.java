package com.example.API.DTO.Reponse;

import java.time.LocalDate;

public class ScheduleResponse {
    private LocalDate startDate;
    private String programName;
    private String teacherName;
    private String teacherImage;
    private String teacherSpecialization;

    public ScheduleResponse(LocalDate startDate, String programName, String teacherName, String teacherImage, String teacherSpecialization) {
        this.startDate = startDate;
        this.programName = programName;
        this.teacherName = teacherName;
        this.teacherImage = teacherImage;
        this.teacherSpecialization = teacherSpecialization;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public String getProgramName() {
        return programName;
    }

    public String getTeacherName() {
        return teacherName;
    }

    public String getTeacherImage() {
        return teacherImage;
    }

    public String getTeacherSpecialization() {
        return teacherSpecialization;
    }
}
