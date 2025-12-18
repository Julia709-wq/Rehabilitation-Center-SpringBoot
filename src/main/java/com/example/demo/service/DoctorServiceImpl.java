package com.example.demo.service;

import com.example.demo.model.Doctor;
import com.example.demo.repository.DoctorRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;


@Service
public class DoctorServiceImpl implements DoctorService{
    private final DoctorRepository doctorRepository;

    @Autowired
    public DoctorServiceImpl(DoctorRepository doctorRepository) {
        this.doctorRepository = doctorRepository;
    }

    @Override
    public List<Doctor> getAllDoctors() {
        return doctorRepository.findAll();
    }

    @Override
    public List<Doctor> searchDoctors(String keyword, String sortField, String sortDir) {
        String sortBy = (sortField == null || sortField.isBlank()) ? "surname" : sortField;
        Sort.Direction direction = "desc".equalsIgnoreCase(sortDir) ? Sort.Direction.DESC : Sort.Direction.ASC;
        Sort sort = Sort.by(direction, sortBy);

        if (keyword == null || keyword.isBlank()) {
            return doctorRepository.findAll(sort);
        }
        String q = keyword.trim();
        return doctorRepository
                .findBySurnameContainingIgnoreCaseOrNameContainingIgnoreCaseOrEmailContainingIgnoreCase(q, q, q, sort);
    }

    @Override
    public Doctor save(Doctor doctor) {
        return doctorRepository.save(doctor);
    }

    @Override
    public Doctor getDoctorById(Long id) {
        return doctorRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Врач не найден с id: " + id));
    }

    @Override
    public void deleteById(Long id) {
        doctorRepository.deleteById(id);
    }

}
