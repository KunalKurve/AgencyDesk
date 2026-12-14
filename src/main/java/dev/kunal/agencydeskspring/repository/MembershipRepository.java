package dev.kunal.agencydeskspring.repository;

import dev.kunal.agencydeskspring.entity.Membership;
import dev.kunal.agencydeskspring.entity.MembershipRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MembershipRepository extends JpaRepository<Membership, UUID> {

    Optional<Membership> findByUserIdAndAgencyId(UUID userId, UUID agencyId);

    @Query("select m from Membership m where m.userId = :userId and m.agencyId = :agencyId and m.role = :role")
    Optional<Membership> findByUserAndAgencyAndRole(@Param("userId") UUID userId,
                                                     @Param("agencyId") UUID agencyId,
                                                     @Param("role") MembershipRole role);

    @Query("select a.id as agencyId, a.name as agencyName, m.role as role " +
            "from Membership m join Agency a on a.id = m.agencyId " +
            "where m.userId = :userId order by a.name")
    List<AgencyMembershipSummary> findAgencySummariesByUserId(@Param("userId") UUID userId);

    interface AgencyMembershipSummary {
        UUID getAgencyId();

        String getAgencyName();

        MembershipRole getRole();
    }
}