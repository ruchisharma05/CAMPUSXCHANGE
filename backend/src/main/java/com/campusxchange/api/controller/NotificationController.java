package com.campusxchange.api.controller;

import com.campusxchange.api.dto.notification.NotificationDto;
import com.campusxchange.api.model.Notification;
import com.campusxchange.api.model.User;
import com.campusxchange.api.repository.NotificationRepository;
import com.campusxchange.api.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;

    public NotificationController(NotificationRepository notificationRepository,
                                  UserRepository userRepository) {
        this.notificationRepository = notificationRepository;
        this.userRepository = userRepository;
    }

    @GetMapping
    public List<NotificationDto> getMyNotifications(Authentication authentication) {
        User currentUser = getCurrentUser(authentication);

        return notificationRepository.findByRecipientUserIdOrderByCreatedAtDesc(currentUser.getUserId())
                .stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @GetMapping("/unread-count")
    public Map<String, Long> getUnreadCount(Authentication authentication) {
        User currentUser = getCurrentUser(authentication);
        long unreadCount = notificationRepository.countByRecipientUserIdAndIsReadFalse(currentUser.getUserId());
        return Map.of("unreadCount", unreadCount);
    }

    @PostMapping("/{id}/read")
    public void markAsRead(@PathVariable Long id, Authentication authentication) {
        User currentUser = getCurrentUser(authentication);

        Notification notification = notificationRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Notification not found"));

        if (notification.getRecipient() == null || !notification.getRecipient().getUserId().equals(currentUser.getUserId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Cannot update another user's notification");
        }

        notification.setIsRead(true);
        notificationRepository.save(notification);
    }

    @PostMapping("/read-all")
    public void markAllAsRead(Authentication authentication) {
        User currentUser = getCurrentUser(authentication);

        List<Notification> notifications = notificationRepository.findByRecipientUserIdOrderByCreatedAtDesc(currentUser.getUserId());
        for (Notification notification : notifications) {
            notification.setIsRead(true);
        }

        if (!notifications.isEmpty()) {
            notificationRepository.saveAll(notifications);
        }
    }

    private NotificationDto toDto(Notification notification) {
        NotificationDto dto = new NotificationDto();
        dto.setId(notification.getId());
        dto.setType(notification.getType());

        Map<String, String> content = buildContent(notification.getType());
        dto.setTitle(content.get("title"));
        dto.setBody(content.get("body"));

        dto.setPayload(notification.getPayload());
        dto.setRead(Boolean.TRUE.equals(notification.getIsRead()));
        dto.setCreatedAt(notification.getCreatedAt());
        return dto;
    }

    private Map<String, String> buildContent(String type) {
        return switch (type != null ? type : "") {
            case "NEW_TRADE" -> Map.of("title", "New Trade Offer", "body", "You received a new trade proposal.");
            case "TRADE_ACCEPTED" -> Map.of("title", "Trade Accepted", "body", "Your trade offer was accepted.");
            case "TRADE_REJECTED" -> Map.of("title", "Trade Rejected", "body", "Your trade offer was rejected.");
            case "TRADE_COUNTERED" -> Map.of("title", "Trade Countered", "body", "You received a counter offer.");
            case "TRADE_COMPLETED" -> Map.of("title", "Trade Completed", "body", "A trade has been marked completed.");
            case "NEW_MESSAGE" -> Map.of("title", "New Message", "body", "You have a new message in a conversation.");
            case "NEW_REVIEW" -> Map.of("title", "New Review", "body", "A new review was posted for you.");
            default -> Map.of("title", "Notification", "body", "You have a new notification.");
        };
    }

    private User getCurrentUser(Authentication authentication) {
        if (authentication == null || !(authentication.getPrincipal() instanceof UserDetails userDetails)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Authentication required");
        }

        return userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not found"));
    }
}
