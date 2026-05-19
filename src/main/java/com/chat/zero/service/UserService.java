package com.chat.zero.service;

import com.chat.zero.model.User;
import com.chat.zero.repository.UserRepository;
import com.chat.zero.utils.EncryptionService;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.security.KeyPair;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

@Service
public class UserService {

    private final UserRepository userRepository;

    private final EncryptionService encryptionService;

    private final RedisTemplate<String, Object> redisTemplate;

    public UserService(UserRepository userRepository, EncryptionService encryptionService, RedisTemplate<String, Object> redisTemplate) {
        this.userRepository = userRepository;
        this.encryptionService = encryptionService;
        this.redisTemplate = redisTemplate;
    }

    public User createUser(String username) throws Exception {
        if (userRepository.existsByUsername(username)) {
            throw new RuntimeException("User already exists");
        }

        KeyPair keyPair = encryptionService.generateRSAKeyPair();
        String publicKey = encryptionService.publicKeyToString(keyPair.getPublic());
        String privateKey = encryptionService.privateKeyToString(keyPair.getPrivate());

        User user = new User(username, publicKey, privateKey);
        return userRepository.save(user);
    }

    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    public List<User> getAllUsers() {
        return StreamSupport.stream(userRepository.findAll().spliterator(), false)
                .collect(Collectors.toList());
    }

    public List<User> getOnlineUsers() {
        return getAllUsers().stream()
                .filter(User::isOnline)
                .collect(Collectors.toList());
    }

    public String getUserPublicKey(String username) {
        Optional<User> user = userRepository.findByUsername(username);
        return user.map(User::getPublicKey).orElse(null);
    }

    public void updateUserActivity(String username) {
        Optional<User> userOpt = userRepository.findByUsername(username);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            user.setLastActive(LocalDateTime.now());
            user.setOnline(true);
            userRepository.save(user);
        }
    }

    public void setUserOffline(String username) {
        Optional<User> userOpt = userRepository.findByUsername(username);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            user.setOnline(false);
            userRepository.save(user);
        }
    }

    // Store recent messages in Redis for UI
    public void storeRecentMessage(String roomName, String messageJson) {
        String key = "recent_messages:" + roomName;
        redisTemplate.opsForList().leftPush(key, messageJson);
        redisTemplate.opsForList().trim(key, 0, 49); // Keep the last 50 messages
        redisTemplate.expire(key, java.time.Duration.ofHours(24)); // Expire after 24 hours
    }

    public List<Object> getRecentMessages(String roomName) {
        String key = "recent_messages:" + roomName;
        return redisTemplate.opsForList().range(key, 0, -1);
    }
}
