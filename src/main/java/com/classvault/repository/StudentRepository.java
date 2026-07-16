package com.classvault.repository;

import com.classvault.entity.Student;
import com.classvault.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {
    Optional<Student> findByUser(User user);
    List<Student> findByDepartment(String department);
    List<Student> findByClassName(String className);

    @Query("SELECT s FROM Student s WHERE s.name LIKE %:name% OR s.user.username LIKE %:name%")
    List<Student> findByNameContaining(@Param("name") String name);

    @Query("SELECT s FROM Student s WHERE s.department = :department AND (s.name LIKE %:name% OR s.user.username LIKE %:name%)")
    List<Student> findByDepartmentAndNameContaining(@Param("department") String department, @Param("name") String name);
}