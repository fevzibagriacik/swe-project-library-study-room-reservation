package net.softwareengineering.lms_back.service.impl;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import lombok.AllArgsConstructor;
import net.softwareengineering.lms_back.dto.UserDto;
import net.softwareengineering.lms_back.entity.Role;
import net.softwareengineering.lms_back.entity.User;
import net.softwareengineering.lms_back.exception.ResourceNotFoundException;
import net.softwareengineering.lms_back.mapper.UserMapper;
import net.softwareengineering.lms_back.repository.UserRepository;
import net.softwareengineering.lms_back.service.UserService;

@Service 
@AllArgsConstructor  
public class UserServiceImpl implements UserService{

    private  UserRepository userRepository;
    private  PasswordEncoder passwordEncoder;

    @Override
    public List<UserDto> getAllUsers() {
        List<User> users = userRepository.findAll(); 
        return users.stream().map((user) -> UserMapper.mapToUserDto(user)).collect(Collectors.toList());
    }

    @Override
    public UserDto getUser(Long userID) {
        User user = userRepository.findById(userID).orElseThrow(() -> new ResourceNotFoundException("User is not exists with given id: " + userID));
        return UserMapper.mapToUserDto(user);
    }

    @Override
    public UserDto createAccount(String firstName, String lastName, String email, String rawPassword, Role role) {
        User user = new User(null, firstName, lastName, email, passwordEncoder.encode(rawPassword), role, false);
        return UserMapper.mapToUserDto(userRepository.save(user));
    }
}