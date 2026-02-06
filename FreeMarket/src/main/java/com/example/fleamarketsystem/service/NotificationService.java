package com.example.fleamarketsystem.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.fleamarketsystem.entity.Item;
import com.example.fleamarketsystem.entity.Notification;
import com.example.fleamarketsystem.entity.User;
import com.example.fleamarketsystem.repository.NotificationRepository;

@Service
public class NotificationService {

	@Autowired
	private NotificationRepository notificationRepository;

	public List<Notification> getUserNotifications(User user) {
		return notificationRepository.findByUserOrderByCreatedAtDesc(user);
	}

	@Autowired
	private LineNotifyService lineNotifyService;

	@Autowired
	private EmailService emailService; // 後で作成

	/**
	 * 通知を作成して保存、LINE・メール送信
	 */
	@Transactional
	public void createNotification(User user, String type, String message, Item relatedItem) {
		// DB保存
		Notification notification = new Notification();
		notification.setUser(user);
		notification.setType(type);
		notification.setMessage(message);
		notification.setRelatedItem(relatedItem);
		notification.setRead(false);
		notificationRepository.save(notification);

		// LINE通知送信（トークンがある場合のみ）
		if (user.getLineNotifyToken() != null && !user.getLineNotifyToken().isEmpty()) {
			lineNotifyService.sendNotification(user.getLineNotifyToken(), message);
		}

		// メール通知送信
		if (user.getEmail() != null && !user.getEmail().isEmpty()) {
			emailService.sendNotificationEmail(user.getEmail(), "新しい通知", message);
		}
	}

	/**
	 * ユーザーの未読通知取得
	 */
	public List<Notification> getUnreadNotifications(User user) {
		return notificationRepository.findByUserAndIsReadFalseOrderByCreatedAtDesc(user);
	}

	/**
	 * 未読件数取得
	 */
	public long getUnreadCount(User user) {
		return notificationRepository.countByUserAndIsReadFalse(user);
	}

	/**
	 * 通知を既読にする
	 */
	@Transactional
	public void markAsRead(Long notificationId) {
		Notification notification = notificationRepository.findById(notificationId).orElse(null);
		if (notification != null) {
			notification.setRead(true);
			notificationRepository.save(notification);
		}
	}
}