package dev.kunal.agencydeskspring.service;

import dev.kunal.agencydeskspring.entity.Membership;
import dev.kunal.agencydeskspring.entity.MembershipRole;
import dev.kunal.agencydeskspring.entity.Project;
import dev.kunal.agencydeskspring.entity.ProjectMember;
import dev.kunal.agencydeskspring.repository.MembershipRepository;
import dev.kunal.agencydeskspring.repository.ProjectMemberRepository;
import dev.kunal.agencydeskspring.repository.ProjectRepository;
import dev.kunal.agencydeskspring.repository.TaskRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

@Service
public class ProjectMemberService {

    private final ProjectMemberRepository projectMemberRepository;
    private final ProjectRepository projectRepository;
    private final MembershipRepository membershipRepository;
    private final TaskRepository taskRepository;

    public ProjectMemberService(ProjectMemberRepository projectMemberRepository,
                                ProjectRepository projectRepository,
                                MembershipRepository membershipRepository,
                                TaskRepository taskRepository) {
        this.projectMemberRepository = projectMemberRepository;
        this.projectRepository = projectRepository;
        this.membershipRepository = membershipRepository;
        this.taskRepository = taskRepository;
    }

    @Transactional
    public ProjectMember add(Membership actor, UUID projectId, UUID userId) {
        requireAgencyAdmin(actor);
        requireProject(actor.getAgencyId(), projectId);

        Membership targetMembership = membershipRepository.findByUserIdAndAgencyId(userId, actor.getAgencyId())
                .orElseThrow(this::notFound);
        if (targetMembership.getRole() == MembershipRole.client_user) {
            throw notFound();
        }

        if (projectMemberRepository.findByAgencyIdAndProjectIdAndUserId(
                actor.getAgencyId(), projectId, userId).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT);
        }

        return projectMemberRepository.save(new ProjectMember(actor.getAgencyId(), projectId, userId));
    }

    @Transactional
    public void remove(Membership actor, UUID projectId, UUID userId) {
        requireAgencyAdmin(actor);
        requireProject(actor.getAgencyId(), projectId);

        ProjectMember projectMember = projectMemberRepository
                .findByAgencyIdAndProjectIdAndUserId(actor.getAgencyId(), projectId, userId)
                .orElseThrow(this::notFound);

        taskRepository.clearOpenTaskAssignments(actor.getAgencyId(), projectId, userId);
        projectMemberRepository.delete(projectMember);
    }

    private void requireAgencyAdmin(Membership actor) {
        if (actor == null || actor.getRole() != MembershipRole.agency_admin) {
            throw notFound();
        }
    }

    private void requireProject(UUID agencyId, UUID projectId) {
        Project project = projectRepository.findById(projectId).orElseThrow(this::notFound);
        if (!project.getAgencyId().equals(agencyId)) {
            throw notFound();
        }
    }

    private ResponseStatusException notFound() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND);
    }
}