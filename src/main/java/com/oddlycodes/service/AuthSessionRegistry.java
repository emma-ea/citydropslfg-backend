/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.oddlycodes.service;

import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.json.bind.Jsonb;
import jakarta.json.bind.JsonbBuilder;
import jakarta.websocket.Session;
import java.io.IOException;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Tracks in-flight OAuth sessions.
 *
 * Persisted bits (sessionId -> serial, sessionId -> buffered JWT) live in
 * the JCache via CacheService — same 10-minute TTL applies. Live WebSocket
 * Sessions are not serializable, so they stay in an in-memory map keyed by
 * the same sessionId.
 *
 * @author root
 */
@ApplicationScoped
public class AuthSessionRegistry {

    private static final Logger LOGGER = Logger.getLogger(AuthSessionRegistry.class.getName());

    private static final String SESSION_PREFIX = "auth:session:";
    private static final String JWT_PREFIX = "auth:jwt:";

    @Inject
    private CacheService cache;

    private final ConcurrentMap<String, Session> wsConnections = new ConcurrentHashMap<>();

    private Jsonb jsonb;

    @PostConstruct
    void init() {
        this.jsonb = JsonbBuilder.create();
    }

    public void register(String sessionId, String serial) {
        cache.put(SESSION_PREFIX + sessionId, serial);
    }

    public Optional<String> findSerial(String sessionId) {
        return Optional.ofNullable(cache.get(SESSION_PREFIX + sessionId));
    }

    public void attachWebSocket(String sessionId, Session ws) {
        wsConnections.put(sessionId, ws);
        String pending = cache.get(JWT_PREFIX + sessionId);
        if (pending != null) {
            deliverJwt(sessionId, pending);
        }
    }

    public void detachWebSocket(String sessionId) {
        wsConnections.remove(sessionId);
    }
    
    public Session retrieveWebSocket(String sessionId) {
        return wsConnections.get(sessionId);
    }

    public void deliverJwt(String sessionId, String jwt) {
        Session ws = wsConnections.get(sessionId);
        if (ws != null && ws.isOpen()) {
            try {
                String payload = jsonb.toJson(Map.of(
                        "event", "AUTHENTICATED",
                        "token", jwt));
                ws.getBasicRemote().sendText(payload);
                ws.close();
            } catch (IOException ex) {
                LOGGER.log(Level.WARNING, "Failed to deliver JWT over WebSocket; buffering", ex);
                cache.put(JWT_PREFIX + sessionId, jwt);
                return;
            }
            wsConnections.remove(sessionId);
            cache.remove(SESSION_PREFIX + sessionId);
            cache.remove(JWT_PREFIX + sessionId);
        } else {
            cache.put(JWT_PREFIX + sessionId, jwt);
        }
    }

}
