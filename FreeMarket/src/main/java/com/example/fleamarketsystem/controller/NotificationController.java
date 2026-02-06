package com.example.fleamarketsystem.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.example.fleamarketsystem.entity.Notification;
import com.example.fleamarketsystem.entity.User;
import com.example.fleamarketsystem.service.NotificationService;

@Controller
@RequestMapping("/notifications")
public class NotificationController {

	@Autowired
	private NotificationService notificationService;

	// 通知一覧表示
	@GetMapping
	public String notificationList(
			@AuthenticationPrincipal User user,
			Model model) {
		List<Notification> notifications = notificationService.getUserNotifications(user);

		model.addAttribute("notifications", notifications);
		return "notification_list";
	}
}