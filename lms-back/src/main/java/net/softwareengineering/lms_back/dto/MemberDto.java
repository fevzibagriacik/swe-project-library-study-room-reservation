package net.softwareengineering.lms_back.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// Screen 09 (docs/10-ui-design.md): one member as staff see them, with the block state and the
// number of warnings (REQ-S-21).
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MemberDto {
    private Long id;
    private String name;
    private String email;
    private boolean blocked;
    private long warningCount;
}
