package dev.kunal.agencydeskspring;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import dev.kunal.agencydeskspring.entity.Comment;
import dev.kunal.agencydeskspring.entity.FileAttachment;
import dev.kunal.agencydeskspring.repository.CommentRepository;
import dev.kunal.agencydeskspring.repository.FileAttachmentRepository;
import dev.kunal.agencydeskspring.security.JwtService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ClientVisibilityIntegrationTest {

    private static final UUID NORTHWIND_AGENCY_ID = UUID.fromString("00000000-0000-0000-0000-000000000001");
    private static final UUID CLIENT_USER_ID = UUID.fromString("00000000-0000-0000-0000-000000000101");
    private static final UUID ADMIN_USER_ID = UUID.fromString("00000000-0000-0000-0000-000000000102");
    private static final UUID NORTHWIND_PROJECT_ID = UUID.fromString("00000000-0000-0000-0000-000000000301");
    private static final UUID CLIENT_VISIBLE_TASK_ID = UUID.fromString("00000000-0000-0000-0000-000000000401");
    private static final UUID INTERNAL_TASK_ID = UUID.fromString("00000000-0000-0000-0000-000000000402");

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private FileAttachmentRepository fileAttachmentRepository;

    @Autowired
    private CommentRepository commentRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void clientCannotReadInternalTask() throws Exception {
        mockMvc.perform(get("/tasks/{taskId}", INTERNAL_TASK_ID)
                        .with(authenticatedAs(CLIENT_USER_ID)))
                .andExpect(status().isNotFound());
    }

    @Test
    void clientSeesOnlyVisibleCommentsWhileAdminSeesBoth() throws Exception {
        commentRepository.saveAndFlush(new Comment(NORTHWIND_AGENCY_ID, CLIENT_VISIBLE_TASK_ID, ADMIN_USER_ID,
                "Client-visible comment", true));
        commentRepository.saveAndFlush(new Comment(NORTHWIND_AGENCY_ID, CLIENT_VISIBLE_TASK_ID, ADMIN_USER_ID,
                "Internal comment", false));

        MvcResult clientComments = mockMvc.perform(get("/tasks/{taskId}/comments", CLIENT_VISIBLE_TASK_ID)
                        .with(authenticatedAs(CLIENT_USER_ID)))
                .andExpect(status().isOk())
                .andReturn();
        MvcResult adminComments = mockMvc.perform(get("/tasks/{taskId}/comments", CLIENT_VISIBLE_TASK_ID)
                        .with(authenticatedAs(ADMIN_USER_ID)))
                .andExpect(status().isOk())
                .andReturn();

        assertThat(objectMapper.readTree(clientComments.getResponse().getContentAsString())
                .findValuesAsText("body")).contains("Client-visible comment").doesNotContain("Internal comment");
        assertThat(objectMapper.readTree(adminComments.getResponse().getContentAsString())
                .findValuesAsText("body")).contains("Client-visible comment", "Internal comment");
    }

    @Test
    void clientSearchForInternalTaskTitleReturnsEmpty() throws Exception {
        mockMvc.perform(get("/projects/{projectId}/tasks", NORTHWIND_PROJECT_ID)
                        .param("q", "Prepare internal estimate")
                        .with(authenticatedAs(CLIENT_USER_ID)))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));
    }

    @Test
    void clientCannotDownloadInternalFile() throws Exception {
        FileAttachment internalFile = fileAttachmentRepository.saveAndFlush(new FileAttachment(
                NORTHWIND_AGENCY_ID, NORTHWIND_PROJECT_ID, INTERNAL_TASK_ID, ADMIN_USER_ID,
                "internal-estimate.pdf", "integration-test-internal-estimate.pdf", "application/pdf", 12, false));

        assertThat(internalFile.isClientVisible()).isFalse();

        mockMvc.perform(get("/files/{fileId}/download", internalFile.getId())
                        .with(authenticatedAs(CLIENT_USER_ID)))
                .andExpect(status().isNotFound());
    }

    @Test
    void clientDashboardCountsFewerTasksThanAdminForSameProject() throws Exception {
        MvcResult clientDashboard = mockMvc.perform(get("/projects/{projectId}/dashboard", NORTHWIND_PROJECT_ID)
                        .with(authenticatedAs(CLIENT_USER_ID)))
                .andExpect(status().isOk())
                .andReturn();
        MvcResult adminDashboard = mockMvc.perform(get("/projects/{projectId}/dashboard", NORTHWIND_PROJECT_ID)
                        .with(authenticatedAs(ADMIN_USER_ID)))
                .andExpect(status().isOk())
                .andReturn();

        assertThat(totalTaskCount(clientDashboard)).isLessThan(totalTaskCount(adminDashboard));
    }

    private RequestPostProcessor authenticatedAs(UUID userId) {
        return request -> {
            request.addHeader("Authorization", "Bearer " + jwtService.createToken(userId));
            request.addHeader("X-Agency-Id", NORTHWIND_AGENCY_ID.toString());
            return request;
        };
    }

    private long totalTaskCount(MvcResult dashboard) throws Exception {
        JsonNode counts = objectMapper.readTree(dashboard.getResponse().getContentAsString())
                .path("taskCountsByStatus");
        long total = 0;
        for (JsonNode count : counts) {
            total += count.asLong();
        }
        return total;
    }
}