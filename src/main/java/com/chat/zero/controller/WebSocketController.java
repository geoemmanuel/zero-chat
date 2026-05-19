package com.chat.zero.controller;

import com.chat.zero.model.Message;
import com.chat.zero.service.ChatService;
import com.chat.zero.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.stereotype.Controller;


@Controller
public class WebSocketController {

    private final ChatService chatService;

    private static final Logger logger = LoggerFactory.getLogger(WebSocketController.class);

    public WebSocketController(ChatService chatService) {
        this.chatService = chatService;
    }

    @MessageMapping("/chat.sendMessage")
    public void sendMessage(@Payload Message message) {
        try {
            chatService.sendMessage(message.getRoomName(),
                    message.getSender(),
                    message.getEncryptedContent());
        } catch (Exception e) {
            logger.error(e.getMessage());
        }
    }

    @MessageMapping("/chat.addUser")
    public void addUser(@Payload Message message,
                        SimpMessageHeaderAccessor headerAccessor) {
        headerAccessor.getSessionAttributes().put("username", message.getSender());
        try {
            chatService.joinChatRoom(message.getRoomName(), message.getSender());
        } catch (Exception e) {
            logger.error(e.getMessage());
        }
    }
}