package dev.kunal.agencydeskspring.repository;

import dev.kunal.agencydeskspring.entity.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface ProjectRepository extends JpaRepository<Project, UUID> {

    @Query(value = """
            SELECT p.*
            FROM public.projects p
            WHERE p.agency_id = :agencyId
              AND (:agencyAdmin = true OR EXISTS (
                  SELECT 1
                  FROM public.project_members pm
                  WHERE pm.agency_id = p.agency_id
                    AND pm.project_id = p.id
                    AND pm.user_id = :userId
              ))
            """, nativeQuery = true)
    List<Project> findVisibleByAgencyAndMembership(@Param("agencyId") UUID agencyId,
                                                    @Param("userId") UUID userId,
                                                    @Param("agencyAdmin") boolean agencyAdmin);
}