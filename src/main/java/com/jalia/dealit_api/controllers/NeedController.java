package com.jalia.dealit_api.controllers;

import com.jalia.dealit_api.entities.Need;
import com.jalia.dealit_api.entities.Proposal;
import com.jalia.dealit_api.services.NeedService;
import com.jalia.dealit_api.services.ProposalService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/ideal/api/v1/needs")
public class NeedController {


    private final NeedService needService;
    private final ProposalService proposalService;

    public NeedController(NeedService needService, ProposalService proposalService) {
        this.needService = needService;
        this.proposalService = proposalService;
    }

    @PostMapping("/create")
    public ResponseEntity<Need> createNeed(@RequestBody Need need) {
        return ResponseEntity.ok(needService.createNeed(need));
    }

    @GetMapping("/active")
    public ResponseEntity<List<Need>> getActiveNeeds() {
        return ResponseEntity.ok(needService.getActiveNeeds());
    }

    @GetMapping("/my-needs")
    public ResponseEntity<List<Need>> getMyNeeds(@RequestParam String userId) {
        return ResponseEntity.ok(needService.getMyNeeds(userId));
    }

    @GetMapping("/{needId}/proposals")
    public ResponseEntity<List<Proposal>> getProposalsForNeed(@PathVariable String needId) {
        // Le service filtrera pour s'assurer que seul l'acheteur (ou le vendeur concerné) puisse voir
        return ResponseEntity.ok(proposalService.getProposalsForNeed(needId));
    }
}
