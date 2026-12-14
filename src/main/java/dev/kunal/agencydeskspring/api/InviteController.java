package dev.kunal.agencydeskspring.api;

import dev.kunal.agencydeskspring.api.dto.AcceptInviteRequest;
import dev.kunal.agencydeskspring.api.dto.CreateInviteRequest;
import dev.kunal.agencydeskspring.api.dto.InviteResponse;
import dev.kunal.agencydeskspring.entity.Membership;
import dev.kunal.agencydeskspring.security.AgencyMembershipFilter;
import dev.kunal.agencydeskspring.service.InviteService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/invites")
public class InviteController {

    private final InviteService inviteService;

    public InviteController(InviteService inviteService) {
        this.inviteService = inviteService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public InviteResponse create(@Valid @RequestBody CreateInviteRequest request,
                                 @RequestAttribute(AgencyMembershipFilter.MEMBERSHIP_ATTRIBUTE)
                                 Membership membership) {
        return inviteService.create(membership, request);
    }

    @PostMapping("/{inviteId}/resend")
    public InviteResponse resend(@PathVariable UUID inviteId,
                                 @RequestAttribute(AgencyMembershipFilter.MEMBERSHIP_ATTRIBUTE)
                                 Membership membership) {
        return inviteService.resend(membership, inviteId);
    }

    @PostMapping("/{token}/accept")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void accept(@PathVariable String token,
                       @RequestBody(required = false) AcceptInviteRequest request) {
        inviteService.accept(token, request);
    }
}