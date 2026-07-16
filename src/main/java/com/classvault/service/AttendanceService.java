package com.classvault.service;

import com.classvault.entity.Attendance;
import com.classvault.entity.Student;
import com.classvault.repository.AttendanceRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class AttendanceService {

    @Autowired
    private AttendanceRepository attendanceRepository;

    public List<Attendance> getAttendanceByStudent(Student student) {
        return attendanceRepository.findByStudent(student);
    }

    public List<Attendance> getAttendanceByStudentAndSemester(Student student, String semester) {
        return attendanceRepository.findByStudentAndSemester(student, semester);
    }

    public Attendance saveAttendance(Attendance attendance) {
        return attendanceRepository.save(attendance);
    }

    public Optional<Attendance> getAttendanceByStudentSubjectSemester(Student student, String subject, String semester) {
        return attendanceRepository.findByStudentAndSubjectAndSemester(student, subject, semester);
    }

    public List<Attendance> saveAllAttendance(List<Attendance> attendanceList) {
        return attendanceRepository.saveAll(attendanceList);
    }

    public void deleteAttendance(Long id) {
        attendanceRepository.deleteById(id);
    }
}