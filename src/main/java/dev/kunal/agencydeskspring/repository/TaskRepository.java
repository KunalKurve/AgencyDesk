package dev.kunal.agencydeskspring.repository;

import dev.kunal.agencydeskspring.entity.MembershipRole;
import dev.kunal.agencydeskspring.entity.Task;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TaskRepository extends JpaRepository<Task, UUID> {

    Optional<Task> findByIdAndAgencyId(UUID id, UUID agencyId);

    @Modifying(flushAutomatically = true)
    @Query(value = """
            UPDATE public.tasks
            SET assignee_user_id = NULL
            WHERE agency_id = :agencyId
              AND project_id = :projectId
              AND assignee_user_id = :userId
              AND status <> 'done'
            """, nativeQuery = true)
    int clearOpenTaskAssignments(@Param("agencyId") UUID agencyId,
                                 @Param("projectId") UUID projectId,
                                 @Param("userId") UUID userId);

    @Query("""
            SELECT task
            FROM Task task
            WHERE task.agencyId = :agencyId
              AND task.projectId = :projectId
              AND (:role = dev.kunal.agencydeskspring.entity.MembershipRole.agency_admin OR (
                  :role = dev.kunal.agencydeskspring.entity.MembershipRole.agency_member AND EXISTS (
                  SELECT projectMember.id
                  FROM ProjectMember projectMember
                  WHERE projectMember.agencyId = task.agencyId
                    AND projectMember.projectId = task.projectId
                    AND projectMember.userId = :userId
                  )
              ))
              AND (:status IS NULL OR task.status = :status)
              AND (:priority IS NULL OR task.priority = :priority)
              AND (:titleSearch IS NULL OR LOWER(task.title) LIKE LOWER(CONCAT('%', :titleSearch, '%')))
            """)
    List<Task> findVisibleByAgencyAndProject(@Param("agencyId") UUID agencyId,
                                              @Param("projectId") UUID projectId,
                                              @Param("role") MembershipRole role,
                                              @Param("userId") UUID userId,
                                              @Param("status") Task.TaskStatus status,
                                              @Param("priority") Task.TaskPriority priority,
                                              @Param("titleSearch") String titleSearch);
}