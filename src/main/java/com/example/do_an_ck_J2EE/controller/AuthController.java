package com.example.do_an_ck_J2EE.controller;

import com.example.do_an_ck_J2EE.entity.ForgotPasswordForm;
import com.example.do_an_ck_J2EE.entity.User;
import com.example.do_an_ck_J2EE.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
public class AuthController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @GetMapping("/login")
    public String login(Model model) {
        return "login";
    }

    @GetMapping("/register")
    public String registerPage(Model model) {
        model.addAttribute("user", new User());
        return "register";
    }

    @PostMapping("/register")
    public String register(@ModelAttribute("user") User user, Model model, RedirectAttributes redirectAttributes) {

        if (userRepository.existsByUsername(user.getUsername())) {
            model.addAttribute("error", "Username đã tồn tại");
            return "register";
        }

        if (userRepository.existsByEmail(user.getEmail())) {
            model.addAttribute("error", "Email đã tồn tại");
            return "register";
        }

        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setRole("ROLE_USER");
        user.setEnabled(true);

        try {
            userRepository.save(user);
        } catch (Exception e) {
            e.printStackTrace();
            model.addAttribute("error", "Lỗi khi lưu tài khoản: " + e.getMessage());
            return "register";
        }

        redirectAttributes.addFlashAttribute("successMessage", "Đăng ký thành công. Bạn hãy đăng nhập.");
        return "redirect:/login";
    }

    @GetMapping("/forgot-password")
    public String forgotPasswordPage(Model model) {
        model.addAttribute("form", new ForgotPasswordForm());
        return "forgot-password";
    }

    @PostMapping("/forgot-password")
    public String forgotPassword(@ModelAttribute("form") ForgotPasswordForm form,
                                 Model model,
                                 RedirectAttributes redirectAttributes) {

        if (!form.getNewPassword().equals(form.getConfirmPassword())) {
            model.addAttribute("errorMessage", "Mật khẩu xác nhận không khớp.");
            return "forgot-password";
        }

        User user = userRepository.findByUsernameAndEmail(form.getUsername(), form.getEmail()).orElse(null);

        if (user == null) {
            model.addAttribute("errorMessage", "Không tìm thấy tài khoản khớp với username và email.");
            return "forgot-password";
        }

        user.setPassword(passwordEncoder.encode(form.getNewPassword()));
        userRepository.save(user);

        redirectAttributes.addFlashAttribute("successMessage", "Đổi mật khẩu thành công. Hãy đăng nhập lại.");
        return "redirect:/login";
    }
}