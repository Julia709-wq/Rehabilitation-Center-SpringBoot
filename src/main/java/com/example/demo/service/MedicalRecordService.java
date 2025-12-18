package com.example.demo.service;

import com.example.demo.model.MedicalRecord;

import java.util.List;
import java.util.Optional;

public interface MedicalRecordService {

    List<MedicalRecord> getAllRecords();
    MedicalRecord save(MedicalRecord medicalRecord);
    MedicalRecord findById(Long id);
    Optional<MedicalRecord> findByPatientId(Long patientId);
    void deleteById(Long id);
}
