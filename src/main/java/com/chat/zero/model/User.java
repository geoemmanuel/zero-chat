package com.chat.zero.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.redis.core.RedisHash;
import org.springframework.data.redis.core.index.Indexed;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@RedisHash("users")
public class User {
    @Id
    private String id;

    @Indexed
    private String username;

    private String publicKey;
    private String privateKey;
    private LocalDateTime lastActive;
    private Set<String> joinedRooms = new HashSet<>();
    private boolean online;

    public User() {
        this.lastActive = LocalDateTime.now();
        this.online = true;
    }

    public User(String username, String publicKey, String privateKey) {
        this();
        this.username = username;
        this.publicKey = publicKey;
        this.privateKey = privateKey;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPublicKey() {
        return publicKey;
    }

    public void setPublicKey(String publicKey) {
        this.publicKey = publicKey;
    }

    public String getPrivateKey() {
        return privateKey;
    }

    public void setPrivateKey(String privateKey) {
        this.privateKey = privateKey;
    }

    public LocalDateTime getLastActive() {
        return lastActive;
    }

    public void setLastActive(LocalDateTime lastActive) {
        this.lastActive = lastActive;
    }

    public Set<String> getJoinedRooms() {
        return joinedRooms;
    }

    public void setJoinedRooms(Set<String> joinedRooms) {
        this.joinedRooms = joinedRooms;
    }

    public boolean isOnline() {
        return online;
    }

    public void setOnline(boolean online) {
        this.online = online;
    }
}
