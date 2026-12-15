package dev.kunal.agencydeskspring.repository;

import dev.kunal.agencydeskspring.entity.Comment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface CommentRepository extends JpaRepository<Comment, UUID> {

    @Query("""
            SELECT comment
            FROM Comment comment
            WHERE comment.agencyId = :agencyId
              AND comment.taskId = :taskId
              AND (:clientUser = false OR comment.clientVisible = true)
            ORDER BY comment.createdAt, comment.id
            """)
    List<Comment> findVisibleByAgencyAndTask(@Param("agencyId") UUID agencyId,
                                            @Param("taskId") UUID taskId,
                                            @Param("clientUser") boolean clientUser);
}