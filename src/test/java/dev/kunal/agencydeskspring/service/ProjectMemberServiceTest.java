package dev.kunal.agencydeskspring.service;

import dev.kunal.agencydeskspring.entity.Membership;
import dev.kunal.agencydeskspring.entity.MembershipRole;
import dev.kunal.agencydeskspring.entity.ProjectMember;
import dev.kunal.agencydeskspring.entity.Task;
import dev.kunal.agencydeskspring.repository.ProjectMemberRepository;
import dev.kunal.agencydeskspring.repository.TaskRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
class ProjectMemberServiceTest {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private EntityManager entityManager;

    @Autowired
    private ProjectMemberRepository projectMemberRepository;

    @Autowired
    private ProjectMemberService projectMemberService;

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private TaskService taskService;

    @Test
    @Transactional
    void removingProjectMemberKeepsTaskAndClearsAssignee() {
        UUID agencyId = UUID.randomUUID();
        UUID adminId = UUID.randomUUID();
        UUID memberId = UUID.randomUUID();
        UUID projectId = UUID.randomUUID();

        jdbcTemplate.update("INSERT INTO public.agencies (id, name, slug) VALUES (?, ?, ?)",
                agencyId, "Test agency", "test-" + agencyId);
        insertUser(adminId, "admin-" + agencyId + "@test.example");
        insertUser(memberId, "member-" + agencyId + "@test.example");
        insertMembership(agencyId, adminId, MembershipRole.agency_admin);
        insertMembership(agencyId, memberId, MembershipRole.agency_member);
        jdbcTemplate.update("INSERT INTO public.projects (id, agency_id, name) VALUES (?, ?, ?)",
                projectId, agencyId, "Test project");
        projectMemberRepository.save(new ProjectMember(agencyId, projectId, memberId));

        Membership admin = new Membership(agencyId, adminId, MembershipRole.agency_admin);
        Task assignedTask = taskService.create(admin, projectId, "Assigned task", null,
                Task.TaskStatus.todo, Task.TaskPriority.medium, memberId, null, true);

        projectMemberService.remove(admin, projectId, memberId);
        entityManager.clear();

        Task remainingTask = taskRepository.findByIdAndAgencyId(assignedTask.getId(), agencyId).orElseThrow();
        assertThat(remainingTask.getAssigneeUserId()).isNull();
    }

    private void insertUser(UUID userId, String email) {
        jdbcTemplate.update("""
                INSERT INTO public.users (id, email, password_hash, full_name)
                VALUES (?, ?, 'test-hash', 'Test user')
                """, userId, email);
    }

    private void insertMembership(UUID agencyId, UUID userId, MembershipRole role) {
        jdbcTemplate.update("""
                INSERT INTO public.memberships (agency_id, user_id, role)
                VALUES (?, ?, CAST(? AS public.membership_role))
                """, agencyId, userId, role.name());
    }
}