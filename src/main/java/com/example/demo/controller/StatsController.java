package com.example.demo.controller;

import com.example.demo.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Controller
@RequestMapping("/stats")
public class StatsController {

    @Autowired
    private PatientRepository patientRepository;
    @Autowired
    private DoctorRepository doctorRepository;
    @Autowired
    private AppointmentRepository appointmentRepository;

    @GetMapping
    public String stats(Model model) {
        long patientsCount = patientRepository.count();
        long doctorsCount = doctorRepository.count();
        long totalAppointments = appointmentRepository.count();

        long upcomingAppointments = appointmentRepository
                .findAll().stream()
                .filter(a -> a.getAppointmentTime() != null &&
                        a.getAppointmentTime().isAfter(LocalDateTime.now()))
                .count();

        long todayAppointments = appointmentRepository
                .findAll().stream()
                .filter(a -> a.getAppointmentTime() != null &&
                        a.getAppointmentTime().toLocalDate().equals(LocalDate.now()))
                .count();

        long activeAppointments = appointmentRepository
                .findAll().stream()
                .filter(a -> a.getStatus() == com.example.demo.model.Appointment.AppointmentStatus.ACTIVE)
                .count();

        double doctorLoad = doctorsCount > 0
                ? (double) totalAppointments / doctorsCount
                : 0.0;

        model.addAttribute("patientsCount", patientsCount);
        model.addAttribute("doctorsCount", doctorsCount);
        model.addAttribute("totalAppointments", totalAppointments);
        model.addAttribute("upcomingAppointments", upcomingAppointments);
        model.addAttribute("todayAppointments", todayAppointments);
        model.addAttribute("activeAppointments", activeAppointments);
        model.addAttribute("avgAppointmentsPerDoctor", doctorLoad);

        return "stats/stats";
    }
}


