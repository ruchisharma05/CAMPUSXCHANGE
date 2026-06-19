package com.campusxchange.api.repository;

import com.campusxchange.api.model.Message;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MessageRepository extends JpaRepository<Message, Long> {

    List<Message> findByConversation_IdOrderBySentAtAsc(Long conversationId);

    Message findTop1ByConversation_IdOrderBySentAtDesc(Long conversationId);

    long countByConversation_IdAndReceiverUserIdAndIsReadFalse(Long conversationId, Long receiverUserId);

    List<Message> findByConversation_IdAndReceiverUserIdAndIsReadFalse(Long conversationId, Long receiverUserId);

    Optional<Message> findTopByConversation_IdOrderBySentAtDesc(Long conversationId);
}
