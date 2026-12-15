package dev.kunal.agencydeskspring.service;

import dev.kunal.agencydeskspring.entity.Membership;
import dev.kunal.agencydeskspring.entity.MembershipRole;
import dev.kunal.agencydeskspring.entity.Task;
import dev.kunal.agencydeskspring.entity.TimeEntry;
import dev.kunal.agencydeskspring.repository.TimeEntryRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class TimeEntryService {

    private final TimeEntryRepository timeEntryRepository;
    private final TaskService taskService;
    private final ProjectService projectService;

    public TimeEntryService(TimeEntryRepository timeEntryRepository, TaskService taskService,
                            ProjectService projectService) {
        this.timeEntryRepository = timeEntryRepository;
        this.taskService = taskService;
        this.projectService = projectService;
    }

    @Transactional
    public TimeEntry create(Membership membership, UUID taskId, int minutes, String note, LocalDate entryDate) {
        requireAgencyStaff(membership);
        if (minutes <= 0 || entryDate == null) {
            throw badRequest();
        }

        Task task = taskService.get(membership, taskId);
        return timeEntryRepository.save(new TimeEntry(task.getAgencyId(), task.getId(), membership.getUserId(),
                minutes, note, entryDate));
    }

    @Transactional(readOnly = true)
    public List<TimeEntry> list(Membership membership, UUID taskId) {
        requireAgencyStaff(membership);
        Task task = taskService.get(membership, taskId);
        return timeEntryRepository.findByAgencyIdAndTaskIdOrderByLoggedAtAscIdAsc(
                task.getAgencyId(), task.getId());
    }

    @Transactional(readOnly = true)
    public double projectHours(Membership membership, UUID projectId) {
        if (membership == null || projectService.list(membership).stream()
                .noneMatch(project -> project.id().equals(projectId))) {
            throw notFound();
        }
        boolean clientUser = membership.getRole() == MembershipRole.client_user;
        long totalMinutes = timeEntryRepository.sumMinutesByAgencyAndProject(
                membership.getAgencyId(), projectId, clientUser);
        return totalMinutes / 60.0;
    }

    @Transactional(readOnly = true)
    public Map<String, Object> projectDashboard(Membership membership, UUID projectId) {
        double totalHours = projectHours(membership, projectId);
        Map<String, Long> taskCountsByStatus = new LinkedHashMap<>();
        for (Task.TaskStatus status : Task.TaskStatus.values()) {
            taskCountsByStatus.put(status.name(), 0L);
        }
        for (Task task : taskService.list(membership, projectId, null, null, null)) {
            taskCountsByStatus.compute(task.getStatus().name(), (status, count) -> count + 1);
        }
        return Map.of("taskCountsByStatus", taskCountsByStatus, "totalHours", totalHours);
    }

    private void requireAgencyStaff(Membership membership) {
        if (membership == null || (membership.getRole() != MembershipRole.agency_admin
                && membership.getRole() != MembershipRole.agency_member)) {
            throw notFound();
        }
    }

    private ResponseStatusException badRequest() {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST);
    }

    private ResponseStatusException notFound() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND);
    }
}