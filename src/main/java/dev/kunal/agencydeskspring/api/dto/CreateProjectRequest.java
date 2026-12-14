package dev.kunal.agencydeskspring.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.util.UUID;

public record CreateProjectRequest(
        @NotBlank @Size(max = 200) String name,
        String description,
        @Size(max = 30) String status,
        Instant startsAt,
        Instant dueAt,
        UUID clientId
) {
}