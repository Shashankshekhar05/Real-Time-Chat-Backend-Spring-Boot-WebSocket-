package com.chat.repository;

import com.chat.model.UserSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserSessionRepository extends JpaRepository<UserSession, Long> {

    Optional<UserSession> findBySessionId(String sessionId);

    List<UserSession> findAllByUserId(Long userId);

    List<UserSession> findByDisconnectedAtIsNull();

    void deleteBySessionId(String sessionId);

    long countByUserIdAndDisconnectedAtIsNull(Long userId);
}
