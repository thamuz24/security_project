package com.bezkoder.springjwt.security.services;

import com.bezkoder.springjwt.models.Product;
import com.bezkoder.springjwt.payload.dto.ProductDto;
import com.bezkoder.springjwt.repository.ProductRepository;
import com.bezkoder.springjwt.unit.BusinessUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.security.NoSuchAlgorithmException;
import java.util.Optional;

@Service
public class ProductService {
    private final ProductRepository productRepository;

    @Value("${file.upload-dir}")
    private String fileDir;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Transactional
    public ResponseEntity<Object> create(ProductDto productDto) {
        UserDetailsImpl userDetails = BusinessUtil.getUserDetails();
        if (userDetails == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("User not authenticated");
        }

        Product product = productDto.convertToEntity();
        product.setUserId(userDetails.getId());
        MultipartFile file = productDto.getFile();
        String fileName = String.format(file.getOriginalFilename());
        product.setFileName(fileName);

        if (file != null ) {
            try {
                File newFile = new File(fileDir + file.getOriginalFilename());
                try (FileOutputStream fos = new FileOutputStream(newFile)) {
                    fos.write(file.getBytes());
                }

                String sha = BusinessUtil.hashFile(newFile.toPath());
                product.setSha(sha);
            } catch (IOException e) {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error uploading file: " + e.getMessage());
            } catch (NoSuchAlgorithmException e) {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Hashing algorithm not found");
            }
        }

        product = productRepository.save(product);
        return new ResponseEntity<>(product, HttpStatus.CREATED);
    }

    @Transactional
    public ResponseEntity<Object> update(ProductDto productDto) {
        UserDetailsImpl userDetails = BusinessUtil.getUserDetails();
        if (userDetails == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("User not authenticated");
        }

        Optional<Product> productOpt = productRepository.findById(productDto.getId());
        if (productOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Product not found");
        }

        Product product = productDto.updateDataForEntity(productOpt.get());
        if (productDto.getIsChangeFile() && productDto.getFile() != null) {
            String fileName = String.format(product.getFileName());
            File fileToDelete = new File(fileDir + fileName);
            if (!fileToDelete.exists()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("File not found: " + fileName);
            }

            if (!fileToDelete.delete()) {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Failed to delete the file: " + fileName);
            }

            MultipartFile file = productDto.getFile();
            if (file != null) {
                try {
                    File newFile = new File(fileDir + File.separator + fileName);
                    try (FileOutputStream fos = new FileOutputStream(newFile)) {
                        fos.write(file.getBytes());
                    }

                    String sha = BusinessUtil.hashFile(newFile.toPath());
                    product.setSha(sha);
                } catch (IOException e) {
                    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error uploading file: " + e.getMessage());
                } catch (NoSuchAlgorithmException e) {
                    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Hashing algorithm not found");
                }
            }

        }

        product = productRepository.save(product);
        return new ResponseEntity<>(product, HttpStatus.CREATED);
    }

    public ResponseEntity<Object> findById(Long id) {
        Optional<Product> productOpt = productRepository.findById(id);
        if (productOpt.isEmpty()) {
            return new  ResponseEntity(HttpStatus.NOT_FOUND);
        }
        ProductDto productDto = new ProductDto(productOpt.get());
        return new ResponseEntity<>(productDto, HttpStatus.OK);
    }

    public ResponseEntity<Object> deleteById(Long id) {
        UserDetailsImpl userDetails = BusinessUtil.getUserDetails();
        if (userDetails == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("User not authenticated");
        }
        Optional<Product> productOpt = productRepository.findById(id);
        if (productOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Product not found");
        }

        Product product = productOpt.get();

        String fileName = String.format("%s_%s", product.getName(), userDetails.getUsername());
        File fileToDelete = new File(fileDir + File.separator + fileName);
        if (!fileToDelete.exists()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("File not found: " + fileName);
        }

        if (!fileToDelete.delete()) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Failed to delete the file: " + fileName);
        }
        productRepository.deleteById(id);
        return new ResponseEntity<>(HttpStatus.OK);
    }
}
