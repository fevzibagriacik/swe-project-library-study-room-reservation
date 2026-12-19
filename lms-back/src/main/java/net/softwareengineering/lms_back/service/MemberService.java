package net.softwareengineering.lms_back.service;

import java.util.List;

import net.softwareengineering.lms_back.dto.MemberDto;
import net.softwareengineering.lms_back.dto.WarningDto;

public interface MemberService {

    List<MemberDto> search(String text);

    MemberDto block(Long memberId);

    MemberDto unblock(Long memberId);

    WarningDto warn(Long memberId, String reason, Long staffId);

    List<WarningDto> warnings(Long memberId);
}
