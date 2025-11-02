package com.example.qlsv.Service.DTO.Response;

import com.example.qlsv.Entity.Student;
import com.example.qlsv.Entity.Teacher;
import java.util.List;

public class SearchResponse {
    private List<Teacher> teachers;
    private List<Student> students;
    private List<ListScheduleResponse> schedules;

    public List<Teacher> getTeachers() {
        return teachers;
    }

    public void setTeachers(List<Teacher> teachers) {
        this.teachers = teachers;
    }

    public List<Student> getStudents() {
        return students;
    }

    public void setStudents(List<Student> students) {
        this.students = students;
    }

    public List<ListScheduleResponse> getSchedules() {
        return schedules;
    }

    public void setSchedules(List<ListScheduleResponse> schedules) {
        this.schedules = schedules;
    }
}
