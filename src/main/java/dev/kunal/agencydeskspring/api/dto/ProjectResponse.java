package dev.kunal.agencydeskspring.api.dto;

import java.time.Instant;
import java.util.UUID;

public record ProjectResponse(UUID id, UUID agencyId, UUID clientId, String name, String description,
                              String status, Instant startsAt, Instant dueAt, Instant createdAt) {
}