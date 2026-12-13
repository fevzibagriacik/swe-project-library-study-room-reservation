package net.softwareengineering.lms_back.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.AllArgsConstructor;
import net.softwareengineering.lms_back.dto.UserDto;
import net.softwareengineering.lms_back.security.LibraryUserPrincipal;
import net.softwareengineering.lms_back.service.UserService;

// Login check for the frontend (REQ-U-11): with HTTP Basic there is no separate login call.
// The UI sends the email and password; 200 returns the account and its role, 401 means wrong login.
@AllArgsConstructor
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserService userService;

    @GetMapping("/me")
    public ResponseEntity<UserDto> me(@AuthenticationPrincipal LibraryUserPrincipal principal) {
        return ResponseEntity.ok(userService.getUser(principal.getId()));
    }
}