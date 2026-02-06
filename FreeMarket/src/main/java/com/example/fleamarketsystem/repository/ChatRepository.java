package com.example.fleamarketsystem.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.fleamarketsystem.entity.Chat;
import com.example.fleamarketsystem.entity.ChatRoom;

@Repository
public interface ChatRepository extends JpaRepository<Chat, Long> {

	// チャットルーム内のメッセージを取得（古い順）
	List<Chat> findByChatRoomOrderByCreatedAtAsc(ChatRoom chatRoom);

	// チャットルーム内の未読メッセージ数を取得
	@Query("SELECT COUNT(c) FROM Chat c WHERE c.chatRoom = :chatRoom AND c.isRead = false AND c.sender != :user")
	long countUnreadMessages(@Param("chatRoom") ChatRoom chatRoom,
			@Param("user") com.example.fleamarketsystem.entity.User user);

	// チャットルーム内の最新メッセージを取得
	Chat findFirstByChatRoomOrderByCreatedAtDesc(ChatRoom chatRoom);
}