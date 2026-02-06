package com.example.fleamarketsystem.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.fleamarketsystem.entity.BannedUser;
import com.example.fleamarketsystem.entity.Inquiry;
import com.example.fleamarketsystem.entity.User;
import com.example.fleamarketsystem.repository.BannedUserRepository;
import com.example.fleamarketsystem.repository.InquiryRepository;
import com.example.fleamarketsystem.repository.UserRepository;

@Service
public class UserAdminService {

	private final UserRepository userRepository;
	private final BannedUserRepository bannedRepository;
	private final InquiryRepository inquiryRepository; // 追加

	public UserAdminService(UserRepository userRepository,
			BannedUserRepository bannedRepository,
			InquiryRepository inquiryRepository) { // コンストラクタに追加
		this.userRepository = userRepository;
		this.bannedRepository = bannedRepository;
		this.inquiryRepository = inquiryRepository;
	}

	// ====== ユーザー一覧 ======
	public List<User> getAllUsers() {
		return userRepository.findAll();
	}

	// ====== BANユーザー一覧 ======
	public List<BannedUser> getAllBannedUsers() {
		return bannedRepository.findAll();
	}

	// ====== お問い合わせ一覧 ======
	public List<Inquiry> getAllInquiries() {
		// 作成日時の降順で取得
		return inquiryRepository.findAllByOrderByCreatedAtDesc();
	}

	// ====== BAN ======
	@Transactional
	public void banUser(Long userId) {
		User user = userRepository.findById(userId)
				.orElseThrow(() -> new RuntimeException("ユーザーが見つかりません"));

		if (bannedRepository.findByUser(user).isPresent())
			return;

		BannedUser banned = new BannedUser();
		banned.setUser(user);
		banned.setBannedAt(LocalDateTime.now());
		bannedRepository.save(banned);
	}

	// ====== BAN解除 ======
	@Transactional
	public void unbanUser(Long userId) {
		User user = userRepository.findById(userId)
				.orElseThrow(() -> new RuntimeException("ユーザーが見つかりません"));

		bannedRepository.findByUser(user).ifPresent(bannedRepository::delete);
	}

	// ====== アカウントロック（minutes分） ======
	@Transactional
	public void lockUser(Long userId, int minutes) {
		if (minutes < 1 || minutes > 72 * 60) {
			throw new IllegalArgumentException("ロック時間は1分〜72時間以内で指定してください");
		}

		User user = userRepository.findById(userId)
				.orElseThrow(() -> new RuntimeException("ユーザーが見つかりません"));

		user.setLockedUntil(LocalDateTime.now().plusMinutes(minutes));
		userRepository.save(user);
	}

	// ====== アカウントロック解除 ======
	@Transactional
	public void unlockUser(Long userId) {
		User user = userRepository.findById(userId)
				.orElseThrow(() -> new RuntimeException("ユーザーが見つかりません"));

		user.setLockedUntil(null);
		userRepository.save(user);
	}
}