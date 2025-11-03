package com.chat.controller;

import com.chat.model.ChatMessage;
import com.chat.model.PrivateChatMessage;
import com.chat.service.ChatRoomService;
import com.chat.service.AuthService; // ADD THIS IMPORT
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
public class ChatController {

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    @Autowired
    private ChatRoomService chatRoomService;

    @Autowired
    private AuthService authService; // ADD THIS

    // Public chat messages
    @MessageMapping("/chat.sendMessage")
    @SendTo("/topic/public")
    public ChatMessage sendMessage(@Payload ChatMessage chatMessage) {
        System.out.println("📨 Public message from " + chatMessage.getSender() + ": " + chatMessage.getContent());
        return chatMessage;
    }

    @MessageMapping("/chat.addUser")
    @SendTo("/topic/public")
    public ChatMessage addUser(@Payload ChatMessage chatMessage,
                               SimpMessageHeaderAccessor headerAccessor) {
        headerAccessor.getSessionAttributes().put("username", chatMessage.getSender());
        System.out.println("👤 User joined public chat: " + chatMessage.getSender());
        return chatMessage;
    }

    // One-to-one private messages
    @MessageMapping("/chat.private.{roomId}")
    public void sendPrivateMessage(@DestinationVariable String roomId,
                                   @Payload ChatMessage chatMessage) {
        System.out.println("🔒 Private message in room " + roomId + " from " + chatMessage.getSender() + ": " + chatMessage.getContent());

        // Save to database
        chatRoomService.savePrivateMessage(roomId, chatMessage.getSender(), chatMessage.getContent());

        // Send to specific room
        messagingTemplate.convertAndSend("/topic/private." + roomId, chatMessage);
    }

    // Random chat messages
    @MessageMapping("/chat.random.{roomId}")
    public void sendRandomMessage(@DestinationVariable String roomId,
                                  @Payload ChatMessage chatMessage) {
        System.out.println("🎲 Random chat message in room " + roomId + " from " + chatMessage.getSender() + ": " + chatMessage.getContent());

        // Send to specific random room
        messagingTemplate.convertAndSend("/topic/random." + roomId, chatMessage);
    }

    // REST endpoints for chat management
    @GetMapping("/api/chat/online-users")
    @ResponseBody
    public List<String> getOnlineUsers(@RequestParam String currentUser) {
        return authService.getOnlineUsers(currentUser);
    }

    @PostMapping("/api/chat/one-to-one")
    @ResponseBody
    public Map<String, Object> createOneToOneRoom(@RequestBody Map<String, String> request) {
        String user1 = request.get("user1");
        String user2 = request.get("user2");

        var room = chatRoomService.getOrCreateOneToOneRoom(user1, user2);

        Map<String, Object> response = new HashMap<>();
        response.put("roomId", room.getRoomId());
        response.put("roomName", room.getRoomName());
        response.put("type", room.getRoomType().toString());

        return response;
    }

    @PostMapping("/api/chat/random/join")
    @ResponseBody
    public Map<String, Object> joinRandomChat(@RequestBody Map<String, String> request) {
        String username = request.get("username");

        var room = chatRoomService.joinRandomChat(username);

        Map<String, Object> response = new HashMap<>();
        response.put("roomId", room.getRoomId());
        response.put("roomName", room.getRoomName());
        response.put("type", room.getRoomType().toString());
        response.put("userCount", room.getUsers().size());

        return response;
    }

    @PostMapping("/api/chat/random/leave")
    @ResponseBody
    public Map<String, Object> leaveRandomChat(@RequestBody Map<String, String> request) {
        String username = request.get("username");
        String roomId = request.get("roomId");

        chatRoomService.leaveRandomChat(username, roomId);

        Map<String, Object> response = new HashMap<>();
        response.put("message", "Left random chat successfully");
        response.put("status", "success");

        return response;
    }

    @GetMapping("/api/chat/history/{roomId}")
    @ResponseBody
    public List<PrivateChatMessage> getChatHistory(@PathVariable String roomId) {
        return chatRoomService.getChatHistory(roomId);
    }

    @GetMapping("/api/chat/my-rooms")
    @ResponseBody
    public List<String> getMyChatPartners(@RequestParam String username) {
        return chatRoomService.getOneToOnePartners(username);
    }
}