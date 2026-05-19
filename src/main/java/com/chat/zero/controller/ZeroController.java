package com.chat.zero.controller;

import com.chat.zero.model.ChatRoom;
import com.chat.zero.model.User;
import com.chat.zero.service.ChatService;
import com.chat.zero.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class ZeroController {

    private final UserService userService;

    private final ChatService chatService;

    public ZeroController(UserService userService, ChatService chatService) {
        this.userService = userService;
        this.chatService = chatService;
    }

    @PostMapping("/users")
    public ResponseEntity<?> createUser(@RequestBody Map<String, String> request) {
        try {
            String username = request.get("username");
            User user = userService.createUser(username);
            return ResponseEntity.ok(Map.of(
                    "message", "User created successfully",
                    "username", user.getUsername(),
                    "publicKey", user.getPublicKey()
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/users")
    public ResponseEntity<List<User>> getAllUsers() {
        return ResponseEntity.ok(userService.getAllUsers());
    }

    @GetMapping("/users/online")
    public ResponseEntity<List<User>> getOnlineUsers() {
        return ResponseEntity.ok(userService.getOnlineUsers());
    }

    @PostMapping("/rooms")
    public ResponseEntity<?> createRoom(@RequestBody Map<String, String> request) {
        try {
            String name = request.get("name");
            String description = request.get("description");
            String createdBy = request.get("createdBy");
            ChatRoom room = chatService.createChatRoom(name, description, createdBy);
            return ResponseEntity.ok(Map.of("message", "Room created successfully", "room", room));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/rooms")
    public ResponseEntity<List<ChatRoom>> getAllRooms() {
        return ResponseEntity.ok(chatService.getAllChatRooms());
    }

    @PostMapping("/rooms/{roomName}/join")
    public ResponseEntity<?> joinRoom(@PathVariable String roomName,
                                      @RequestBody Map<String, String> request) {
        try {
            String username = request.get("username");
            chatService.joinChatRoom(roomName, username);
            return ResponseEntity.ok(Map.of("message", "Joined room successfully"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}
