package com.jalia.dealit_api.requests;

import lombok.Data;

@Data
public class LoginRequest {
    private String phoneNumber;
    private String otpCode;
}
