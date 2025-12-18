package com.example.demo.model;

import jakarta.persistence.*;
import java.time.LocalDate;


@Entity
@Table(name = "patients")
public class Patient {
    public enum Sex {
        М, Ж
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private long id;

    @Enumerated(EnumType.STRING)
    @Column(name = "sex")
    private Sex sex;

    @Column(name = "surname")
    private String surname;

    @Column(name = "name")
    private String name;

    @Column(name = "last_name")
    private String lastName;

    @Column(name = "birth_date")
    private LocalDate birthDate;

    @Column(name = "email")
    private String email;

    @Column(name = "phone_number")
    private String phoneNumber;

    @Column(name = "therapist_id")
    private String therapistId;

    @Column(name = "comment")
    private String comment;

    @Column(name = "passport_data")
    private String passportData;

    @Column(name = "polis_data")
    private String polisData;

    @OneToOne(mappedBy = "patient", fetch = FetchType.LAZY)
    private MedicalRecord medicalRecord;

    public long getId() {return id;}

    public void setId(long id) {this.id = id;}


    public String getSurname() {return surname;}

    public void setSurname(String surname) {this.surname = surname;}

    public String getName() {return name;}

    public void setName(String name) {this.name = name;}

    public String getLastName() {return lastName;}

    public void setLastName(String lastName) {this.lastName = lastName;}

    public LocalDate getBirthDate() {return birthDate;}

    public void setBirthDate(LocalDate birthDate) {this.birthDate = birthDate;}

    public String getEmail() {return email;}

    public void setEmail(String email) {this.email = email;}

    public String getPhoneNumber() {return phoneNumber;}

    public void setPhoneNumber(String phoneNumber) {this.phoneNumber = phoneNumber;}

    public String getTherapistId() {return therapistId;}

    public void setTherapistId(String therapistId) {this.therapistId = therapistId;}

    public String getComment() {return comment;}

    public void setComment(String comment) {this.comment = comment;}

    public String getPassportData() {return passportData;}

    public void setPassportData(String passportData) {this.passportData = passportData;}

    public String getPolisData() {return polisData;}

    public void setPolisData(String polisData) {this.polisData = polisData;}
}
