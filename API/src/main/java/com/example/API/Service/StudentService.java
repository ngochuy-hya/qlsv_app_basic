package com.example.API.Service;

import com.example.API.DTO.Reponse.StudentDetailResponse;
import com.example.API.Entity.ClassEntity;
import com.example.API.Entity.Schedule;
import com.example.API.Entity.Student;
import com.example.API.Entity.TrainingProgram;
import com.example.API.Repository.ClassEntityRepository;
import com.example.API.Repository.StudentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

@Service
public class StudentService {
    @Autowired
    private StudentRepository repository;
    @Autowired
    private ClassEntityRepository classRepository; //

    @Autowired
    private CloudinaryService cloudinaryService;

    public List<Student> getAll() {
        return repository.findAll();
    }

    public Student getById(int id) {
        return repository.findById(id).orElse(null);
    }

    public List<Student> search(String keyword) {
        return repository.findByFullNameContainingOrStudentCodeContainingOrClassEntity_NameContaining(keyword, keyword, keyword);
    }

    public Student save(Student s) {
        return repository.save(s);
    }

    public void delete(int id) {
        repository.deleteById(id);
    }
    public Student createStudentWithGeneratedCode(Student s) {
        String generatedCode;
        do {
            generatedCode = generateRandomCode();
        } while (repository.existsByStudentCode(generatedCode));

        s.setStudentCode(generatedCode);
        return repository.save(s);
    }
    public Student updateStudent(int id, String fullName, String email, String address, String dob, Integer classId, String imageUrl) {
        Student student = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy sinh viên với id: " + id));

        student.setFullName(fullName);
        student.setEmail(email);
        student.setAddress(address);
        student.setDob(LocalDate.parse(dob)); // Chuẩn định dạng yyyy-MM-dd

        if (imageUrl != null && !imageUrl.isEmpty()) {
            student.setImage(imageUrl);
        }

        return repository.save(student);
    }
    private String generateRandomCode() {
        return "SV" + (int)(Math.random() * 90000 + 10000); // VD: SV12345
    }
    public Student createStudent(String fullName, String email, String address, String dob,
                                 Integer classId, String imageUrl) {

        Student student = new Student();
        student.setFullName(fullName);
        student.setEmail(email);
        student.setAddress(address);
        student.setDob(LocalDate.parse(dob));
        student.setImage(imageUrl); // dùng URL ảnh từ Cloudinary

        // Nếu có classId, gán lớp tương ứng
        if (classId != null) {
            ClassEntity classEntity = classRepository.findById(classId).orElse(null);
            student.setClassEntity(classEntity);
        }

        // Tạo mã sinh viên không trùng
        String studentCode;
        do {
            studentCode = generateRandomCode();
        } while (repository.existsByStudentCode(studentCode));
        student.setStudentCode(studentCode);

        return repository.save(student);
    }

    public Student updateStudentWithImage(int id, String fullName, String email, String address, String dob,
                                          Integer classId, MultipartFile imageFile) {
        Student student = repository.findById(id).orElseThrow(() -> new RuntimeException("Không tìm thấy sinh viên"));

        student.setFullName(fullName);
        student.setEmail(email);
        student.setAddress(address);
        student.setDob(LocalDate.parse(dob));

        if (classId != null) {
            ClassEntity classEntity = classRepository.findById(classId).orElse(null);
            student.setClassEntity(classEntity);
        }

        // Nếu có ảnh mới thì upload lên Cloudinary
        if (imageFile != null && !imageFile.isEmpty()) {
            String imageUrl = cloudinaryService.uploadImage(imageFile);
            student.setImage(imageUrl);
        }

        return repository.save(student); // ID đã giữ nguyên
    }

    public StudentDetailResponse getStudentDetail(int id) {
        Student student = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy sinh viên"));

        StudentDetailResponse.ClassInfo classInfo = null;

        if (student.getClassEntity() != null) {
            ClassEntity c = student.getClassEntity();
            TrainingProgram tp = c.getTrainingProgram();

            // Lấy ngày bắt đầu sớm nhất từ lịch học của chương trình
            String startDate = null;
            if (tp != null && tp.getSchedules() != null) {
                startDate = tp.getSchedules().stream()
                        .map(Schedule::getStartDate)
                        .filter(Objects::nonNull)
                        .min(LocalDate::compareTo)
                        .map(LocalDate::toString)
                        .orElse(null);
            }

            String teacherName = (c.getTeacher() != null) ? c.getTeacher().getFullName() : null;

            classInfo = new StudentDetailResponse.ClassInfo(
                    c.getId(),
                    c.getName(),
                    tp != null ? tp.getDescription() : null,
                    startDate,
                    teacherName
            );
        }

        return new StudentDetailResponse(
                student.getId(),
                student.getStudentCode(),
                student.getFullName(),
                student.getDob().toString(),
                student.getAddress(),
                student.getEmail(),
                student.getImage(),
                classInfo
        );
    }
    public List<Student> searchByKeyword(String keyword) {
        return repository.findByFullNameContainingIgnoreCaseOrEmailContainingIgnoreCase(keyword, keyword);
    }
    public List<Student> getUnassignedStudents() {
        return repository.findByClassEntityIsNull();
    }

    public List<Student> getStudentsByClass(int classId) {
        return repository.findByClassEntity_Id(classId);
    }
}
