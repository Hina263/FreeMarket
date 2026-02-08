package com.example.fleamarketsystem.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import lombok.Data;

@Entity
@Table(name = "notifications")
@Data
public class Notification {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne
	@JoinColumn(name = "user_id", nullable = false)
	private User user;

	@Column(nullable = false)
	private String type; // CHAT, PURCHASE, PRICE_DROP

	@Column(nullable = false, columnDefinition = "TEXT")
	private String message;

	@Column(nullable = false)
	private boolean isRead = false;

	@ManyToOne
	@JoinColumn(name = "related_item_id")
	private Item relatedItem;

	@Column(nullable = false)
	private LocalDateTime createdAt;

	@PrePersist
	public void onCreate() {
		this.createdAt = LocalDateTime.now();
	}

	/**
	 * 通知の遷移先URL（ベルパネル用）
	 */
	public String getUrl() {
		if ("CHAT".equals(type)) {
			return "/chat/list";
		}
		if (relatedItem != null) {
			return "/items/" + relatedItem.getId();
		}
		return "/chat/list";
	}
}