package com.example.demo.controller;

import com.example.demo.model.Role;
import com.example.demo.model.Student;
import com.example.demo.repository.RoleRepository;
import com.example.demo.repository.StudentRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class AuthController {

    private final StudentRepository studentRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthController(StudentRepository studentRepository,
                          RoleRepository roleRepository,
                          PasswordEncoder passwordEncoder) {
        this.studentRepository = studentRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping("/register")
    public String showRegisterForm(Model model) {
        model.addAttribute("student", new Student());
        return "register";
    }

    @PostMapping("/register")
    public String register(@ModelAttribute Student student, Model model) {
        if (studentRepository.existsByUsername(student.getUsername())) {
            model.addAttribute("error", "Username đã tồn tại");
            return "register";
        }

        if (studentRepository.existsByEmail(student.getEmail())) {
            model.addAttribute("error", "Email đã tồn tại");
            return "register";
        }

        student.setPassword(passwordEncoder.encode(student.getPassword()));
        Role role = roleRepository.findByName("ROLE_STUDENT").orElseThrow();
        student.getRoles().add(role);
        studentRepository.save(student);

        return "redirect:/login";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }
}