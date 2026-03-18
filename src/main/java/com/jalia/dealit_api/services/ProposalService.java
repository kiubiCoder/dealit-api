package com.jalia.dealit_api.services;
import com.jalia.dealit_api.entities.Need;
import com.jalia.dealit_api.entities.Proposal;
import com.jalia.dealit_api.enums.ProposalStatus;
import com.jalia.dealit_api.repositories.NeedRepository;
import com.jalia.dealit_api.repositories.ProposalRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class ProposalService {

    private final ProposalRepository proposalRepository;
    private final NeedRepository needRepository;

    public ProposalService(ProposalRepository proposalRepository, NeedRepository needRepository) {
        this.proposalRepository = proposalRepository;
        this.needRepository = needRepository;
    }


    public List<Proposal> getProposalsForNeed(String needId) {
        return proposalRepository.findByNeedId(UUID.fromString(needId));
    }

    public void acceptProposal(String proposalId) {
        // 1. Récupérer la proposition (on suppose ici que l'ID est un Long ou UUID selon ta config)
        Proposal proposal = proposalRepository.findById(UUID.fromString(proposalId))
                .orElseThrow(() -> new RuntimeException("Proposition non trouvée avec l'ID : " + proposalId));

        // 2. Mettre à jour le statut de la proposition
        proposal.setStatus(ProposalStatus.ACCEPTED);
        proposalRepository.save(proposal);

        // 3. Mettre à jour le besoin lié
        Need need = proposal.getNeed();
        if (need != null) {
            need.setFulfilled(true); // Le besoin n'est plus affiché dans le flux public
            needRepository.save(need);
        }
    }


    public Proposal createProposal(Proposal proposal) {
        // Tu peux ajouter ici une logique de validation (ex: prix positif)
        return proposalRepository.save(proposal);
    }

    /**
     * Récupère toutes les propositions.
     */
    public List<Proposal> getAllProposals() {
        return proposalRepository.findAll();
    }

    /**
     * Récupère une proposition par son ID.
     */
    public Proposal getProposalById(UUID id) {
        return proposalRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Proposition non trouvée avec l'id : " + id));
    }

    /**
     * Met à jour une proposition existante.
     */

    public Proposal updateProposal(UUID id, Proposal proposalDetails) {
        Proposal proposal = getProposalById(id);

        // Mise à jour des champs modifiables
        proposal.setMessage(proposalDetails.getMessage());
        proposal.setProposedPrice(proposalDetails.getProposedPrice());
        proposal.setProductPhotoUrl(proposalDetails.getProductPhotoUrl());
        proposal.setStatus(proposalDetails.getStatus());

        return proposalRepository.save(proposal);
    }

    /**
     * Supprime une proposition.
     */

    public void deleteProposal(UUID id) {
        Proposal proposal = getProposalById(id);
        proposalRepository.delete(proposal);
    }

    /**
     * Change le statut d'une proposition (ex: ACCEPTED, REJECTED).
     */

    public Proposal updateStatus(UUID id, ProposalStatus status) {
        Proposal proposal = getProposalById(id);
        proposal.setStatus(status);
        return proposalRepository.save(proposal);
    }
}