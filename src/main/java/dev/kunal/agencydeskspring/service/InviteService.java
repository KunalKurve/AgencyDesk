package dev.kunal.agencydeskspring.service;

import dev.kunal.agencydeskspring.api.dto.AcceptInviteRequest;
import dev.kunal.agencydeskspring.api.dto.CreateInviteRequest;
import dev.kunal.agencydeskspring.api.dto.InviteResponse;
import dev.kunal.agencydeskspring.entity.ClientContact;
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
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Locale;
import java.util.UUID;

@Service
public class InviteService {

    private final InviteRepository inviteRepository;
    private final MembershipRepository membershipRepository;
    private final UserRepository userRepository;
    private final ClientContactRepository clientContactRepository;
    private final PasswordEncoder passwordEncoder;
    private final EntityManager entityManager;
    private final SecureRandom secureRandom = new SecureRandom();

    public InviteService(InviteRepository inviteRepository, MembershipRepository membershipRepository,
                         UserRepository userRepository, ClientContactRepository clientContactRepository,
                         PasswordEncoder passwordEncoder, EntityManager entityManager) {
        this.inviteRepository = inviteRepository;
        this.membershipRepository = membershipRepository;
        this.userRepository = userRepository;
        this.clientContactRepository = clientContactRepository;
        this.passwordEncoder = passwordEncoder;
        this.entityManager = entityManager;
    }

    @Transactional
    public InviteResponse create(Membership inviter, CreateInviteRequest request) {
        requireAgencyAdmin(inviter);
        if (request.role() == MembershipRole.client_user && request.clientId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }

        String email = normalizeEmail(request.email());
        lockInviteKey(inviter.getAgencyId(), email, request.clientId());
        String rawToken = newToken();
        Instant expiresAt = Instant.now().plus(7, ChronoUnit.DAYS);
        Invite invite = (request.clientId() == null
                ? inviteRepository.findPendingWithoutClientForUpdate(
                        inviter.getAgencyId(), email, InviteStatus.pending)
                : inviteRepository.findPendingForClientForUpdate(
                        inviter.getAgencyId(), email, request.clientId(), InviteStatus.pending))
                .orElse(null);
        if (invite == null) {
            invite = new Invite(inviter.getAgencyId(), email, request.role(), request.clientId(),
                    inviter.getUserId(), hashToken(rawToken), expiresAt);
        } else {
            invite.renew(hashToken(rawToken), expiresAt);
        }

        invite = inviteRepository.saveAndFlush(invite);
        return response(invite, rawToken);
    }

    @Transactional
    public InviteResponse resend(Membership inviter, UUID inviteId) {
        requireAgencyAdmin(inviter);
        Invite invite = inviteRepository.findByIdAndAgencyIdForUpdate(inviteId, inviter.getAgencyId())
                .filter(candidate -> candidate.getStatus() == InviteStatus.pending)
                .orElseThrow(this::notFound);
        String rawToken = newToken();
        Instant expiresAt = Instant.now().plus(7, ChronoUnit.DAYS);
        invite.renew(hashToken(rawToken), expiresAt);
        return response(inviteRepository.saveAndFlush(invite), rawToken);
    }

    @Transactional
    public void accept(String rawToken, AcceptInviteRequest request) {
        Invite invite = inviteRepository.findByTokenHashForUpdate(hashToken(rawToken))
                .orElseThrow(this::notFound);
        if (invite.getStatus() == InviteStatus.accepted) {
            return;
        }
        if (invite.getStatus() != InviteStatus.pending || invite.getExpiresAt().isBefore(Instant.now())) {
            throw notFound();
        }

        User user = userRepository.findByEmail(invite.getEmail()).orElse(null);
        if (user == null) {
            if (request == null || isBlank(request.fullName()) || isBlank(request.password())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
            }
            user = userRepository.saveAndFlush(new User(invite.getEmail(),
                    passwordEncoder.encode(request.password()), request.fullName().trim()));
        }
        if (!user.isActive()) {
            throw notFound();
        }

        if (membershipRepository.findByUserIdAndAgencyId(user.getId(), invite.getAgencyId()).isEmpty()) {
            membershipRepository.save(new Membership(invite.getAgencyId(), user.getId(), invite.getRole()));
        }

        if (invite.getRole() == MembershipRole.client_user && invite.getClientId() != null) {
            ClientContact existingContact = clientContactRepository
                    .findByAgencyIdAndUserId(invite.getAgencyId(), user.getId()).orElse(null);
            if (existingContact == null) {
                clientContactRepository.save(new ClientContact(
                        invite.getAgencyId(), invite.getClientId(), user.getId()));
            } else if (!existingContact.getClientId().equals(invite.getClientId())) {
                throw notFound();
            }
        }

        invite.accept();
        inviteRepository.save(invite);
    }

    private void lockInviteKey(UUID agencyId, String email, UUID clientId) {
        String lockKey = agencyId + ":" + email + ":" + (clientId == null ? "" : clientId);
        entityManager.createNativeQuery("select pg_advisory_xact_lock(hashtextextended(:lockKey, 0))")
                .setParameter("lockKey", lockKey)
                .getSingleResult();
    }

    private void requireAgencyAdmin(Membership membership) {
        if (membership == null || membership.getRole() != MembershipRole.agency_admin) {
            throw notFound();
        }
    }

    private InviteResponse response(Invite invite, String rawToken) {
        return new InviteResponse(invite.getId(), invite.getEmail(), rawToken, invite.getExpiresAt());
    }

    private String newToken() {
        byte[] bytes = new byte[32];
        secureRandom.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private String hashToken(String token) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(token.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException(exception);
        }
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    private ResponseStatusException notFound() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND);
    }
}