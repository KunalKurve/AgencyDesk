package dev.kunal.agencydeskspring.security;

import dev.kunal.agencydeskspring.entity.Membership;
import dev.kunal.agencydeskspring.repository.MembershipRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;

@Component
public class AgencyMembershipFilter extends OncePerRequestFilter {

    public static final String MEMBERSHIP_ATTRIBUTE = "agencyMembership";

    private final MembershipRepository membershipRepository;

    public AgencyMembershipFilter(MembershipRepository membershipRepository) {
        this.membershipRepository = membershipRepository;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String agencyHeader = request.getHeader("X-Agency-Id");
        if (agencyHeader == null || agencyHeader.isBlank()) {
            filterChain.doFilter(request, response);
            return;
        }

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof UUID userId)) {
            filterChain.doFilter(request, response);
            return;
        }

        UUID agencyId;
        try {
            agencyId = UUID.fromString(agencyHeader);
        } catch (IllegalArgumentException exception) {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        Membership membership = membershipRepository.findByUserIdAndAgencyId(userId, agencyId)
                .orElse(null);
        if (membership == null) {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        request.setAttribute(MEMBERSHIP_ATTRIBUTE, membership);
        filterChain.doFilter(request, response);
    }
}