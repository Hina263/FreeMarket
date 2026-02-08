package com.example.fleamarketsystem.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.example.fleamarketsystem.entity.Notification;
import com.example.fleamarketsystem.entity.User;
import com.example.fleamarketsystem.service.NotificationService;
import com.example.fleamarketsystem.service.UserService;

@Controller
@RequestMapping("/notifications")
public class NotificationController {

	@Autowired
	private NotificationService notificationService;

	@Autowired
	private UserService userService;

	// 通知一覧表示
	@GetMapping
	public String notificationList(
			@AuthenticationPrincipal UserDetails userDetails,
			Model model) {
		User user = userService.getUserByEmail(userDetails.getUsername())
				.orElseThrow(() -> new RuntimeException("User not found"));
		List<Notification> notifications = notificationService.getUserNotifications(user);
		model.addAttribute("notifications", notifications);
		return "notification_list";
	}

	/**
	 * 全通知を既読にする（パネルを開いたときに呼ぶ）
	 */
	@PostMapping("/mark-all-read")
	public ResponseEntity<Void> markAllRead(@AuthenticationPrincipal UserDetails userDetails) {
		User user = userService.getUserByEmail(userDetails.getUsername()).orElse(null);
		if (user != null) {
			notificationService.markAllAsRead(user);
		}
		return ResponseEntity.ok().build();
	}
}