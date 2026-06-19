package com.campusxchange.api.repository;

import com.campusxchange.api.model.Notification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, Long> {
	List<Notification> findByRecipientUserIdOrderByCreatedAtDesc(Long recipientUserId);

	long countByRecipientUserIdAndIsReadFalse(Long recipientUserId);
}
