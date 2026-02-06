package com.example.fleamarketsystem.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.fleamarketsystem.entity.BannedUser;
import com.example.fleamarketsystem.entity.User;
import com.example.fleamarketsystem.repository.BannedUserRepository;
import com.example.fleamarketsystem.repository.UserRepository;

@Service
public class UserService {

	private final UserRepository userRepository;
	private final BannedUserRepository bannedRepository;
	private final PasswordEncoder passwordEncoder;

	public UserService(UserRepository userRepository,
			BannedUserRepository bannedRepository,
			PasswordEncoder passwordEncoder) {

		this.userRepository = userRepository;
		this.bannedRepository = bannedRepository;
		this.passwordEncoder = passwordEncoder;
	}

	// ====== ユーザー取得系 ======
	public List<User> getAllUsers() {
		return userRepository.findAll();
	}

	public Optional<User> getUserById(Long id) {
		return userRepository.findById(id);
	}

	public Optional<User> getUserByEmail(String email) {
		return userRepository.findByEmail(email);
	}

	// ====== 保存 ======
	@Transactional
	public User saveUser(User user, boolean encodePassword) {
		if (encodePassword) {
			user.setPassword(passwordEncoder.encode(user.getPassword()));
		}
		return userRepository.save(user);
	}

	// ====== 削除 ======
	@Transactional
	public void deleteUser(Long id) {
		userRepository.deleteById(id);
	}

	// ====== 有効・無効切り替え ======
	@Transactional
	public void toggleUserEnabled(Long userId) {
		User user = userRepository.findById(userId)
				.orElseThrow(() -> new IllegalArgumentException("User not found"));
		user.setEnabled(!user.isEnabled());
		userRepository.save(user);
	}

	// ===========================================================
	// ★★★ BAN / アンBAN ★★★
	// ===========================================================
	@Transactional
	public void banUser(Long userId) {
		User user = userRepository.findById(userId)
				.orElseThrow(() -> new IllegalArgumentException("User not found"));

		// 既にBANされていたら何もしない
		if (bannedRepository.findByUser(user).isPresent()) {
			return;
		}

		BannedUser banned = new BannedUser();
		banned.setUser(user);
		banned.setBannedAt(LocalDateTime.now());

		bannedRepository.save(banned);
	}

	@Transactional
	public void unbanUser(Long userId) {
		User user = userRepository.findById(userId)
				.orElseThrow(() -> new IllegalArgumentException("User not found"));

		bannedRepository.findByUser(user).ifPresent(bannedRepository::delete);
	}

	// ===========================================================
	// ★★★ アカウントロック（最大 72時間）★★★
	// ===========================================================
	@Transactional
	public void lockUser(Long userId, int minutes) {

		if (minutes < 1 || minutes > 72 * 60) {
			throw new IllegalArgumentException("ロック時間は1分〜4320分（72時間）で指定してください");
		}

		User user = userRepository.findById(userId)
				.orElseThrow(() -> new IllegalArgumentException("User not found"));

		LocalDateTime until = LocalDateTime.now().plusMinutes(minutes);
		user.setLockedUntil(until);

		userRepository.save(user);
	}

	// 解除
	@Transactional
	public void unlockUser(Long userId) {
		User user = userRepository.findById(userId)
				.orElseThrow(() -> new IllegalArgumentException("User not found"));

		user.setLockedUntil(null);
		userRepository.save(user);
	}

	public User findById(Long id) {
		return userRepository.findById(id).orElse(null);
	}

}