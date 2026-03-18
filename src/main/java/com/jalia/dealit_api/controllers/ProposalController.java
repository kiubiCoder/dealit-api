package com.jalia.dealit_api.controllers;

import com.jalia.dealit_api.entities.Proposal;
import com.jalia.dealit_api.enums.ProposalStatus;
import com.jalia.dealit_api.services.ProposalService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("ideal/api/v1/proposals")
@RequiredArgsConstructor
public class ProposalController {

    private final ProposalService proposalService;

    // --- Endpoints Spécifiques Métier ---

    @PutMapping("/{id}/accept")
    public ResponseEntity<Void> acceptProposal(@PathVariable String id) {
        proposalService.acceptProposal(id);
        return ResponseEntity.noContent().build(); // 204 No Content est souvent préféré pour un simple succès de mise à jour
    }

    @GetMapping("/need/{needId}")
    public ResponseEntity<List<Proposal>> getProposalsByNeed(@PathVariable String needId) {
        return ResponseEntity.ok(proposalService.getProposalsForNeed(needId));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<Proposal> updateStatus(@PathVariable UUID id, @RequestParam ProposalStatus status) {
        return ResponseEntity.ok(proposalService.updateStatus(id, status));
    }

    // --- Endpoints CRUD Standard ---

    @PostMapping
    public ResponseEntity<Proposal> createProposal(@RequestBody Proposal proposal) {
        Proposal savedProposal = proposalService.createProposal(proposal);
        return new ResponseEntity<>(savedProposal, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<Proposal>> getAllProposals() {
        return ResponseEntity.ok(proposalService.getAllProposals());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Proposal> getProposalById(@PathVariable UUID id) {
        return ResponseEntity.ok(proposalService.getProposalById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Proposal> updateProposal(@PathVariable UUID id, @RequestBody Proposal proposalDetails) {
        return ResponseEntity.ok(proposalService.updateProposal(id, proposalDetails));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProposal(@PathVariable UUID id) {
        proposalService.deleteProposal(id);
        return ResponseEntity.noContent().build();
    }
}