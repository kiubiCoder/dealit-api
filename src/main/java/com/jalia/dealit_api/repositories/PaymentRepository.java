package com.jalia.dealit_api.repositories;

import com.jalia.dealit_api.entities.PublicationPayment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface PaymentRepository extends JpaRepository<PublicationPayment, UUID> {
}
