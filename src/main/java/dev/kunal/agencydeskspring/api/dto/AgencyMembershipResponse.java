package dev.kunal.agencydeskspring.api.dto;

import dev.kunal.agencydeskspring.entity.MembershipRole;

import java.util.UUID;

public record AgencyMembershipResponse(UUID agencyId, String agencyName, MembershipRole role) {
}