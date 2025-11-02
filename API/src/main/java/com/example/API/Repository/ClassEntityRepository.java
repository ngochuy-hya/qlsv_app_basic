package com.example.API.Repository;

import com.example.API.Entity.ClassEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClassEntityRepository extends JpaRepository<ClassEntity, Integer> {
    ClassEntity findByTrainingProgramId(Integer trainingProgramId);
}