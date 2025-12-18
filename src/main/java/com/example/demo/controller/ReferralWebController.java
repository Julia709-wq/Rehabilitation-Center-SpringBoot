package com.example.demo.controller;

import com.example.demo.model.*;
import com.example.demo.repository.*;
import com.example.demo.service.DoctorService;
import com.example.demo.service.PatientService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/referrals")
public class ReferralWebController {
    @Autowired
    private ReferralRepository referralRepository;
    @Autowired
    private PatientService patientService;
    @Autowired
    private DoctorService doctorService;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private DoctorRepository doctorRepository;

    @GetMapping("/")
    public String home() {
        return "home";
    }

    @GetMapping("/referrals_list")
    public String showReferralsList(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();
        User currentUser = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Пользователь не найден"));

        boolean isManager = auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_MANAGER"));

        List<Referral> referrals;
        if (isManager) {
            // Менеджер видит все направления
            referrals = referralRepository.findAll();
        } else {
            // Врач видит только свои направления (как fromDoctor)
            Optional<Doctor> doctorOpt = doctorRepository.findByUser(currentUser);
            if (doctorOpt.isPresent()) {
                referrals = referralRepository.findAll().stream()
                        .filter(r -> r.getFromDoctor().getId() == doctorOpt.get().getId() ||
                                   r.getToDoctor().getId() == doctorOpt.get().getId())
                        .toList();
            } else {
                referrals = List.of();
            }
        }

        model.addAttribute("referrals", referrals);
        return "referrals/referrals_list";
    }

    @GetMapping("/create_referral")
    public String showCreateReferralForm(@RequestParam(value = "patientId", required = false) Long patientId, Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();
        User currentUser = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Пользователь не найден"));

        Optional<Doctor> doctorOpt = doctorRepository.findByUser(currentUser);
        if (doctorOpt.isEmpty()) {
            return "redirect:/referrals/referrals_list?error=doctor_not_found";
        }

        Referral referral = new Referral();
        if (patientId != null) {
            Patient patient = patientService.findById(patientId);
            if (patient != null) {
                referral.setPatient(patient);
            }
        }

        model.addAttribute("referral", referral);
        model.addAttribute("patients", patientService.getAllPatients());
        model.addAttribute("doctors", doctorService.getAllDoctors());
        model.addAttribute("currentDoctor", doctorOpt.get());
        return "referrals/referral_form";
    }

    @PostMapping("/create_referral")
    public String createReferral(@ModelAttribute("referral") Referral referral,
                                @RequestParam("patientId") Long patientId,
                                @RequestParam("toDoctorId") Long toDoctorId,
                                RedirectAttributes redirectAttributes) {
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            String email = auth.getName();
            User currentUser = userRepository.findByEmail(email)
                    .orElseThrow(() -> new IllegalArgumentException("Пользователь не найден"));

            Optional<Doctor> fromDoctorOpt = doctorRepository.findByUser(currentUser);
            if (fromDoctorOpt.isEmpty()) {
                redirectAttributes.addFlashAttribute("error", "Врач не найден");
                return "redirect:/referrals/referrals_list";
            }

            Patient patient = patientService.findById(patientId);
            if (patient == null) {
                redirectAttributes.addFlashAttribute("error", "Пациент не найден");
                return "redirect:/referrals/create_referral";
            }

            Doctor toDoctor = doctorService.getDoctorById(toDoctorId);
            if (toDoctor == null) {
                redirectAttributes.addFlashAttribute("error", "Врач не найден");
                return "redirect:/referrals/create_referral";
            }

            if (fromDoctorOpt.get().getId() == toDoctorId) {
                redirectAttributes.addFlashAttribute("error", "Нельзя выписать направление самому себе");
                return "redirect:/referrals/create_referral";
            }

            referral.setPatient(patient);
            referral.setFromDoctor(fromDoctorOpt.get());
            referral.setToDoctor(toDoctor);
            referral.setStatus(Referral.ReferralStatus.ACTIVE);
            referral.setCreatedAt(LocalDateTime.now());

            referralRepository.save(referral);
            redirectAttributes.addFlashAttribute("success", "Направление успешно создано");
            return "redirect:/referrals/referrals_list";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Ошибка при создании направления: " + e.getMessage());
            return "redirect:/referrals/create_referral";
        }
    }

    @GetMapping("/edit/{id}")
    public String editReferral(@PathVariable("id") long id, Model model, RedirectAttributes redirectAttributes) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();
        User currentUser = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Пользователь не найден"));

        Referral referral = referralRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Направление не найдено"));

        boolean isManager = auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_MANAGER"));

        // Проверяем права: только менеджер или врач, который создал направление
        if (!isManager) {
            Optional<Doctor> doctorOpt = doctorRepository.findByUser(currentUser);
            if (doctorOpt.isEmpty() || referral.getFromDoctor().getId() != doctorOpt.get().getId()) {
                redirectAttributes.addFlashAttribute("error", "Вы можете редактировать только свои направления");
                return "redirect:/referrals/referrals_list";
            }
        }

        model.addAttribute("referral", referral);
        model.addAttribute("patients", patientService.getAllPatients());
        model.addAttribute("doctors", doctorService.getAllDoctors());
        return "referrals/referral_form";
    }

    @PostMapping("/edit/{id}")
    public String updateReferral(@PathVariable("id") long id,
                                @ModelAttribute("referral") Referral referral,
                                @RequestParam("patientId") Long patientId,
                                @RequestParam("toDoctorId") Long toDoctorId,
                                RedirectAttributes redirectAttributes) {
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            String email = auth.getName();
            User currentUser = userRepository.findByEmail(email)
                    .orElseThrow(() -> new IllegalArgumentException("Пользователь не найден"));

            Referral existingReferral = referralRepository.findById(id)
                    .orElseThrow(() -> new IllegalArgumentException("Направление не найдено"));

            boolean isManager = auth.getAuthorities().stream()
                    .anyMatch(a -> a.getAuthority().equals("ROLE_MANAGER"));

            // Проверяем права
            if (!isManager) {
                Optional<Doctor> doctorOpt = doctorRepository.findByUser(currentUser);
                if (doctorOpt.isEmpty() || existingReferral.getFromDoctor().getId() != doctorOpt.get().getId()) {
                    redirectAttributes.addFlashAttribute("error", "Вы можете редактировать только свои направления");
                    return "redirect:/referrals/referrals_list";
                }
            }

            Patient patient = patientService.findById(patientId);
            Doctor toDoctor = doctorService.getDoctorById(toDoctorId);

            referral.setId(id);
            referral.setPatient(patient);
            referral.setFromDoctor(existingReferral.getFromDoctor()); // Не меняем врача, который создал
            referral.setToDoctor(toDoctor);
            referral.setCreatedAt(existingReferral.getCreatedAt());

            referralRepository.save(referral);
            redirectAttributes.addFlashAttribute("success", "Направление успешно обновлено");
            return "redirect:/referrals/referrals_list";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Ошибка при обновлении направления: " + e.getMessage());
            return "redirect:/referrals/edit/" + id;
        }
    }

    @GetMapping("/delete/{id}")
    public String deleteReferral(@PathVariable("id") long id, RedirectAttributes redirectAttributes) {
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            String email = auth.getName();
            User currentUser = userRepository.findByEmail(email)
                    .orElseThrow(() -> new IllegalArgumentException("Пользователь не найден"));

            Referral referral = referralRepository.findById(id)
                    .orElseThrow(() -> new IllegalArgumentException("Направление не найдено"));

            boolean isManager = auth.getAuthorities().stream()
                    .anyMatch(a -> a.getAuthority().equals("ROLE_MANAGER"));

            // Проверяем права
            if (!isManager) {
                Optional<Doctor> doctorOpt = doctorRepository.findByUser(currentUser);
                if (doctorOpt.isEmpty() || referral.getFromDoctor().getId() != doctorOpt.get().getId()) {
                    redirectAttributes.addFlashAttribute("error", "Вы можете удалять только свои направления");
                    return "redirect:/referrals/referrals_list";
                }
            }

            referralRepository.delete(referral);
            redirectAttributes.addFlashAttribute("success", "Направление удалено");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Ошибка при удалении: " + e.getMessage());
        }
        return "redirect:/referrals/referrals_list";
    }
}

