package dev.kunal.agencydeskspring.repository;

import dev.kunal.agencydeskspring.entity.ProjectMember;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface ProjectMemberRepository extends JpaRepository<ProjectMember, UUID> {

    Optional<ProjectMember> findByAgencyIdAndProjectIdAndUserId(UUID agencyId, UUID projectId, UUID userId);
}