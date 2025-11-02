package com.example.qlsv.Service.DTO.Response;

import java.io.Serializable;
import java.util.List;

public class EditScheduleResponse implements Serializable {

    private Integer classId;
    private String programName;
    private String programDescription;
    private String programDuration;
    private String className;
    private String startDate;
    private Integer teacherId;
    private String teacherName;
    private List<Integer> studentIds;

    public EditScheduleResponse() {
    }

    public EditScheduleResponse(Integer classId, String programName, String programDescription,
                                String programDuration, String className, String startDate,
                                Integer teacherId, String teacherName, List<Integer> studentIds) {
        this.classId = classId;
        this.programName = programName;
        this.programDescription = programDescription;
        this.programDuration = programDuration;
        this.className = className;
        this.startDate = startDate;
        this.teacherId = teacherId;
        this.teacherName = teacherName;
        this.studentIds = studentIds;
    }

    public Integer getClassId() {
        return classId;
    }

    public String getProgramName() {
        return programName;
    }

    public String getProgramDescription() {
        return programDescription;
    }

    public String getProgramDuration() {
        return programDuration;
    }

    public String getClassName() {
        return className;
    }

    public String getStartDate() {
        return startDate;
    }

    public Integer getTeacherId() {
        return teacherId;
    }

    public String getTeacherName() {
        return teacherName;
    }

    public List<Integer> getStudentIds() {
        return studentIds;
    }
}
