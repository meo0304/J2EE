package com.example.demo.model;

import jakarta.validation.constraints.*;
import lombok.*;
import org.hibernate.validator.constraints.Length;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
public class Product {
    private int id;

    @NotBlank(message = "Tên sản phẩm không được để trống")
    private String name;

    // image sẽ chứa: hoặc "tenfile.jpg" hoặc "https://...."
    @Length(max = 500, message = "Đường dẫn hình ảnh không quá 500 kí tự")
    private String image;

    @NotNull(message = "Giá sản phẩm không được để trống")
    @Min(value = 1, message = "Giá sản phẩm không được nhỏ hơn 1")
    @Max(value = 9999999, message = "Giá sản phẩm không được lớn hơn 9999999")
    private Integer price;

    private Category category;

    // chỉ dùng cho form nhập URL (không lưu DB cũng được, nhưng lưu tạm để binding)
    @Length(max = 500, message = "Link ảnh không quá 500 kí tự")
    private String imageUrl;
}
