package com.example.demo.controller;

import com.example.demo.model.Product;
import com.example.demo.service.CategoryService;
import com.example.demo.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@Controller
@RequestMapping("/products")
public class ProductController {

    private final ProductService productService;
    private final CategoryService categoryService;

    public ProductController(ProductService productService, CategoryService categoryService) {
        this.productService = productService;
        this.categoryService = categoryService;
    }

    @GetMapping
    public String index(Model model) {
        model.addAttribute("listproduct", productService.getAll());
        return "product/products";
    }

    @GetMapping("/create")
    public String create(Model model) {
        model.addAttribute("product", new Product());
        model.addAttribute("categories", categoryService.getAll());
        return "product/create";
    }

    @PostMapping("/create")
    public String createPost(
            @Valid @ModelAttribute("product") Product newProduct,
            BindingResult result,
            @RequestParam("category_id") int categoryId,
            @RequestParam("imageProduct") MultipartFile imageProduct,
            Model model
    ) {
        // validate category (nếu bạn muốn bắt buộc chọn)
        if (categoryService.get(categoryId) == null) {
            result.rejectValue("category", "category.invalid", "Vui lòng chọn danh mục");
        }

        // Nếu có lỗi -> quay lại form và hiển thị lỗi
        if (result.hasErrors()) {
            model.addAttribute("categories", categoryService.getAll());
            return "product/create";
        }

        // 1) Nếu user upload file -> dùng file
// 2) Nếu không upload -> nếu nhập URL -> dùng URL
// 3) Nếu cả 2 trống -> image = null (không bắt buộc)

try {
    String fileName = productService.saveImage(imageProduct);
    if (fileName != null) {
        newProduct.setImage(fileName);
    } else if (newProduct.getImageUrl() != null && !newProduct.getImageUrl().trim().isEmpty()) {
        newProduct.setImage(newProduct.getImageUrl().trim());
    } else {
        newProduct.setImage(null);
    }
} catch (Exception e) {
    result.rejectValue("image", "image.invalid", e.getMessage());
    model.addAttribute("categories", categoryService.getAll());
    return "product/create";
}


        newProduct.setCategory(categoryService.get(categoryId));
        productService.add(newProduct);
        return "redirect:/products";
    }

    @GetMapping("/edit/{id}")
    public String edit(@PathVariable int id, Model model) {
        Product found = productService.get(id);
        if (found == null) return "redirect:/products";

        model.addAttribute("product", found);
        model.addAttribute("categories", categoryService.getAll());
        return "product/edit";
    }

    @PostMapping("/edit")
    public String editPost(
            @Valid @ModelAttribute("product") Product editProduct,
            BindingResult result,
            @RequestParam("category_id") int categoryId,
            @RequestParam("imageProduct") MultipartFile imageProduct,
            Model model
    ) {
        if (categoryService.get(categoryId) == null) {
            result.rejectValue("category", "category.invalid", "Vui lòng chọn danh mục");
        }

        if (result.hasErrors()) {
            model.addAttribute("categories", categoryService.getAll());
            return "product/edit";
        }

        // Nếu user upload ảnh mới thì update
        try {
            String fileName = productService.saveImage(imageProduct);
        
            if (fileName != null) {
                // upload mới
                editProduct.setImage(fileName);
            } else if (editProduct.getImageUrl() != null && !editProduct.getImageUrl().trim().isEmpty()) {
                // nhập URL mới
                editProduct.setImage(editProduct.getImageUrl().trim());
            } else {
                // không đổi ảnh -> giữ ảnh cũ
                Product old = productService.get(editProduct.getId());
                if (old != null) editProduct.setImage(old.getImage());
            }
        } catch (Exception e) {
            result.rejectValue("image", "image.invalid", e.getMessage());
            model.addAttribute("categories", categoryService.getAll());
            return "product/edit";
        }
        

        editProduct.setCategory(categoryService.get(categoryId));
        productService.update(editProduct);
        return "redirect:/products";
    }

    @PostMapping("/delete/{id}")
    public String delete(@PathVariable int id) {
        productService.delete(id);
        return "redirect:/products";
    }
}
