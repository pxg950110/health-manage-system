package com.health.datacenter.alert.websocket;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketSession;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * WebSocket会话管理器
 */
@Component
public class SessionManager {
    private static final Logger log = LoggerFactory.getLogger(SessionManager.class);

    private final Map<String, WebSocketSession> sessions = new ConcurrentHashMap<>();
    private final Map<String, Set<String>> patientSessions = new ConcurrentHashMap<>();

    /**
     * 添加会话
     */
    public void addSession(String sessionId, WebSocketSession session) {
        sessions.put(sessionId, session);
    }

    /**
     * 移除会话
     */
    public void removeSession(String sessionId) {
        WebSocketSession session = sessions.remove(sessionId);
        if (session != null) {
            // 移除患者映射
            patientSessions.forEach((patientId, sessionIds) -> {
                sessionIds.remove(sessionId);
                if (sessionIds.isEmpty()) {
                    patientSessions.remove(patientId);
                }
            });
        }
    }

    /**
     * 绑定患者会话
     */
    public void bindPatientSession(String patientId, String sessionId) {
        patientSessions.computeIfAbsent(patientId, k -> ConcurrentHashMap.newKeySet())
                .add(sessionId);
    }

    /**
     * 获取患者的会话ID集合
     */
    public Set<String> getPatientSessions(String patientId) {
        return patientSessions.getOrDefault(patientId, Set.of());
    }

    /**
     * 获取会话
     */
    public WebSocketSession getSession(String sessionId) {
        return sessions.get(sessionId);
    }

    /**
     * 获取所有会话
     */
    public Map<String, WebSocketSession> getAllSessions() {
        return Map.copyOf(sessions);
    }

    /**
     * 获取在线患者数
     */
    public int getOnlinePatientCount() {
        return patientSessions.size();
    }

    /**
     * 获取连接数
     */
    public int getConnectionCount() {
        return sessions.size();
    }
}
