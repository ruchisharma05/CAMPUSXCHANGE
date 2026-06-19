package com.campusxchange.api.repository;

import com.campusxchange.api.model.Conversation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ConversationRepository extends JpaRepository<Conversation, Long> {
	List<Conversation> findByTradeOfferProposerUserIdOrTradeOfferRecipientUserId(Long proposerId, Long recipientId);

	Optional<Conversation> findByTradeOfferId(Long tradeOfferId);
}
