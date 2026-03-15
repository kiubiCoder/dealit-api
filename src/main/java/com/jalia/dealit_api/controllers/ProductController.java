package com.jalia.dealit_api.controllers;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jalia.dealit_api.entities.Product;
import com.jalia.dealit_api.entities.PublicationPayment;
import com.jalia.dealit_api.enums.ProductStatus;
import com.jalia.dealit_api.services.FeeService;
import com.jalia.dealit_api.services.PaymentService;
import com.jalia.dealit_api.services.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("ideal/api/v1/products")
@RequiredArgsConstructor
public class ProductController {
    private final ProductService productService;
    private final PaymentService paymentService;
    private final FeeService feeService;

    //enregistrement d'un produit
    @PostMapping(value = "/save", consumes = { MediaType.MULTIPART_FORM_DATA_VALUE })
    public ResponseEntity<Map<String, Object>> postProduct(
            @RequestPart("product") String productJson,
            @RequestPart("images") List<MultipartFile> images) {

        try {
            ObjectMapper objectMapper = new ObjectMapper()
                    .findAndRegisterModules()
                    .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

            Product product = objectMapper.readValue(productJson, Product.class);
            List<String> imageUrls = productService.uploadImages(images);
            product.setImageUrls(imageUrls);
            Product saved = productService.createProduct(product);
            Double fee = feeService.calculatePublishingFee(saved.getPrice());

            Map<String, Object> response = new HashMap<>();
            response.put("product", saved);
            response.put("requiredFee", fee);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PostMapping("/{id}/confirm-payment")
    public ResponseEntity<PublicationPayment> confirm(@PathVariable String id, @RequestParam String ref) {
        return ResponseEntity.ok(paymentService.processPayment(id, ref));
    }

    //liste de tous les biens
    @GetMapping("/list")
    public ResponseEntity<Page<Product>> getPublishedProducts(
            @RequestParam(required = false) UUID categoryId,
            @RequestParam(required = false) String q,
            @RequestParam(required = false) Double minPrice,
            @RequestParam(required = false) Double maxPrice,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {

        String searchQuery = (q != null && !q.isEmpty()) ? q.trim() : null;

        Page<Product> products = productService.getPublishedProducts(
                categoryId,
                searchQuery,
                minPrice,
                maxPrice,
                pageable
        );

        return ResponseEntity.ok(products);
    }

    //liste des biens par utilisateur
    @GetMapping("user/{userId}/list")
    public ResponseEntity<Page<Product>> getUsersProducts(
            @PathVariable UUID userId,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        Page<Product> products = productService.getUserProducts(userId, pageable);
        return ResponseEntity.ok(products);
    }

    @PatchMapping("/{productId}/status")
    public ResponseEntity<Product> updateProductStatus(
            @PathVariable String productId,
            @RequestParam("status") String status) {

        try {
            ProductStatus newStatus = ProductStatus.valueOf(status.toUpperCase());
            Product updatedProduct = productService.updateStatus(productId, newStatus);
            return ResponseEntity.ok(updatedProduct);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteProduct(@PathVariable UUID id) {
        productService.deleteProduct(id);
        return ResponseEntity.ok().build();
    }

    @PatchMapping(value = "/{id}/images", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Product> updateProductImages(
            @PathVariable UUID id,
            @RequestPart("images") List<MultipartFile> images) {

        Product updated = productService.updateImages(id, images);
        return ResponseEntity.ok(updated);
    }
}
