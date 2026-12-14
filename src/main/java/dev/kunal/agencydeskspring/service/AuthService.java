package dev.kunal.agencydeskspring.service;

import dev.kunal.agencydeskspring.api.dto.AgencyMembershipResponse;
import dev.kunal.agencydeskspring.api.dto.LoginRequest;
import dev.kunal.agencydeskspring.api.dto.LoginResponse;
import dev.kunal.agencydeskspring.repository.MembershipRepository;
import dev.kunal.agencydeskspring.repository.UserRepository;
import dev.kunal.agencydeskspring.security.JwtService;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final MembershipRepository membershipRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UserRepository userRepository, MembershipRepository membershipRepository,
                       PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.userRepository = userRepository;
        this.membershipRepository = membershipRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest request) {
        String email = normalizeEmail(request.email());
        var user = userRepository.findByEmail(email)
                .filter(candidate -> candidate.isActive() &&
                        passwordEncoder.matches(request.password(), candidate.getPasswordHash()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
        return new LoginResponse(jwtService.createToken(user.getId()), "Bearer");
    }

    @Transactional(readOnly = true)
    public List<AgencyMembershipResponse> agenciesForUser(UUID userId) {
        return membershipRepository.findAgencySummariesByUserId(userId).stream()
                .map(summary -> new AgencyMembershipResponse(
                        summary.getAgencyId(), summary.getAgencyName(), summary.getRole()))
                .toList();
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}