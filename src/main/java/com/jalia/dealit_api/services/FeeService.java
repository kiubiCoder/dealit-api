package com.jalia.dealit_api.services;

import org.springframework.stereotype.Service;

@Service
public class FeeService {
    public Double calculatePublishingFee(Double productPrice) {
        if (productPrice == null) return 0.0;
        if (productPrice <= 50000) return 500.0;
        if (productPrice <= 200000) return 1500.0;
        return 3000.0;
    }
}