package dev.kunal.agencydeskspring.api;

import com.fasterxml.jackson.databind.JsonNode;
import dev.kunal.agencydeskspring.entity.Comment;
import dev.kunal.agencydeskspring.entity.FileAttachment;
import dev.kunal.agencydeskspring.entity.Membership;
import dev.kunal.agencydeskspring.entity.Task;
import dev.kunal.agencydeskspring.entity.TimeEntry;
import dev.kunal.agencydeskspring.security.AgencyMembershipFilter;
import dev.kunal.agencydeskspring.service.CommentService;
import dev.kunal.agencydeskspring.service.FileAttachmentService;
import dev.kunal.agencydeskspring.service.TaskService;
import dev.kunal.agencydeskspring.service.TimeEntryService;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.multipart.MultipartFile;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
public class TaskController {

    private final TaskService taskService;
    private final CommentService commentService;
    private final TimeEntryService timeEntryService;
    private final FileAttachmentService fileAttachmentService;

    public TaskController(TaskService taskService, CommentService commentService, TimeEntryService timeEntryService,
                          FileAttachmentService fileAttachmentService) {
        this.taskService = taskService;
        this.commentService = commentService;
        this.timeEntryService = timeEntryService;
        this.fileAttachmentService = fileAttachmentService;
    }

    @PostMapping("/projects/{projectId}/tasks")
    @ResponseStatus(HttpStatus.CREATED)
    public Task create(@PathVariable UUID projectId,
                       @RequestAttribute(value = AgencyMembershipFilter.MEMBERSHIP_ATTRIBUTE, required = false)
                       Membership membership,
                       @RequestBody JsonNode body) {
        requireObject(body);
        return taskService.create(membership, projectId, requiredText(body, "title"),
                nullableText(body, "description"), enumValue(body, "status", Task.TaskStatus.class,
                        Task.TaskStatus.todo),
                enumValue(body, "priority", Task.TaskPriority.class, Task.TaskPriority.medium),
                nullableUuid(body, "assigneeUserId"), nullableInstant(body, "dueAt"),
                booleanValue(body, "clientVisible", true));
    }

    @GetMapping("/projects/{projectId}/tasks")
    public List<Task> list(@PathVariable UUID projectId,
                           @RequestAttribute(value = AgencyMembershipFilter.MEMBERSHIP_ATTRIBUTE, required = false)
                           Membership membership,
                           @RequestParam(required = false) Task.TaskStatus status,
                           @RequestParam(required = false) Task.TaskPriority priority,
                           @RequestParam(name = "q", required = false) String titleSearch) {
        return taskService.list(membership, projectId, status, priority, titleSearch);
    }

    @GetMapping("/tasks/{taskId}/comments")
    public List<Comment> listComments(@PathVariable UUID taskId,
                                      @RequestAttribute(value = AgencyMembershipFilter.MEMBERSHIP_ATTRIBUTE,
                                              required = false) Membership membership) {
        return commentService.list(membership, taskId);
    }

    @PostMapping("/tasks/{taskId}/comments")
    @ResponseStatus(HttpStatus.CREATED)
    public Comment createComment(@PathVariable UUID taskId,
                                 @RequestAttribute(value = AgencyMembershipFilter.MEMBERSHIP_ATTRIBUTE,
                                         required = false) Membership membership,
                                 @RequestBody JsonNode body) {
        requireObject(body);
        JsonNode commentBody = body.get("body");
        if (commentBody == null || !commentBody.isTextual() || commentBody.asText().isBlank()) {
            throw badRequest();
        }
        return commentService.create(membership, taskId, commentBody.asText(),
                booleanValue(body, "clientVisible", false));
    }

    @GetMapping("/tasks/{taskId}/time-entries")
    public List<TimeEntry> listTimeEntries(@PathVariable UUID taskId,
                                          @RequestAttribute(value = AgencyMembershipFilter.MEMBERSHIP_ATTRIBUTE,
                                                  required = false) Membership membership) {
        return timeEntryService.list(membership, taskId);
    }

    @PostMapping("/tasks/{taskId}/time-entries")
    @ResponseStatus(HttpStatus.CREATED)
    public TimeEntry createTimeEntry(@PathVariable UUID taskId,
                                     @RequestAttribute(value = AgencyMembershipFilter.MEMBERSHIP_ATTRIBUTE,
                                             required = false) Membership membership,
                                     @RequestBody JsonNode body) {
        requireObject(body);
        JsonNode minutes = body.get("minutes");
        if (minutes == null || !minutes.isIntegralNumber() || !minutes.canConvertToInt() || minutes.asInt() <= 0) {
            throw badRequest();
        }
        return timeEntryService.create(membership, taskId, minutes.asInt(), nullableText(body, "note"),
                requiredDate(body, "entryDate"));
    }

    @PostMapping(path = "/tasks/{taskId}/files", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public FileAttachment uploadFile(@PathVariable UUID taskId,
                                     @RequestAttribute(value = AgencyMembershipFilter.MEMBERSHIP_ATTRIBUTE,
                                             required = false) Membership membership,
                                     @RequestPart("file") MultipartFile file,
                                     @RequestParam(name = "clientVisible", defaultValue = "false")
                                     boolean clientVisible) {
        return fileAttachmentService.upload(membership, taskId, file, clientVisible);
    }

    @GetMapping("/tasks/{taskId}/files")
    public List<FileAttachment> listFiles(@PathVariable UUID taskId,
                                          @RequestAttribute(value = AgencyMembershipFilter.MEMBERSHIP_ATTRIBUTE,
                                                  required = false) Membership membership) {
        return fileAttachmentService.list(membership, taskId);
    }

    @GetMapping("/files/{fileId}/download")
    public ResponseEntity<Resource> downloadFile(
            @PathVariable UUID fileId,
            @RequestAttribute(value = AgencyMembershipFilter.MEMBERSHIP_ATTRIBUTE, required = false)
            Membership membership) {
        FileAttachmentService.Download download = fileAttachmentService.download(membership, fileId);
        FileAttachment attachment = download.attachment();
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(attachment.getContentType()))
                .contentLength(attachment.getSizeBytes())
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment()
                        .filename(attachment.getFilename(), StandardCharsets.UTF_8)
                        .build()
                        .toString())
                .body(new FileSystemResource(download.path()));
    }

    @PostMapping("/files/{fileId}/approval")
    public FileAttachment approveFile(
            @PathVariable UUID fileId,
            @RequestAttribute(value = AgencyMembershipFilter.MEMBERSHIP_ATTRIBUTE, required = false)
            Membership membership,
            @RequestBody JsonNode body) {
        requireObject(body);
        JsonNode status = body.get("status");
        if (status == null || !status.isTextual()) {
            throw badRequest();
        }
        FileAttachment.ApprovalStatus approvalStatus = switch (status.asText()) {
            case "approved" -> FileAttachment.ApprovalStatus.approved;
            case "changes_requested" -> FileAttachment.ApprovalStatus.changes_requested;
            default -> throw badRequest();
        };
        return fileAttachmentService.approve(membership, fileId, approvalStatus);
    }

    @GetMapping("/tasks/{taskId}")
    public Task get(@PathVariable UUID taskId,
                    @RequestAttribute(value = AgencyMembershipFilter.MEMBERSHIP_ATTRIBUTE, required = false)
                    Membership membership) {
        return taskService.get(membership, taskId);
    }

    @PatchMapping("/tasks/{taskId}")
    public Task patch(@PathVariable UUID taskId,
                      @RequestAttribute(value = AgencyMembershipFilter.MEMBERSHIP_ATTRIBUTE, required = false)
                      Membership membership,
                      @RequestBody JsonNode body) {
        requireObject(body);
        Map<String, Object> updates = new LinkedHashMap<>();
        Iterator<String> fields = body.fieldNames();
        while (fields.hasNext()) {
            String field = fields.next();
            switch (field) {
                case "title" -> updates.put(field, requiredText(body, field));
                case "description" -> updates.put(field, nullableText(body, field));
                case "status" -> updates.put(field, enumValue(body, field, Task.TaskStatus.class, null));
                case "priority" -> updates.put(field, enumValue(body, field, Task.TaskPriority.class, null));
                case "assigneeUserId" -> updates.put(field, nullableUuid(body, field));
                case "dueAt" -> updates.put(field, nullableInstant(body, field));
                case "clientVisible" -> updates.put(field, booleanValue(body, field, null));
                default -> throw badRequest();
            }
        }
        return taskService.patch(membership, taskId, updates);
    }

    private void requireObject(JsonNode body) {
        if (body == null || !body.isObject()) {
            throw badRequest();
        }
    }

    private String requiredText(JsonNode body, String field) {
        JsonNode value = body.get(field);
        if (value == null || !value.isTextual() || value.asText().isBlank() || value.asText().length() > 240) {
            throw badRequest();
        }
        return value.asText();
    }

    private String nullableText(JsonNode body, String field) {
        JsonNode value = body.get(field);
        if (value == null || value.isNull()) {
            return null;
        }
        if (!value.isTextual()) {
            throw badRequest();
        }
        return value.asText();
    }

    private UUID nullableUuid(JsonNode body, String field) {
        String value = nullableText(body, field);
        if (value == null) {
            return null;
        }
        try {
            return UUID.fromString(value);
        } catch (IllegalArgumentException exception) {
            throw badRequest();
        }
    }

    private Instant nullableInstant(JsonNode body, String field) {
        String value = nullableText(body, field);
        if (value == null) {
            return null;
        }
        try {
            return Instant.parse(value);
        } catch (DateTimeParseException exception) {
            throw badRequest();
        }
    }

    private LocalDate requiredDate(JsonNode body, String field) {
        JsonNode value = body.get(field);
        if (value == null || !value.isTextual()) {
            throw badRequest();
        }
        try {
            return LocalDate.parse(value.asText());
        } catch (DateTimeParseException exception) {
            throw badRequest();
        }
    }

    private <T extends Enum<T>> T enumValue(JsonNode body, String field, Class<T> type, T defaultValue) {
        JsonNode value = body.get(field);
        if (value == null) {
            return defaultValue;
        }
        if (!value.isTextual()) {
            throw badRequest();
        }
        try {
            return Enum.valueOf(type, value.asText());
        } catch (IllegalArgumentException exception) {
            throw badRequest();
        }
    }

    private Boolean booleanValue(JsonNode body, String field, Boolean defaultValue) {
        JsonNode value = body.get(field);
        if (value == null) {
            return defaultValue;
        }
        if (!value.isBoolean()) {
            throw badRequest();
        }
        return value.booleanValue();
    }

    private ResponseStatusException badRequest() {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST);
    }
}