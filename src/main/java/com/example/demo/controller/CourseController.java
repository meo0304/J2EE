package com.example.demo.controller;

import com.example.demo.model.Course;
import com.example.demo.repository.CourseRepository;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class CourseController {

    private final CourseRepository courseRepository;

    public CourseController(CourseRepository courseRepository) {
        this.courseRepository = courseRepository;
    }

    @GetMapping({"/", "/home", "/courses"})
    public String listCourses(@RequestParam(defaultValue = "0") int page,
                              @RequestParam(defaultValue = "") String keyword,
                              Model model) {
        Pageable pageable = PageRequest.of(page, 5);
        Page<Course> coursePage = keyword.isBlank()
                ? courseRepository.findAll(pageable)
                : courseRepository.findByNameContainingIgnoreCase(keyword, pageable);

        model.addAttribute("coursePage", coursePage);
        model.addAttribute("keyword", keyword);
        return "courses";
    }
}