package net.softwareengineering.lms_back.service;

import java.util.List;

import net.softwareengineering.lms_back.dto.UserDto;

public interface UserService {
    UserDto createUser(UserDto userDto);
    UserDto getUser(Long userID);
    List<UserDto> getAllUsers();
    UserDto updateUser(Long userID, UserDto updatedUserDto);
    void deleteUser(Long userID);
}
