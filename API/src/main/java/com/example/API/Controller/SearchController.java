package com.example.API.Controller;

import com.example.API.DTO.Reponse.ListScheduleResponse;
import com.example.API.Entity.Schedule;
import com.example.API.Entity.Student;
import com.example.API.Entity.Teacher;
import com.example.API.Service.ScheduleService;
import com.example.API.Service.StudentService;
import com.example.API.Service.TeacherService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/search")
public class SearchController {

    private final TeacherService teacherService;
    private final StudentService studentService;
    private final ScheduleService scheduleService;

    public SearchController(TeacherService teacherService, StudentService studentService, ScheduleService scheduleService) {
        this.teacherService = teacherService;
        this.studentService = studentService;
        this.scheduleService = scheduleService;
    }

    @GetMapping
    public ResponseEntity<?> search(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "all") String type) {

        Map<String, Object> result = new HashMap<>();

        if (type.equals("all") || type.equals("teacher")) {
            List<Teacher> teachers = teacherService.searchByKeyword(keyword);
            result.put("teachers", teachers);
        }

        if (type.equals("all") || type.equals("student")) {
            List<Student> students = studentService.searchByKeyword(keyword);
            result.put("students", students);
        }
        if (type.equals("all") || type.equalsIgnoreCase("schedule")) {
            List<ListScheduleResponse> schedules = scheduleService.searchScheduleDetails(keyword);
            result.put("schedules", schedules);
        }
        return ResponseEntity.ok(result);
    }
}
