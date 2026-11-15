package com.gymnius.gymnius.user.controller;

import com.gymnius.gymnius.user.dto.AssignClientRequest;
import com.gymnius.gymnius.user.dto.ClientSummaryResponse;
import com.gymnius.gymnius.user.dto.ProfileResponse;
import com.gymnius.gymnius.user.model.User;
import com.gymnius.gymnius.user.service.TrainerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/trainer")
@PreAuthorize("hasRole('TRAINER')")
@RequiredArgsConstructor
public class TrainerController {

    private final TrainerService trainerService;

    @PostMapping("/clients")
    public ResponseEntity<ClientSummaryResponse> addClient(
            @AuthenticationPrincipal User trainer,
            @Valid @RequestBody AssignClientRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(trainerService.addClient(trainer, request.clientIdentifier()));
    }

    @GetMapping("/clients")
    public ResponseEntity<List<ClientSummaryResponse>> getMyClients(@AuthenticationPrincipal User trainer) {
        return ResponseEntity.ok(trainerService.getMyClients(trainer));
    }

    @GetMapping("/clients/{clientId}/profile")
    public ResponseEntity<ProfileResponse> getClientProfile(
            @AuthenticationPrincipal User trainer,
            @PathVariable Long clientId
    ) {
        return ResponseEntity.ok(trainerService.getClientProfile(trainer, clientId));
    }
}