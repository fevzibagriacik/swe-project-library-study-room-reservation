package net.softwareengineering.lms_back.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.AllArgsConstructor;
import net.softwareengineering.lms_back.dto.MemberDto;
import net.softwareengineering.lms_back.service.MemberService;

// REQ-S-21, REQ-U-09, SRS Section 8.2, screen 09 (KAN-49): staff only.
@AllArgsConstructor
@RestController
@RequestMapping("/api/members")
@PreAuthorize("hasRole('STAFF')")
public class MemberController {

    private final MemberService memberService;

    @PostMapping("/{id}/block")
    public ResponseEntity<MemberDto> block(@PathVariable("id") Long memberId) {
        return ResponseEntity.ok(memberService.block(memberId));
    }

    @PostMapping("/{id}/unblock")
    public ResponseEntity<MemberDto> unblock(@PathVariable("id") Long memberId) {
        return ResponseEntity.ok(memberService.unblock(memberId));
    }
}
