package dev.kunal.agencydeskspring.service;

import dev.kunal.agencydeskspring.entity.Comment;
import dev.kunal.agencydeskspring.entity.Membership;
import dev.kunal.agencydeskspring.entity.MembershipRole;
import dev.kunal.agencydeskspring.entity.Task;
import dev.kunal.agencydeskspring.repository.CommentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class CommentService {

    private final CommentRepository commentRepository;
    private final TaskService taskService;

    public CommentService(CommentRepository commentRepository, TaskService taskService) {
        this.commentRepository = commentRepository;
        this.taskService = taskService;
    }

    @Transactional(readOnly = true)
    public List<Comment> list(Membership membership, UUID taskId) {
        Task task = taskService.get(membership, taskId);
        boolean clientUser = membership.getRole() == MembershipRole.client_user;
        return commentRepository.findVisibleByAgencyAndTask(task.getAgencyId(), task.getId(), clientUser);
    }

    @Transactional
    public Comment create(Membership membership, UUID taskId, String body, boolean clientVisible) {
        Task task = taskService.get(membership, taskId);
        boolean visibleToClient = membership.getRole() == MembershipRole.client_user || clientVisible;
        Comment comment = new Comment(task.getAgencyId(), task.getId(), membership.getUserId(), body,
                visibleToClient);
        return commentRepository.save(comment);
    }
}