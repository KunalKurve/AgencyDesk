package dev.kunal.agencydeskspring.repository;

import dev.kunal.agencydeskspring.entity.Client;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface ClientRepository extends JpaRepository<Client, UUID> {

    Optional<Client> findByIdAndAgencyId(UUID id, UUID agencyId);
}