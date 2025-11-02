package com.example.API.Controller;

import com.example.API.DTO.Reponse.TeacherDetailResponse;
import com.example.API.Entity.Teacher;
import com.example.API.Service.TeacherService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/teachers")
public class TeacherController {

    @Autowired
    private TeacherService service;

    @GetMapping
    public List<Teacher> getAll() {
        return service.getAll();
    }

    @GetMapping("/{id}")
    public Teacher getById(@PathVariable int id) {
        return service.getById(id);
    }

    @PostMapping("/create-by-url")
    public Teacher createByUrl(@RequestBody Map<String, Object> body) {
        String fullName = (String) body.get("fullName");
        String specialization = (String) body.get("specialization");
        String phone = (String) body.get("phone");
        String email = (String) body.get("email");
        String image = (String) body.get("image");

        return service.createTeacher(fullName, specialization, phone, email, image);
    }

    @PutMapping("/{id}/update-by-url")
    public Teacher updateByUrl(@PathVariable int id, @RequestBody Map<String, Object> body) {
        String fullName = (String) body.get("fullName");
        String specialization = (String) body.get("specialization");
        String phone = (String) body.get("phone");
        String email = (String) body.get("email");
        String image = (String) body.get("image");

        return service.updateTeacher(id, fullName, specialization, phone, email, image);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable int id) {
        service.delete(id);
    }

    @GetMapping("/{id}/detail")
    public ResponseEntity<TeacherDetailResponse> getTeacherDetail(@PathVariable int id) {
        TeacherDetailResponse response = service.getTeacherDetail(id);
        return ResponseEntity.ok(response);
    }
    @GetMapping("/without-class")
    public ResponseEntity<List<Teacher>> getTeachersWithoutClass() {
        return ResponseEntity.ok(service.getTeachersWithoutClass());
    }
}
