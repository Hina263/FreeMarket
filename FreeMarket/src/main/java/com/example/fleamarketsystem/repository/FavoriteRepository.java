package com.example.fleamarketsystem.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.fleamarketsystem.entity.Favorite;
import com.example.fleamarketsystem.entity.Item;
import com.example.fleamarketsystem.entity.User;

public interface FavoriteRepository extends JpaRepository<Favorite, Long> {

	// ユーザーと商品でお気に入りを検索
	Optional<Favorite> findByUserAndItem(User user, Item item);

	// ユーザーのお気に入り一覧
	List<Favorite> findByUserOrderByCreatedAtDesc(User user);

	// ユーザーが特定の商品をお気に入りしているか確認
	boolean existsByUserAndItem(User user, Item item);

	// ユーザーのお気に入り商品IDリストを取得
	@Query("SELECT f.item.id FROM Favorite f WHERE f.user = :user")
	List<Long> findItemIdsByUser(@Param("user") User user);

	// 特定の商品をお気に入りしているユーザー一覧を取得
	List<Favorite> findByItem(Item item);
}