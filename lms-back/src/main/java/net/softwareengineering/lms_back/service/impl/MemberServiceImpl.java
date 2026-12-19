package net.softwareengineering.lms_back.service.impl;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.AllArgsConstructor;
import net.softwareengineering.lms_back.dto.MemberDto;
import net.softwareengineering.lms_back.entity.Role;
import net.softwareengineering.lms_back.entity.User;
import net.softwareengineering.lms_back.exception.ResourceNotFoundException;
import net.softwareengineering.lms_back.repository.UserRepository;
import net.softwareengineering.lms_back.service.MemberService;

// REQ-S-21, REQ-U-09 (KAN-49): staff block members and remove blocks. A block does not touch the
// member's bookings (SQ-03); repeating a block or an unblock changes nothing (KAN-49 decision).
@Service
@AllArgsConstructor
public class MemberServiceImpl implements MemberService {

    private final UserRepository userRepository;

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

    private static MemberDto toDto(User member) {
        return new MemberDto(member.getId(), member.fullName(), member.getEmail(), member.isBlocked());
    }
}
