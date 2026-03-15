package com.jalia.dealit_api.services;

import com.jalia.dealit_api.entities.Product;
import com.jalia.dealit_api.enums.ProductStatus;
import com.jalia.dealit_api.repositories.ProductRepository;
import org.springframework.beans.factory.annotation.Value; // ✅ CORRECTION : Import Spring
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class ProductService {
    private final ProductRepository productRepository;
    private final FeeService feeService;

    // repertoire de destination des photos
    @Value("${dossier-sauvegarde}")
    private String uploadPath;

    public ProductService(ProductRepository productRepository, FeeService feeService) {
        this.productRepository = productRepository;
        this.feeService = feeService;
    }

    public List<String> uploadImages(List<MultipartFile> images) throws IOException {
        if (images == null || images.isEmpty()) return new ArrayList<>();

        List<String> imageUrls = new ArrayList<>();

        // Protection contre le Null (si la config manque encore)
        if (uploadPath == null) {
            throw new IllegalStateException("La propriété dossier-sauvegarde n'est pas configurée dans application.properties");
        }

        File uploadDir = new File(uploadPath);
        if (!uploadDir.exists()) {
            uploadDir.mkdirs();
        }

        for (MultipartFile image : images) {
            if (image.isEmpty()) continue;

            String fileName = UUID.randomUUID().toString() + "_" + image.getOriginalFilename();
            // Utilisation de resolve() qui est plus propre que File.separator
            Path path = Paths.get(uploadPath).resolve(fileName);

            Files.copy(image.getInputStream(), path, StandardCopyOption.REPLACE_EXISTING);

            // Stocker l'URL relative (assure-toi que ton WebConfig utilise /uploads/)
            imageUrls.add("/IDEAL_FILES/" + fileName);
        }
        return imageUrls;
    }

    public Product createProduct(Product product) {
        product.setStatus(ProductStatus.PUBLISHED);
        return productRepository.save(product);
    }

    //liste des produits publiés
    public Page<Product> getPublishedProducts(UUID categoryId, String q, Double min, Double max, Pageable pageable) {
        // Si une catégorie est sélectionnée
        if (categoryId != null) {
            return productRepository.findByStatusAndCategoryIdAndSearch(
                    ProductStatus.PUBLISHED, categoryId, q, min, max, pageable
            );
        }
        // Sinon, recherche globale
        return productRepository.findByStatusAndSearch(
                ProductStatus.PUBLISHED, q, min, max, pageable
        );
    }

    // changement du statut du produit
    public Product updateStatus(String productId, ProductStatus status) {
        Product product = productRepository.findById(UUID.fromString(productId))
                .orElseThrow(() -> new RuntimeException("Produit non trouvé avec l'id : " + productId));
        product.setStatus(status);
        return productRepository.save(product);
    }

    // liste des produit par utilisateur
    public Page<Product> getUserProducts(UUID userId, Pageable pageable) {
        return productRepository.getUserProducts(userId, pageable);
    }

    public void deleteProduct(UUID id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Produit non trouvé"));

        // 1. Supprimer les fichiers physiques
        for (String imageUrl : product.getImageUrls()) {
            File file = new File("/var/www/ideal-api/IDEAL_FILES/" + imageUrl);
            if (file.exists()) file.delete();
        }

        // 2. Supprimer de la DB
        productRepository.delete(product);
    }

    public Product updateImages(UUID productId, List<MultipartFile> newImages) {
        // 1. Récupérer le produit
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Produit non trouvé"));

        // 2. Nettoyage physique des anciennes images
        String storagePath = "/var/www/ideal-api/IDEAL_FILES/";
        for (String oldImageUrl : product.getImageUrls()) {
            try {
                Files.deleteIfExists(Paths.get(storagePath + oldImageUrl));
            } catch (IOException e) {
                System.err.println("Erreur lors de la suppression du fichier : " + oldImageUrl);
            }
        }

        // 3. Stockage des nouvelles images
        List<String> newNames = new ArrayList<>();
        for (MultipartFile file : newImages) {
            if (!file.isEmpty()) {
                String fileName = UUID.randomUUID().toString() + "_" + file.getOriginalFilename();
                try {
                    file.transferTo(new File(storagePath + fileName));
                    newNames.add(fileName);
                } catch (IOException e) {
                    throw new RuntimeException("Erreur lors de la sauvegarde de l'image : " + fileName);
                }
            }
        }

        // 4. Mise à jour de l'entité et sauvegarde
        product.setImageUrls(newNames);
        return productRepository.save(product);
    }
}