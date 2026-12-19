package net.softwareengineering.lms_back.service;

import net.softwareengineering.lms_back.dto.MemberDto;

public interface MemberService {

    MemberDto block(Long memberId);

    MemberDto unblock(Long memberId);
}
