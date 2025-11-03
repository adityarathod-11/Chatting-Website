package com.chat.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "chat_rooms")
public class ChatRoom {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private String roomId; // For one-to-one rooms: user1_user2 (sorted)

    private String roomName; // For group chats

    @Enumerated(EnumType.STRING)
    private RoomType roomType;

    @ManyToMany
    @JoinTable(
            name = "chat_room_users",
            joinColumns = @JoinColumn(name = "room_id"),
            inverseJoinColumns = @JoinColumn(name = "user_id")
    )
    private Set<User> users = new HashSet<>();

    private LocalDateTime createdAt;

    private boolean active = true;

    public enum RoomType {
        ONE_TO_ONE,
        RANDOM,
        GROUP
    }

    // Constructors
    public ChatRoom() {
        this.createdAt = LocalDateTime.now();
    }

    public ChatRoom(String roomId, RoomType roomType) {
        this();
        this.roomId = roomId;
        this.roomType = roomType;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getRoomId() { return roomId; }
    public void setRoomId(String roomId) { this.roomId = roomId; }

    public String getRoomName() { return roomName; }
    public void setRoomName(String roomName) { this.roomName = roomName; }

    public RoomType getRoomType() { return roomType; }
    public void setRoomType(RoomType roomType) { this.roomType = roomType; }

    public Set<User> getUsers() { return users; }
    public void setUsers(Set<User> users) { this.users = users; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    // Helper methods
    public void addUser(User user) {
        this.users.add(user);
    }

    public boolean containsUser(String username) {
        return this.users.stream().anyMatch(user -> user.getUsername().equals(username));
    }
}