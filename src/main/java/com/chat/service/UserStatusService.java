package com.chat.service;

import com.chat.dto.UserStatus;
import com.chat.model.User;
import com.chat.model.UserSession;
import com.chat.repository.UserRepository;
import com.chat.repository.UserSessionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.socket.messaging.SessionConnectEvent;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;

import java.security.Principal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserStatusService {

    private final UserRepository userRepository;
    private final UserSessionRepository userSessionRepository;
    private final SimpMessagingTemplate messagingTemplate;

    @Transactional
    public void createUserSession(Long userId, String sessionId) {
        UserSession session = new UserSession();
        session.setUserId(userId);
        session.setSessionId(sessionId);
        session.setDisconnectedAt(null);
        userSessionRepository.save(session);

        log.info("User session created: userId={}, sessionId={}", userId, sessionId);
    }

    @Transactional
    public void removeUserSession(String sessionId) {
        userSessionRepository.findBySessionId(sessionId).ifPresent(session -> {
            session.setDisconnectedAt(LocalDateTime.now());
            userSessionRepository.save(session);
            log.info("User session terminated: userId={}, sessionId={}", session.getUserId(), sessionId);
        });
    }

    public List<UserStatus> getOnlineUsers() {
        // Get all active sessions efficiently without loading all sessions
        List<UserSession> activeSessions = userSessionRepository.findByDisconnectedAtIsNull();

        List<Long> activeUserIds = activeSessions.stream()
                .map(UserSession::getUserId)
                .distinct()
                .collect(Collectors.toList());

        return userRepository.findAllById(activeUserIds).stream()
                .map(this::convertToUserStatus)
                .collect(Collectors.toList());
    }

    public boolean isUserOnline(Long userId) {
        return userSessionRepository.countByUserIdAndDisconnectedAtIsNull(userId) > 0;
    }

    @EventListener
    public void handleWebSocketConnectListener(SessionConnectEvent event) {
        StompHeaderAccessor headerAccessor = StompHeaderAccessor.wrap(event.getMessage());
        String sessionId = headerAccessor.getSessionId();
        Principal principal = headerAccessor.getUser();

        if (principal != null) {

            Long userId = (Long) ((UsernamePasswordAuthenticationToken) principal).getPrincipal();
            userRepository.findById(userId).ifPresent(user -> {
                createUserSession(userId, sessionId);


                UserStatus userStatus = new UserStatus();
                userStatus.setUserId(user.getId());
                userStatus.setUsername(user.getUsername());
                userStatus.setIsOnline(true); // Explicitly set to true on connect
                userStatus.setLastSeen(LocalDateTime.now());

                messagingTemplate.convertAndSend("/topic/status", userStatus);

                log.info("User connected: {} (Session: {})", user.getUsername(), sessionId);
            });
        }
    }

    @EventListener
    @Transactional
    public void handleWebSocketDisconnectListener(SessionDisconnectEvent event) {
        StompHeaderAccessor headerAccessor = StompHeaderAccessor.wrap(event.getMessage());
        String sessionId = headerAccessor.getSessionId();

        userSessionRepository.findBySessionId(sessionId).ifPresent(session -> {
            Long userId = session.getUserId();
            removeUserSession(sessionId);

            userRepository.findById(userId).ifPresent(user -> {

                boolean stillOnline = isUserOnline(userId);


                if (!stillOnline) {
                    UserStatus userStatus = new UserStatus();
                    userStatus.setUserId(user.getId());
                    userStatus.setUsername(user.getUsername());
                    userStatus.setIsOnline(false);
                    userStatus.setLastSeen(LocalDateTime.now());

                    messagingTemplate.convertAndSend("/topic/status", userStatus);
                }

                log.info("User disconnected: {} (Session: {})", user.getUsername(), sessionId);
            });
        });
    }

    private UserStatus convertToUserStatus(User user) {
        UserStatus status = new UserStatus();
        status.setUserId(user.getId());
        status.setUsername(user.getUsername());
        status.setIsOnline(isUserOnline(user.getId()));
        status.setLastSeen(LocalDateTime.now());
        return status;
    }
}
