package com.example.demo.service;

import com.example.demo.model.Product;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

@Service
public class ProductService {
    private final List<Product> products = new ArrayList<>();
    private int nextId = 1;

    public List<Product> getAll() {
        return products;
    }

    public Product get(int id) {
        return products.stream().filter(p -> p.getId() == id).findFirst().orElse(null);
    }

    public void add(Product product) {
        product.setId(nextId++);
        products.add(product);
    }

    public void update(Product product) {
        Product existing = get(product.getId());
        if (existing != null) {
            int index = products.indexOf(existing);
            products.set(index, product);
        }
    }

    public void delete(int id) {
        products.removeIf(p -> p.getId() == id);
    }

    public String saveImage(MultipartFile imageProduct) throws IOException {
        if (imageProduct == null || imageProduct.isEmpty()) return null;
    
        String contentType = imageProduct.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            throw new IllegalArgumentException("Tệp tải lên không phải là hình ảnh!");
        }
    
        // Lưu vào thư mục runtime: ./uploads (cùng cấp pom.xml)
        Path uploadDir = Paths.get(System.getProperty("user.dir"), "uploads");
        if (Files.notExists(uploadDir)) Files.createDirectories(uploadDir);
    
        String original = imageProduct.getOriginalFilename();
        String ext = (original != null && original.contains("."))
                ? original.substring(original.lastIndexOf("."))
                : "";
    
        String newFileName = java.util.UUID.randomUUID() + ext;
        Path filePath = uploadDir.resolve(newFileName);
    
        Files.copy(imageProduct.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);
        return newFileName; // trả về tên file để ghép /images/<tenfile>
    }
    
}
