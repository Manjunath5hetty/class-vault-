package com.classvault.repository;

import com.classvault.entity.Marks;
import com.classvault.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MarksRepository extends JpaRepository<Marks, Long> {
    List<Marks> findByStudent(Student student);
    List<Marks> findByStudentAndSemester(Student student, String semester);
    List<Marks> findByStudentAndSubject(Student student, String subject);
}