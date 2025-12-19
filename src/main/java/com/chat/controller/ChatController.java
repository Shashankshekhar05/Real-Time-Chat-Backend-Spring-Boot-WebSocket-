package com.chat.controller;

import com.chat.dto.ChatMessageResponse;
import com.chat.dto.SendMessageRequest;
import com.chat.service.MessageService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Controller;

import java.security.Principal;

@Controller
@RequiredArgsConstructor
@Slf4j
public class ChatController {

        private final MessageService messageService;
        private final SimpMessagingTemplate messagingTemplate;

        @MessageMapping("/chat.send")
        public void sendMessage(@Valid @Payload SendMessageRequest request, Principal principal) {

                Long senderId = (Long) ((UsernamePasswordAuthenticationToken) principal).getPrincipal();


                ChatMessageResponse response = messageService.sendMessage(
                                senderId,
                                request.getReceiverId(),
                                request.getContent());


                messagingTemplate.convertAndSendToUser(
                                request.getReceiverId().toString(),
                                "/queue/messages",
                                response);


                messagingTemplate.convertAndSendToUser(
                                senderId.toString(),
                                "/queue/messages",
                                response);

                log.info("Message sent from userId={} to userId={}", senderId, request.getReceiverId());
        }
}
