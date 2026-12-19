package net.softwareengineering.lms_back.service.impl;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import net.softwareengineering.lms_back.dto.MessageDto;
import net.softwareengineering.lms_back.entity.Booking;
import net.softwareengineering.lms_back.entity.Message;
import net.softwareengineering.lms_back.entity.User;
import net.softwareengineering.lms_back.repository.MessageRepository;
import net.softwareengineering.lms_back.service.MessageService;

@Service
@RequiredArgsConstructor
public class MessageServiceImpl implements MessageService {

    private static final DateTimeFormatter DAY = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter HOUR = DateTimeFormatter.ofPattern("HH:mm");

    private final MessageRepository messageRepository;
    private final Clock clock;

    // REQ-S-18, REQ-S-26: the text names the booking and whether its hours count (staff choice).
    @Override
    @Transactional
    public void bookingCancelledByStaff(Booking booking) {
        sendToParticipants(booking, null, "was cancelled by the library.");
    }

    // REQ-S-15, CR-09, REQ-S-26: the member who cancelled gets no message; the text does not name
    // them (UQ-03). A member's cancellation counts for every listed person (REQ-S-11, Q-04).
    @Override
    @Transactional
    public void bookingCancelledByMember(Booking booking, Long cancellerId) {
        sendToParticipants(booking, cancellerId, "was cancelled by another member of the group.");
    }

    // REQ-S-20, REQ-S-26: the hours of a closed day cancellation never count.
    @Override
    @Transactional
    public void bookingCancelledForClosedDay(Booking booking) {
        sendToParticipants(booking, null, "was cancelled because the library is closed on that day.");
    }

    // CR-10 (team decision, 2026-12-14): opening the message box marks all messages as read;
    // the answer still shows which of them were new.
    @Override
    @Transactional
    public List<MessageDto> openMessageBox(Long memberId) {
        List<Message> messages = messageRepository.findByRecipientIdOrderByCreatedAtDescIdDesc(memberId);
        List<MessageDto> answer = messages.stream()
                .map(message -> new MessageDto(message.getId(), message.getBooking().getId(),
                        message.getText(), message.getCreatedAt(), !message.isRead()))
                .toList();
        messages.forEach(message -> message.setRead(true));
        messageRepository.saveAll(messages);
        return answer;
    }

    @Override
    @Transactional(readOnly = true)
    public long unreadCount(Long memberId) {
        return messageRepository.countByRecipientIdAndReadFalse(memberId);
    }

    // REQ-S-26: one message "Your booking <place, day, hours> <what happened> <whether the hours
    // count>" for every listed person of the booking except the one who caused the change (null:
    // nobody is left out).
    private void sendToParticipants(Booking booking, Long leftOutId, String whatHappened) {
        String text = "Your booking " + describe(booking) + " " + whatHappened + " "
                + hoursSentence(Boolean.TRUE.equals(booking.getCountsTowardLimit()));
        LocalDateTime now = LocalDateTime.now(clock);
        for (User person : booking.getParticipants()) {
            if (!person.getId().equals(leftOutId)) {
                messageRepository.save(new Message(null, person, booking, text, now, false));
            }
        }
    }

    // "I-05 on 2026-12-15, 10:00–12:00"
    private static String describe(Booking booking) {
        return booking.getPlace().getCode() + " on " + booking.getStart().format(DAY) + ", "
                + booking.getStart().format(HOUR) + "–" + booking.getEnd().format(HOUR);
    }

    private static String hoursSentence(boolean count) {
        return count ? "Its hours count toward your daily limit."
                : "Its hours do not count toward your daily limit.";
    }
}
