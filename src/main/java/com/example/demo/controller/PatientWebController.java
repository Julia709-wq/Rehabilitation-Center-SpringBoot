package com.example.demo.controller;

import com.example.demo.model.Appointment;
import com.example.demo.model.MedicalRecord;
import com.example.demo.model.Patient;
import com.example.demo.repository.PatientRepository;
import com.example.demo.repository.ReferralRepository;
import com.example.demo.service.AppointmentService;
import com.example.demo.service.MedicalRecordService;
import com.example.demo.service.PatientService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;


@Controller
@RequestMapping("/patients")
public class PatientWebController {

    @Autowired
    private PatientService patientService;
    @Autowired
    private PatientRepository patientRepository;
    @Autowired
    private MedicalRecordService medicalRecordService;
    @Autowired
    private AppointmentService appointmentService;
    @Autowired
    private ReferralRepository referralRepository;

    @GetMapping("/")
    public String home() {
        return "home";
    }

    @GetMapping("/patients_list")
    public String showPatientList(@RequestParam(value = "q", required = false) String q,
                                  @RequestParam(value = "sort", required = false) String sort,
                                  @RequestParam(value = "dir", required = false) String dir,
                                  Model model) {

        var patients = patientService.searchPatients(q, sort, dir);
        model.addAttribute("patients", patients);
        model.addAttribute("q", q);
        model.addAttribute("sort", sort);
        model.addAttribute("dir", dir);
        return "patients/patients_list";
    }

    @GetMapping("/patient_detail")
    public String getPatientDetails(@RequestParam("id") Long id, Model model) {

        Patient patient = patientService.findById(id);
        Optional<MedicalRecord> medicalRecordOpt = medicalRecordService.findByPatientId(id);
        List<Appointment> upcomingAppointments = appointmentService.getUpcomingAppointmentsForPatient(id);

        model.addAttribute("patient", patient);
        model.addAttribute("record", medicalRecordOpt.orElse(null));
        model.addAttribute("upcomingAppointments", upcomingAppointments);

        return "/patients/patient_detail";
    }

    @GetMapping("/create_patient")
    public String createPatient(Model model) {
        model.addAttribute("patient", new Patient());
        return "patients/patient_form";
    }

    @PostMapping("/create_patient")
    public String savePatient(@ModelAttribute("patient") Patient patient) {
        patientRepository.save(patient);
        return "redirect:/patients/patients_list";
    }

    @GetMapping("/edit_patient/{id}")
    public String editPatient(@PathVariable("id") long id, Model model) {
        Patient patient = patientRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Пациента с таким ID нет: " + id));

        model.addAttribute("patient", patient);
        return "patients/patient_form";
    }

    @PostMapping("/edit_patient/{id}")
    public String updatePatient(@PathVariable("id") long id, @ModelAttribute("patient") Patient patient) {
        Patient existing = patientRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Пациента с таким ID нет: " + id));

        existing.setSurname(patient.getSurname());
        existing.setName(patient.getName());
        existing.setLastName(patient.getLastName());
        if (patient.getBirthDate() != null) {
            existing.setBirthDate(patient.getBirthDate());
        }
        existing.setEmail(patient.getEmail());
        existing.setPhoneNumber(patient.getPhoneNumber());
        existing.setTherapistId(patient.getTherapistId());
        existing.setComment(patient.getComment());
        existing.setPassportData(patient.getPassportData());
        existing.setPolisData(patient.getPolisData());

        patientRepository.save(existing);
        return "redirect:/patients/patients_list";
    }

    @GetMapping("/delete_patient/{id}")
    public String deletePatient(@PathVariable("id") long id) {
        Patient patient = patientRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Пациента с таким ID нет: " + id));

        // удаляем связанные сущности, чтобы не было ошибок внешних ключей
        // 1) приемы
        for (Appointment appt : appointmentService.getAppointmentsByPatient(id)) {
            appointmentService.deleteById(appt.getId());
        }
        // 2) медицинская карта
        medicalRecordService.findByPatientId(id)
                .ifPresent(record -> medicalRecordService.deleteById(record.getId()));
        // 3) направления
        referralRepository.findByPatientId(id)
                .forEach(referralRepository::delete);

        // сам пациент
        patientRepository.delete(patient);
        return "redirect:/patients/patients_list";
    }

    @GetMapping("/access-denied")
    public String accessDenied() {
        return "access_denied";
    }
}