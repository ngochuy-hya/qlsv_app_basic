package com.example.API.Repository;

import com.example.API.Entity.Teacher;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface TeacherRepository extends JpaRepository<Teacher, Integer> {
    List<Teacher> findByFullNameContainingIgnoreCaseOrSpecializationContainingIgnoreCase(String name, String spec);
    @Query("SELECT t FROM Teacher t WHERE t.assignedClasses IS EMPTY")
    List<Teacher> findTeachersWithoutClass();
}