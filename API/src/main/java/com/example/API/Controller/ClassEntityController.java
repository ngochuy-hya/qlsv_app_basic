package com.example.API.Controller;
import com.example.API.DTO.Reponse.EditScheduleResponse;
import com.example.API.DTO.Request.CreateClassRequest;
import com.example.API.Entity.*;
import com.example.API.Service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/classes")
public class ClassEntityController {
    @Autowired
    private ClassEntityService service;

    @GetMapping
    public List<ClassEntity> getAll() {
        return service.getAll();
    }

    @GetMapping("/{id}")
    public ClassEntity getById(@PathVariable int id) {
        return service.getById(id);
    }

    @PostMapping
    public ClassEntity save(@RequestBody ClassEntity c) {
        return service.save(c);
    }


    @PostMapping("/create-full")
    public ResponseEntity<String> createClassWithDetails(@RequestBody CreateClassRequest request) {
        service.createClassWithFullDetails(request);
        return ResponseEntity.ok("Tạo lớp và chương trình đào tạo thành công.");
    }
    @DeleteMapping("/full/{id}")
    public ResponseEntity<String> deleteFull(@PathVariable int id) {
        service.deleteFull(id);
        return ResponseEntity.ok("Xóa lớp, chương trình, lịch học và gỡ liên kết sinh viên thành công.");
    }
    @PutMapping("/{id}")
    public ResponseEntity<String> updateClass(@PathVariable int id, @RequestBody CreateClassRequest request) {
        service.updateClass(id, request);
        return ResponseEntity.ok("Cập nhật lớp thành công.");
    }
    @GetMapping("/details")
    public List<EditScheduleResponse> getAllScheduleDetails() {
        List<ClassEntity> classList = service.getAll();

        return classList.stream().map(classEntity -> {
            TrainingProgram program = classEntity.getTrainingProgram();
            Teacher teacher = classEntity.getTeacher();
            List<Student> students = classEntity.getStudents();

            String startDate = "";
            if (program.getSchedules() != null && !program.getSchedules().isEmpty()) {
                startDate = program.getSchedules().get(0).getStartDate().toString(); // bạn có thể chọn cách lấy khác
            }

            return new EditScheduleResponse(
                    classEntity.getId(),                        // classId
                    program.getName(),                         // programName
                    program.getDescription(),                  // programDescription
                    program.getDuration(),                     // programDuration
                    classEntity.getName(),                     // className
                    startDate,                                 // startDate
                    teacher != null ? teacher.getId() : null,  // teacherId
                    teacher != null ? teacher.getFullName() : "", // teacherName
                    students.stream().map(Student::getId).collect(Collectors.toList()) // studentIds
            );
        }).collect(Collectors.toList());
    }


}

