package dev.kunal.agencydeskspring.api.dto;

import java.time.Instant;
import java.util.UUID;

public record InviteResponse(UUID id, String email, String token, Instant expiresAt) {
}