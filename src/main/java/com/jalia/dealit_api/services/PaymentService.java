package com.jalia.dealit_api.services;

import com.jalia.dealit_api.entities.Product;
import com.jalia.dealit_api.entities.PublicationPayment;
import com.jalia.dealit_api.enums.PaymentStatus;
import com.jalia.dealit_api.enums.ProductStatus;
import com.jalia.dealit_api.repositories.PaymentRepository;
import com.jalia.dealit_api.repositories.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PaymentService {
    private final PaymentRepository paymentRepository;
    private final ProductRepository productRepository;

    @Transactional
    public PublicationPayment processPayment(String productId, String transactionRef) {
        Product product = productRepository.findById(UUID.fromString(productId))
                .orElseThrow(() -> new RuntimeException("Produit introuvable"));

        // Simulation d'une vérification de transaction (API Mobile Money / Stripe)
        boolean isSuccess = verifyWithProvider(transactionRef);

        PublicationPayment payment = new PublicationPayment();
        payment.setProduct(product);
        payment.setTransactionReference(transactionRef);
        payment.setStatus(isSuccess ? PaymentStatus.SUCCESS : PaymentStatus.FAILED);

        if (isSuccess) {
            product.setStatus(ProductStatus.PUBLISHED); // Le produit devient visible
            productRepository.save(product);
        }

        return paymentRepository.save(payment);
    }

    private boolean verifyWithProvider(String ref) {
        // Logique d'appel API externe ici
        return true;
    }
}