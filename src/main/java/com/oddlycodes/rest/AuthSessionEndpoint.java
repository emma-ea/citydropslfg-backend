/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.oddlycodes.rest;

import com.oddlycodes.service.AuthSessionRegistry;
import jakarta.inject.Inject;
import jakarta.json.Json;
import jakarta.json.JsonObject;
import jakarta.json.stream.JsonParser;
import jakarta.websocket.CloseReason;
import jakarta.websocket.OnClose;
import jakarta.websocket.OnError;
import jakarta.websocket.OnMessage;
import jakarta.websocket.OnOpen;
import jakarta.websocket.Session;
import jakarta.websocket.server.PathParam;
import jakarta.websocket.server.ServerEndpoint;
import java.io.IOException;
import java.io.StringReader;
import java.time.LocalDateTime;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * WebSocket endpoint the mobile client opens immediately after /v1/auth/initiate.
 * The Epic OAuth callback pushes the resulting JWT down this socket and closes it.
 *
 * @author root
 */
@ServerEndpoint("/v1/auth/ws/{sessionId}")
public class AuthSessionEndpoint {

    @Inject
    private Logger logger;

    @Inject
    private AuthSessionRegistry registry;

    @OnOpen
    public void onOpen(Session session, @PathParam("sessionId") String sessionId) throws IOException {
        if (registry.findSerial(sessionId).isEmpty()) {
            session.close(new CloseReason(
                    CloseReason.CloseCodes.VIOLATED_POLICY, "Unknown or expired session"));
            return;
        }
        registry.attachWebSocket(sessionId, session);
    }

    @OnClose
    public void onClose(@PathParam("sessionId") String sessionId) {
        registry.detachWebSocket(sessionId);
    }
    
    @OnMessage
    public void onMessage(String payload) {
        logger.fine(payload);
//        JsonObject jsono = Json.createReader(new StringReader(payload)).readObject();
//        Session session = registry.retrieveWebSocket(jsono.getString("sessionId"));
    }

    @OnError
    public void onError(Throwable t, @PathParam("sessionId") String sessionId) {
        logger.log(Level.WARNING, "Auth WebSocket error for session " + sessionId, t);
        registry.detachWebSocket(sessionId);
    }

}
