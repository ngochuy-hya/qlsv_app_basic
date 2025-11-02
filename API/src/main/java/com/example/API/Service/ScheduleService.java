package com.example.API.Service;

import com.example.API.DTO.Reponse.ListScheduleResponse;
import com.example.API.DTO.Reponse.ScheduleResponse;
import com.example.API.Entity.*;
import com.example.API.Repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class ScheduleService {

    @Autowired
    private ScheduleRepository scheduleRepository;

    @Autowired
    private TrainingProgramRepository trainingProgramRepository;

    @Autowired
    private ClassEntityRepository classRepository;

    @Autowired
    private TeacherRepository teacherRepository;

    @Autowired
    private StudentRepository studentRepository;

    // Lấy toàn bộ lịch học
    public List<Schedule> getAll() {
        return scheduleRepository.findAll();
    }

    // Lấy theo ID
    public Schedule getById(int id) {
        return scheduleRepository.findById(id).orElse(null);
    }

    // Thêm mới
    public Schedule save(Schedule s) {
        return scheduleRepository.save(s);
    }

    // Xóa
    public void delete(int id) {
        scheduleRepository.deleteById(id);
    }

    // Cập nhật
    public Schedule update(int id, Schedule updated) {
        Schedule existing = scheduleRepository.findById(id).orElseThrow();
        existing.setStartDate(updated.getStartDate());
        existing.setLessonPlan(updated.getLessonPlan());

        // Gán lại training program nếu thay đổi
        if (updated.getTrainingProgram() != null) {
            existing.setTrainingProgram(updated.getTrainingProgram());
        }

        return scheduleRepository.save(existing);
    }

    // Lấy lịch học sắp tới nhất (dành cho trang homepage)
    public ScheduleResponse getNearestScheduleWithTeacher() {
        Schedule nearest = scheduleRepository.findTopByStartDateAfterOrderByStartDateAsc(LocalDate.now());

        if (nearest == null) {
            throw new RuntimeException("Không có lịch học nào trong tương lai");
        }

        TrainingProgram program = nearest.getTrainingProgram();
        String programName = (program != null) ? program.getName() : "Không xác định";

        String teacherName = "Không xác định";
        String teacherImage = null;
        String teacherSpecialization = null;

        if (program != null && program.getClasses() != null && !program.getClasses().isEmpty()) {
            ClassEntity classEntity = program.getClasses().get(0);
            if (classEntity != null && classEntity.getTeacher() != null) {
                Teacher teacher = classEntity.getTeacher();
                teacherName = teacher.getFullName();
                teacherImage = teacher.getImage();
                teacherSpecialization = teacher.getSpecialization();
            }
        }

        return new ScheduleResponse(
                nearest.getStartDate(),
                programName,
                teacherName,
                teacherImage,
                teacherSpecialization
        );
    }

    // Trả về danh sách lịch học + thông tin lớp/giảng viên/số SV
    public List<ListScheduleResponse> getAllScheduleDetails() {
        List<Schedule> schedules = scheduleRepository.findAll();
        List<ListScheduleResponse> responses = new ArrayList<>();

        for (Schedule schedule : schedules) {
            String programName = "Không xác định";
            String className = "Không xác định";
            String teacherName = "Không xác định";
            int studentCount = 0;

            TrainingProgram program = schedule.getTrainingProgram();
            if (program != null) {
                programName = program.getName();

                List<ClassEntity> classes = program.getClasses();
                if (classes != null && !classes.isEmpty()) {
                    // Duyệt từng class (nếu bạn muốn lấy hết class)
                    ClassEntity classEntity = classes.get(0); // hoặc chọn class phù hợp hơn nếu cần
                    className = classEntity.getName();

                    Teacher teacher = classEntity.getTeacher();
                    if (teacher != null) {
                        teacherName = teacher.getFullName();
                    }

                    List<Student> students = classEntity.getStudents();
                    studentCount = (students != null) ? students.size() : 0;
                }
            }

            responses.add(new ListScheduleResponse(
                    programName,
                    className,
                    teacherName,
                    studentCount,
                    schedule.getStartDate().toString()
            ));
        }

        return responses;
    }
    public List<ListScheduleResponse> searchScheduleDetails(String keyword) {
        List<Schedule> schedules = scheduleRepository.findAll();
        List<ListScheduleResponse> result = new ArrayList<>();
        String lowerKeyword = keyword.toLowerCase();

        for (Schedule s : schedules) {
            TrainingProgram program = s.getTrainingProgram();
            if (program == null) continue;

            String programName = program.getName();
            String className = "";
            String teacherName = "";
            int studentCount = 0;

            List<ClassEntity> classes = program.getClasses();
            if (classes != null && !classes.isEmpty()) {
                ClassEntity classEntity = classes.get(0);
                className = classEntity.getName();

                Teacher teacher = classEntity.getTeacher();
                if (teacher != null) {
                    teacherName = teacher.getFullName();
                }

                if (classEntity.getStudents() != null) {
                    studentCount = classEntity.getStudents().size();
                }
            }

            // Kiểm tra keyword xuất hiện trong 1 trong các trường
            if (
                    programName.toLowerCase().contains(lowerKeyword) ||
                            className.toLowerCase().contains(lowerKeyword) ||
                            teacherName.toLowerCase().contains(lowerKeyword)
            ) {
                result.add(new ListScheduleResponse(
                        programName,
                        className,
                        teacherName,
                        studentCount,
                        s.getStartDate().toString()
                ));
            }
        }

        return result;
    }


}
