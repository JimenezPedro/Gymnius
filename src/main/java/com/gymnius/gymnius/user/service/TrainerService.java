package com.gymnius.gymnius.user.service;

import com.gymnius.gymnius.user.dto.ClientSummaryResponse;
import com.gymnius.gymnius.user.dto.ProfileResponse;
import com.gymnius.gymnius.user.model.*;
import com.gymnius.gymnius.user.repository.TrainerClientRepository;
import com.gymnius.gymnius.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TrainerService {

    private final TrainerClientRepository trainerClientRepository;
    private final UserRepository userRepository;
    private final ProfileService profileService;

    @Transactional
    public ClientSummaryResponse addClient(User trainer, String clientIdentifier) {
        if (trainer.getRole() != Role.TRAINER) {
            throw new AccessDeniedException("Solo los entrenadores pueden añadir asesorados");
        }

        User client = userRepository.findByEmail(clientIdentifier)
                .or(() -> userRepository.findByUsername(clientIdentifier))
                .orElseThrow(() -> new IllegalArgumentException("No existe ningún usuario con ese email o username"));

        if (client.getId().equals(trainer.getId())) {
            throw new IllegalArgumentException("No puedes añadirte a ti mismo como asesorado");
        }

        TrainerClient relation = trainerClientRepository.findByTrainerIdAndClientId(trainer.getId(), client.getId())
                .map(existing -> {
                    existing.setStatus(ClientStatus.ACTIVE);
                    return existing;
                })
                .orElseGet(() -> TrainerClient.builder()
                        .trainer(trainer)
                        .client(client)
                        .status(ClientStatus.ACTIVE)
                        .build());

        TrainerClient saved = trainerClientRepository.save(relation);

        return new ClientSummaryResponse(
                saved.getId(),
                client.getId(),
                client.getDisplayUsername(),
                client.getEmail(),
                saved.getStatus(),
                saved.getAssignedAt()
        );
    }

    @Transactional(readOnly = true)
    public List<ClientSummaryResponse> getMyClients(User trainer) {
        if (trainer.getRole() != Role.TRAINER) {
            throw new AccessDeniedException("Solo los entrenadores pueden listar asesorados");
        }

        return trainerClientRepository.findByTrainerIdAndStatus(trainer.getId(), ClientStatus.ACTIVE)
                .stream()
                .map(tc -> new ClientSummaryResponse(
                        tc.getId(),
                        tc.getClient().getId(),
                        tc.getClient().getDisplayUsername(),
                        tc.getClient().getEmail(),
                        tc.getStatus(),
                        tc.getAssignedAt()
                ))
                .toList();
    }

    @Transactional(readOnly = true)
    public ProfileResponse getClientProfile(User trainer, Long clientId) {
        validateTrainerAccessToClient(trainer.getId(), clientId);
        return profileService.getProfileByUserId(clientId);
    }

    public void validateTrainerAccessToClient(Long trainerId, Long clientId) {
        boolean isClient = trainerClientRepository.existsByTrainerIdAndClientIdAndStatus(
                trainerId, clientId, ClientStatus.ACTIVE
        );
        if (!isClient) {
            throw new AccessDeniedException("No tienes permiso para acceder a los datos de este usuario");
        }
    }
}