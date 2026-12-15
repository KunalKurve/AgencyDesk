package dev.kunal.agencydeskspring;

import dev.kunal.agencydeskspring.security.JwtService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class TenantIsolationIntegrationTest {

    private static final UUID NORTHWIND_AGENCY_ID = UUID.fromString("00000000-0000-0000-0000-000000000001");
    private static final UUID NORTHWIND_ADMIN_USER_ID = UUID.fromString("00000000-0000-0000-0000-000000000102");
    private static final UUID NORTHWIND_MEMBER_USER_ID = UUID.fromString("00000000-0000-0000-0000-000000000103");
    private static final UUID NORTHWIND_PROJECT_ID = UUID.fromString("00000000-0000-0000-0000-000000000301");
    private static final UUID NORTHWIND_TASK_ID = UUID.fromString("00000000-0000-0000-0000-000000000401");
    private static final UUID BLUEPEAK_PROJECT_ID = UUID.fromString("00000000-0000-0000-0000-000000000302");
    private static final UUID BLUEPEAK_TASK_ID = UUID.fromString("00000000-0000-0000-0000-000000000403");

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void agencyCannotReadAnotherAgencysTask() throws Exception {
        mockMvc.perform(get("/tasks/{taskId}", BLUEPEAK_TASK_ID)
                        .with(authenticatedAsNorthwindAdmin()))
                .andExpect(status().isNotFound());
    }

    @Test
    void agencyCannotUpdateAnotherAgencysTask() throws Exception {
        mockMvc.perform(patch("/tasks/{taskId}", BLUEPEAK_TASK_ID)
                        .with(authenticatedAsNorthwindAdmin())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Unauthorized update\"}"))
                .andExpect(status().isNotFound());
    }

    @Test
    void databaseRejectsTaskReferencingAnotherAgencysProject() {
        assertThatThrownBy(() -> jdbcTemplate.update("""
                INSERT INTO public.tasks (id, agency_id, project_id, title)
                VALUES (?, ?, ?, ?)
                """, UUID.randomUUID(), NORTHWIND_AGENCY_ID, BLUEPEAK_PROJECT_ID, "Cross-agency task"))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void unassignedAgencyMemberCannotCreateOrUpdateProjectTasks() throws Exception {
        int removedMemberships = jdbcTemplate.update("""
                DELETE FROM public.project_members
                WHERE agency_id = ? AND project_id = ? AND user_id = ?
                """, NORTHWIND_AGENCY_ID, NORTHWIND_PROJECT_ID, NORTHWIND_MEMBER_USER_ID);
        assertThat(removedMemberships).isEqualTo(1);

        int createStatus = mockMvc.perform(post("/projects/{projectId}/tasks", NORTHWIND_PROJECT_ID)
                        .with(authenticatedAsNorthwindMember())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Unauthorized task\"}"))
                .andReturn().getResponse().getStatus();
        int patchStatus = mockMvc.perform(patch("/tasks/{taskId}", NORTHWIND_TASK_ID)
                        .with(authenticatedAsNorthwindMember())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Unauthorized update\"}"))
                .andReturn().getResponse().getStatus();

        assertThat(createStatus).isEqualTo(404);
        assertThat(patchStatus).isEqualTo(404);
    }

    private RequestPostProcessor authenticatedAsNorthwindAdmin() {
        return request -> {
            request.addHeader("Authorization", "Bearer " + jwtService.createToken(NORTHWIND_ADMIN_USER_ID));
            request.addHeader("X-Agency-Id", NORTHWIND_AGENCY_ID.toString());
            return request;
        };
    }

    private RequestPostProcessor authenticatedAsNorthwindMember() {
        return request -> {
            request.addHeader("Authorization", "Bearer " + jwtService.createToken(NORTHWIND_MEMBER_USER_ID));
            request.addHeader("X-Agency-Id", NORTHWIND_AGENCY_ID.toString());
            return request;
        };
    }
}