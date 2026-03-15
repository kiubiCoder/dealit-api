package com.jalia.dealit_api.security;

import com.jalia.dealit_api.requests.RegisterRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/ideal/api/v1/auth")
public class AuthController {

    @Autowired private AuthService authService;


    @PostMapping("/signup/init")
    public ResponseEntity<?> initSignup(@RequestBody RegisterRequest request) {
        authService.initiateSignup(request);
        return ResponseEntity.ok(Map.of("message", "OTP d'inscription envoyé"));
    }

    @PostMapping("/signup/verify")
    public ResponseEntity<?> verifySignup(@RequestParam String phoneNumber, @RequestParam String otp) {
        String token = authService.finalizeSignup(phoneNumber, otp);
        return ResponseEntity.ok(Map.of("token", token));
    }

    @PostMapping("/login/init")
    public ResponseEntity<?> initLogin(@RequestParam String phoneNumber) {
        authService.initiateLogin(phoneNumber);
        return ResponseEntity.ok(Map.of("message", "OTP de connexion envoyé"));
    }

    @PostMapping("/login/verify")
    public ResponseEntity<?> verifyLogin(@RequestParam String phoneNumber, @RequestParam String otp) {
        String token = authService.finalizeLogin(phoneNumber, otp);
        return ResponseEntity.ok(Map.of("token", token));
    }

    @GetMapping("/me")
    public ResponseEntity<?> getMe() {
        String phone = (String) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return ResponseEntity.ok(Map.of("phoneNumber", phone));
    }
}