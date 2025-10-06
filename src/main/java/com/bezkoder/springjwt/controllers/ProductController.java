package com.bezkoder.springjwt.controllers;

import com.bezkoder.springjwt.payload.dto.ProductDto;
import com.bezkoder.springjwt.security.services.ProductService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController()
@RequestMapping("/api/product")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @PostMapping(value = "/create", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Object> create(@ModelAttribute ProductDto productDto) {
        return productService.create(productDto);
    }

    @PutMapping(value = "/update", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Object> update(@ModelAttribute ProductDto productDto) {
        return productService.update(productDto);
    }

    @GetMapping(value = "/{id}")
    public ResponseEntity<Object> getProduct(@PathVariable Long id) {
        return productService.findById(id);
    }

    @DeleteMapping(value = "/id")
    public ResponseEntity<Object> delete(@PathVariable Long id) {
        return productService.deleteById(id);
    }
}
