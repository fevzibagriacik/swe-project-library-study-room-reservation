package net.softwareengineering.lms_back.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// REQ-S-14, FS-01 inputs: one person of a group room booking, the booker included.
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class GroupMemberRequest {

    private String name;
    private String email;
}
