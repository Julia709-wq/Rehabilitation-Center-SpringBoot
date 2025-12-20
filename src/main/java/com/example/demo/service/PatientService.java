package com.example.demo.service;

import com.example.demo.model.Patient;

import java.util.List;


public interface PatientService {

    List<Patient> getAllPatients();
    Patient save(Patient patient);
    Patient findById(Long id);
    void deleteById(Long id);

    List<Patient> searchPatients(String keyword, String sortField, String sortDir);
}
