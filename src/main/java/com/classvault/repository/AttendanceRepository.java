package com.classvault.repository;

import com.classvault.entity.Attendance;
import com.classvault.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AttendanceRepository extends JpaRepository<Attendance, Long> {
    List<Attendance> findByStudent(Student student);
    List<Attendance> findByStudentAndSemester(Student student, String semester);

    @Query("SELECT a FROM Attendance a WHERE a.student = :student AND a.subject = :subject AND a.semester = :semester")
    Optional<Attendance> findByStudentAndSubjectAndSemester(@Param("student") Student student,
                                                            @Param("subject") String subject,
                                                            @Param("semester") String semester);
}