package dev.kunal.agencydeskspring.repository;

import dev.kunal.agencydeskspring.entity.Agency;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface AgencyRepository extends JpaRepository<Agency, UUID> {
}