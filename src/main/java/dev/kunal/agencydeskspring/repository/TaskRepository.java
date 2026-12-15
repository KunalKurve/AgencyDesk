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
              AND task.projectId = COALESCE(:projectId, task.projectId)
              AND task.id = COALESCE(:taskId, task.id)
              AND (
                  :agencyAdmin = true
                  OR (:agencyMember = true AND EXISTS (
                  SELECT projectMember.id
                  FROM ProjectMember projectMember
                  WHERE projectMember.agencyId = task.agencyId
                    AND projectMember.projectId = task.projectId
                    AND projectMember.userId = :userId
                  ))
                  OR (:clientUser = true AND task.clientVisible = true AND EXISTS (
                      SELECT project.id
                      FROM Project project
                      WHERE project.agencyId = task.agencyId
                        AND project.id = task.projectId
                        AND EXISTS (
                            SELECT clientContact.id
                            FROM ClientContact clientContact
                            WHERE clientContact.agencyId = project.agencyId
                              AND clientContact.clientId = project.clientId
                              AND clientContact.userId = :userId
                        )
                  )
                  )
              )
              AND task.status = COALESCE(:status, task.status)
              AND task.priority = COALESCE(:priority, task.priority)
              AND LOWER(task.title) LIKE LOWER(CONCAT('%', COALESCE(:titleSearch, ''), '%'))
            """)
    List<Task> findVisibleTasks(@Param("agencyId") UUID agencyId,
                                @Param("projectId") UUID projectId,
                                @Param("taskId") UUID taskId,
                                @Param("agencyAdmin") boolean agencyAdmin,
                                @Param("agencyMember") boolean agencyMember,
                                @Param("clientUser") boolean clientUser,
                                @Param("userId") UUID userId,
                                @Param("status") Task.TaskStatus status,
                                @Param("priority") Task.TaskPriority priority,
                                @Param("titleSearch") String titleSearch);
}