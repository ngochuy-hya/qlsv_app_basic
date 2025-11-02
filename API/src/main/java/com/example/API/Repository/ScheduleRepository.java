package com.example.API.Repository;

import com.example.API.Entity.Schedule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface ScheduleRepository extends JpaRepository<Schedule, Integer> {
    Schedule findTopByStartDateAfterOrderByStartDateAsc(LocalDate date);
    @Query("SELECT s FROM Schedule s " +
            "JOIN s.trainingProgram tp " +
            "WHERE LOWER(tp.name) LIKE %:keyword% " +
            "   OR LOWER(s.lessonPlan) LIKE %:keyword%")
    List<Schedule> findByKeyword(@Param("keyword") String keyword);
    List<Schedule> findByTrainingProgram_Id(Integer trainingProgramId);
}
