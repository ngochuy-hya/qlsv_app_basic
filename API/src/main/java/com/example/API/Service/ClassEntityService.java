package com.example.API.Service;

import com.example.API.DTO.Request.CreateClassRequest;
import com.example.API.Entity.ClassEntity;
import com.example.API.Entity.Schedule;
import com.example.API.Entity.Student;
import com.example.API.Entity.Teacher;
import com.example.API.Entity.TrainingProgram;
import com.example.API.Repository.*;

import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class ClassEntityService {

    @Autowired
    private ClassEntityRepository classRepo;

    @Autowired
    private TrainingProgramRepository trainingProgramRepo;

    @Autowired
    private TeacherRepository teacherRepo;

    @Autowired
    private StudentRepository studentRepo;

    @Autowired
    private ScheduleRepository scheduleRepo;

    public List<ClassEntity> getAll() {
        return classRepo.findAll();
    }

    public ClassEntity getById(int id) {
        return classRepo.findById(id).orElse(null);
    }

    public ClassEntity save(ClassEntity c) {
        return classRepo.save(c);
    }

    @Transactional
    public void createClassWithFullDetails(CreateClassRequest req) {
        // 1. Tạo chương trình đào tạo
        TrainingProgram program = new TrainingProgram();
        program.setName(req.getProgramName());
        program.setDescription(req.getProgramDescription());
        program.setDuration(req.getProgramDuration());
        trainingProgramRepo.save(program);

        // 2. Tạo lớp học
        ClassEntity classEntity = new ClassEntity();
        classEntity.setName(req.getClassName());
        classEntity.setTrainingProgram(program);

        if (req.getTeacherId() != null) {
            Teacher teacher = teacherRepo.findById(req.getTeacherId())
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy giáo viên"));
            classEntity.setTeacher(teacher);
        }

        classRepo.save(classEntity);

        // 3. Gán học sinh vào lớp
        if (req.getStudentIds() != null && !req.getStudentIds().isEmpty()) {
            for (Integer studentId : req.getStudentIds()) {
                Student student = studentRepo.findById(studentId)
                        .orElseThrow(() -> new RuntimeException("Không tìm thấy học sinh ID: " + studentId));
                student.setClassEntity(classEntity);
                studentRepo.save(student);
            }
        }

        // 4. Tạo lịch học
        if (req.getStartDate() != null && !req.getStartDate().isEmpty()) {
            Schedule schedule = new Schedule();
            schedule.setStartDate(LocalDate.parse(req.getStartDate()));
            schedule.setTrainingProgram(program);
            scheduleRepo.save(schedule);
        }
    }
    @Transactional
    public void deleteFull(int id) {
        // 1. Tìm lớp học cần xóa
        ClassEntity classEntity = classRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Class not found"));

        // 2. Gỡ liên kết giữa sinh viên và lớp học
        List<Student> students = studentRepo.findByClassEntity_Id(id);
        for (Student student : students) {
            student.setClassEntity(null); // Gỡ liên kết
        }
        studentRepo.saveAll(students); // Lưu lại thay đổi

        // 3. Xóa các lịch học liên quan đến chương trình đào tạo
        TrainingProgram program = classEntity.getTrainingProgram();
        if (program != null) {
            List<Schedule> schedules = scheduleRepo.findByTrainingProgram_Id(program.getId());
            scheduleRepo.deleteAll(schedules);
        }

        // 4. Xóa chương trình đào tạo nếu không cần dùng lại
        if (program != null) {
            trainingProgramRepo.delete(program);
        }

        // 5. Xóa lớp học
        classRepo.delete(classEntity);
    }


    @Transactional
    public void updateClass(int id, CreateClassRequest req) {
        ClassEntity classEntity = classRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Class not found"));

        // Cập nhật tên lớp
        classEntity.setName(req.getClassName());

        // Cập nhật giáo viên
        if (req.getTeacherId() != null) {
            Teacher teacher = teacherRepo.findById(req.getTeacherId())
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy giáo viên"));
            classEntity.setTeacher(teacher);
        }

        // Gỡ bỏ học sinh cũ khỏi lớp
        List<Student> oldStudents = studentRepo.findByClassEntity_Id(classEntity.getId());
        oldStudents.forEach(s -> s.setClassEntity(null));
        studentRepo.saveAll(oldStudents);

        // Gán học sinh mới (nếu có)
        if (req.getStudentIds() != null && !req.getStudentIds().isEmpty()) {
            List<Student> newStudents = studentRepo.findAllById(req.getStudentIds());
            newStudents.forEach(s -> s.setClassEntity(classEntity));
            studentRepo.saveAll(newStudents);
        }

        //  (Tuỳ chọn) Cập nhật thông tin chương trình đào tạo
        TrainingProgram program = classEntity.getTrainingProgram();
        if (program != null) {
            program.setName(req.getProgramName());
            program.setDescription(req.getProgramDescription());
            program.setDuration(req.getProgramDuration());
            trainingProgramRepo.save(program);
        }

        // Cập nhật lớp
        classRepo.save(classEntity);
    }




}
