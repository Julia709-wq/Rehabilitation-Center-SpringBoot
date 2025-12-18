package com.example.demo.controller;

import com.example.demo.model.*;
import com.example.demo.repository.*;
import com.example.demo.service.MedicalRecordService;
import com.example.demo.service.PatientService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;
import java.util.Optional;

@Controller
@RequestMapping("/records")
public class MedicalRecordWebController {
    @Autowired
    private MedicalRecordService medicalRecordService;
    @Autowired
    private MedicalRecordRepository medicalRecordRepository;
    @Autowired
    private PatientService patientService;


    @GetMapping("/")
    public String home() {
        return "home";
    }

    @GetMapping("/records_list")
    public String showDoctorsList(Model model) {
        model.addAttribute("records", medicalRecordService.getAllRecords());
        return "records/records_list";
    }

    @GetMapping("/create_record")
    public String createMedicalRecord(Model model) {
        model.addAttribute("record", new MedicalRecord());
        model.addAttribute("patients", patientService.getAllPatients());
        return "records/record_form";
    }

    @GetMapping("/create_for_patient/{patientId}")
    public String createMedicalRecordForPatient(@PathVariable("patientId") Long patientId, Model model) {
        Patient patient = patientService.findById(patientId);
        if (patient == null) {
            return "redirect:/patients/patients_list?error=patient_not_found";
        }

        MedicalRecord record = new MedicalRecord();
        record.setPatient(patient);
        model.addAttribute("record", record);
        model.addAttribute("patient", patient);
        return "records/record_form";
    }

    @PostMapping("/create_record")
    public String saveMedicalRecord(@RequestParam("patientId") Long patientId,
                                   @RequestParam(value = "diagnosis", required = false) String diagnosis,
                                   @RequestParam(value = "history", required = false) String history,
                                   @RequestParam(value = "recs", required = false) String recs,
                                   RedirectAttributes redirectAttributes) {
        try {
            Patient patient = patientService.findById(patientId);
            if (patient == null) {
                redirectAttributes.addFlashAttribute("error", "Пациент не найден");
                return "redirect:/records/create_record";
            }

            // Проверяем, нет ли уже карты у этого пациента
            Optional<MedicalRecord> existing = medicalRecordService.findByPatientId(patientId);
            if (existing.isPresent()) {
                redirectAttributes.addFlashAttribute("error", "У этого пациента уже есть медицинская карта. Используйте редактирование.");
                return "redirect:/records/edit_for_patient/" + patientId;
            }

            MedicalRecord medicalRecord = new MedicalRecord();
            medicalRecord.setPatient(patient);
            medicalRecord.setDiagnosis(diagnosis);
            medicalRecord.setHistory(history);
            medicalRecord.setRecs(recs);
            medicalRecord.setCreatedAt(LocalDateTime.now());
            medicalRecord.setUpdatedAt(LocalDateTime.now());
            medicalRecordRepository.save(medicalRecord);
            redirectAttributes.addFlashAttribute("success", "Медицинская карта успешно создана");
            return "redirect:/records/records_list";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Ошибка при создании карты: " + e.getMessage());
            return "redirect:/records/create_record";
        }
    }

    @GetMapping("/edit_record/{id}")
    public String editMedicalRecord(@PathVariable("id") long id, Model model, RedirectAttributes redirectAttributes) {
        MedicalRecord medicalRecord = medicalRecordRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Медицинская карта с таким ID не найдена: " + id));
        
        // Проверяем права доступа
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        boolean isManager = auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_MANAGER"));
        
        // Врач и менеджер могут редактировать
        model.addAttribute("record", medicalRecord);
        model.addAttribute("patient", medicalRecord.getPatient());
        return "records/record_form";
    }

    @GetMapping("/edit_for_patient/{patientId}")
    public String editMedicalRecordForPatient(@PathVariable("patientId") Long patientId, Model model, RedirectAttributes redirectAttributes) {
        Patient patient = patientService.findById(patientId);
        if (patient == null) {
            redirectAttributes.addFlashAttribute("error", "Пациент не найден");
            return "redirect:/patients/patients_list";
        }

        Optional<MedicalRecord> recordOpt = medicalRecordService.findByPatientId(patientId);
        if (recordOpt.isEmpty()) {
            // Если карты нет, создаем новую
            return "redirect:/records/create_for_patient/" + patientId;
        }

        model.addAttribute("record", recordOpt.get());
        model.addAttribute("patient", patient);
        return "records/record_form";
    }

    @PostMapping("/edit_record/{id}")
    public String updateMedicalRecord(@PathVariable("id") long id,
                                     @RequestParam(value = "diagnosis", required = false) String diagnosis,
                                     @RequestParam(value = "history", required = false) String history,
                                     @RequestParam(value = "recs", required = false) String recs,
                                     RedirectAttributes redirectAttributes) {
        try {
            MedicalRecord existing = medicalRecordRepository.findById(id)
                    .orElseThrow(() -> new IllegalArgumentException("Медицинская карта не найдена"));

            existing.setDiagnosis(diagnosis);
            existing.setHistory(history);
            existing.setRecs(recs);
            existing.setUpdatedAt(LocalDateTime.now());
            medicalRecordRepository.save(existing);
            redirectAttributes.addFlashAttribute("success", "Медицинская карта успешно обновлена");
            return "redirect:/records/records_list";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Ошибка при обновлении: " + e.getMessage());
            return "redirect:/records/edit_record/" + id;
        }
    }

    @GetMapping("/delete_record/{id}")
    public String deleteMedicalRecord(@PathVariable("id") long id) {
        MedicalRecord medicalRecord = medicalRecordRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Направления с таким ID нет: " + id));
        medicalRecordRepository.delete(medicalRecord);
        return "redirect:/records/records_list";
    }
}
