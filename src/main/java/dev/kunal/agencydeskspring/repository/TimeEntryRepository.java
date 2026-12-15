package dev.kunal.agencydeskspring.repository;

import dev.kunal.agencydeskspring.entity.TimeEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface TimeEntryRepository extends JpaRepository<TimeEntry, UUID> {

    List<TimeEntry> findByAgencyIdAndTaskIdOrderByLoggedAtAscIdAsc(UUID agencyId, UUID taskId);

    @Query(value = """
            SELECT COALESCE(SUM(te.minutes), 0)
            FROM public.time_entries te
            JOIN public.tasks t
              ON t.agency_id = te.agency_id
             AND t.id = te.task_id
            WHERE te.agency_id = :agencyId
              AND t.project_id = :projectId
              AND (:clientUser = false OR t.is_client_visible = true)
            """, nativeQuery = true)
    Long sumMinutesByAgencyAndProject(@Param("agencyId") UUID agencyId,
                                      @Param("projectId") UUID projectId,
                                      @Param("clientUser") boolean clientUser);
}