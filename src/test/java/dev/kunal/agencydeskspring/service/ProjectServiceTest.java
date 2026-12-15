package dev.kunal.agencydeskspring.service;

import dev.kunal.agencydeskspring.api.dto.CreateProjectRequest;
import dev.kunal.agencydeskspring.entity.Membership;
import dev.kunal.agencydeskspring.entity.MembershipRole;
import dev.kunal.agencydeskspring.entity.Project;
import dev.kunal.agencydeskspring.repository.ClientRepository;
import dev.kunal.agencydeskspring.repository.ProjectRepository;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ProjectServiceTest {

    private final ProjectRepository projectRepository = mock(ProjectRepository.class);
    private final ClientRepository clientRepository = mock(ClientRepository.class);
    private final ProjectService projectService = new ProjectService(projectRepository, clientRepository);

    @Test
    void agencyMemberProjectListUsesMembershipVisibilityQuery() {
        UUID agencyId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        Project project = project(agencyId, UUID.randomUUID());
        when(projectRepository.findVisibleByAgencyAndMembership(agencyId, userId, false))
                .thenReturn(List.of(project));

        var projects = projectService.list(new Membership(agencyId, userId, MembershipRole.agency_member));

        assertThat(projects).hasSize(1);
        verify(projectRepository).findVisibleByAgencyAndMembership(agencyId, userId, false);
    }

    @Test
    void agencyAdminProjectListRequestsAllProjectsInTheirAgency() {
        UUID agencyId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        when(projectRepository.findVisibleByAgencyAndMembership(agencyId, userId, true)).thenReturn(List.of());

        projectService.list(new Membership(agencyId, userId, MembershipRole.agency_admin));

        verify(projectRepository).findVisibleByAgencyAndMembership(agencyId, userId, true);
    }

    @Test
    void clientUserCanListProjectsButCannotCreateProjects() {
        UUID agencyId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        Membership membership = new Membership(agencyId, userId, MembershipRole.client_user);
        when(projectRepository.findVisibleByAgencyAndMembership(agencyId, userId, false)).thenReturn(List.of());

        assertThat(projectService.list(membership)).isEmpty();
        assertNotFound(() -> projectService.create(membership,
                new CreateProjectRequest("Project", null, null, null, null, null)));

        verify(projectRepository).findVisibleByAgencyAndMembership(agencyId, userId, false);
        verify(projectRepository, never()).save(any(Project.class));
    }

    @Test
    void agencyMemberCannotCreateProjects() {
        Membership membership = new Membership(UUID.randomUUID(), UUID.randomUUID(), MembershipRole.agency_member);

        assertNotFound(() -> projectService.create(membership,
                new CreateProjectRequest("Project", null, null, null, null, null)));

        verify(projectRepository, never()).save(any(Project.class));
    }

    @Test
    void agencyAdminCreatesProjectUsingMembershipAgencyId() {
        UUID agencyId = UUID.randomUUID();
        UUID projectId = UUID.randomUUID();
        when(projectRepository.save(any(Project.class))).thenAnswer(invocation -> {
            Project project = invocation.getArgument(0);
            ReflectionTestUtils.setField(project, "id", projectId);
            return project;
        });

        var response = projectService.create(
                new Membership(agencyId, UUID.randomUUID(), MembershipRole.agency_admin),
                new CreateProjectRequest("Project", "Description", null, null, null, null));

        assertThat(response.id()).isEqualTo(projectId);
        assertThat(response.agencyId()).isEqualTo(agencyId);
        assertThat(response.status()).isEqualTo("active");
    }

    @Test
    void agencyAdminCannotUseClientFromAnotherAgency() {
        UUID agencyId = UUID.randomUUID();
        UUID clientId = UUID.randomUUID();
        when(clientRepository.findByIdAndAgencyId(clientId, agencyId)).thenReturn(Optional.empty());

        assertNotFound(() -> projectService.create(
                new Membership(agencyId, UUID.randomUUID(), MembershipRole.agency_admin),
                new CreateProjectRequest("Project", null, null, null, null, clientId)));

        verify(projectRepository, never()).save(any(Project.class));
    }

    private Project project(UUID agencyId, UUID id) {
        Project project = new Project(agencyId, null, "Project", null, null, null, null);
        ReflectionTestUtils.setField(project, "id", id);
        return project;
    }

    private void assertNotFound(org.assertj.core.api.ThrowableAssert.ThrowingCallable action) {
        assertThatThrownBy(action).isInstanceOfSatisfying(ResponseStatusException.class,
                exception -> assertThat(exception.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND));
    }
}