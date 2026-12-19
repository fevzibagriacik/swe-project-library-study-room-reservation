package net.softwareengineering.lms_back.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;
import net.softwareengineering.lms_back.dto.MessageDto;
import net.softwareengineering.lms_back.dto.UnreadCountDto;
import net.softwareengineering.lms_back.security.LibraryUserPrincipal;
import net.softwareengineering.lms_back.service.MessageService;

// REQ-S-26, REQ-U-12, SRS Section 8.2 (KAN-52): the message box of the logged-in member. A member
// reaches only their own messages; the message box is for members, so staff get 403.
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/messages")
public class MessageController {

    private final MessageService messageService;

    // Screen 05: the member's messages, newest first; opening marks them as read (CR-10).
    @GetMapping("/mine")
    @PreAuthorize("hasRole('MEMBER')")
    public ResponseEntity<List<MessageDto>> myMessages(@AuthenticationPrincipal LibraryUserPrincipal principal) {
        return ResponseEntity.ok(messageService.openMessageBox(principal.getId()));
    }

    // CR-10: the number of new messages for the menu.
    @GetMapping("/mine/unread-count")
    @PreAuthorize("hasRole('MEMBER')")
    public ResponseEntity<UnreadCountDto> unreadCount(@AuthenticationPrincipal LibraryUserPrincipal principal) {
        return ResponseEntity.ok(new UnreadCountDto(messageService.unreadCount(principal.getId())));
    }
}
