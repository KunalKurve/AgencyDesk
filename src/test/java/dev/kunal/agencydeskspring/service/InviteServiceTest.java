package dev.kunal.agencydeskspring.service;

import dev.kunal.agencydeskspring.api.dto.AcceptInviteRequest;
import dev.kunal.agencydeskspring.api.dto.CreateInviteRequest;
import dev.kunal.agencydeskspring.entity.Invite;
import dev.kunal.agencydeskspring.entity.InviteStatus;
import dev.kunal.agencydeskspring.entity.Membership;
import dev.kunal.agencydeskspring.entity.MembershipRole;
import dev.kunal.agencydeskspring.entity.User;
import dev.kunal.agencydeskspring.repository.ClientContactRepository;
import dev.kunal.agencydeskspring.repository.InviteRepository;
import dev.kunal.agencydeskspring.repository.MembershipRepository;
import dev.kunal.agencydeskspring.repository.UserRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class InviteServiceTest {

    private final InviteRepository inviteRepository = mock(InviteRepository.class);
    private final MembershipRepository membershipRepository = mock(MembershipRepository.class);
    private final UserRepository userRepository = mock(UserRepository.class);
    private final ClientContactRepository clientContactRepository = mock(ClientContactRepository.class);
    private final PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);
    private final EntityManager entityManager = mock(EntityManager.class);
    private final Query lockQuery = mock(Query.class);
    private final InviteService inviteService = new InviteService(inviteRepository, membershipRepository,
            userRepository, clientContactRepository, passwordEncoder, entityManager);

    @Test
    void creatingAnExistingPendingInviteRotatesItInsteadOfAddingAnotherRow() {
        UUID agencyId = UUID.randomUUID();
        UUID inviterId = UUID.randomUUID();
        Invite existing = new Invite(agencyId, "person@example.test", MembershipRole.agency_member,
                null, inviterId, "old-hash", Instant.now().plusSeconds(3600));
        UUID inviteId = UUID.randomUUID();
        ReflectionTestUtils.setField(existing, "id", inviteId);
        when(entityManager.createNativeQuery(anyString())).thenReturn(lockQuery);
        when(lockQuery.setParameter(anyString(), any())).thenReturn(lockQuery);
        when(lockQuery.getSingleResult()).thenReturn(null);
        when(inviteRepository.findPendingWithoutClientForUpdate(
                agencyId, "person@example.test", InviteStatus.pending)).thenReturn(Optional.of(existing));
        when(inviteRepository.saveAndFlush(any(Invite.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var response = inviteService.create(new Membership(agencyId, inviterId, MembershipRole.agency_admin),
                new CreateInviteRequest("PERSON@example.test", MembershipRole.agency_member, null));

        assertThat(response.id()).isEqualTo(inviteId);
        assertThat(response.token()).isNotBlank();
        assertThat(existing.getTokenHash()).isNotEqualTo("old-hash");
        verify(inviteRepository, times(1)).saveAndFlush(existing);
    }

    @Test
    void acceptingTheSameInviteTwiceCreatesOneUserAndMembership() {
        UUID agencyId = UUID.randomUUID();
        UUID inviterId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        Invite invite = new Invite(agencyId, "person@example.test", MembershipRole.agency_member,
                null, inviterId, "token-hash", Instant.now().plusSeconds(3600));
        Map<String, User> users = new java.util.HashMap<>();
        AtomicReference<Membership> membership = new AtomicReference<>();
        when(inviteRepository.findByTokenHashForUpdate(anyString())).thenReturn(Optional.of(invite));
        when(userRepository.findByEmail("person@example.test"))
                .thenAnswer(invocation -> Optional.ofNullable(users.get("person@example.test")));
        when(passwordEncoder.encode("password")).thenReturn("encoded-password");
        when(userRepository.saveAndFlush(any(User.class))).thenAnswer(invocation -> {
            User saved = invocation.getArgument(0);
            ReflectionTestUtils.setField(saved, "id", userId);
            users.put(saved.getEmail(), saved);
            return saved;
        });
        when(membershipRepository.findByUserIdAndAgencyId(userId, agencyId))
                .thenAnswer(invocation -> Optional.ofNullable(membership.get()));
        when(membershipRepository.save(any(Membership.class))).thenAnswer(invocation -> {
            Membership saved = invocation.getArgument(0);
            membership.set(saved);
            return saved;
        });

        inviteService.accept("raw-token", new AcceptInviteRequest("Person", "password"));
        inviteService.accept("raw-token", null);

        assertThat(invite.getStatus()).isEqualTo(InviteStatus.accepted);
        verify(userRepository, times(1)).saveAndFlush(any(User.class));
        verify(membershipRepository, times(1)).save(any(Membership.class));
        verify(inviteRepository, times(1)).save(invite);
        verify(clientContactRepository, never()).save(any());
    }
}