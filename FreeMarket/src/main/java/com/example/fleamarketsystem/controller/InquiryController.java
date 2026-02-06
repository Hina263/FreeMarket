package com.example.fleamarketsystem.controller;

import java.time.LocalDateTime;
import java.util.Optional;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.fleamarketsystem.entity.Inquiry;
import com.example.fleamarketsystem.entity.User;
import com.example.fleamarketsystem.repository.BannedUserRepository;
import com.example.fleamarketsystem.repository.InquiryRepository;
import com.example.fleamarketsystem.repository.UserRepository;

@Controller
public class InquiryController {

	private final InquiryRepository inquiryRepository;
	private final UserRepository userRepository;
	private final BannedUserRepository bannedUserRepository;

	public InquiryController(InquiryRepository inquiryRepository,
			UserRepository userRepository,
			BannedUserRepository bannedUserRepository) {
		this.inquiryRepository = inquiryRepository;
		this.userRepository = userRepository;
		this.bannedUserRepository = bannedUserRepository;
	}

	@GetMapping("/inquiry")
	public String showForm() {
		return "inquiry";
	}

	@PostMapping("/inquiry")
	public String submitInquiry(@RequestParam String email,
			@RequestParam String title,
			@RequestParam String content,
			Model model) {

		try {
			// BANの場合
			if ("BAN".equalsIgnoreCase(title)) {
				Optional<User> userOpt = userRepository.findByEmail(email);
				if (userOpt.isEmpty() || bannedUserRepository.findByUser(userOpt.get()).isEmpty()) {
					model.addAttribute("error", "BANされていないアカウントです");
					return "inquiry";
				}
			}
			// LOCKEDの場合
			else if ("LOCKED".equalsIgnoreCase(title)) {
				Optional<User> userOpt = userRepository.findByEmail(email);
				if (userOpt.isEmpty() || userOpt.get().getLockedUntil() == null ||
						userOpt.get().getLockedUntil().isBefore(LocalDateTime.now())) {
					model.addAttribute("error", "アカウントはロックされていません");
					return "inquiry";
				}
			}

			// 問い合わせを作成して保存
			Inquiry inquiry = new Inquiry();
			inquiry.setEmail(email);
			inquiry.setTitle(title);
			inquiry.setContent(content);
			inquiry.setCreatedAt(LocalDateTime.now());

			inquiryRepository.save(inquiry);

			model.addAttribute("success", "お問い合わせを送信しました。管理者からの返信は、こちらのメールアドレス宛に行われますので、お待ちください。");

		} catch (Exception e) {
			model.addAttribute("error", "お問い合わせ送信中にエラーが発生しました: " + e.getMessage());
			e.printStackTrace();
		}

		return "inquiry";
	}
}