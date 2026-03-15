package com.jalia.dealit_api.requests;

import lombok.Data;

@Data
public class RegisterRequest {
    private String phoneNumber;
    private String mail;
    private String pseudo;
    private String photoUrl;
    private String otpCode;
}