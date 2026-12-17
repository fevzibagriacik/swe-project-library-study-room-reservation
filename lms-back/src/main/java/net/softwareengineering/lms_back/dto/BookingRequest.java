package net.softwareengineering.lms_back.dto;

import java.time.LocalDateTime;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// FS-01 inputs: the place and the interval. The booker is not part of the request;
// it comes from the logged-in account (REQ-S-23). For a group room the request also lists
// every person of the group, the booker included (REQ-S-14); other places send no list.
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class BookingRequest {

    private Long placeId;
    private LocalDateTime start;
    private LocalDateTime end;
    private List<GroupMemberRequest> groupMembers;
}
