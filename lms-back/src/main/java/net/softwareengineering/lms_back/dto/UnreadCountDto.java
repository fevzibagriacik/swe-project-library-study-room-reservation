package net.softwareengineering.lms_back.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// CR-10: the number of new messages, shown in the menu of every member page.
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UnreadCountDto {
    private long count;
}
