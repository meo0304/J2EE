package com.example.do_an_ck_J2EE.controller;

import com.example.do_an_ck_J2EE.entity.CartItem;
import com.example.do_an_ck_J2EE.entity.Order;
import com.example.do_an_ck_J2EE.entity.OrderItem;
import com.example.do_an_ck_J2EE.entity.User;
import com.example.do_an_ck_J2EE.repository.CartItemRepository;
import com.example.do_an_ck_J2EE.repository.OrderItemRepository;
import com.example.do_an_ck_J2EE.repository.OrderRepository;
import com.example.do_an_ck_J2EE.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;
import java.util.List;

@Controller
@RequiredArgsConstructor
@RequestMapping("/order")
public class OrderController {

    private final CartItemRepository cartItemRepository;
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final UserRepository userRepository;

    @PostMapping("/checkout")
    public String checkout(Authentication auth, RedirectAttributes redirectAttributes) {

        String username = auth.getName();
        User user = userRepository.findByUsername(username).orElseThrow();

        List<CartItem> cartItems = cartItemRepository.findByUser(user);

        if (cartItems.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Giỏ hàng đang trống, không thể đặt hàng.");
            return "redirect:/cart";
        }

        double total = cartItems.stream()
                .mapToDouble(item -> item.getPlant().getPrice() * item.getQuantity())
                .sum();

        Order order = Order.builder()
                .user(user)
                .totalAmount(total)
                .status("PENDING")
                .createdAt(LocalDateTime.now())
                .build();

        orderRepository.save(order);

        for (CartItem item : cartItems) {
            OrderItem orderItem = OrderItem.builder()
                    .order(order)
                    .plant(item.getPlant())
                    .quantity(item.getQuantity())
                    .price(item.getPlant().getPrice())
                    .build();

            orderItemRepository.save(orderItem);
        }

        cartItemRepository.deleteAll(cartItems);

        redirectAttributes.addFlashAttribute("successMessage", "Đặt hàng thành công.");
        return "redirect:/";
    }
}