package dev.kunal.agencydeskspring.security;

import dev.kunal.agencydeskspring.entity.Membership;
import dev.kunal.agencydeskspring.entity.MembershipRole;
import dev.kunal.agencydeskspring.repository.MembershipRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AgencyMembershipFilterTest {

    @AfterEach
    void clearAuthentication() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void missingMembershipReturns404AndDoesNotContinue() throws Exception {
        MembershipRepository repository = mock(MembershipRepository.class);
        AgencyMembershipFilter filter = new AgencyMembershipFilter(repository);
        UUID userId = UUID.randomUUID();
        UUID agencyId = UUID.randomUUID();
        MockHttpServletRequest request = inviteRequest(agencyId);
        MockHttpServletResponse response = new MockHttpServletResponse();
        AtomicBoolean continued = new AtomicBoolean();
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(userId, null, List.of()));
        when(repository.findByUserIdAndAgencyId(userId, agencyId)).thenReturn(Optional.empty());

        filter.doFilter(request, response, (servletRequest, servletResponse) -> continued.set(true));

        assertThat(response.getStatus()).isEqualTo(404);
        assertThat(continued).isFalse();
    }

    @Test
    void membershipIsResolvedForAnyRouteWhenAgencyHeaderIsPresent() throws Exception {
        MembershipRepository repository = mock(MembershipRepository.class);
        AgencyMembershipFilter filter = new AgencyMembershipFilter(repository);
        UUID userId = UUID.randomUUID();
        UUID agencyId = UUID.randomUUID();
        Membership membership = new Membership(agencyId, userId, MembershipRole.agency_member);
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/projects");
        request.setServletPath("/projects");
        request.addHeader("X-Agency-Id", agencyId.toString());
        MockHttpServletResponse response = new MockHttpServletResponse();
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(userId, null, List.of()));
        when(repository.findByUserIdAndAgencyId(userId, agencyId)).thenReturn(Optional.of(membership));

        filter.doFilter(request, response, (servletRequest, servletResponse) -> {
        });

        assertThat(request.getAttribute(AgencyMembershipFilter.MEMBERSHIP_ATTRIBUTE)).isSameAs(membership);
    }

    @Test
    void missingAgencyHeaderPassesThroughForSecurityConfigToDecide() throws Exception {
        MembershipRepository repository = mock(MembershipRepository.class);
        AgencyMembershipFilter filter = new AgencyMembershipFilter(repository);
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/projects");
        request.setServletPath("/projects");
        MockHttpServletResponse response = new MockHttpServletResponse();
        AtomicBoolean continued = new AtomicBoolean();

        filter.doFilter(request, response, (servletRequest, servletResponse) -> continued.set(true));

        assertThat(continued).isTrue();
        verify(repository, never()).findByUserIdAndAgencyId(any(), any());
    }

    private MockHttpServletRequest inviteRequest(UUID agencyId) {
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/invites");
        request.setServletPath("/invites");
        request.addHeader("X-Agency-Id", agencyId.toString());
        return request;
    }
}