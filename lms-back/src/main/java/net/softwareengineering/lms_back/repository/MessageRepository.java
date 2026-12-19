package net.softwareengineering.lms_back.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import net.softwareengineering.lms_back.entity.Message;

// REQ-S-26 (KAN-52): the messages of the members' message boxes.
public interface MessageRepository extends JpaRepository<Message, Long> {

    // Screen 05: the member's messages, newest first.
    List<Message> findByRecipientIdOrderByCreatedAtDescIdDesc(Long recipientId);

    // CR-10: the number of new messages for the menu.
    long countByRecipientIdAndReadFalse(Long recipientId);
}
