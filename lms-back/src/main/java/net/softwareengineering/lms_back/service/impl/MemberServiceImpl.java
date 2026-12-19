package net.softwareengineering.lms_back.service.impl;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.AllArgsConstructor;
import net.softwareengineering.lms_back.dto.MemberDto;
import net.softwareengineering.lms_back.dto.WarningDto;
import net.softwareengineering.lms_back.entity.Role;
import net.softwareengineering.lms_back.entity.User;
import net.softwareengineering.lms_back.entity.Warning;
import net.softwareengineering.lms_back.exception.MissingReasonException;
import net.softwareengineering.lms_back.exception.ResourceNotFoundException;
import net.softwareengineering.lms_back.repository.UserRepository;
import net.softwareengineering.lms_back.repository.WarningRepository;
import net.softwareengineering.lms_back.service.MemberService;

// REQ-S-21, REQ-U-09 (KAN-49): staff block members and remove blocks. A block does not touch the
// member's bookings (SQ-03); repeating a block or an unblock changes nothing (KAN-49 decision).
@Service
@AllArgsConstructor
public class MemberServiceImpl implements MemberService {

    private final UserRepository userRepository;
    private final WarningRepository warningRepository;
    private final Clock clock;

    // Screen 09: members only, by a part of the name or the email, case ignored, sorted by name.
    // Without a search text every member is listed.
    @Override
    @Transactional(readOnly = true)
    public List<MemberDto> search(String text) {
        String part = text == null ? "" : text.strip().toLowerCase(Locale.ROOT);
        return userRepository.findByRole(Role.MEMBER).stream()
                .filter(member -> member.fullName().toLowerCase(Locale.ROOT).contains(part)
                        || member.getEmail().toLowerCase(Locale.ROOT).contains(part))
                .sorted(Comparator.comparing(User::fullName))
                .map(this::toDto)
                .toList();
    }

    @Override
    @Transactional
    public MemberDto block(Long memberId) {
        return setBlocked(memberId, true);
    }

    @Override
    @Transactional
    public MemberDto unblock(Long memberId) {
        return setBlocked(memberId, false);
    }

    // REQ-S-21, IR-11: a warning stores date, reason and staff member; it does not touch bookings
    // and creates no message.
    @Override
    @Transactional
    public WarningDto warn(Long memberId, String reason, Long staffId) {
        User member = member(memberId);
        if (reason == null || reason.isBlank()) {
            throw new MissingReasonException("A warning needs a reason.");
        }
        User staff = userRepository.findById(staffId)
                .orElseThrow(() -> new ResourceNotFoundException("Staff member not found: " + staffId));
        Warning warning = warningRepository.save(
                new Warning(null, member, reason.strip(), staff, LocalDateTime.now(clock)));
        return toDto(warning);
    }

    // Newest first.
    @Override
    @Transactional(readOnly = true)
    public List<WarningDto> warnings(Long memberId) {
        member(memberId);
        return warningRepository.findByMemberIdOrderByIdDesc(memberId).stream()
                .map(MemberServiceImpl::toDto)
                .toList();
    }

    private MemberDto setBlocked(Long memberId, boolean blocked) {
        User member = member(memberId);
        member.setBlocked(blocked);
        return toDto(userRepository.save(member));
    }

    // Only members can be warned or blocked; a staff account is reported like an unknown id.
    private User member(Long memberId) {
        return userRepository.findById(memberId)
                .filter(user -> user.getRole() == Role.MEMBER)
                .orElseThrow(() -> new ResourceNotFoundException("Member not found: " + memberId));
    }

    private MemberDto toDto(User member) {
        return new MemberDto(member.getId(), member.fullName(), member.getEmail(), member.isBlocked(),
                warningRepository.countByMemberId(member.getId()));
    }

    private static WarningDto toDto(Warning warning) {
        return new WarningDto(warning.getId(), warning.getCreatedAt(), warning.getReason(),
                warning.getStaff().fullName());
    }
}
