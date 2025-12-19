package com.chat;

import com.chat.dto.ChatMessageResponse;
import com.chat.exception.ResourceNotFoundException;
import com.chat.model.Message;
import com.chat.model.User;
import com.chat.repository.MessageRepository;
import com.chat.repository.UserRepository;
import com.chat.service.MessageService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class MessageServiceTest {

    @Mock
    private MessageRepository messageRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private MessageService messageService;

    private User sender;
    private User receiver;
    private Message message;

    @BeforeEach
    public void setup() {
        sender = new User();
        sender.setId(1L);
        sender.setUsername("sender");
        sender.setEmail("sender@test.com");

        receiver = new User();
        receiver.setId(2L);
        receiver.setUsername("receiver");
        receiver.setEmail("receiver@test.com");

        message = new Message();
        message.setId(1L);
        message.setSenderId(sender.getId());
        message.setReceiverId(receiver.getId());
        message.setContent("Test message");
        message.setTimestamp(LocalDateTime.now());
    }

    @Test
    public void testSendMessage_Success() {
        // Arrange
        when(userRepository.existsById(receiver.getId())).thenReturn(true);
        when(messageRepository.save(any(Message.class))).thenReturn(message);

        // Act
        ChatMessageResponse response = messageService.sendMessage(
                sender.getId(),
                receiver.getId(),
                "Test message");

        // Assert
        assertNotNull(response);
        assertEquals(message.getId(), response.getMessageId());
        assertEquals(sender.getId(), response.getSenderId());
        assertEquals(receiver.getId(), response.getReceiverId());
        assertEquals("Test message", response.getContent());
        verify(userRepository).existsById(receiver.getId());
        verify(messageRepository).save(any(Message.class));
    }

    @Test
    public void testSendMessage_ReceiverNotFound() {
        // Arrange
        when(userRepository.existsById(receiver.getId())).thenReturn(false);

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> {
            messageService.sendMessage(
                    sender.getId(),
                    receiver.getId(),
                    "Test message");
        });
        verify(userRepository).existsById(receiver.getId());
        verify(messageRepository, never()).save(any(Message.class));
    }

    @Test
    public void testGetMessagesBetweenUsers() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10);
        Page<Message> messagePage = new PageImpl<>(Arrays.asList(message));
        when(messageRepository.findChatHistory(sender.getId(), receiver.getId(), pageable))
                .thenReturn(messagePage);

        // Act
        Page<ChatMessageResponse> result = messageService.getMessagesBetweenUsers(
                sender.getId(),
                receiver.getId(),
                pageable);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals(message.getId(), result.getContent().get(0).getMessageId());
        verify(messageRepository).findChatHistory(sender.getId(), receiver.getId(), pageable);
    }
}
