package com.example.demo.service;

import com.example.demo.model.Doctor;
import java.util.List;


public interface DoctorService {

    List<Doctor> getAllDoctors();
    List<Doctor> searchDoctors(String keyword, String sortField, String sortDir);
    Doctor save(Doctor doctor);
    Doctor getDoctorById(Long id);
    void deleteById(Long id);
}
