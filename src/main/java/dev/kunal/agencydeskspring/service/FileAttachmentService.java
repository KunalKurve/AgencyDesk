package dev.kunal.agencydeskspring.service;

import dev.kunal.agencydeskspring.entity.FileAttachment;
import dev.kunal.agencydeskspring.entity.Membership;
import dev.kunal.agencydeskspring.entity.MembershipRole;
import dev.kunal.agencydeskspring.entity.Task;
import dev.kunal.agencydeskspring.repository.FileAttachmentRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

@Service
public class FileAttachmentService {

    private static final long MAX_FILE_SIZE = 10L * 1024 * 1024;
    private static final Map<String, String> CONTENT_TYPES = Map.of(
            ".pdf", "application/pdf",
            ".png", "image/png",
            ".jpg", "image/jpeg",
            ".zip", "application/zip");

    private final FileAttachmentRepository fileAttachmentRepository;
    private final TaskService taskService;

    public FileAttachmentService(FileAttachmentRepository fileAttachmentRepository, TaskService taskService) {
        this.fileAttachmentRepository = fileAttachmentRepository;
        this.taskService = taskService;
    }

    @Transactional
    public FileAttachment upload(Membership membership, UUID taskId, MultipartFile upload, boolean clientVisible) {
        requireAgencyStaff(membership);
        Task task = taskService.get(membership, taskId);
        if (upload == null || upload.isEmpty() || upload.getSize() > MAX_FILE_SIZE) {
            throw badRequest();
        }

        String filename = filename(upload.getOriginalFilename());
        String extension = filename.substring(filename.lastIndexOf('.')).toLowerCase(Locale.ROOT);
        String contentType = CONTENT_TYPES.get(extension);
        if (contentType == null) {
            throw badRequest();
        }

        String storageKey = UUID.randomUUID() + extension;
        Path destination = storagePath(membership.getAgencyId(), storageKey);
        try {
            Files.createDirectories(destination.getParent());
            try (InputStream input = upload.getInputStream()) {
                Files.copy(input, destination);
            }
            FileAttachment attachment = new FileAttachment(task.getAgencyId(), task.getProjectId(), task.getId(),
                    membership.getUserId(), filename, storageKey, contentType, upload.getSize(), clientVisible);
            try {
                return fileAttachmentRepository.save(attachment);
            } catch (RuntimeException exception) {
                Files.deleteIfExists(destination);
                throw exception;
            }
        } catch (IOException exception) {
            deleteIfExists(destination);
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @Transactional(readOnly = true)
    public List<FileAttachment> list(Membership membership, UUID taskId) {
        requireReader(membership);
        Task task = taskService.get(membership, taskId);
        boolean clientUser = membership.getRole() == MembershipRole.client_user;
        return fileAttachmentRepository.findVisibleAttachments(task.getAgencyId(), task.getId(), null, clientUser);
    }

    @Transactional(readOnly = true)
    public Download download(Membership membership, UUID fileId) {
        requireReader(membership);
        boolean clientUser = membership.getRole() == MembershipRole.client_user;
        FileAttachment attachment = fileAttachmentRepository.findVisibleAttachments(
                        membership.getAgencyId(), null, fileId, clientUser)
                .stream()
                .findFirst()
                .orElseThrow(this::notFound);
        if (attachment.getTaskId() == null) {
            throw notFound();
        }
        taskService.get(membership, attachment.getTaskId());

        Path path = storagePath(attachment.getAgencyId(), attachment.getStorageKey());
        if (!Files.isRegularFile(path)) {
            throw notFound();
        }
        return new Download(attachment, path);
    }

    @Transactional
    public FileAttachment approve(Membership membership, UUID fileId, FileAttachment.ApprovalStatus status) {
        if (membership == null || membership.getRole() != MembershipRole.client_user) {
            throw notFound();
        }
        if (status != FileAttachment.ApprovalStatus.approved
                && status != FileAttachment.ApprovalStatus.changes_requested) {
            throw badRequest();
        }

        FileAttachment attachment = fileAttachmentRepository.findVisibleAttachments(
                        membership.getAgencyId(), null, fileId, true)
                .stream()
                .findFirst()
                .orElseThrow(this::notFound);
        if (attachment.getTaskId() == null) {
            throw notFound();
        }
        taskService.get(membership, attachment.getTaskId());

        attachment.updateApprovalStatus(status);
        return fileAttachmentRepository.save(attachment);
    }

    private String filename(String originalFilename) {
        if (originalFilename == null || originalFilename.isBlank()) {
            throw badRequest();
        }
        String normalized = originalFilename.replace('\\', '/');
        String filename = normalized.substring(normalized.lastIndexOf('/') + 1);
        if (filename.isBlank() || filename.length() > 255 || filename.lastIndexOf('.') <= 0) {
            throw badRequest();
        }
        return filename;
    }

    private Path storagePath(UUID agencyId, String storageKey) {
        Path directory = Path.of("data", "uploads", agencyId.toString()).toAbsolutePath().normalize();
        Path path = directory.resolve(storageKey).normalize();
        if (!path.startsWith(directory)) {
            throw notFound();
        }
        return path;
    }

    private void requireAgencyStaff(Membership membership) {
        if (membership == null || (membership.getRole() != MembershipRole.agency_admin
                && membership.getRole() != MembershipRole.agency_member)) {
            throw notFound();
        }
    }

    private void requireReader(Membership membership) {
        if (membership == null || (membership.getRole() != MembershipRole.agency_admin
                && membership.getRole() != MembershipRole.agency_member
                && membership.getRole() != MembershipRole.client_user)) {
            throw notFound();
        }
    }

    private void deleteIfExists(Path path) {
        try {
            Files.deleteIfExists(path);
        } catch (IOException ignored) {
        }
    }

    private ResponseStatusException badRequest() {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST);
    }

    private ResponseStatusException notFound() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND);
    }

    public record Download(FileAttachment attachment, Path path) {
    }
}