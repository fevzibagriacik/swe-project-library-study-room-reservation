package net.softwareengineering.lms_back.service.impl;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import lombok.AllArgsConstructor;
import net.softwareengineering.lms_back.dto.UserDto;
import net.softwareengineering.lms_back.entity.User;
import net.softwareengineering.lms_back.exception.ResourceNotFoundException;
import net.softwareengineering.lms_back.mapper.UserMapper;
import net.softwareengineering.lms_back.repository.UserRepository;
import net.softwareengineering.lms_back.service.UserService;


@Service 
@AllArgsConstructor  
public class UserServiceImpl implements UserService{

    private  UserRepository userRepository;

    @Override
    public UserDto createUser(UserDto userDto) {
        User user = UserMapper.mapToUser(userDto);
        User savedUser = userRepository.save(user);
        return UserMapper.mapToUserDto(savedUser);

                
    }

    @Override
    public void deleteUser(Long userID) {
        User user = userRepository.findById(userID).orElseThrow(() -> new ResourceNotFoundException("User is not exists with given id: " + userID));
        userRepository.deleteById(userID);
        
    }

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
    public UserDto updateUser(Long userID, UserDto updatedUserDto) {
        User user = userRepository.findById(userID).orElseThrow(() -> new ResourceNotFoundException("User is not exists with given id: "+ userID));
        user.setFirstName(updatedUserDto.getFirstName());
        user.setLastName(updatedUserDto.getLastName());
        user.setEmail(updatedUserDto.getEmail());

        User updatedUserObj =userRepository.save(user);
        return UserMapper.mapToUserDto(updatedUserObj);
    }

}
