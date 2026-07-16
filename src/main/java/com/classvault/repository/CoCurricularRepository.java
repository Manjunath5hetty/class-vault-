package com.classvault.repository;

import com.classvault.entity.CoCurricular;
import com.classvault.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CoCurricularRepository extends JpaRepository<CoCurricular, Long> {
    List<CoCurricular> findByStudentOrderByUploadedAtDesc(Student student);
    List<CoCurricular> findByStudentAndActivityNameContaining(Student student, String activityName);
}