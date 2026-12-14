package dev.kunal.agencydeskspring.repository;

import dev.kunal.agencydeskspring.entity.Invite;
import dev.kunal.agencydeskspring.entity.InviteStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface InviteRepository extends JpaRepository<Invite, UUID> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select i from Invite i where i.tokenHash = :tokenHash")
    Optional<Invite> findByTokenHashForUpdate(@Param("tokenHash") String tokenHash);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select i from Invite i where i.id = :id and i.agencyId = :agencyId")
    Optional<Invite> findByIdAndAgencyIdForUpdate(@Param("id") UUID id,
                                                  @Param("agencyId") UUID agencyId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select i from Invite i where i.agencyId = :agencyId and i.email = :email " +
            "and i.clientId is null and i.status = :status")
    Optional<Invite> findPendingWithoutClientForUpdate(@Param("agencyId") UUID agencyId,
                                                       @Param("email") String email,
                                                       @Param("status") InviteStatus status);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select i from Invite i where i.agencyId = :agencyId and i.email = :email " +
            "and i.clientId = :clientId and i.status = :status")
    Optional<Invite> findPendingForClientForUpdate(@Param("agencyId") UUID agencyId,
                                                   @Param("email") String email,
                                                   @Param("clientId") UUID clientId,
                                                   @Param("status") InviteStatus status);
}