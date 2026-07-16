package com.classvault.service;

import com.classvault.entity.HOD;
import com.classvault.entity.User;
import com.classvault.repository.HODRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class HODService {

    @Autowired
    private HODRepository hodRepository;

    public List<HOD> getAllHODs() {
        return hodRepository.findAll();
    }

    public Optional<HOD> getHODById(Long id) {
        return hodRepository.findById(id);
    }

    public Optional<HOD> getHODByUser(User user) {
        return hodRepository.findByUser(user);
    }

    public HOD saveHOD(HOD hod) {
        return hodRepository.save(hod);
    }

    public void deleteHOD(Long id) {
        hodRepository.deleteById(id);
    }

    public Optional<HOD> getHODByDepartment(String department) {
        return hodRepository.findByDepartment(department);
    }

    public List<HOD> getHODsByDepartment(String department) {
        // Since HOD is one per department, this returns a list with one element or empty
        return hodRepository.findByDepartment(department)
                .map(List::of)
                .orElse(List.of());
    }
}