package dev.kunal.agencydeskspring.service;

import dev.kunal.agencydeskspring.api.dto.LoginRequest;
import dev.kunal.agencydeskspring.entity.User;
import dev.kunal.agencydeskspring.repository.MembershipRepository;
import dev.kunal.agencydeskspring.repository.UserRepository;
import dev.kunal.agencydeskspring.security.JwtService;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class AuthServiceTest {

    private final UserRepository userRepository = mock(UserRepository.class);
    private final MembershipRepository membershipRepository = mock(MembershipRepository.class);
    private final PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);
    private final JwtService jwtService = new JwtService("agencydesk-test-signing-key-that-is-at-least-32-bytes");
    private final AuthService authService = new AuthService(
            userRepository, membershipRepository, passwordEncoder, jwtService);

    @Test
    void loginIssuesTokenForExistingActiveUser() {
        UUID userId = UUID.randomUUID();
        User user = new User("person@example.test", "encoded", "Person");
        ReflectionTestUtils.setField(user, "id", userId);
        when(userRepository.findByEmail("person@example.test")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("password", "encoded")).thenReturn(true);

        String token = authService.login(new LoginRequest("PERSON@example.test", "password")).token();

        assertThat(jwtService.readUserId(token)).isEqualTo(userId);
    }

    @Test
    void invalidPasswordIsUnauthorized() {
        User user = new User("person@example.test", "encoded", "Person");
        when(userRepository.findByEmail("person@example.test")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrong", "encoded")).thenReturn(false);

        assertThatThrownBy(() -> authService.login(new LoginRequest("person@example.test", "wrong")))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("401");
    }
}