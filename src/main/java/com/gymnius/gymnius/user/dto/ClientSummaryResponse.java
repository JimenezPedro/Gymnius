package com.gymnius.gymnius.user.dto;

import com.gymnius.gymnius.user.model.ClientStatus;
import java.time.OffsetDateTime;

public record ClientSummaryResponse(
        Long relationshipId,
        Long clientId,
        String username,
        String email,
        ClientStatus status,
        OffsetDateTime assignedAt
) {}
