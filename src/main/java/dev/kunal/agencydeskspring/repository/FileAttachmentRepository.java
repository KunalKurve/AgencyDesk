package dev.kunal.agencydeskspring.repository;

import dev.kunal.agencydeskspring.entity.FileAttachment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface FileAttachmentRepository extends JpaRepository<FileAttachment, UUID> {

    @Query("""
            SELECT attachment
            FROM FileAttachment attachment
            WHERE attachment.agencyId = :agencyId
              AND (:taskId IS NULL OR attachment.taskId = :taskId)
              AND (:fileId IS NULL OR attachment.id = :fileId)
              AND (:clientUser = false OR attachment.clientVisible = true)
            ORDER BY attachment.createdAt, attachment.id
            """)
    List<FileAttachment> findVisibleAttachments(@Param("agencyId") UUID agencyId,
                                                @Param("taskId") UUID taskId,
                                                @Param("fileId") UUID fileId,
                                                @Param("clientUser") boolean clientUser);
}