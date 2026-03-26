package com.example.do_an_ck_J2EE.controller;

import com.example.do_an_ck_J2EE.entity.User;
import com.example.do_an_ck_J2EE.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.ui.Model;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
@RequestMapping("/admin/users")
public class AdminUserController {

    private final UserRepository userRepository;

    @GetMapping
    public String listUsers(Model model) {
        model.addAttribute("users", userRepository.findAll());
        return "admin/users";
    }

    @PostMapping("/toggle-status")
    public String toggleStatus(@RequestParam Long id, RedirectAttributes redirectAttributes) {
        User user = userRepository.findById(id).orElseThrow();

        user.setEnabled(!user.getEnabled());
        userRepository.save(user);

        if (user.getEnabled()) {
            redirectAttributes.addFlashAttribute("successMessage", "Đã mở khóa user: " + user.getUsername());
        } else {
            redirectAttributes.addFlashAttribute("successMessage", "Đã khóa user: " + user.getUsername());
        }

        return "redirect:/admin/users";
    }

    @PostMapping("/toggle-role")
    public String toggleRole(@RequestParam Long id, RedirectAttributes redirectAttributes) {
        User user = userRepository.findById(id).orElseThrow();

        if ("ROLE_ADMIN".equals(user.getRole())) {
            user.setRole("ROLE_USER");
            redirectAttributes.addFlashAttribute("successMessage", "Đã chuyển " + user.getUsername() + " thành USER");
        } else {
            user.setRole("ROLE_ADMIN");
            redirectAttributes.addFlashAttribute("successMessage", "Đã chuyển " + user.getUsername() + " thành ADMIN");
        }

        userRepository.save(user);
        return "redirect:/admin/users";
    }

    @PostMapping("/delete")
    public String deleteUser(@RequestParam Long id, RedirectAttributes redirectAttributes) {
        User user = userRepository.findById(id).orElseThrow();
        userRepository.delete(user);
        redirectAttributes.addFlashAttribute("successMessage", "Đã xóa user: " + user.getUsername());
        return "redirect:/admin/users";
    }
}