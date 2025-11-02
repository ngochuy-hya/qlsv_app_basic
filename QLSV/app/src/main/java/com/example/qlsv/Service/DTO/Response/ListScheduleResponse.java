package com.example.qlsv.Service.DTO.Response;

import java.io.Serializable;
import java.util.List;

public class ListScheduleResponse implements Serializable {
    private String programName;
    private String className;
    private String teacherName;
    private int studentCount;
    private String startDate;

    public ListScheduleResponse() {
    }

    public ListScheduleResponse(String programName, String className, String teacherName, int studentCount, String startDate) {
        this.programName = programName;
        this.className = className;
        this.teacherName = teacherName;
        this.studentCount = studentCount;
        this.startDate = startDate;
    }

    public String getProgramName() {
        return programName;
    }

    public void setProgramName(String programName) {
        this.programName = programName;
    }

    public String getClassName() {
        return className;
    }

    public void setClassName(String className) {
        this.className = className;
    }

    public String getTeacherName() {
        return teacherName;
    }

    public void setTeacherName(String teacherName) {
        this.teacherName = teacherName;
    }

    public int getStudentCount() {
        return studentCount;
    }

    public void setStudentCount(int studentCount) {
        this.studentCount = studentCount;
    }

    public String getStartDate() {
        return startDate;
    }

    public void setStartDate(String startDate) {
        this.startDate = startDate;
    }
}
