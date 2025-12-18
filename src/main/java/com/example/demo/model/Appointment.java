package com.example.demo.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;


@Entity
@Table(name = "appointments")
public class Appointment {
    public enum AppointmentStatus {
        ACTIVE, USED, CANCELLED
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private long id;

    @ManyToOne
    @JoinColumn(name = "patient_id", nullable = false)
    private Patient patient;

    @ManyToOne
    @JoinColumn(name = "doctor_id", nullable = false)
    private Doctor doctor;

    @Column(name = "appointment_time")
    private LocalDateTime appointmentTime;

    @Column(name = "status")
    private AppointmentStatus status;

    @ManyToOne
    @JoinColumn(name = "referral_id")
    private Referral referral;

    @Column(name = "comments")
    private String comments;

    @ManyToOne
    @JoinColumn(name = "created_by")
    private User createdBy;

    @ManyToOne
    @JoinColumn(name = "schedule_id")
    private Schedule schedule;

    public Schedule getSchedule() {return schedule;}

    public void setSchedule(Schedule schedule) {this.schedule = schedule;}


    public void setCreatedBy(User createdBy) {this.createdBy = createdBy;}

    public String getComment() {return comments;}

    public void setComment(String comments) {this.comments = comments;}

    public Referral getReferral() {return referral;}

    public void setReferral(Referral referral) {this.referral = referral;}

    public AppointmentStatus getStatus() {return status;}

    public void setStatus(AppointmentStatus status) {this.status = status;}

    public LocalDateTime getAppointmentTime() {return appointmentTime;}

    public void setAppointmentTime(LocalDateTime appointmentTime) {this.appointmentTime = appointmentTime;}

    public Doctor getDoctor() {return doctor;}

    public void setDoctor(Doctor doctor) {this.doctor = doctor;}

    public Patient getPatient() {return patient;}

    public void setPatient(Patient patient) {this.patient = patient;}

    public long getId() {return id;}

    public void setId(long id) {this.id = id;}
}
