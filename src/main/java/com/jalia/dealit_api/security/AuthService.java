package com.jalia.dealit_api.security;

import com.jalia.dealit_api.entities.User;
import com.jalia.dealit_api.repositories.UserRepository;
import com.jalia.dealit_api.requests.RegisterRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class AuthService {
    private static final Logger log = LoggerFactory.getLogger(AuthService.class);

    @Autowired private UserRepository userRepository;
    @Autowired private JwtUtils jwtUtils;
    @Autowired private EmailService emailService;

    // Stockage temporaire pour Inscription
    private final Map<String, RegisterRequest> pendingRegistrations = new ConcurrentHashMap<>();
    private final Map<String, String> signupOtpStorage = new ConcurrentHashMap<>();

    // Stockage temporaire pour Connexion
    private final Map<String, String> loginOtpStorage = new ConcurrentHashMap<>();

    // --- LOGIQUE INSCRIPTION ---
    public void initiateSignup(RegisterRequest request) {
        if(userRepository.findByPhoneNumber(request.getPhoneNumber()).isPresent())
            throw new RuntimeException("Numéro déjà utilisé");

        String otp = generateOtp();
        signupOtpStorage.put(request.getPhoneNumber(), otp);
        pendingRegistrations.put(request.getPhoneNumber(), request);

        sendOtpToChannels(request.getPhoneNumber(), request.getMail(), otp);
    }

    @Transactional
    public String finalizeSignup(String phoneNumber, String code) {
        // 1. Vérification de l'OTP
        String serverOtp = signupOtpStorage.get(phoneNumber);
        if (serverOtp == null || !serverOtp.equals(code)) {
            throw new RuntimeException("OTP invalide ou expiré");
        }

        // 2. Récupération des données (C'est ici que ça casse souvent)
        RegisterRequest data = pendingRegistrations.get(phoneNumber);

        if (data == null) {
            // Au lieu de laisser planter, on lance une erreur claire
            throw new RuntimeException("Session d'inscription introuvable pour ce numéro.");
        }

        // 3. Création de l'utilisateur avec précautions
        User user = new User();
        user.setPhoneNumber(phoneNumber); // On utilise le paramètre sûr du controlleur
        user.setMail(data.getMail());
        user.setPseudo(data.getPseudo());

        // On ne set la photo que si elle n'est pas nulle
        if (data.getPhotoUrl() != null) {
            user.setPhotoUrl(data.getPhotoUrl());
        }

        User savedUser = userRepository.save(user);

        // 4. Nettoyage
        signupOtpStorage.remove(phoneNumber);
        pendingRegistrations.remove(phoneNumber);

        return jwtUtils.generateToken(savedUser);
    }

   /* @Transactional
    public String finalizeSignup(String phoneNumber, String code) {
        String serverOtp = signupOtpStorage.get(phoneNumber);
        if (serverOtp != null && serverOtp.equals(code)) {
            RegisterRequest data = pendingRegistrations.get(phoneNumber);

            User user = new User();
            user.setPhoneNumber(data.getPhoneNumber());
            user.setMail(data.getMail());
            user.setPseudo(data.getPseudo());
            user.setPhotoUrl(data.getPhotoUrl());

            User savedUser = userRepository.save(user);

            signupOtpStorage.remove(phoneNumber);
            pendingRegistrations.remove(phoneNumber);
            return jwtUtils.generateToken(savedUser);
        }
        throw new RuntimeException("OTP d'inscription invalide ou expiré");
    }*/

    public void initiateLogin(String phoneNumber) {
        User user = userRepository.findByPhoneNumber(phoneNumber)
                .orElseThrow(() -> new RuntimeException("Compte inexistant. Veuillez vous inscrire."));

        String otp = generateOtp();
        loginOtpStorage.put(phoneNumber, otp);

        sendOtpToChannels(phoneNumber, user.getMail(), otp);
    }

    public String finalizeLogin(String phoneNumber, String code) {
        String serverOtp = loginOtpStorage.get(phoneNumber);
        if (serverOtp != null && serverOtp.equals(code)) {
            User user = userRepository.findByPhoneNumber(phoneNumber)
                    .orElseThrow(() -> new RuntimeException("Utilisateur introuvable"));

            loginOtpStorage.remove(phoneNumber);
            return jwtUtils.generateToken(user);
        }
        throw new RuntimeException("OTP de connexion invalide");
    }

    // --- MÉTHODES UTILITAIRES ---
    private String generateOtp() {
        return String.format("%04d", new Random().nextInt(10000));
    }

    private void sendOtpToChannels(String phone, String mail, String otp) {
        log.info("[SMS SIMULATION] Vers {} : Votre code Dealit est {}", phone, otp);
        if (mail != null && !mail.isEmpty()) {
            try {
                emailService.sendHtmlOtpEmail(mail, otp);
                log.info("Email envoyé à {}", mail);
            } catch (Exception e) {
                log.error("Erreur envoi mail : {}", e.getMessage());
            }
        }
    }
}