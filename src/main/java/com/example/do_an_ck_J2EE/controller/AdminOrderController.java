package com.example.do_an_ck_J2EE.controller;

import com.example.do_an_ck_J2EE.entity.Order;
import com.example.do_an_ck_J2EE.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.ui.Model;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
@RequestMapping("/admin/orders")
public class AdminOrderController {

    private final OrderRepository orderRepository;

    @GetMapping
    public String listOrders(Model model) {
        model.addAttribute("orders", orderRepository.findAll());
        return "admin/orders";
    }

    @PostMapping("/update-status")
    public String updateStatus(@RequestParam Long id,
                               @RequestParam String status,
                               RedirectAttributes redirectAttributes) {

        Order order = orderRepository.findById(id).orElseThrow();

        order.setStatus(status);
        orderRepository.save(order);

        redirectAttributes.addFlashAttribute("successMessage",
                "Cập nhật trạng thái đơn #" + id + " thành " + status);

        return "redirect:/admin/orders";
    }
}