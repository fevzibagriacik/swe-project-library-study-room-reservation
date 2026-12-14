package net.softwareengineering.lms_back.mapper;

import net.softwareengineering.lms_back.dto.UserDto;
import net.softwareengineering.lms_back.entity.User;

public class UserMapper {

    public static UserDto mapToUserDto(User user){
        return new UserDto(
            user.getId(),
            user.getFirstName(),
            user.getLastName(),
            user.getEmail(),
            user.getRole()
        );
    }
}