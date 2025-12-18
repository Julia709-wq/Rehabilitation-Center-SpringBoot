package com.example.demo.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;


@Entity
@Table(name = "referrals")
public class Referral {
    public enum ReferralStatus {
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
    @JoinColumn(name = "from_doctor_id", nullable = false)
    private Doctor fromDoctor;

    @ManyToOne
    @JoinColumn(name = "to_doctor_id", nullable = false)
    private Doctor toDoctor;

    @Column(name = "reason")
    private String reason;

    @Column(name = "status")
    private ReferralStatus status;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    public long getId() {return id;}

    public void setId(long id) {this.id = id;}

    public Patient getPatient() {return patient;}

    public void setPatient(Patient patient) {this.patient = patient;}

    public Doctor getFromDoctor() {return fromDoctor;}

    public void setFromDoctor(Doctor fromDoctor) {this.fromDoctor = fromDoctor;}

    public Doctor getToDoctor() {return toDoctor;}

    public void setToDoctor(Doctor toDoctor) {this.toDoctor = toDoctor;}

    public String getReason() {return reason;}

    public ReferralStatus getStatus() {return status;}

    public void setStatus(ReferralStatus status) {this.status = status;}

    public LocalDateTime getCreatedAt() {return createdAt;}

    public void setCreatedAt(LocalDateTime createdAt) {this.createdAt = createdAt;}
}
