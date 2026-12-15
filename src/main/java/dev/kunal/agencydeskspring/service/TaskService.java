package dev.kunal.agencydeskspring.service;

import dev.kunal.agencydeskspring.entity.Membership;
import dev.kunal.agencydeskspring.entity.MembershipRole;
import dev.kunal.agencydeskspring.entity.Project;
import dev.kunal.agencydeskspring.entity.Task;
import dev.kunal.agencydeskspring.repository.ProjectRepository;
import dev.kunal.agencydeskspring.repository.TaskRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class TaskService {

    private final TaskRepository taskRepository;
    private final ProjectRepository projectRepository;

    public TaskService(TaskRepository taskRepository, ProjectRepository projectRepository) {
        this.taskRepository = taskRepository;
        this.projectRepository = projectRepository;
    }

    @Transactional(readOnly = true)
    public List<Task> list(Membership membership, UUID projectId, Task.TaskStatus status,
                           Task.TaskPriority priority, String titleSearch) {
        requireTaskReader(membership);
        MembershipRole role = membership.getRole();
        return taskRepository.findVisibleTasks(membership.getAgencyId(), projectId, null,
                role == MembershipRole.agency_admin, role == MembershipRole.agency_member,
                role == MembershipRole.client_user, membership.getUserId(), status, priority, titleSearch);
    }

    @Transactional
    public Task create(Membership membership, UUID projectId, String title, String description,
                       Task.TaskStatus status, Task.TaskPriority priority, UUID assigneeUserId,
                       Instant dueAt, boolean clientVisible) {
        if (membership == null || membership.getRole() == MembershipRole.client_user) {
            throw notFound();
        }

        Project project = projectRepository.findById(projectId).orElseThrow(this::notFound);
        if (!project.getAgencyId().equals(membership.getAgencyId())) {
            throw notFound();
        }

        Task task = new Task(membership.getAgencyId(), projectId, assigneeUserId, title, description,
                status, priority, clientVisible, dueAt);
        return taskRepository.save(task);
    }

    @Transactional(readOnly = true)
    public Task get(Membership membership, UUID taskId) {
        requireTaskReader(membership);
        MembershipRole role = membership.getRole();
        return taskRepository.findVisibleTasks(membership.getAgencyId(), null, taskId,
                        role == MembershipRole.agency_admin, role == MembershipRole.agency_member,
                        role == MembershipRole.client_user, membership.getUserId(), null, null, null)
                .stream()
                .findFirst()
                .orElseThrow(this::notFound);
    }

    @Transactional
    public Task patch(Membership membership, UUID taskId, Map<String, Object> updates) {
        Task task = findInAgency(membership, taskId);
        updates.forEach((field, value) -> {
            switch (field) {
                case "title" -> task.updateTitle((String) value);
                case "description" -> task.updateDescription((String) value);
                case "status" -> task.updateStatus((Task.TaskStatus) value);
                case "priority" -> task.updatePriority((Task.TaskPriority) value);
                case "assigneeUserId" -> task.updateAssigneeUserId((UUID) value);
                case "dueAt" -> task.updateDueAt((Instant) value);
                case "clientVisible" -> task.updateClientVisible((Boolean) value);
                default -> throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
            }
        });
        return task;
    }

    private Task findInAgency(Membership membership, UUID taskId) {
        if (membership == null || membership.getRole() == MembershipRole.client_user) {
            throw notFound();
        }
        return taskRepository.findByIdAndAgencyId(taskId, membership.getAgencyId())
                .orElseThrow(this::notFound);
    }

    private void requireTaskReader(Membership membership) {
        if (membership == null || (membership.getRole() != MembershipRole.agency_admin
                && membership.getRole() != MembershipRole.agency_member
                && membership.getRole() != MembershipRole.client_user)) {
            throw notFound();
        }
    }

    private ResponseStatusException notFound() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND);
    }
}