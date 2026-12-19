package net.softwareengineering.lms_back.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import net.softwareengineering.lms_back.entity.Message;

// REQ-S-26 (KAN-52): the messages of the members' message boxes.
public interface MessageRepository extends JpaRepository<Message, Long> {
}
