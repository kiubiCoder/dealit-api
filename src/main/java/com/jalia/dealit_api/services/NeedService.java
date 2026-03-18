package com.jalia.dealit_api.services;

import com.jalia.dealit_api.dto.NeedSummaryDTO;
import com.jalia.dealit_api.entities.Need;
import com.jalia.dealit_api.entities.User;
import com.jalia.dealit_api.repositories.NeedRepository;
import com.jalia.dealit_api.repositories.ProposalRepository;
import com.jalia.dealit_api.repositories.UserRepository;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class NeedService {


    private final NeedRepository needRepository;
    private final UserRepository userRepository;
    private final ProposalRepository proposalRepository;

    public NeedService(NeedRepository needRepository, UserRepository userRepository, ProposalRepository proposalRepository) {
        this.needRepository = needRepository;
        this.userRepository = userRepository;
        this.proposalRepository = proposalRepository;
    }

    /**
     * Crée un nouveau besoin pour l'utilisateur actuellement authentifié.
     */
    @Transactional
    public Need createNeed(Need need) {
        // Extraction du numéro de téléphone depuis le Security Context (JWT)
        String phoneNumber = (String) SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        User requester = userRepository.findByPhoneNumber(phoneNumber)
                .orElseThrow(() -> new RuntimeException("Utilisateur introuvable pour ce numéro : " + phoneNumber));

        need.setRequester(requester);
        // On s'assure que les flags par défaut sont corrects à la création
        need.setFulfilled(false);
        need.setExpired(false);

        return needRepository.save(need);
    }

    /**
     * Récupère tous les besoins actifs pour le flux principal.
     */
    public List<Need> getActiveNeeds() {
        return needRepository.findAllByIsExpiredFalseAndIsFulfilledFalseOrderByCreatedAtDesc();
    }

    /**
     * Récupère les besoins spécifiques de l'utilisateur connecté.
     */
    public List<Need> getMyNeeds(String userId) {

        User currentUser = userRepository.findById(UUID.fromString(userId))
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));
        return needRepository.findByRequesterId(currentUser.getId());
    }

    /**
     * Marque un besoin comme satisfait.
     */
    @Transactional
    public void markAsFulfilled(String needId) {
        Need need = needRepository.findById(UUID.fromString(needId))
                .orElseThrow(() -> new RuntimeException("Besoin introuvable"));

        // Optionnel : Vérifier ici si l'utilisateur connecté est bien le propriétaire
        need.setFulfilled(true);
        needRepository.save(need);
    }

    @Transactional(readOnly = true)
    public List<NeedSummaryDTO> getMyNeedsWithCount() {
        String phone = (String) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        User user = userRepository.findByPhoneNumber(phone)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

        List<Need> myNeeds = needRepository.findByRequesterId(user.getId());

        return myNeeds.stream().map(need -> {
            long count = proposalRepository.countByNeedId(need.getId());
            return new NeedSummaryDTO(need, count);
        }).collect(Collectors.toList());
    }
}