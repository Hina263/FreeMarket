package com.example.fleamarketsystem.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.fleamarketsystem.entity.Notification;
import com.example.fleamarketsystem.entity.User;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {

	// ユーザーの未読通知を取得
	List<Notification> findByUserAndIsReadFalseOrderByCreatedAtDesc(User user);

	// ユーザーの全通知を取得
	List<Notification> findByUserOrderByCreatedAtDesc(User user);

	// 未読件数を取得
	long countByUserAndIsReadFalse(User user);
}