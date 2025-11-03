package com.chat.repository;

import com.chat.model.ChatRoom;
import com.chat.model.PrivateChatMessage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface PrivateChatMessageRepository extends JpaRepository<PrivateChatMessage, Long> {

    List<PrivateChatMessage> findByChatRoomOrderByTimestampAsc(ChatRoom chatRoom);

    List<PrivateChatMessage> findByChatRoomRoomIdOrderByTimestampAsc(String roomId);
}