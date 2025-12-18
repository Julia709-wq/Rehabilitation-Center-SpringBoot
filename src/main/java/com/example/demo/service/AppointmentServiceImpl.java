package com.example.demo.service;

import com.example.demo.model.*;
import com.example.demo.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Service
public class AppointmentServiceImpl implements AppointmentService{
    private final AppointmentRepository appointmentRepository;
    private final ScheduleRepository scheduleRepository;
    private final PatientRepository patientRepository;
    private final ReferralRepository referralRepository;
    private final UserRepository userRepository;

    @Autowired
    public AppointmentServiceImpl(AppointmentRepository appointmentRepository,
                                  ScheduleRepository scheduleRepository,
                                  PatientRepository patientRepository,
                                  ReferralRepository referralRepository,
                                  UserRepository userRepository) {
        this.appointmentRepository = appointmentRepository;
        this.scheduleRepository = scheduleRepository;
        this.patientRepository = patientRepository;
        this.referralRepository = referralRepository;
        this.userRepository = userRepository;
    }

    @Override
    public List<Appointment> getAllAppoints() {
        return appointmentRepository.findAll();
    }

    @Override
    public Appointment save(Appointment appointment) {
        return appointmentRepository.save(appointment);
    }

    @Override
    public Appointment findById(Long id) {
        return appointmentRepository.findById(id).orElse(null);
    }

    @Override
    public void deleteById(Long id) {
        appointmentRepository.deleteById(id);
    }

    @Override
    public boolean isTimeSlotAvailable(Long scheduleId, LocalDateTime appointmentTime) {
        List<Appointment> existingAppointments = appointmentRepository
                .findActiveByScheduleAndTime(scheduleId, appointmentTime, Appointment.AppointmentStatus.ACTIVE);
        return existingAppointments.isEmpty();
    }

    @Override
    public List<Appointment> getAppointmentsBySchedule(Long scheduleId) {
        return appointmentRepository.findActiveBySchedule(scheduleId, Appointment.AppointmentStatus.ACTIVE);
    }

    @Override
    @Transactional
    public Appointment createAppointment(Long scheduleId, Long patientId, Long referralId,
                                         LocalDateTime appointmentTime, String comments, Long createdByUserId) {
        Schedule schedule = scheduleRepository.findById(scheduleId)
                .orElseThrow(() -> new IllegalArgumentException("Расписание не найдено"));
        
        Patient patient = patientRepository.findById(patientId)
                .orElseThrow(() -> new IllegalArgumentException("Пациент не найден"));
        
        User createdBy = userRepository.findById(createdByUserId)
                .orElseThrow(() -> new IllegalArgumentException("Пользователь не найден"));

        // Проверка доступности времени
        if (!isTimeSlotAvailable(scheduleId, appointmentTime)) {
            throw new IllegalArgumentException("Время уже занято");
        }

        // Проверка, что время находится в пределах расписания
        LocalTime appointmentTimeAsLocalTime = appointmentTime.toLocalTime();

        if (appointmentTimeAsLocalTime.isBefore(schedule.getStartTime()) ||
                appointmentTimeAsLocalTime.isAfter(schedule.getEndTime())) {
            throw new IllegalArgumentException("Время приема вне рабочего времени врача");
        }

        Appointment appointment = new Appointment();
        appointment.setSchedule(schedule);
        appointment.setPatient(patient);
        appointment.setDoctor(schedule.getDoctor());
        appointment.setAppointmentTime(appointmentTime);
        appointment.setStatus(Appointment.AppointmentStatus.ACTIVE);
        appointment.setComment(comments);
        appointment.setCreatedBy(createdBy);

        // Если есть направление, привязываем его
        if (referralId != null) {
            Referral referral = referralRepository.findById(referralId)
                    .orElseThrow(() -> new IllegalArgumentException("Направление не найдено"));
            
            // Проверка, что направление активно и для правильного пациента
            if (referral.getStatus() != Referral.ReferralStatus.ACTIVE) {
                throw new IllegalArgumentException("Направление не активно");
            }
            if (referral.getPatient().getId() != (patientId)) {
                throw new IllegalArgumentException("Направление не принадлежит данному пациенту");
            }
            if (referral.getToDoctor().getId() != (schedule.getDoctor().getId())) {
                throw new IllegalArgumentException("Направление не для этого врача");
            }
            
            appointment.setReferral(referral);
            // Помечаем направление как использованное
            referral.setStatus(Referral.ReferralStatus.USED);
            referralRepository.save(referral);
        }

        return appointmentRepository.save(appointment);
    }

    @Override
    public List<Appointment> getAppointmentsByDoctor(Long doctorId) {
        return appointmentRepository.findByDoctorId(doctorId);
    }

    @Override
    public List<Appointment> getAppointmentsByPatient(Long patientId) {
        return appointmentRepository.findByPatientId(patientId);
    }

    @Override
    public List<Appointment> getUpcomingAppointmentsForPatient(Long patientId) {
        return appointmentRepository.findUpcomingByPatientId(patientId);
    }

    @Override
    public List<Appointment> findUpcomingByDoctorId(Long doctorId) {
        return appointmentRepository.findUpcomingByDoctorId(doctorId);
    }

}
