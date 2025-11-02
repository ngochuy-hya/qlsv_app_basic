package com.example.API.Controller;

import com.example.API.DTO.Reponse.StudentDetailResponse;
import com.example.API.Entity.Student;
import com.example.API.Repository.StudentRepository;
import com.example.API.Service.StudentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/students")
public class StudentController {

    @Autowired
    private StudentService service;
    @Autowired
    private StudentRepository studentRepository;

    @GetMapping
    public List<Student> getAll() {
        return service.getAll();
    }

    @GetMapping("/{id}")
    public Student getById(@PathVariable int id) {
        return service.getById(id);
    }

    @GetMapping("/search")
    public List<Student> search(@RequestParam String keyword) {
        return service.search(keyword);
    }

    // Tạo sinh viên mới với ảnh và dữ liệu lớp
    @PostMapping("/create-by-url")
    public Student createByUrl(@RequestBody Map<String, Object> body) {
        String fullName = (String) body.get("fullName");
        String email = (String) body.get("email");
        String address = (String) body.get("address");
        String dob = (String) body.get("dob");
        Integer classId = body.get("classId") != null ? (Integer) body.get("classId") : null;
        String imageUrl = (String) body.get("imageUrl");

        return service.createStudent(fullName, email, address, dob, classId, imageUrl);
    }


    // Cập nhật thông tin sinh viên có hỗ trợ upload ảnh mới
    @PutMapping("/{id}/update-by-url")
    public Student updateByUrl(
            @PathVariable int id,
            @RequestBody Map<String, Object> body
    ) {
        String fullName = (String) body.get("fullName");
        String email = (String) body.get("email");
        String address = (String) body.get("address");
        String dob = (String) body.get("dob");
        Integer classId = body.get("classId") != null ? (Integer) body.get("classId") : null;
        String imageUrl = (String) body.get("imageUrl");

        return service.updateStudent(id, fullName, email, address, dob, classId, imageUrl);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable int id) {
        service.delete(id);
    }

    @GetMapping("/{id}/detail")
    public ResponseEntity<?> getStudentDetail(@PathVariable int id) {
        try {
            StudentDetailResponse response = service.getStudentDetail(id);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }
    @GetMapping("/unassigned")
    public ResponseEntity<List<Student>> getUnassignedStudents() {
        return ResponseEntity.ok(service.getUnassignedStudents());
    }
    @GetMapping("/{id}/students")
    public List<Student> getStudentsByClass(@PathVariable int id) {
        return service.getStudentsByClass(id);
    }
    @GetMapping("/class/{classId}")
    public ResponseEntity<List<Student>> getStudentsByClassId(@PathVariable int classId) {
        List<Student> students = studentRepository.findByClassEntity_Id(classId);
        return ResponseEntity.ok(students);
    }
}
