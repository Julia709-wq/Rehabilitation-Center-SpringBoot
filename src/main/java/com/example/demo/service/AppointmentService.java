package com.example.demo.service;

import com.example.demo.model.Appointment;
import java.time.LocalDateTime;
import java.util.List;

public interface AppointmentService {
    List<Appointment> getAllAppoints();
    Appointment save(Appointment appointment);
    Appointment findById(Long id);
    void deleteById(Long id);
    
    // Новые методы для работы с записями
    boolean isTimeSlotAvailable(Long scheduleId, LocalDateTime appointmentTime);
    List<Appointment> getAppointmentsBySchedule(Long scheduleId);
    Appointment createAppointment(Long scheduleId, Long patientId, Long referralId, 
                                  LocalDateTime appointmentTime, String comments, Long createdByUserId);
    List<Appointment> getAppointmentsByDoctor(Long doctorId);
    List<Appointment> getAppointmentsByPatient(Long patientId);

    List<Appointment> getUpcomingAppointmentsForPatient(Long patientId);
    List<Appointment> findUpcomingByDoctorId(Long doctorId);
}
