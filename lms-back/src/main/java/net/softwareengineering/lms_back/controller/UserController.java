package net.softwareengineering.lms_back.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.AllArgsConstructor;
import net.softwareengineering.lms_back.dto.UserDto;
import net.softwareengineering.lms_back.service.UserService;

// KAN-34: staff only (REQ-S-23). Accounts are seeded (AD-05), so the skeleton's
// create, update and delete endpoints were removed; reading stays for staff.
@AllArgsConstructor 
@RestController 
@RequestMapping("/api/users")
@PreAuthorize("hasRole('STAFF')")
public class UserController {

    private UserService userService;

    @GetMapping("{id}")
    public ResponseEntity<UserDto> getUser(@PathVariable("id") Long userID){
        return ResponseEntity.ok(userService.getUser(userID));
    }

    @GetMapping()
    public ResponseEntity<List<UserDto>> getAllUsers(){
        return ResponseEntity.ok(userService.getAllUsers());
    }
}