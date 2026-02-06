package com.example.fleamarketsystem.controller;

import jakarta.servlet.http.HttpServletRequest;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.fleamarketsystem.entity.User;
import com.example.fleamarketsystem.service.UserService;

@Controller
public class RegisterController {

	private static final Logger logger = LoggerFactory.getLogger(RegisterController.class);

	@Autowired
	private UserService userService;

	@Autowired
	private PasswordEncoder passwordEncoder;

	@Autowired
	private HttpServletRequest request;

	@GetMapping("/register")
	public String showRegisterForm(Model model) {
		model.addAttribute("user", new User());
		return "register";
	}

	@PostMapping("/register")
	public String registerUser(@ModelAttribute User user, RedirectAttributes redirectAttributes) throws Exception {

		// メール重複チェック
		if (userService.getUserByEmail(user.getEmail()).isPresent()) {
			redirectAttributes.addFlashAttribute("error", "このメールアドレスは既に登録されています");
			return "redirect:/register";
		}

		// 生パスワードを保持
		String rawPassword = user.getPassword();

		// ロール付与
		user.setRole("USER");

		// ハッシュ化して保存（encodePassword = true）
		userService.saveUser(user, true);

		// DB から確認用に再取得してログ出力
		userService.getUserByEmail(user.getEmail()).ifPresent(u -> {
			logger.info("DBから取得: Email={}, PasswordHash={}", u.getEmail(), u.getPassword());
			boolean matches = passwordEncoder.matches(rawPassword, u.getPassword());
			logger.info("パスワード照合結果: {}", matches);
		});

		// 自動ログイン
		request.login(user.getEmail(), rawPassword);

		// 登録完了メッセージ
		redirectAttributes.addFlashAttribute("registerSuccessMessage",
				"登録完了！詳しくはマイページをご覧ください！");

		return "redirect:/items/list";
	}
}