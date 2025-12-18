package com.example.demo.repository;

import com.example.demo.model.Appointment;
import com.example.demo.model.Appointment.AppointmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

    @Query("SELECT a FROM Appointment a WHERE a.schedule.id = :scheduleId " +
           "AND a.appointmentTime = :appointmentTime " +
           "AND a.status = :status")
    List<Appointment> findActiveByScheduleAndTime(@Param("scheduleId") Long scheduleId,
                                                  @Param("appointmentTime") LocalDateTime appointmentTime,
                                                  @Param("status") AppointmentStatus status);
    
    @Query("SELECT a FROM Appointment a WHERE a.schedule.id = :scheduleId " +
           "AND a.status = :status")
    List<Appointment> findActiveBySchedule(@Param("scheduleId") Long scheduleId,
                                           @Param("status") AppointmentStatus status);
    
    List<Appointment> findByDoctorId(Long doctorId);
    List<Appointment> findByPatientId(Long patientId);

    @Query("SELECT a FROM Appointment a WHERE a.patient.id = :patientId AND a.appointmentTime >= CURRENT_TIMESTAMP ORDER BY a.appointmentTime ASC")
    List<Appointment> findUpcomingByPatientId(@Param("patientId") Long patientId);

    @Query("SELECT a FROM Appointment a WHERE a.doctor.id = :doctorId AND a.appointmentTime >= CURRENT_TIMESTAMP ORDER BY a.appointmentTime ASC")
    List<Appointment> findUpcomingByDoctorId(@Param("doctorId") Long doctorId);
}
