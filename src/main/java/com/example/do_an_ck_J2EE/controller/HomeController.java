package com.example.do_an_ck_J2EE.controller;

import com.example.do_an_ck_J2EE.repository.PlantRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@RequiredArgsConstructor
public class HomeController {

    private final PlantRepository plantRepository;

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("plants", plantRepository.findAll());
        return "index";
    }
}