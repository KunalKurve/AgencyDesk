package dev.kunal.agencydeskspring.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "tasks", schema = "public")
public class Task {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "agency_id", nullable = false)
    private UUID agencyId;

    @Column(name = "project_id", nullable = false)
    private UUID projectId;

    @Column(name = "assignee_user_id")
    private UUID assigneeUserId;

    @Column(nullable = false, length = 240)
    private String title;

    @Column(columnDefinition = "text")
    private String description;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(nullable = false, columnDefinition = "task_status")
    private TaskStatus status;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(nullable = false, columnDefinition = "task_priority")
    private TaskPriority priority;

    @Column(name = "is_client_visible", nullable = false)
    private boolean clientVisible;

    @Column(name = "due_at")
    private Instant dueAt;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected Task() {
    }

    public Task(UUID agencyId, UUID projectId, UUID assigneeUserId, String title, String description,
                TaskStatus status, TaskPriority priority, boolean clientVisible, Instant dueAt) {
        this.agencyId = agencyId;
        this.projectId = projectId;
        this.assigneeUserId = assigneeUserId;
        this.title = title;
        this.description = description;
        this.status = status == null ? TaskStatus.todo : status;
        this.priority = priority == null ? TaskPriority.medium : priority;
        this.clientVisible = clientVisible;
        this.dueAt = dueAt;
        this.createdAt = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public UUID getAgencyId() {
        return agencyId;
    }

    public UUID getProjectId() {
        return projectId;
    }

    public UUID getAssigneeUserId() {
        return assigneeUserId;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public TaskStatus getStatus() {
        return status;
    }

    public TaskPriority getPriority() {
        return priority;
    }

    public boolean isClientVisible() {
        return clientVisible;
    }

    public Instant getDueAt() {
        return dueAt;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void updateTitle(String title) {
        this.title = title;
    }

    public void updateDescription(String description) {
        this.description = description;
    }

    public void updateStatus(TaskStatus status) {
        this.status = status;
    }

    public void updatePriority(TaskPriority priority) {
        this.priority = priority;
    }

    public void updateAssigneeUserId(UUID assigneeUserId) {
        this.assigneeUserId = assigneeUserId;
    }

    public void updateDueAt(Instant dueAt) {
        this.dueAt = dueAt;
    }

    public void updateClientVisible(boolean clientVisible) {
        this.clientVisible = clientVisible;
    }

    public enum TaskStatus {
        todo,
        in_progress,
        in_review,
        done
    }

    public enum TaskPriority {
        low,
        medium,
        high,
        urgent
    }
}