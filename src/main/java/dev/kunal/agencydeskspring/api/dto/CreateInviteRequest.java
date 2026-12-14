package dev.kunal.agencydeskspring.api.dto;

import dev.kunal.agencydeskspring.entity.MembershipRole;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record CreateInviteRequest(
        @NotBlank @Email String email,
        @NotNull MembershipRole role,
        UUID clientId
) {
}