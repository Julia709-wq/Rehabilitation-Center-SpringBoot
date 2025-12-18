package com.example.demo.controller;


import com.example.demo.model.Role;
import com.example.demo.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;


@Controller
@RequestMapping("/admin")
public class UserWebController {

    @Autowired
    private UserService userService;


    @GetMapping("/")
    public String home() {return "admin/admin_home";}


    @GetMapping("/users")
    public String listUsers(Model model) {
        model.addAttribute("users", userService.findAll());
        model.addAttribute("roles", Role.values()); // для выпадающего списка
        return "admin/users_list";
    }

    @PostMapping("/users/update-role")
    public String updateRole(@RequestParam Long userId, @RequestParam String role) {
        userService.updateUserRole(userId, role);
        return "redirect:/admin/users_list";
    }

}
