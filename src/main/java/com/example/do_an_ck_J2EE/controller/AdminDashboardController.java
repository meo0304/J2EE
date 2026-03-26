package com.example.do_an_ck_J2EE.controller;

import com.example.do_an_ck_J2EE.entity.Order;
import com.example.do_an_ck_J2EE.repository.OrderRepository;
import com.example.do_an_ck_J2EE.repository.PlantRepository;
import com.example.do_an_ck_J2EE.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.ArrayList;
import java.util.List;

@Controller
@RequiredArgsConstructor
public class AdminDashboardController {

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final PlantRepository plantRepository;

    @GetMapping("/admin")
    public String dashboard(Model model) {

        long totalOrders = orderRepository.count();
        long totalUsers = userRepository.count();
        long totalPlants = plantRepository.count();

        double revenue = orderRepository.findAll()
                .stream()
                .mapToDouble(Order::getTotalAmount)
                .sum();

        List<Object[]> revenueData = orderRepository.getRevenueByDate();
        List<String> labels = new ArrayList<>();
        List<Double> values = new ArrayList<>();

        for (Object[] row : revenueData) {
            labels.add(String.valueOf(row[0]));
            values.add(Double.valueOf(String.valueOf(row[1])));
        }

        model.addAttribute("totalOrders", totalOrders);
        model.addAttribute("totalUsers", totalUsers);
        model.addAttribute("totalPlants", totalPlants);
        model.addAttribute("revenue", revenue);
        model.addAttribute("orders", orderRepository.findAll());

        model.addAttribute("chartLabels", labels);
        model.addAttribute("chartValues", values);

        return "admin/dashboard";
    }
}