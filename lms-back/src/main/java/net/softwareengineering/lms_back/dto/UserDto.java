package net.softwareengineering.lms_back.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import net.softwareengineering.lms_back.entity.Role;

@Getter 
@Setter 
@NoArgsConstructor 
@AllArgsConstructor 
public class UserDto {
    private Long id;
    private String firstName;
    private String lastName;
    private String email;
    private Role role;
}
