package dev.kunal.agencydeskspring.api;

import dev.kunal.agencydeskspring.api.dto.CreateProjectRequest;
import dev.kunal.agencydeskspring.api.dto.ProjectResponse;
import dev.kunal.agencydeskspring.entity.Membership;
import dev.kunal.agencydeskspring.security.AgencyMembershipFilter;
import dev.kunal.agencydeskspring.service.ProjectService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/projects")
public class ProjectController {

    private final ProjectService projectService;

    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    @GetMapping
    public List<ProjectResponse> list(
            @RequestAttribute(AgencyMembershipFilter.MEMBERSHIP_ATTRIBUTE) Membership membership) {
        return projectService.list(membership);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProjectResponse create(@Valid @RequestBody CreateProjectRequest request,
                                  @RequestAttribute(AgencyMembershipFilter.MEMBERSHIP_ATTRIBUTE)
                                  Membership membership) {
        return projectService.create(membership, request);
    }
}