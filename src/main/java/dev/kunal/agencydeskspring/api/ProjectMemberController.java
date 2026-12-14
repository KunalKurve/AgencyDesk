package dev.kunal.agencydeskspring.api;

import dev.kunal.agencydeskspring.entity.Membership;
import dev.kunal.agencydeskspring.entity.ProjectMember;
import dev.kunal.agencydeskspring.security.AgencyMembershipFilter;
import dev.kunal.agencydeskspring.service.ProjectMemberService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/projects/{projectId}/members")
public class ProjectMemberController {

    private final ProjectMemberService projectMemberService;

    public ProjectMemberController(ProjectMemberService projectMemberService) {
        this.projectMemberService = projectMemberService;
    }

    @PostMapping("/{userId}")
    @ResponseStatus(HttpStatus.CREATED)
    public ProjectMember add(@PathVariable UUID projectId, @PathVariable UUID userId,
                             @RequestAttribute(AgencyMembershipFilter.MEMBERSHIP_ATTRIBUTE)
                             Membership membership) {
        return projectMemberService.add(membership, projectId, userId);
    }

    @DeleteMapping("/{userId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remove(@PathVariable UUID projectId, @PathVariable UUID userId,
                       @RequestAttribute(AgencyMembershipFilter.MEMBERSHIP_ATTRIBUTE)
                       Membership membership) {
        projectMemberService.remove(membership, projectId, userId);
    }
}