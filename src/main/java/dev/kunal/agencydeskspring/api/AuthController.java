package dev.kunal.agencydeskspring.api;

import dev.kunal.agencydeskspring.api.dto.AgencyMembershipResponse;
import dev.kunal.agencydeskspring.api.dto.LoginRequest;
import dev.kunal.agencydeskspring.api.dto.LoginResponse;
import dev.kunal.agencydeskspring.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @GetMapping("/me")
    public List<AgencyMembershipResponse> me(@AuthenticationPrincipal UUID userId) {
        return authService.agenciesForUser(userId);
    }
}