package com.chat.repository;

import com.chat.model.ChatRoom;
import com.chat.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;



@Repository
public interface ChatRoomRepository extends JpaRepository<ChatRoom, Long> {

    Optional<ChatRoom> findByRoomId(String roomId);

    List<ChatRoom> findByUsersUsername(String username);

    List<ChatRoom> findByRoomType(ChatRoom.RoomType roomType);

    @Query("SELECT cr FROM ChatRoom cr WHERE :user MEMBER OF cr.users AND cr.roomType = 'ONE_TO_ONE'")
    List<ChatRoom> findOneToOneRoomsByUser(@Param("user") User user);

    @Query("SELECT cr FROM ChatRoom cr WHERE cr.roomType = 'RANDOM' AND cr.active = true AND SIZE(cr.users) < 10")
    List<ChatRoom> findAvailableRandomRooms();

    boolean existsByRoomId(String roomId);
}
