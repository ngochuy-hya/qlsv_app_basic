package com.example.qlsv.Service.DTO.Request;

import java.util.List;

public class CreateClassRequest {
    private String className;
    private String programName;
    private String programDescription;
    private String programDuration;
    private Integer teacherId;
    private List<Integer> studentIds;

    public CreateClassRequest() {}

    public CreateClassRequest(String className, String programName, String programDescription,
                              String programDuration, Integer teacherId, List<Integer> studentIds) {
        this.className = className;
        this.programName = programName;
        this.programDescription = programDescription;
        this.programDuration = programDuration;
        this.teacherId = teacherId;
        this.studentIds = studentIds;
    }

    public String getClassName() { return className; }
    public void setClassName(String className) { this.className = className; }

    public String getProgramName() { return programName; }
    public void setProgramName(String programName) { this.programName = programName; }

    public String getProgramDescription() { return programDescription; }
    public void setProgramDescription(String programDescription) { this.programDescription = programDescription; }

    public String getProgramDuration() { return programDuration; }
    public void setProgramDuration(String programDuration) { this.programDuration = programDuration; }

    public Integer getTeacherId() { return teacherId; }
    public void setTeacherId(Integer teacherId) { this.teacherId = teacherId; }

    public List<Integer> getStudentIds() { return studentIds; }
    public void setStudentIds(List<Integer> studentIds) { this.studentIds = studentIds; }
}
