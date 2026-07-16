package com.classvault.repository;

import com.classvault.entity.HOD;
import com.classvault.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface HODRepository extends JpaRepository<HOD, Long> {
    Optional<HOD> findByUser(User user);

    @Query("SELECT h FROM HOD h WHERE h.department = :department")
    Optional<HOD> findByDepartment(@Param("department") String department);

    List<HOD> findByDepartmentContaining(String department);
}