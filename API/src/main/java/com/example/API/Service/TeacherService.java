package com.example.API.Service;

import com.example.API.DTO.Reponse.TeacherDetailResponse;
import com.example.API.Entity.ClassEntity;
import com.example.API.Entity.Schedule;
import com.example.API.Entity.Teacher;
import com.example.API.Entity.TrainingProgram;
import com.example.API.Repository.TeacherRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class TeacherService {
    @Autowired
    private TeacherRepository repository;

    public List<Teacher> getAll() {
        return repository.findAll();
    }

    public Teacher getById(int id) {
        return repository.findById(id).orElse(null);
    }

    public Teacher save(Teacher t) {
        return repository.save(t);
    }

    public void delete(int id) {
        repository.deleteById(id);
    }
    public Teacher createTeacher(String fullName, String specialization, String phone, String email, String image) {
        Teacher teacher = new Teacher();
        teacher.setFullName(fullName);
        teacher.setSpecialization(specialization);
        teacher.setPhone(phone);
        teacher.setEmail(email);
        teacher.setImage(image);
        return repository.save(teacher);
    }

    public Teacher updateTeacher(int id, String fullName, String specialization, String phone, String email, String image) {
        Teacher teacher = repository.findById(id).orElseThrow();
        teacher.setFullName(fullName);
        teacher.setSpecialization(specialization);
        teacher.setPhone(phone);
        teacher.setEmail(email);
        teacher.setImage(image);
        return repository.save(teacher);
    }

    public TeacherDetailResponse getTeacherDetail(int teacherId) {
        Teacher teacher = repository.findById(teacherId)
                .orElseThrow(() -> new RuntimeException("Not found"));

        TeacherDetailResponse dto = new TeacherDetailResponse();
        dto.setId(teacher.getId());
        dto.setFullName(teacher.getFullName());
        dto.setSpecialization(teacher.getSpecialization());
        dto.setPhone(teacher.getPhone());
        dto.setEmail(teacher.getEmail());
        dto.setImage(teacher.getImage());

        List<TeacherDetailResponse.ClassInfo> classInfoList = new ArrayList<>();
        for (ClassEntity cls : teacher.getAssignedClasses()) {
            TeacherDetailResponse.ClassInfo classDto = new TeacherDetailResponse.ClassInfo();
            classDto.setId(cls.getId());
            classDto.setName(cls.getName());

            TrainingProgram tp = cls.getTrainingProgram();
            TeacherDetailResponse.TrainingProgramInfo tpDto = new TeacherDetailResponse.TrainingProgramInfo();
            tpDto.setId(tp.getId());
            tpDto.setName(tp.getName());
            classDto.setTrainingProgram(tpDto);

            List<TeacherDetailResponse.ScheduleInfo> scheduleList = new ArrayList<>();
            for (Schedule schedule : tp.getSchedules()) {
                TeacherDetailResponse.ScheduleInfo sDto = new TeacherDetailResponse.ScheduleInfo();
                sDto.setId(schedule.getId());
                sDto.setStartDate(schedule.getStartDate().toString());
                sDto.setLessonPlan(schedule.getLessonPlan());
                scheduleList.add(sDto);
            }

            classDto.setSchedules(scheduleList);
            classInfoList.add(classDto);
        }

        dto.setClasses(classInfoList);
        return dto;
    }
    public List<Teacher> searchByKeyword(String keyword) {
        return repository.findByFullNameContainingIgnoreCaseOrSpecializationContainingIgnoreCase(keyword, keyword);
    }
    public List<Teacher> getTeachersWithoutClass() {
        return repository.findTeachersWithoutClass();
    }

}