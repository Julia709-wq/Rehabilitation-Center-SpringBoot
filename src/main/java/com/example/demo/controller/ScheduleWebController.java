package com.example.demo.controller;

import com.example.demo.model.Doctor;
import com.example.demo.model.Schedule;
import com.example.demo.model.User;
import com.example.demo.repository.DoctorRepository;
import com.example.demo.repository.ScheduleRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.service.DoctorService;
import com.example.demo.service.ScheduleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;


@Controller
@RequestMapping("/schedules")
public class ScheduleWebController {

    @Autowired
    private ScheduleService scheduleService;
    @Autowired
    private ScheduleRepository scheduleRepository;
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

    @GetMapping("/schedules_list")
    public String showSchedulesList(Model model) {
        List<Schedule> schedules = scheduleService.getAllSchedulesWithDoctors();

        // Сортируем расписание по дням недели и времени начала
        schedules.sort(Comparator
                .comparingInt((Schedule s) -> getDayOrder(s.getDay()))
                .thenComparing(Schedule::getStartTime));

        model.addAttribute("schedules", schedules);
        return "schedules/schedules_list";
    }

    /**
     * Порядок дней недели для сортировки (Пн ... Вс).
     */
    private int getDayOrder(String day) {
        if (day == null) return 99;
        return switch (day) {
            case "Понедельник" -> 1;
            case "Вторник" -> 2;
            case "Среда" -> 3;
            case "Четверг" -> 4;
            case "Пятница" -> 5;
            case "Суббота" -> 6;
            case "Воскресенье" -> 7;
            default -> 99;
        };
    }

    @GetMapping("/create_schedule")
    public String createSchedule(Model model) {
        model.addAttribute("schedule", new Schedule());
        model.addAttribute("doctors", doctorService.getAllDoctors());
        return "schedules/schedule_form";
    }

    @GetMapping("/schedule_form")
    public String showScheduleForm(Model model) {
        model.addAttribute("schedule", new Schedule());
        model.addAttribute("doctors", doctorService.getAllDoctors());
        return "schedules/schedule_form";
    }

    @PostMapping("/create_schedule")
    public String saveSchedule(@ModelAttribute("schedule") Schedule schedule,
                               @RequestParam("doctorId") Long doctorId) {
        Doctor doctor = doctorService.getDoctorById(doctorId);
        schedule.setDoctor(doctor);

        scheduleRepository.save(schedule);
        return "redirect:/schedules/schedules_list";
    }

    @GetMapping("/edit_schedule/{id}")
    public String editSchedule(@PathVariable("id") long id, Model model) {
        Schedule schedule = scheduleRepository.findByIdWithDoctor(id)
                .orElseThrow(()-> new IllegalArgumentException("Расписание не найдено."));
        model.addAttribute("schedule", schedule);
        model.addAttribute("doctors", doctorService.getAllDoctors());
        return "schedules/schedule_form";
    }

    @GetMapping("/edit/{id}")
    public String editScheduleShort(@PathVariable("id") long id, Model model) {
        Schedule schedule = scheduleRepository.findByIdWithDoctor(id)
                .orElseThrow(()-> new IllegalArgumentException("Расписание не найдено."));
        model.addAttribute("schedule", schedule);
        model.addAttribute("doctors", doctorService.getAllDoctors());
        return "schedules/schedule_form";
    }

    @PostMapping("/edit_schedule/{id}")
    public String updateSchedule(@PathVariable("id") long id,
                                 @ModelAttribute("schedule") Schedule schedule,
                                 @RequestParam("doctorId") Long doctorId) {
        Doctor doctor = doctorService.getDoctorById(doctorId);

        schedule.setId(id);
        schedule.setDoctor(doctor);
        scheduleRepository.save(schedule);
        return "redirect:/schedules/schedules_list";
    }

    @GetMapping("/delete_schedule/{id}")
    public String deleteSchedule(@PathVariable("id") long id) {
        scheduleService.deleteSchedule(id);
        return "redirect:/schedules/schedules_list";
    }

    @GetMapping("/delete/{id}")
    public String deleteScheduleShort(@PathVariable("id") long id) {
        scheduleService.deleteSchedule(id);
        return "redirect:/schedules/schedules_list";
    }

    @GetMapping("/schedule_detail/{id}")
    public String showScheduleDetail(@PathVariable("id") long id, Model model) {
        Schedule schedule = scheduleService.getScheduleWithDoctor(id);
        model.addAttribute("schedule", schedule);
        return "schedules/schedule_detail";
    }

    @GetMapping("/book_appointment/{scheduleId}")
    public String showBookAppointmentForm(@PathVariable("scheduleId") long scheduleId, Model model) {
        Schedule schedule = scheduleService.getScheduleWithDoctor(scheduleId);
        model.addAttribute("schedule", schedule);
        return "schedules/book_appointment";
    }

    // Методы для врача - управление своим расписанием
    @GetMapping("/my_schedule")
    public String showMySchedule(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();
        User currentUser = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Пользователь не найден"));
        
        Optional<Doctor> doctorOpt = doctorRepository.findByUser(currentUser);
        if (doctorOpt.isEmpty()) {
            return "redirect:/schedules/schedules_list?error=doctor_not_found";
        }
        
        Doctor doctor = doctorOpt.get();
        List<Schedule> schedules = scheduleRepository.findAll().stream()
                .filter(s -> s.getDoctor().getId() == doctor.getId())
                .toList();
        
        model.addAttribute("schedules", schedules);
        model.addAttribute("doctor", doctor);
        return "schedules/my_schedule_list";
    }

    @GetMapping("/my_schedule_form")
    public String showMyScheduleForm(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();
        User currentUser = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Пользователь не найден"));
        
        Optional<Doctor> doctorOpt = doctorRepository.findByUser(currentUser);
        if (doctorOpt.isEmpty()) {
            return "redirect:/schedules/my_schedule?error=doctor_not_found";
        }
        
        model.addAttribute("schedule", new Schedule());
        model.addAttribute("doctor", doctorOpt.get());
        model.addAttribute("isDoctor", true);
        return "schedules/my_schedule_form";
    }

    @PostMapping("/my_schedule/create")
    public String createMySchedule(@ModelAttribute("schedule") Schedule schedule,
                                   RedirectAttributes redirectAttributes) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();
        User currentUser = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Пользователь не найден"));
        
        Optional<Doctor> doctorOpt = doctorRepository.findByUser(currentUser);
        if (doctorOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Врач не найден");
            return "redirect:/schedules/my_schedule";
        }
        
        schedule.setDoctor(doctorOpt.get());
        scheduleRepository.save(schedule);
        redirectAttributes.addFlashAttribute("success", "Расписание успешно создано");
        return "redirect:/schedules/my_schedule";
    }

    @GetMapping("/my_schedule/edit/{id}")
    public String editMySchedule(@PathVariable("id") long id, Model model, RedirectAttributes redirectAttributes) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();
        User currentUser = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Пользователь не найден"));
        
        Optional<Doctor> doctorOpt = doctorRepository.findByUser(currentUser);
        if (doctorOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Врач не найден");
            return "redirect:/schedules/my_schedule";
        }
        
        Schedule schedule = scheduleRepository.findByIdWithDoctor(id)
                .orElseThrow(() -> new IllegalArgumentException("Расписание не найдено"));
        
        // Проверяем, что расписание принадлежит текущему врачу
        if (schedule.getDoctor().getId() != doctorOpt.get().getId()) {
            redirectAttributes.addFlashAttribute("error", "Вы можете редактировать только свое расписание");
            return "redirect:/schedules/my_schedule";
        }
        
        model.addAttribute("schedule", schedule);
        model.addAttribute("doctor", doctorOpt.get());
        model.addAttribute("isDoctor", true);
        return "schedules/my_schedule_form";
    }

    @PostMapping("/my_schedule/edit/{id}")
    public String updateMySchedule(@PathVariable("id") long id,
                                   @ModelAttribute("schedule") Schedule schedule,
                                   RedirectAttributes redirectAttributes) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();
        User currentUser = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Пользователь не найден"));
        
        Optional<Doctor> doctorOpt = doctorRepository.findByUser(currentUser);
        if (doctorOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Врач не найден");
            return "redirect:/schedules/my_schedule";
        }
        
        Schedule existingSchedule = scheduleRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Расписание не найдено"));
        
        // Проверяем, что расписание принадлежит текущему врачу
        if (existingSchedule.getDoctor().getId() != doctorOpt.get().getId()) {
            redirectAttributes.addFlashAttribute("error", "Вы можете редактировать только свое расписание");
            return "redirect:/schedules/my_schedule";
        }
        
        schedule.setId(id);
        schedule.setDoctor(doctorOpt.get());
        scheduleRepository.save(schedule);
        redirectAttributes.addFlashAttribute("success", "Расписание успешно обновлено");
        return "redirect:/schedules/my_schedule";
    }

    @GetMapping("/my_schedule/delete/{id}")
    public String deleteMySchedule(@PathVariable("id") long id, RedirectAttributes redirectAttributes) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();
        User currentUser = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Пользователь не найден"));
        
        Optional<Doctor> doctorOpt = doctorRepository.findByUser(currentUser);
        if (doctorOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Врач не найден");
            return "redirect:/schedules/my_schedule";
        }
        
        Schedule schedule = scheduleRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Расписание не найдено"));
        
        // Проверяем, что расписание принадлежит текущему врачу
        if (schedule.getDoctor().getId() != doctorOpt.get().getId()) {
            redirectAttributes.addFlashAttribute("error", "Вы можете удалять только свое расписание");
            return "redirect:/schedules/my_schedule";
        }
        
        scheduleRepository.delete(schedule);
        redirectAttributes.addFlashAttribute("success", "Расписание успешно удалено");
        return "redirect:/schedules/my_schedule";
    }

}
