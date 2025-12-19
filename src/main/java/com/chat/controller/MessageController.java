package com.chat.controller;

import com.chat.dto.ChatHistoryResponse;
import com.chat.dto.ChatMessageResponse;
import com.chat.dto.UserStatus;
import com.chat.service.MessageService;
import com.chat.service.UserStatusService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/messages")
@RequiredArgsConstructor
public class MessageController {

    private final MessageService messageService;
    private final UserStatusService userStatusService;

    @GetMapping("/history/{otherUserId}")
    public ResponseEntity<ChatHistoryResponse> getChatHistory(
            @PathVariable Long otherUserId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size) {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Long currentUserId = (Long) ((UsernamePasswordAuthenticationToken) authentication).getPrincipal();


        Pageable pageable = PageRequest.of(page, size);
        Page<ChatMessageResponse> messagesPage = messageService.getMessagesBetweenUsers(
                currentUserId, otherUserId, pageable);

        ChatHistoryResponse response = new ChatHistoryResponse();
        response.setMessages(messagesPage.getContent());
        response.setCurrentPage(messagesPage.getNumber());
        response.setTotalPages(messagesPage.getTotalPages());
        response.setTotalMessages(messagesPage.getTotalElements());
        response.setHasMore(messagesPage.hasNext());

        return ResponseEntity.ok(response);
    }

    @GetMapping("/online-users")
    public ResponseEntity<List<UserStatus>> getOnlineUsers() {
        List<UserStatus> onlineUsers = userStatusService.getOnlineUsers();
        return ResponseEntity.ok(onlineUsers);
    }
}
