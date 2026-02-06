package com.example.fleamarketsystem.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.fleamarketsystem.entity.ChatRoom;
import com.example.fleamarketsystem.entity.Item;
import com.example.fleamarketsystem.entity.User;

@Repository
public interface ChatRoomRepository extends JpaRepository<ChatRoom, Long> {

	// 商品と購入希望者でチャットルームを検索
	Optional<ChatRoom> findByItemAndBuyer(Item item, User buyer);

	// ユーザーが参加している全チャットルーム（購入者として）
	List<ChatRoom> findByBuyerOrderByUpdatedAtDesc(User buyer);

	// ユーザーが参加している全チャットルーム（出品者として）
	List<ChatRoom> findBySellerOrderByUpdatedAtDesc(User seller);

	// ユーザーが参加している全チャットルーム（購入者または出品者として）
	@Query("SELECT cr FROM ChatRoom cr WHERE cr.buyer = :user OR cr.seller = :user ORDER BY cr.updatedAt DESC")
	List<ChatRoom> findByUserOrderByUpdatedAtDesc(@Param("user") User user);

	// 商品に関連する全チャットルーム
	List<ChatRoom> findByItemOrderByUpdatedAtDesc(Item item);

	// 管理者用：全チャットルーム取得
	List<ChatRoom> findAllByOrderByUpdatedAtDesc();
}