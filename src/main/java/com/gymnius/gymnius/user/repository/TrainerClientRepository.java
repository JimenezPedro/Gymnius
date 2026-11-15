package com.gymnius.gymnius.user.repository;

import com.gymnius.gymnius.user.model.ClientStatus;
import com.gymnius.gymnius.user.model.TrainerClient;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TrainerClientRepository extends JpaRepository<TrainerClient, Long> {
    List<TrainerClient> findByTrainerIdAndStatus(Long trainerId, ClientStatus status);
    List<TrainerClient> findByClientIdAndStatus(Long clientId, ClientStatus status);
    Optional<TrainerClient> findByTrainerIdAndClientId(Long trainerId, Long clientId);
    boolean existsByTrainerIdAndClientIdAndStatus(Long trainerId, Long clientId, ClientStatus status);
}