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
@Table(name = "comments", schema = "public")
public class Comment {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "agency_id", nullable = false)
    private UUID agencyId;

    @Column(name = "task_id", nullable = false)
    private UUID taskId;

    @Column(name = "author_user_id", nullable = false)
    private UUID authorUserId;

    @Column(name = "body", nullable = false, columnDefinition = "text")
    private String body;

    @Column(name = "is_client_visible", nullable = false)
    private boolean clientVisible;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected Comment() {
    }

    public Comment(UUID agencyId, UUID taskId, UUID authorUserId, String body, boolean clientVisible) {
        this.agencyId = agencyId;
        this.taskId = taskId;
        this.authorUserId = authorUserId;
        this.body = body;
        this.clientVisible = clientVisible;
        this.createdAt = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public UUID getAgencyId() {
        return agencyId;
    }

    public UUID getTaskId() {
        return taskId;
    }

    public UUID getAuthorUserId() {
        return authorUserId;
    }

    public String getBody() {
        return body;
    }

    public boolean isClientVisible() {
        return clientVisible;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}