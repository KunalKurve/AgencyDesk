package dev.kunal.agencydeskspring.api;

import dev.kunal.agencydeskspring.api.dto.CreateProjectRequest;
import dev.kunal.agencydeskspring.api.dto.ProjectResponse;
import dev.kunal.agencydeskspring.entity.Membership;
import dev.kunal.agencydeskspring.security.AgencyMembershipFilter;
import dev.kunal.agencydeskspring.service.ProjectService;
import dev.kunal.agencydeskspring.service.TimeEntryService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/projects")
public class ProjectController {

    private final ProjectService projectService;
    private final TimeEntryService timeEntryService;

    public ProjectController(ProjectService projectService, TimeEntryService timeEntryService) {
        this.projectService = projectService;
        this.timeEntryService = timeEntryService;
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

    @GetMapping("/{projectId}/hours")
    public double hours(@PathVariable UUID projectId,
                        @RequestAttribute(AgencyMembershipFilter.MEMBERSHIP_ATTRIBUTE) Membership membership) {
        return timeEntryService.projectHours(membership, projectId);
    }

    @GetMapping("/{projectId}/dashboard")
    public Map<String, Object> dashboard(
            @PathVariable UUID projectId,
            @RequestAttribute(AgencyMembershipFilter.MEMBERSHIP_ATTRIBUTE) Membership membership) {
        return timeEntryService.projectDashboard(membership, projectId);
    }
}