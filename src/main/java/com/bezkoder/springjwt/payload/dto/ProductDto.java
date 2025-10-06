package com.bezkoder.springjwt.payload.dto;

import com.bezkoder.springjwt.models.Product;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.web.multipart.MultipartFile;

@Data
@NoArgsConstructor
public class ProductDto {
    private Long id;
    private Long userId;
    private String name;
    private Long price;
    private Long quantity;
    private String fileName;
    private String sha;
    private Boolean isChangeFile = false;
    private MultipartFile file;

    public Product convertToEntity() {
        Product product = new Product();
        product.setUserId(this.userId);
        product.setName(this.name);
        product.setPrice(this.price);
        product.setQuantity(this.quantity);
        product.setFileName(this.fileName);
        return product;
    }

    public Product updateDataForEntity(Product product) {
        product.setName(this.name);
        product.setPrice(this.price);
        product.setQuantity(this.quantity);
        return product;
    }

    public ProductDto(Product product) {
        this.id = product.getId();
        this.userId = product.getUserId();
        this.name = product.getName();
        this.price = product.getPrice();
        this.quantity = product.getQuantity();
        this.fileName = product.getFileName();
        this.sha = product.getSha();
    }
}
