package net.softwareengineering.lms_back.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import net.softwareengineering.lms_back.entity.Warning;

public interface WarningRepository extends JpaRepository<Warning, Long> {

    List<Warning> findByMemberIdOrderByIdDesc(Long memberId);

    long countByMemberId(Long memberId);
}
