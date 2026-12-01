package net.softwareengineering.lms_back.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import net.softwareengineering.lms_back.entity.User;

public interface UserRepository extends JpaRepository<User, Long>{
}
