package net.softwareengineering.lms_back.dto;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// Screen 05 (docs/10-ui-design.md): one message with its booking, text and time; unread is true
// for a message that was new when the member opened the message box (CR-10).
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MessageDto {
    private Long id;
    private Long bookingId;
    private String text;
    private LocalDateTime createdAt;
    private boolean unread;
}
