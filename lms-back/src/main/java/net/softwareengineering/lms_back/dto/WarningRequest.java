package net.softwareengineering.lms_back.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// REQ-S-21: the body of POST /api/members/{id}/warnings.
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class WarningRequest {
    private String reason;
}
