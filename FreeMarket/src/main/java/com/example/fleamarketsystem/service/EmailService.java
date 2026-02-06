package com.example.fleamarketsystem.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

	@Autowired
	private JavaMailSender mailSender;

	/**
	 * 通知メール送信
	 */
	public void sendNotificationEmail(String to, String subject, String text) {
		try {
			SimpleMailMessage message = new SimpleMailMessage();
			message.setTo(to);
			message.setSubject(subject);
			message.setText(text);
			message.setFrom("noreply@fleamarket.com"); // 送信元アドレス

			mailSender.send(message);
		} catch (Exception e) {
			// メール送信失敗してもアプリは継続
			System.err.println("メール送信エラー: " + e.getMessage());
		}
	}
}