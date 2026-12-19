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
    private static final String MAINTENANCE = "because the place is closed for maintenance.";
    private static final String COUNT = "Its hours count toward your daily limit.";
    private static final String NO_COUNT = "Its hours do not count toward your daily limit.";

    private final MessageRepository messageRepository;
    private final Clock clock;

    // REQ-S-18, REQ-S-26: the text names the booking and whether its hours count (staff choice).
    @Override
    @Transactional
    public void bookingCancelledByStaff(Booking booking) {
        sendToParticipants(booking, null, cancelled(booking, "by the library."));
    }

    // REQ-S-15, CR-09, REQ-S-26: the member who cancelled gets no message; the text does not name
    // them (UQ-03). A member's cancellation counts for every listed person (REQ-S-11, Q-04).
    @Override
    @Transactional
    public void bookingCancelledByMember(Booking booking, Long cancellerId) {
        sendToParticipants(booking, cancellerId, cancelled(booking, "by another member of the group."));
    }

    // REQ-S-20, REQ-S-26: the hours of a closed day cancellation never count.
    @Override
    @Transactional
    public void bookingCancelledForClosedDay(Booking booking) {
        sendToParticipants(booking, null, cancelled(booking, "because the library is closed on that day."));
    }

    // REQ-S-19, REQ-S-26: a relocated booking stays the same booking, so its hours count.
    @Override
    @Transactional
    public void bookingMovedByClosure(Booking booking, String fromPlaceCode) {
        sendToParticipants(booking, null, "Your booking "
                + describe(fromPlaceCode, booking.getStart(), booking.getEnd()) + " was moved to "
                + booking.getPlace().getCode() + " " + MAINTENANCE + " " + COUNT);
    }

    // REQ-S-19 (SQ-11), REQ-S-26: only the kept hours count.
    @Override
    @Transactional
    public void bookingTrimmedByClosure(Booking booking, LocalDateTime oldStart, LocalDateTime oldEnd) {
        sendToParticipants(booking, null, "Your booking "
                + describe(booking.getPlace().getCode(), oldStart, oldEnd) + " was shortened to "
                + booking.getStart().format(HOUR) + "–" + booking.getEnd().format(HOUR) + " " + MAINTENANCE
                + " Only the kept hours count toward your daily limit.");
    }

    // REQ-S-19, CR-08, SQ-13, REQ-S-26: none of the hours of a cancelled or ended booking count.
    @Override
    @Transactional
    public void bookingCancelledByClosure(Booking booking, boolean ended) {
        sendToParticipants(booking, null, "Your booking " + describe(booking)
                + (ended ? " was ended " : " was cancelled ") + MAINTENANCE + " " + NO_COUNT);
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

    // REQ-S-26: the same message for every listed person of the booking except the one who caused
    // the change (null: nobody is left out).
    private void sendToParticipants(Booking booking, Long leftOutId, String text) {
        LocalDateTime now = LocalDateTime.now(clock);
        for (User person : booking.getParticipants()) {
            if (!person.getId().equals(leftOutId)) {
                messageRepository.save(new Message(null, person, booking, text, now, false));
            }
        }
    }

    // REQ-S-26: "Your booking <place, day, hours> was cancelled <why>. <whether the hours count>"
    private static String cancelled(Booking booking, String why) {
        return "Your booking " + describe(booking) + " was cancelled " + why + " "
                + (Boolean.TRUE.equals(booking.getCountsTowardLimit()) ? COUNT : NO_COUNT);
    }

    private static String describe(Booking booking) {
        return describe(booking.getPlace().getCode(), booking.getStart(), booking.getEnd());
    }

    // "I-05 on 2026-12-15, 10:00–12:00"
    private static String describe(String placeCode, LocalDateTime start, LocalDateTime end) {
        return placeCode + " on " + start.format(DAY) + ", " + start.format(HOUR) + "–" + end.format(HOUR);
    }
}
