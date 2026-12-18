package net.softwareengineering.lms_back.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import net.softwareengineering.lms_back.entity.Closure;

public interface ClosureRepository extends JpaRepository<Closure, Long> {
}
