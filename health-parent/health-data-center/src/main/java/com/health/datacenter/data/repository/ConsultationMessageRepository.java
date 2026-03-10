package com.health.datacenter.data.repository;

import com.health.datacenter.data.entity.ConsultationMessage;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ConsultationMessageRepository extends JpaRepository<ConsultationMessage, Long> {
    List<ConsultationMessage> findByConversationId(Long conversationId);
    List<ConsultationMessage> findByConversationIdOrderByCreatedAtAsc(Long conversationId);
    List<ConsultationMessage> findByConversationIdOrderByCreatedAtDesc(Long conversationId, Pageable pageable);
}
