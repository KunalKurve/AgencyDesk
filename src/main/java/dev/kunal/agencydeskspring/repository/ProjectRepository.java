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
                  FROM public.memberships m
                  WHERE m.agency_id = p.agency_id
                    AND m.user_id = :userId
                    AND m.role = 'client_user'::public.membership_role
                    AND EXISTS (
                        SELECT 1
                        FROM public.client_contacts cc
                        WHERE cc.agency_id = p.agency_id
                          AND cc.client_id = p.client_id
                          AND cc.user_id = :userId
                    )
              ) OR EXISTS (
                  SELECT 1
                  FROM public.memberships m
                  JOIN public.project_members pm
                    ON pm.agency_id = m.agency_id
                   AND pm.user_id = m.user_id
                  WHERE m.agency_id = p.agency_id
                    AND m.user_id = :userId
                    AND m.role = 'agency_member'::public.membership_role
                    AND pm.project_id = p.id
              ))
            """, nativeQuery = true)
    List<Project> findVisibleByAgencyAndMembership(@Param("agencyId") UUID agencyId,
                                                    @Param("userId") UUID userId,
                                                    @Param("agencyAdmin") boolean agencyAdmin);
}