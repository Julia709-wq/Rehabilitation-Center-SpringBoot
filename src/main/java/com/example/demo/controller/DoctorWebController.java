package com.example.demo.controller;

import com.example.demo.model.Appointment;
import com.example.demo.model.Doctor;
import com.example.demo.model.Role;
import com.example.demo.model.User;
import com.example.demo.repository.DoctorRepository;
import com.example.demo.repository.ReferralRepository;
import com.example.demo.repository.ScheduleRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.service.AppointmentService;
import com.example.demo.service.DoctorService;
import com.example.demo.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;


@Controller
@RequestMapping("/doctors")
public class DoctorWebController {
    @Autowired
    private DoctorService doctorService;
    @Autowired
    private DoctorRepository doctorRepository;
    @Autowired
    private AppointmentService appointmentService;
    @Autowired
    private UserService userService;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private ScheduleRepository scheduleRepository;
    @Autowired
    private ReferralRepository referralRepository;


    @GetMapping("/")
    public String home() {
        return "home";
    }

    @GetMapping("/doctors_list")
    public String showDoctorsList(@RequestParam(value = "q", required = false) String q,
                                  @RequestParam(value = "sort", required = false) String sort,
                                  @RequestParam(value = "dir", required = false) String dir,
                                  Model model) {
        var doctors = doctorService.searchDoctors(q, sort, dir);
        model.addAttribute("doctors", doctors);
        model.addAttribute("q", q);
        model.addAttribute("sort", sort);
        model.addAttribute("dir", dir);
        return "doctors/doctors_list";
    }

    @GetMapping("/doctor_detail")
    public String getDoctorDetails(@RequestParam("id") Long id, Model model) {

        Doctor doctor = doctorService.getDoctorById(id);
        List<Appointment> upcomingAppointments = appointmentService.findUpcomingByDoctorId(id);

        model.addAttribute("doctor", doctor);
        model.addAttribute("upcomingAppointments", upcomingAppointments);

        return "/doctors/doctor_detail";
    }

    @GetMapping("/create_doctor")
    public String createDoctor(Model model) {
        model.addAttribute("doctor", new Doctor());
        return "doctors/doctor_form";
    }

    @PostMapping("/create_doctor")
    public String saveDoctor(@ModelAttribute("doctor") Doctor doctor,
                             @RequestParam String password,
                             RedirectAttributes redirectAttributes) {

        // проверяем, что email не занят
        if (userService.emailExists(doctor.getEmail())) {
            redirectAttributes.addFlashAttribute("error", "Пользователь с таким email уже существует");
            return "redirect:/doctors/create_doctor";
        }

        // создаем пользователя для врача
        User user = new User(doctor.getEmail(), password);
        user.setRole(Role.DOCTOR);
        user = userService.save(user); // пароль будет зашифрован в UserServiceImpl

        // связываем врача и пользователя
        doctor.setUser(user);
        doctorRepository.save(doctor);

        user.setDoctor(doctor);
        userService.save(user);

        return "redirect:/doctors/doctors_list";
    }

    @GetMapping("/edit_doctor/{id}")
    public String editDoctor(@PathVariable("id") long id, Model model) {
        Doctor doctor = doctorRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Врача с таким ID нет: " + id));
        model.addAttribute("doctor", doctor);
        return "doctors/doctor_form";
    }

    @PostMapping("/edit_doctor/{id}")
    public String updateDoctor(@PathVariable("id") long id,
                               @ModelAttribute("doctor") Doctor doctor,
                               RedirectAttributes redirectAttributes) {
        Doctor existing = doctorRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Врача с таким ID нет: " + id));

        // если email изменился, проверяем уникальность и обновляем у пользователя
        String newEmail = doctor.getEmail();
        String oldEmail = existing.getEmail();
        if (newEmail != null && !newEmail.equals(oldEmail)) {
            if (userService.emailExists(newEmail)) {
                redirectAttributes.addFlashAttribute("error", "Пользователь с таким email уже существует");
                return "redirect:/doctors/edit_doctor/" + id;
            }
            existing.setEmail(newEmail);
            User user = existing.getUser();
            if (user != null) {
                user.setEmail(newEmail);
                userService.save(user);
            }
        }

        // обновляем остальные поля врача
        existing.setName(doctor.getName());
        existing.setSurname(doctor.getSurname());
        existing.setLastName(doctor.getLastName());
        if (doctor.getBirthDate() != null) {
            existing.setBirthDate(doctor.getBirthDate());
        }
        existing.setPhoneNumber(doctor.getPhoneNumber());
        existing.setSpecialization(doctor.getSpecialization());
        existing.setComment(doctor.getComment());

        doctorRepository.save(existing);
        return "redirect:/doctors/doctors_list";
    }

    @GetMapping("/delete_doctor/{id}")
    public String deleteDoctor(@PathVariable("id") long id, RedirectAttributes redirectAttributes) {
        try {
            Doctor doctor = doctorRepository.findById(id)
                    .orElseThrow(() -> new IllegalArgumentException("Врача с таким ID нет: " + id));

            // 1) удалить все приемы врача
            appointmentService.getAppointmentsByDoctor(id)
                    .forEach(a -> appointmentService.deleteById(a.getId()));

            // 2) удалить все расписания врача
            scheduleRepository.findByDoctorId(id)
                    .forEach(scheduleRepository::delete);

            // 3) удалить все направления, где врач участвует как from/to
            referralRepository.findAll().stream()
                    .filter(r -> r.getFromDoctor().getId() == id || r.getToDoctor().getId() == id)
                    .forEach(referralRepository::delete);

            // 4) удалить самого врача и связанного пользователя
            User user = doctor.getUser();
            doctor.setUser(null);
            doctorRepository.delete(doctor);

            // опционально удалить пользователя врача
            if (user != null) {
                userRepository.deleteById(user.getId());
            }

            redirectAttributes.addFlashAttribute("success", "Врач удален");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Не удалось удалить врача: " + e.getMessage());
        }
        return "redirect:/doctors/doctors_list";
    }
}
