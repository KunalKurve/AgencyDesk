package dev.kunal.agencydeskspring.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "client_contacts", schema = "public")
public class ClientContact {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "agency_id", nullable = false)
    private UUID agencyId;

    @Column(name = "client_id", nullable = false)
    private UUID clientId;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(length = 120)
    private String title;

    @Column(name = "is_primary", nullable = false)
    private boolean primary;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected ClientContact() {
    }

    public ClientContact(UUID agencyId, UUID clientId, UUID userId) {
        this.agencyId = agencyId;
        this.clientId = clientId;
        this.userId = userId;
        this.primary = false;
        this.createdAt = Instant.now();
    }

    public UUID getClientId() {
        return clientId;
    }
}