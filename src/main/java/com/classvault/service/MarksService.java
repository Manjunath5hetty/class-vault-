package com.classvault.service;

import com.classvault.entity.Marks;
import com.classvault.entity.Student;
import com.classvault.repository.MarksRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MarksService {

    @Autowired
    private MarksRepository marksRepository;

    public List<Marks> getMarksByStudent(Student student) {
        return marksRepository.findByStudent(student);
    }

    public List<Marks> getMarksByStudentAndSemester(Student student, String semester) {
        return marksRepository.findByStudentAndSemester(student, semester);
    }

    public Marks saveMarks(Marks marks) {
        return marksRepository.save(marks);
    }

    public void deleteMarks(Long id) {
        marksRepository.deleteById(id);
    }

    public List<Marks> saveAllMarks(List<Marks> marksList) {
        return marksRepository.saveAll(marksList);
    }
}