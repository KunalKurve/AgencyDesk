package dev.kunal.agencydeskspring.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.UUID;

@Entity
@Table(name = "time_entries", schema = "public")
public class TimeEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "agency_id", nullable = false)
    private UUID agencyId;

    @Column(name = "task_id", nullable = false)
    private UUID taskId;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(nullable = false)
    private int minutes;

    @Column(columnDefinition = "text")
    private String note;

    @Column(name = "logged_at", nullable = false)
    private Instant loggedAt;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected TimeEntry() {
    }

    public TimeEntry(UUID agencyId, UUID taskId, UUID userId, int minutes, String note, LocalDate entryDate) {
        this.agencyId = agencyId;
        this.taskId = taskId;
        this.userId = userId;
        this.minutes = minutes;
        this.note = note;
        this.loggedAt = entryDate.atStartOfDay(ZoneOffset.UTC).toInstant();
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

    public UUID getUserId() {
        return userId;
    }

    public int getMinutes() {
        return minutes;
    }

    public String getNote() {
        return note;
    }

    public LocalDate getEntryDate() {
        return loggedAt.atOffset(ZoneOffset.UTC).toLocalDate();
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}