package com.uav.uav_management.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Random;
import java.util.Timer;
import java.util.TimerTask;

public class UavWebSocketHandler extends TextWebSocketHandler {

    private static final Map<String, WebSocketSession> sessions = new ConcurrentHashMap<>();
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final Random random = new Random();
    private Timer timer;

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        sessions.put(session.getId(), session);
        System.out.println("WebSocket connected: " + session.getId());
        
        startDataPush();
    }

    @Override
    public void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        System.out.println("Received message: " + message.getPayload());
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
        sessions.remove(session.getId());
        System.out.println("WebSocket disconnected: " + session.getId());
        
        if (sessions.isEmpty() && timer != null) {
            timer.cancel();
            timer = null;
        }
    }

    private void startDataPush() {
        if (timer != null) {
            return;
        }
        
        timer = new Timer();
        timer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                if (sessions.isEmpty()) {
                    return;
                }
                
                try {
                    Map<String, Object> data = Map.of(
                        "battery", random.nextInt(30) + 70,
                        "altitude", random.nextInt(200) + 50,
                        "speed", random.nextInt(15) + 5
                    );
                    
                    String json = objectMapper.writeValueAsString(data);
                    TextMessage message = new TextMessage(json);
                    
                    for (WebSocketSession session : sessions.values()) {
                        if (session.isOpen()) {
                            session.sendMessage(message);
                        }
                    }
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }, 0, 2000);
    }
}