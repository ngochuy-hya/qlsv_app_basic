package com.example.qlsv.utils;

import com.example.qlsv.Entity.Student;
import com.example.qlsv.Entity.Teacher;
import com.example.qlsv.Service.DTO.Response.ListScheduleResponse;

public class SearchResultItem {
    public static final int TYPE_TEACHER = 0;
    public static final int TYPE_STUDENT = 1;
    public static final int TYPE_SCHEDULE = 2;

    private int type;
    private Teacher teacher;
    private Student student;
    private ListScheduleResponse schedule;

    public SearchResultItem(Teacher teacher) {
        this.type = TYPE_TEACHER;
        this.teacher = teacher;
    }

    public SearchResultItem(Student student) {
        this.type = TYPE_STUDENT;
        this.student = student;
    }

    public SearchResultItem(ListScheduleResponse schedule) {
        this.type = TYPE_SCHEDULE;
        this.schedule = schedule;
    }

    public int getType() { return type; }
    public Teacher getTeacher() { return teacher; }
    public Student getStudent() { return student; }
    public ListScheduleResponse getSchedule() { return schedule; }
}
