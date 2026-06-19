package com.campusxchange.api.controller;

import com.campusxchange.api.dto.conversation.ConversationMessageDto;
import com.campusxchange.api.dto.conversation.ConversationSummaryDto;
import com.campusxchange.api.dto.conversation.SendMessageRequest;
import com.campusxchange.api.model.Conversation;
import com.campusxchange.api.model.Listing;
import com.campusxchange.api.model.Message;
import com.campusxchange.api.model.TradeOffer;
import com.campusxchange.api.model.User;
import com.campusxchange.api.repository.ConversationRepository;
import com.campusxchange.api.repository.MessageRepository;
import com.campusxchange.api.repository.UserRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/conversations")
public class ConversationController {

    private final ConversationRepository conversationRepository;
    private final MessageRepository messageRepository;
    private final UserRepository userRepository;

    public ConversationController(ConversationRepository conversationRepository,
                                  MessageRepository messageRepository,
                                  UserRepository userRepository) {
        this.conversationRepository = conversationRepository;
        this.messageRepository = messageRepository;
        this.userRepository = userRepository;
    }

    @GetMapping
    public List<ConversationSummaryDto> getMyConversations(Authentication authentication) {
        User currentUser = getCurrentUser(authentication);

        List<Conversation> conversations = conversationRepository
                .findByTradeOfferProposerUserIdOrTradeOfferRecipientUserId(currentUser.getUserId(), currentUser.getUserId());

        return conversations.stream()
                .map(conversation -> toSummaryDto(conversation, currentUser))
                .sorted(Comparator.comparing(ConversationSummaryDto::getUpdatedAt,
                        Comparator.nullsLast(Comparator.reverseOrder())))
                .collect(Collectors.toList());
    }

    @GetMapping("/{id}/messages")
    public List<ConversationMessageDto> getConversationMessages(@PathVariable Long id, Authentication authentication) {
        User currentUser = getCurrentUser(authentication);
        Conversation conversation = getOwnedConversation(id, currentUser);

        return messageRepository.findByConversation_IdOrderBySentAtAsc(conversation.getId())
                .stream()
                .map(this::toMessageDto)
                .collect(Collectors.toList());
    }

    @PostMapping("/{id}/messages")
    public ConversationMessageDto sendMessage(@PathVariable Long id,
                                              @Valid @RequestBody SendMessageRequest request,
                                              Authentication authentication) {
        User currentUser = getCurrentUser(authentication);
        Conversation conversation = getOwnedConversation(id, currentUser);

        TradeOffer tradeOffer = conversation.getTradeOffer();
        User otherUser = resolveOtherParticipant(tradeOffer, currentUser);

        Message message = new Message();
        message.setConversation(conversation);
        message.setSender(currentUser);
        message.setReceiver(otherUser);
        message.setMessageContent(request.getText().trim());
        message.setIsRead(false);
        message.setSentAt(LocalDateTime.now());

        return toMessageDto(messageRepository.save(message));
    }

    @PostMapping("/{id}/read")
    public void markConversationAsRead(@PathVariable Long id, Authentication authentication) {
        User currentUser = getCurrentUser(authentication);
        Conversation conversation = getOwnedConversation(id, currentUser);

        List<Message> unreadMessages = messageRepository
                .findByConversation_IdAndReceiverUserIdAndIsReadFalse(conversation.getId(), currentUser.getUserId());

        for (Message message : unreadMessages) {
            message.setIsRead(true);
        }

        if (!unreadMessages.isEmpty()) {
            messageRepository.saveAll(unreadMessages);
        }
    }

    private ConversationSummaryDto toSummaryDto(Conversation conversation, User currentUser) {
        ConversationSummaryDto dto = new ConversationSummaryDto();
        dto.setConversationId(conversation.getId());

        TradeOffer tradeOffer = conversation.getTradeOffer();
        User otherParticipant = resolveOtherParticipant(tradeOffer, currentUser);

        ConversationSummaryDto.ParticipantSummary participantSummary = new ConversationSummaryDto.ParticipantSummary();
        participantSummary.setUserId(otherParticipant.getUserId());
        participantSummary.setFirstName(otherParticipant.getFirstName());
        participantSummary.setLastName(otherParticipant.getLastName());
        participantSummary.setUniversity(otherParticipant.getUniversity());
        participantSummary.setTrustScore(otherParticipant.getTrustScore());
        dto.setOtherParticipant(participantSummary);

        Listing listing = tradeOffer.getRequestedListing();
        if (listing != null) {
            ConversationSummaryDto.ListingSummary listingSummary = new ConversationSummaryDto.ListingSummary();
            listingSummary.setListingId(listing.getId());
            listingSummary.setTitle(listing.getTitle());
            listingSummary.setType(listing.getType());
            listingSummary.setStatus(listing.getStatus());
            dto.setListing(listingSummary);
        }

        dto.setTradeStatus(tradeOffer.getStatus());

        Message latestMessage = messageRepository.findTop1ByConversation_IdOrderBySentAtDesc(conversation.getId());
        if (latestMessage != null) {
            dto.setLastMessagePreview(toPreview(latestMessage.getMessageContent()));
            dto.setUpdatedAt(latestMessage.getSentAt());
        } else {
            dto.setLastMessagePreview("");
            dto.setUpdatedAt(conversation.getCreatedAt());
        }

        long unreadCount = messageRepository
                .countByConversation_IdAndReceiverUserIdAndIsReadFalse(conversation.getId(), currentUser.getUserId());
        dto.setUnreadCount(unreadCount);

        return dto;
    }

    private ConversationMessageDto toMessageDto(Message message) {
        ConversationMessageDto dto = new ConversationMessageDto();
        dto.setMessageId(message.getMessageId());
        dto.setSenderId(message.getSender() != null ? message.getSender().getUserId() : null);
        dto.setReceiverId(message.getReceiver() != null ? message.getReceiver().getUserId() : null);
        dto.setText(message.getMessageContent());
        dto.setTimestamp(message.getSentAt());
        dto.setRead(Boolean.TRUE.equals(message.getIsRead()));
        return dto;
    }

    private String toPreview(String content) {
        if (content == null) {
            return "";
        }
        String trimmed = content.trim();
        if (trimmed.length() <= 120) {
            return trimmed;
        }
        return trimmed.substring(0, 117) + "...";
    }

    private Conversation getOwnedConversation(Long conversationId, User currentUser) {
        Conversation conversation = conversationRepository.findById(conversationId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Conversation not found"));

        TradeOffer tradeOffer = conversation.getTradeOffer();
        if (tradeOffer == null || !isParticipant(tradeOffer, currentUser.getUserId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You are not a participant in this conversation");
        }
        return conversation;
    }

    private boolean isParticipant(TradeOffer tradeOffer, Long userId) {
        return tradeOffer.getProposer() != null && tradeOffer.getProposer().getUserId().equals(userId)
                || tradeOffer.getRecipient() != null && tradeOffer.getRecipient().getUserId().equals(userId);
    }

    private User resolveOtherParticipant(TradeOffer tradeOffer, User currentUser) {
        if (tradeOffer.getProposer() != null && tradeOffer.getProposer().getUserId().equals(currentUser.getUserId())) {
            return tradeOffer.getRecipient();
        }
        return tradeOffer.getProposer();
    }

    private User getCurrentUser(Authentication authentication) {
        if (authentication == null || !(authentication.getPrincipal() instanceof UserDetails userDetails)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Authentication required");
        }

        return userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not found"));
    }
}
