package com.example.fleamarketsystem.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import com.example.fleamarketsystem.entity.User;
import com.example.fleamarketsystem.service.NotificationService;
import com.example.fleamarketsystem.service.UserService;

@Controller
public class NotificationTestController {

	@Autowired
	private NotificationService notificationService;

	@Autowired
	private UserService userService;

	@GetMapping("/test/notification")
	@ResponseBody
	public String testNotification() {

		// ★ ログインユーザー or 固定ユーザー取得
		User user = userService.findById(7L); // ← 自分のユーザーIDに変える

		notificationService.createNotification(
				user,
				"TEST",
				"テスト通知です（メールが届けば成功）",
				null);

		return "通知送信処理を実行しました";
	}
}