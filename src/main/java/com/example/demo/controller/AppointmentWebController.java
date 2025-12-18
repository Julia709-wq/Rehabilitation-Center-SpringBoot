package com.example.demo.controller;

import com.example.demo.model.*;
import com.example.demo.repository.*;
import com.example.demo.service.AppointmentService;
import com.example.demo.service.PatientService;
import com.example.demo.service.ScheduleService;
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
@RequestMapping("/appointments")
public class AppointmentWebController {
    @Autowired
    private AppointmentService appointmentService;
    @Autowired
    private AppointmentRepository appointmentRepository;
    @Autowired
    private PatientService patientService;
    @Autowired
    private ScheduleService scheduleService;
    @Autowired
    private ReferralRepository referralRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private DoctorRepository doctorRepository;

    @GetMapping("/")
    public String home(){
        return "home";
    }

    @GetMapping("/appointments_list")
    public String showAppointmentsList(Model model){
        model.addAttribute("appointments", appointmentService.getAllAppoints());
        return "appointments/appointments_list";
    }

    @GetMapping("/book/{scheduleId}")
    public String showBookAppointmentForm(@PathVariable("scheduleId") Long scheduleId, Model model) {
        Schedule schedule = scheduleService.getScheduleWithDoctor(scheduleId);
        if (schedule == null) {
            return "redirect:/schedules/schedules_list?error=schedule_not_found";
        }

        // Получаем текущего пользователя
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();
        User currentUser = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Пользователь не найден"));

        // Проверяем права доступа
        boolean isManager = auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_MANAGER"));
        boolean isDoctor = auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_DOCTOR"));

        // Если не менеджер, проверяем, что это врач и он записывает к себе
        if (!isManager) {
            if (!isDoctor) {
                return "redirect:/schedules/schedules_list?error=access_denied";
            }
            Optional<Doctor> doctorOpt = doctorRepository.findByUser(currentUser);
            if (doctorOpt.isEmpty() || doctorOpt.get().getId() != schedule.getDoctor().getId()) {
                return "redirect:/schedules/schedules_list?error=access_denied";
            }
        }

        model.addAttribute("schedule", schedule);
        model.addAttribute("patients", patientService.getAllPatients());
        
        // Получаем активные направления для выбора (если менеджер)
        if (isManager) {
            model.addAttribute("referrals", referralRepository.findAll()
                    .stream()
                    .filter(r -> r.getStatus() == Referral.ReferralStatus.ACTIVE)
                    .toList());
        }

        // Получаем существующие записи для этого расписания
        List<Appointment> existingAppointments = appointmentService.getAppointmentsBySchedule(scheduleId);
        model.addAttribute("existingAppointments", existingAppointments);

        return "appointments/book_appointment";
    }

    @PostMapping("/book/{scheduleId}")
    public String bookAppointment(@PathVariable("scheduleId") Long scheduleId,
                                  @RequestParam("patientId") Long patientId,
                                  @RequestParam(value = "referralId", required = false) Long referralId,
                                  @RequestParam("appointmentTime") String appointmentTimeStr,
                                  @RequestParam(value = "comments", required = false) String comments,
                                  RedirectAttributes redirectAttributes) {
        try {
            // Получаем текущего пользователя
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            String email = auth.getName();
            User currentUser = userRepository.findByEmail(email)
                    .orElseThrow(() -> new IllegalArgumentException("Пользователь не найден"));

            // Проверяем права доступа
            boolean isManager = auth.getAuthorities().stream()
                    .anyMatch(a -> a.getAuthority().equals("ROLE_MANAGER"));
            boolean isDoctor = auth.getAuthorities().stream()
                    .anyMatch(a -> a.getAuthority().equals("ROLE_DOCTOR"));

            Schedule schedule = scheduleService.getScheduleWithDoctor(scheduleId);
            if (schedule == null) {
                redirectAttributes.addFlashAttribute("error", "Расписание не найдено");
                return "redirect:/schedules/schedules_list";
            }

            // Если не менеджер, проверяем, что это врач и он записывает к себе
            if (!isManager) {
                if (!isDoctor) {
                    redirectAttributes.addFlashAttribute("error", "Недостаточно прав для записи");
                    return "redirect:/schedules/schedules_list";
                }
                Optional<Doctor> doctorOpt = doctorRepository.findByUser(currentUser);
                if (doctorOpt.isEmpty() || doctorOpt.get().getId() != schedule.getDoctor().getId()) {
                    // Врач пытается записать к другому врачу: предлагаем выписать направление
                    redirectAttributes.addFlashAttribute(
                            "error",
                            "Вы можете записывать пациентов только к себе. Для записи к другому врачу выпишите направление."
                    );
                    return "redirect:/referrals/create_referral?patientId=" + patientId;
                }
            }

            // Парсим время
            LocalDateTime appointmentTime = LocalDateTime.parse(appointmentTimeStr);

            // Создаем запись
            Appointment appointment = appointmentService.createAppointment(
                    scheduleId, patientId, referralId, appointmentTime, comments, currentUser.getId());

            redirectAttributes.addFlashAttribute("success", "Запись успешно создана");
            return "redirect:/appointments/appointments_list";
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/appointments/book/" + scheduleId;
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Ошибка при создании записи: " + e.getMessage());
            return "redirect:/appointments/book/" + scheduleId;
        }
    }

    @GetMapping("/edit/{id}")
    public String editAppointment(@PathVariable("id") long id, Model model) {
        Appointment appointment = appointmentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Приема с таким ID нет: " + id));
        model.addAttribute("appointment", appointment);
        return "appointments/appointment_form";
    }

    @PostMapping("/edit/{id}")
    public String updateAppointment(@PathVariable("id") long id, 
                                   @ModelAttribute("appointment") Appointment appointment) {
        Appointment existing = appointmentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Приема с таким ID нет: " + id));

        // обновляем только изменяемые поля
        existing.setStatus(appointment.getStatus());
        existing.setComment(appointment.getComment());

        appointmentRepository.save(existing);
        return "redirect:/appointments/appointments_list";
    }

    @GetMapping("/delete/{id}")
    public String deleteAppointment(@PathVariable("id") long id, RedirectAttributes redirectAttributes) {
        try {
            Appointment appointment = appointmentRepository.findById(id)
                    .orElseThrow(() -> new IllegalArgumentException("Приема с таким ID нет: " + id));
            
            // Если есть направление, можно вернуть его статус в ACTIVE
            if (appointment.getReferral() != null && 
                appointment.getReferral().getStatus() == Referral.ReferralStatus.USED) {
                Referral referral = appointment.getReferral();
                referral.setStatus(Referral.ReferralStatus.ACTIVE);
                referralRepository.save(referral);
            }
            
            appointmentRepository.delete(appointment);
            redirectAttributes.addFlashAttribute("success", "Запись удалена");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Ошибка при удалении: " + e.getMessage());
        }
        return "redirect:/appointments/appointments_list";
    }
}
