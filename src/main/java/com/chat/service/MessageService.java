package com.chat.service;

import com.chat.dto.ChatMessageResponse;
import com.chat.exception.ResourceNotFoundException;
import com.chat.model.Message;
import com.chat.repository.MessageRepository;
import com.chat.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class MessageService {

    private final MessageRepository messageRepository;
    private final UserRepository userRepository;

    @Transactional
    public ChatMessageResponse sendMessage(Long senderId, Long receiverId, String content) {

        if (!userRepository.existsById(receiverId)) {
            throw new ResourceNotFoundException("Receiver not found");
        }

        Message message = new Message();
        message.setSenderId(senderId);
        message.setReceiverId(receiverId);
        message.setContent(content);

        Message savedMessage = messageRepository.save(message);


        return convertToDTO(savedMessage);
    }

    public Page<ChatMessageResponse> getMessagesBetweenUsers(Long userId1, Long userId2, Pageable pageable) {
        Page<Message> messages = messageRepository.findChatHistory(userId1, userId2, pageable);
        return messages.map(this::convertToDTO);
    }

    private ChatMessageResponse convertToDTO(Message message) {
        ChatMessageResponse response = new ChatMessageResponse();
        response.setMessageId(message.getId());
        response.setSenderId(message.getSenderId());
        response.setReceiverId(message.getReceiverId());
        response.setContent(message.getContent());
        response.setTimestamp(message.getTimestamp());
        return response;
    }
}
