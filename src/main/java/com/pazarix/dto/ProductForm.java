package com.pazarix.dto;

import com.pazarix.entity.Product;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public class ProductForm {
    private Long id;

    @NotBlank(message = "Ürün adı zorunludur")
    @Size(max = 120, message = "Ürün adı en fazla 120 karakter olabilir")
    private String name;

    @Size(max = 2000, message = "Açıklama en fazla 2000 karakter olabilir")
    private String description;

    @NotNull(message = "Fiyat zorunludur")
    @DecimalMin(value = "0.01", message = "Fiyat 0'dan büyük olmalıdır")
    @Digits(integer = 8, fraction = 2, message = "Geçersiz fiyat")
    private BigDecimal price;

    @NotNull(message = "Stok zorunludur")
    @Min(value = 0, message = "Stok negatif olamaz")
    @Max(value = 100000, message = "Stok çok büyük")
    private Integer stock;

    @NotNull(message = "Kategori seçiniz")
    private Long categoryId;

    @Size(max = 500, message = "Görsel adresi çok uzun")
    @Pattern(regexp = "^$|^https?://.+", message = "Görsel adresi http:// veya https:// ile başlamalıdır")
    private String imageUrl;

    public static ProductForm from(Product p) {
        ProductForm f = new ProductForm();
        f.id = p.getId();
        f.name = p.getName();
        f.description = p.getDescription();
        f.price = p.getPrice();
        f.stock = p.getStock();
        f.categoryId = p.getCategory().getId();
        f.imageUrl = p.getImageUrl();
        return f;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }
    public Integer getStock() { return stock; }
    public void setStock(Integer stock) { this.stock = stock; }
    public Long getCategoryId() { return categoryId; }
    public void setCategoryId(Long categoryId) { this.categoryId = categoryId; }
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
}
