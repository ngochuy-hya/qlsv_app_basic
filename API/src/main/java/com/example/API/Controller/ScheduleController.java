package com.example.API.Controller;

import com.example.API.DTO.Reponse.ListScheduleResponse;
import com.example.API.DTO.Reponse.ScheduleResponse;
import com.example.API.Entity.Schedule;
import com.example.API.Service.ScheduleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/schedules")
public class ScheduleController {

    @Autowired
    private ScheduleService service;

    // 1. Lấy toàn bộ lịch học
    @GetMapping
    public List<Schedule> getAll() {
        return service.getAll();
    }

    // 2. Lấy chi tiết lịch học theo id
    @GetMapping("/by-id/{id}")
    public Schedule getById(@PathVariable int id) {
        return service.getById(id);
    }

    // 3. Tạo mới lịch học
    @PostMapping
    public Schedule save(@RequestBody Schedule s) {
        return service.save(s);
    }

    // 4. Cập nhật lịch học
    @PutMapping("/{id}")
    public Schedule update(@PathVariable int id, @RequestBody Schedule s) {
        return service.update(id, s);
    }

    // 5. Xoá lịch học
    @DeleteMapping("/{id}")
    public void delete(@PathVariable int id) {
        service.delete(id);
    }

    // 6. Lấy lịch học sắp tới (cho homepage)
    @GetMapping("/nearest")
    public ScheduleResponse getNearestSchedule() {
        return service.getNearestScheduleWithTeacher();
    }

    // 7. Lấy danh sách lịch học chi tiết (dành cho UI)
    @GetMapping("/details")
    public List<ListScheduleResponse> getAllDetails() {
        return service.getAllScheduleDetails();
    }
}
