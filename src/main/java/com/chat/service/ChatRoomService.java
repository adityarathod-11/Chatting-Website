package com.chat.service;

import com.chat.model.ChatRoom;
import com.chat.model.User;
import com.chat.model.PrivateChatMessage;
import com.chat.repository.ChatRoomRepository;
import com.chat.repository.PrivateChatMessageRepository;
import com.chat.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class ChatRoomService {

    @Autowired
    private ChatRoomRepository chatRoomRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PrivateChatMessageRepository privateMessageRepository;

    // Create or get one-to-one chat room
    @Transactional
    public ChatRoom getOrCreateOneToOneRoom(String user1, String user2) {
        // Sort usernames to ensure consistent room ID
        List<String> users = Arrays.asList(user1, user2);
        Collections.sort(users);
        String roomId = users.get(0) + "_" + users.get(1);

        Optional<ChatRoom> existingRoom = chatRoomRepository.findByRoomId(roomId);
        if (existingRoom.isPresent()) {
            return existingRoom.get();
        }

        // Create new room
        ChatRoom room = new ChatRoom(roomId, ChatRoom.RoomType.ONE_TO_ONE);
        room.setRoomName(user1 + " and " + user2);

        // Add users to room
        userRepository.findByUsername(user1).ifPresent(room::addUser);
        userRepository.findByUsername(user2).ifPresent(room::addUser);

        return chatRoomRepository.save(room);
    }

    // Join random chat
    @Transactional
    public ChatRoom joinRandomChat(String username) {
        List<ChatRoom> availableRooms = chatRoomRepository.findAvailableRandomRooms();

        ChatRoom room;
        if (availableRooms.isEmpty()) {
            // Create new random room
            String roomId = "random_" + System.currentTimeMillis();
            room = new ChatRoom(roomId, ChatRoom.RoomType.RANDOM);
            room.setRoomName("Random Chat Room");
        } else {
            // Join existing random room
            room = availableRooms.get(0);
        }

        // Add user to room
        userRepository.findByUsername(username).ifPresent(room::addUser);

        return chatRoomRepository.save(room);
    }

    // Leave random chat
    @Transactional
    public void leaveRandomChat(String username, String roomId) {
        Optional<ChatRoom> roomOpt = chatRoomRepository.findByRoomId(roomId);
        if (roomOpt.isPresent()) {
            ChatRoom room = roomOpt.get();
            // Remove user from room
            room.getUsers().removeIf(user -> user.getUsername().equals(username));

            // If room is empty, mark as inactive
            if (room.getUsers().isEmpty()) {
                room.setActive(false);
            }

            chatRoomRepository.save(room);
        }
    }

    // Get user's chat rooms
    public List<ChatRoom> getUserChatRooms(String username) {
        return chatRoomRepository.findByUsersUsername(username);
    }

    // Get one-to-one chat partners for a user
    public List<String> getOneToOnePartners(String username) {
        Optional<User> userOpt = userRepository.findByUsername(username);
        if (userOpt.isEmpty()) {
            return Collections.emptyList();
        }

        List<ChatRoom> oneToOneRooms = chatRoomRepository.findOneToOneRoomsByUser(userOpt.get());
        return oneToOneRooms.stream()
                .flatMap(room -> room.getUsers().stream())
                .map(User::getUsername)
                .filter(partner -> !partner.equals(username))
                .distinct()
                .collect(Collectors.toList());
    }

    // Save private message
    @Transactional
    public PrivateChatMessage savePrivateMessage(String roomId, String sender, String content) {
        Optional<ChatRoom> roomOpt = chatRoomRepository.findByRoomId(roomId);
        if (roomOpt.isEmpty()) {
            throw new RuntimeException("Chat room not found");
        }

        PrivateChatMessage message = new PrivateChatMessage(
                roomOpt.get(), sender, content, PrivateChatMessage.MessageType.CHAT
        );

        return privateMessageRepository.save(message);
    }

    // Get chat history
    public List<PrivateChatMessage> getChatHistory(String roomId) {
        return privateMessageRepository.findByChatRoomRoomIdOrderByTimestampAsc(roomId);
    }

    // Get online users (for one-to-one chat) - REMOVED DUPLICATE METHOD
    // This method should be in AuthService, not here
}