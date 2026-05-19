package com.chat.zero.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.redis.core.RedisHash;
import org.springframework.data.redis.core.index.Indexed;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@RedisHash("chatroom")
public class ChatRoom {
    @Id
    private String id;

    @Indexed
    private String name;

    private String description;
    private LocalDateTime createdAt;
    private String createdBy;
    private Set<String> members = new HashSet<>();
    private Set<String> onlineMembers = new HashSet<>();
    private boolean isPrivate;

    public ChatRoom() {
        this.createdAt = LocalDateTime.now();
    }

    public ChatRoom(String name, String description, String createdBy) {
        this();
        this.name = name;
        this.description = description;
        this.createdBy = createdBy;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }

    public Set<String> getMembers() {
        return members;
    }

    public void setMembers(Set<String> members) {
        this.members = members;
    }

    public Set<String> getOnlineMembers() {
        return onlineMembers;
    }

    public void setOnlineMembers(Set<String> onlineMembers) {
        this.onlineMembers = onlineMembers;
    }

    public boolean isPrivate() {
        return isPrivate;
    }

    public void setPrivate(boolean aPrivate) {
        isPrivate = aPrivate;
    }
}
