package net.softwareengineering.lms_back.service;

import java.util.List;

import net.softwareengineering.lms_back.dto.UserDto;
import net.softwareengineering.lms_back.entity.Role;

public interface UserService {
    UserDto getUser(Long userID);
    List<UserDto> getAllUsers();

    // Creates an account and stores only the BCrypt hash of the password (NFR-05).
    // Used by the seed loader; there is no public endpoint for it (REQ-S-23: accounts are seeded).
    UserDto createAccount(String firstName, String lastName, String email, String rawPassword, Role role);
}