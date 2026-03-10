package com.health.datacenter.data.repository;

import com.health.datacenter.data.entity.ConsultationConversation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ConsultationConversationRepository extends JpaRepository<ConsultationConversation, Long> {
    List<ConsultationConversation> findByUserId(Long userId);
    Page<ConsultationConversation> findByUserId(Long userId, Pageable pageable);
    Optional<ConsultationConversation> findBySessionId(String sessionId);
    List<ConsultationConversation> findByUserIdAndStatus(Long userId, String status);
}
