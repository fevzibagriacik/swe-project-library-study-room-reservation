package net.softwareengineering.lms_back.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import lombok.AllArgsConstructor;
import net.softwareengineering.lms_back.dto.MemberDto;
import net.softwareengineering.lms_back.dto.WarningDto;
import net.softwareengineering.lms_back.dto.WarningRequest;
import net.softwareengineering.lms_back.security.LibraryUserPrincipal;
import net.softwareengineering.lms_back.service.MemberService;

// REQ-S-21, REQ-U-09, SRS Section 8.2, screen 09 (KAN-49): staff only.
@AllArgsConstructor
@RestController
@RequestMapping("/api/members")
@PreAuthorize("hasRole('STAFF')")
public class MemberController {

    private final MemberService memberService;

    // Screen 09: find members by a part of the name or the email.
    @GetMapping
    public ResponseEntity<List<MemberDto>> search(@RequestParam(name = "search", required = false) String text) {
        return ResponseEntity.ok(memberService.search(text));
    }

    @PostMapping("/{id}/block")
    public ResponseEntity<MemberDto> block(@PathVariable("id") Long memberId) {
        return ResponseEntity.ok(memberService.block(memberId));
    }

    @PostMapping("/{id}/unblock")
    public ResponseEntity<MemberDto> unblock(@PathVariable("id") Long memberId) {
        return ResponseEntity.ok(memberService.unblock(memberId));
    }

    @PostMapping("/{id}/warnings")
    public ResponseEntity<WarningDto> warn(@PathVariable("id") Long memberId, @RequestBody WarningRequest request,
            @AuthenticationPrincipal LibraryUserPrincipal principal) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(memberService.warn(memberId, request.getReason(), principal.getId()));
    }

    // IR-11, UQ-08: warnings are visible only to staff.
    @GetMapping("/{id}/warnings")
    public ResponseEntity<List<WarningDto>> warnings(@PathVariable("id") Long memberId) {
        return ResponseEntity.ok(memberService.warnings(memberId));
    }
}
