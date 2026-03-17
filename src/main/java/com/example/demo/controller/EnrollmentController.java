package com.example.demo.controller;

import com.example.demo.model.Course;
import com.example.demo.model.Enrollment;
import com.example.demo.model.Student;
import com.example.demo.repository.CourseRepository;
import com.example.demo.repository.EnrollmentRepository;
import com.example.demo.repository.StudentRepository;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@Controller
public class EnrollmentController {

    private final EnrollmentRepository enrollmentRepository;
    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;

    public EnrollmentController(EnrollmentRepository enrollmentRepository,
                                StudentRepository studentRepository,
                                CourseRepository courseRepository) {
        this.enrollmentRepository = enrollmentRepository;
        this.studentRepository = studentRepository;
        this.courseRepository = courseRepository;
    }

    @PostMapping("/enroll/{courseId}")
    public String enroll(@PathVariable Integer courseId, Authentication authentication) {
        Student student = studentRepository.findByUsername(authentication.getName()).orElseThrow();
        Course course = courseRepository.findById(courseId).orElseThrow();

        if (enrollmentRepository.findByStudentAndCourse(student, course).isEmpty()) {
            Enrollment enrollment = new Enrollment();
            enrollment.setStudent(student);
            enrollment.setCourse(course);
            enrollment.setEnrollDate(LocalDate.now());
            enrollmentRepository.save(enrollment);
        }

        return "redirect:/courses";
    }

    @GetMapping("/my-courses")
    public String myCourses(Authentication authentication, Model model) {
        Student student = studentRepository.findByUsername(authentication.getName()).orElseThrow();
        List<Enrollment> enrollments = enrollmentRepository.findByStudent(student);
        model.addAttribute("enrollments", enrollments);
        return "my-courses";
    }
}