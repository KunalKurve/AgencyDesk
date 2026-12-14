package dev.kunal.agencydeskspring.repository;

import dev.kunal.agencydeskspring.entity.ClientContact;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface ClientContactRepository extends JpaRepository<ClientContact, UUID> {

    Optional<ClientContact> findByAgencyIdAndUserId(UUID agencyId, UUID userId);
}