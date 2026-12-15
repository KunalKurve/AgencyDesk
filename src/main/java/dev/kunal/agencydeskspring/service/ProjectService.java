package dev.kunal.agencydeskspring.service;

import dev.kunal.agencydeskspring.api.dto.CreateProjectRequest;
import dev.kunal.agencydeskspring.api.dto.ProjectResponse;
import dev.kunal.agencydeskspring.entity.Membership;
import dev.kunal.agencydeskspring.entity.MembershipRole;
import dev.kunal.agencydeskspring.entity.Project;
import dev.kunal.agencydeskspring.repository.ClientRepository;
import dev.kunal.agencydeskspring.repository.ProjectRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final ClientRepository clientRepository;

    public ProjectService(ProjectRepository projectRepository, ClientRepository clientRepository) {
        this.projectRepository = projectRepository;
        this.clientRepository = clientRepository;
    }

    @Transactional(readOnly = true)
    public List<ProjectResponse> list(Membership membership) {
        if (membership.getRole() != MembershipRole.agency_admin
                && membership.getRole() != MembershipRole.agency_member
                && membership.getRole() != MembershipRole.client_user) {
            throw notFound();
        }
        boolean agencyAdmin = membership.getRole() == MembershipRole.agency_admin;
        return projectRepository.findVisibleByAgencyAndMembership(
                        membership.getAgencyId(), membership.getUserId(), agencyAdmin)
                .stream()
                .map(this::response)
                .toList();
    }

    @Transactional
    public ProjectResponse create(Membership membership, CreateProjectRequest request) {
        if (membership.getRole() != MembershipRole.agency_admin) {
            throw notFound();
        }
        if (request.clientId() != null
                && clientRepository.findByIdAndAgencyId(request.clientId(), membership.getAgencyId()).isEmpty()) {
            throw notFound();
        }

        Project project = new Project(membership.getAgencyId(), request.clientId(), request.name(),
                request.description(), request.status(), request.startsAt(), request.dueAt());
        return response(projectRepository.save(project));
    }

    private ProjectResponse response(Project project) {
        return new ProjectResponse(project.getId(), project.getAgencyId(), project.getClientId(),
                project.getName(), project.getDescription(), project.getStatus(), project.getStartsAt(),
                project.getDueAt(), project.getCreatedAt());
    }

    private ResponseStatusException notFound() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND);
    }
}