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
@Table(name = "files", schema = "public")
public class FileAttachment {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "agency_id", nullable = false)
    private UUID agencyId;

    @Column(name = "project_id")
    private UUID projectId;

    @Column(name = "task_id")
    private UUID taskId;

    @Column(name = "uploaded_by_user_id", nullable = false)
    private UUID uploadedByUserId;

    @Column(nullable = false, length = 255)
    private String filename;

    @Column(name = "storage_key", nullable = false, length = 512)
    private String storageKey;

    @Column(name = "content_type", length = 255)
    private String contentType;

    @Column(name = "size_bytes", nullable = false)
    private long sizeBytes;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "approval_status", nullable = false, columnDefinition = "file_approval_status")
    private ApprovalStatus approvalStatus;

    @Column(name = "is_client_visible", nullable = false)
    private boolean clientVisible;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected FileAttachment() {
    }

    public FileAttachment(UUID agencyId, UUID projectId, UUID taskId, UUID uploadedByUserId, String filename,
                          String storageKey, String contentType, long sizeBytes, boolean clientVisible) {
        this.agencyId = agencyId;
        this.projectId = projectId;
        this.taskId = taskId;
        this.uploadedByUserId = uploadedByUserId;
        this.filename = filename;
        this.storageKey = storageKey;
        this.contentType = contentType;
        this.sizeBytes = sizeBytes;
        this.approvalStatus = ApprovalStatus.pending;
        this.clientVisible = clientVisible;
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

    public UUID getTaskId() {
        return taskId;
    }

    public UUID getUploadedByUserId() {
        return uploadedByUserId;
    }

    public String getFilename() {
        return filename;
    }

    public String getStorageKey() {
        return storageKey;
    }

    public String getContentType() {
        return contentType;
    }

    public long getSizeBytes() {
        return sizeBytes;
    }

    public ApprovalStatus getApprovalStatus() {
        return approvalStatus;
    }

    public void updateApprovalStatus(ApprovalStatus approvalStatus) {
        this.approvalStatus = approvalStatus;
    }

    public boolean isClientVisible() {
        return clientVisible;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public enum ApprovalStatus {
        pending,
        approved,
        changes_requested
    }
}