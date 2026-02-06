package com.example.fleamarketsystem;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class PasswordHashGenerator {
	public static void main(String[] args) {
		BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
		String raw = "Hinato0426";
		String hashed = encoder.encode(raw);

		System.out.println("生成されたハッシュ: " + hashed);
		System.out.println("一致チェック: " + encoder.matches(raw, hashed));
	}
}