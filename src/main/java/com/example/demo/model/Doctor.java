package com.example.demo.model;

import jakarta.persistence.*;

import java.time.LocalDate;


@Entity
@Table(name = "doctors")
public class Doctor {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private long id;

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

    @Column(name = "specialization")
    private String specialization;

    @Column(name = "comment")
    private String comment;

    @OneToOne
    @JoinColumn(name = "user_id")
    private User user;

    public User getUser() {return user;}

    public void setUser(User user) {this.user = user;}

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

    public void setPhoneNumber(String phone_number) {this.phoneNumber = phone_number;}

    public String getSpecialization() {return specialization;}

    public void setSpecialization(String specialization) {this.specialization = specialization;}

    public String getComment() {return comment;}

    public void setComment(String comment) {this.comment = comment;}
}
