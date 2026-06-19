package com.campusxchange.api.repository;

import com.campusxchange.api.model.TradeOffer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TradeOfferRepository extends JpaRepository<TradeOffer, Long> {
	List<TradeOffer> findByStatusAndProposerUserIdOrStatusAndRecipientUserId(String status1, Long proposerId, String status2, Long recipientId);
}
