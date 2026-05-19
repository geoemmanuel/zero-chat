package com.chat.zero.service;

import com.chat.zero.enums.MessageType;
import com.chat.zero.model.ChatRoom;
import com.chat.zero.model.Message;
import com.chat.zero.model.User;
import com.chat.zero.repository.ChatRoomRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

@Service
public class ChatService {
    private static final Logger logger = LoggerFactory.getLogger(ChatService.class);

    private final KafkaTemplate<String, Message> kafkaTemplate;

    private final ChatRoomRepository chatRoomRepository;

    private final UserService userService;

    private final ObjectMapper objectMapper;

    private final SimpMessagingTemplate messagingTemplate;

    private static final String CHAT_TOPIC = "chat-messages";

    public ChatService(KafkaTemplate<String, Message> kafkaTemplate, ChatRoomRepository chatRoomRepository, UserService userService, ObjectMapper objectMapper, SimpMessagingTemplate messagingTemplate) {
        this.kafkaTemplate = kafkaTemplate;
        this.chatRoomRepository = chatRoomRepository;
        this.userService = userService;
        this.objectMapper = objectMapper;
        this.messagingTemplate = messagingTemplate;
    }

    public ChatRoom createChatRoom(String roomName, String description, String createdBy) {
        if (chatRoomRepository.existsByName(roomName)) {
            throw new RuntimeException("Chat room already exists");
        }

        ChatRoom room = new ChatRoom(roomName, description, createdBy);
        return chatRoomRepository.save(room);
    }

    public void joinChatRoom(String roomName, String username) {
        Optional<ChatRoom> roomOpt = chatRoomRepository.findByName(roomName);
        if (roomOpt.isEmpty()) {
            throw new RuntimeException("Chat room not found");
        }

        ChatRoom room = roomOpt.get();
        room.getMembers().add(username);
        room.getOnlineMembers().add(username);
        chatRoomRepository.save(room);

        // Update user's joined rooms
        Optional<User> userOpt = userService.findByUsername(username);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            user.getJoinedRooms().add(roomName);
            userService.updateUserActivity(username);
        }

        // Send join notification
        Message joinMessage = new Message(roomName, username,
                username + " joined the room", MessageType.JOIN);
        kafkaTemplate.send(CHAT_TOPIC, joinMessage);
    }

    public void leaveChatRoom(String roomName, String username) {
        Optional<ChatRoom> roomOpt = chatRoomRepository.findByName(roomName);
        if (roomOpt.isPresent()) {
            ChatRoom room = roomOpt.get();
            room.getOnlineMembers().remove(username);
            chatRoomRepository.save(room);

            Message leaveMessage = new Message(roomName, username,
                    username + " left the room", MessageType.LEAVE);
            kafkaTemplate.send(CHAT_TOPIC, leaveMessage);
        }
    }

    public void sendMessage(String roomName, String sender, String message) throws Exception {
        Message chatMessage = new Message(roomName, sender, message, MessageType.CHAT);
        kafkaTemplate.send(CHAT_TOPIC, chatMessage);
        logger.info("Sent message from {} in room {}", sender, roomName);
    }

    @KafkaListener(topics = CHAT_TOPIC, groupId = "zero-chat-group")
    public void listenMessages(Message message) {
        logger.info("Received message: {} from {} in room {}",
                message.getEncryptedContent(), message.getSender(), message.getRoomName());

        // Store recent message for UI
        try {
            String messageJson = objectMapper.writeValueAsString(message);
            userService.storeRecentMessage(message.getRoomName(), messageJson);
        } catch (Exception e) {
            logger.error("Error storing recent message", e);
        }

        // Send via WebSocket to UI
        messagingTemplate.convertAndSend("/topic/room/" + message.getRoomName(), message);
    }

    public List<ChatRoom> getAllChatRooms() {
        return StreamSupport.stream(chatRoomRepository.findAll().spliterator(), false)
                .collect(Collectors.toList());
    }

    public Optional<ChatRoom> getChatRoom(String roomName) {
        return chatRoomRepository.findByName(roomName);
    }
}
