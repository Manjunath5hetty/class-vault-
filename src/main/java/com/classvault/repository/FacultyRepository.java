package com.classvault.repository;

import com.classvault.entity.Faculty;
import com.classvault.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FacultyRepository extends JpaRepository<Faculty, Long> {
    Optional<Faculty> findByUser(User user);
    List<Faculty> findByDepartment(String department);
    List<Faculty> findByClassName(String className);
}