package net.softwareengineering.lms_back.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import net.softwareengineering.lms_back.entity.Warning;

public interface WarningRepository extends JpaRepository<Warning, Long> {
}
