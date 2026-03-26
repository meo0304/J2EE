package com.example.do_an_ck_J2EE.controller;

import com.example.do_an_ck_J2EE.entity.CartItem;
import com.example.do_an_ck_J2EE.entity.Plant;
import com.example.do_an_ck_J2EE.entity.User;
import com.example.do_an_ck_J2EE.repository.CartItemRepository;
import com.example.do_an_ck_J2EE.repository.PlantRepository;
import com.example.do_an_ck_J2EE.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Optional;

@Controller
@RequiredArgsConstructor
@RequestMapping("/cart")
public class CartController {

    private final CartItemRepository cartItemRepository;
    private final PlantRepository plantRepository;
    private final UserRepository userRepository;

    @PostMapping("/add")
    public String addToCart(@RequestParam Long plantId, Authentication auth, RedirectAttributes redirectAttributes) {
        String username = auth.getName();
        User user = userRepository.findByUsername(username).orElseThrow();
        Plant plant = plantRepository.findById(plantId).orElseThrow();

        Optional<CartItem> existingItem = cartItemRepository.findByUserAndPlant(user, plant);

        if (existingItem.isPresent()) {
            CartItem item = existingItem.get();
            item.setQuantity(item.getQuantity() + 1);
            cartItemRepository.save(item);
            redirectAttributes.addFlashAttribute("successMessage", "Đã tăng số lượng \"" + plant.getName() + "\" trong giỏ hàng.");
        } else {
            CartItem item = CartItem.builder()
                    .user(user)
                    .plant(plant)
                    .quantity(1)
                    .build();
            cartItemRepository.save(item);
            redirectAttributes.addFlashAttribute("successMessage", "Đã thêm \"" + plant.getName() + "\" vào giỏ hàng.");
        }

        return "redirect:/cart";
    }

    @GetMapping
    public String viewCart(Model model, Authentication auth) {
        String username = auth.getName();
        User user = userRepository.findByUsername(username).orElseThrow();

        List<CartItem> items = cartItemRepository.findByUser(user);

        double total = items.stream()
                .mapToDouble(item -> item.getPlant().getPrice() * item.getQuantity())
                .sum();

        model.addAttribute("cartItems", items);
        model.addAttribute("total", total);

        return "cart";
    }

    @PostMapping("/increase")
    public String increaseQuantity(@RequestParam Long cartItemId, RedirectAttributes redirectAttributes) {
        CartItem item = cartItemRepository.findById(cartItemId).orElseThrow();
        item.setQuantity(item.getQuantity() + 1);
        cartItemRepository.save(item);
        redirectAttributes.addFlashAttribute("successMessage", "Đã tăng số lượng sản phẩm.");
        return "redirect:/cart";
    }

    @PostMapping("/decrease")
    public String decreaseQuantity(@RequestParam Long cartItemId, RedirectAttributes redirectAttributes) {
        CartItem item = cartItemRepository.findById(cartItemId).orElseThrow();

        if (item.getQuantity() > 1) {
            item.setQuantity(item.getQuantity() - 1);
            cartItemRepository.save(item);
            redirectAttributes.addFlashAttribute("successMessage", "Đã giảm số lượng sản phẩm.");
        } else {
            cartItemRepository.delete(item);
            redirectAttributes.addFlashAttribute("successMessage", "Sản phẩm đã được xóa khỏi giỏ hàng.");
        }

        return "redirect:/cart";
    }

    @PostMapping("/remove")
    public String removeItem(@RequestParam Long cartItemId, RedirectAttributes redirectAttributes) {
        cartItemRepository.deleteById(cartItemId);
        redirectAttributes.addFlashAttribute("successMessage", "Đã xóa sản phẩm khỏi giỏ hàng.");
        return "redirect:/cart";
    }
}