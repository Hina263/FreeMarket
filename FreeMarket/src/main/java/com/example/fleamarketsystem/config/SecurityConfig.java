package com.example.fleamarketsystem.config;

import java.time.LocalDateTime;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import com.example.fleamarketsystem.entity.User;
import com.example.fleamarketsystem.repository.BannedUserRepository;
import com.example.fleamarketsystem.repository.UserRepository;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

	private final UserRepository userRepository;
	private final BannedUserRepository bannedRepository;
	private final PasswordEncoder passwordEncoder;

	public SecurityConfig(UserRepository userRepository, BannedUserRepository bannedRepository) {
		this.userRepository = userRepository;
		this.bannedRepository = bannedRepository;
		this.passwordEncoder = new BCryptPasswordEncoder();
	}

	@Bean
	public PasswordEncoder passwordEncoder() {
		return passwordEncoder;
	}

	@Bean
	public UserDetailsService userDetailsService() {
		return email -> userRepository.findByEmail(email)
				.map(user -> {
					if (bannedRepository.findByUser(user).isPresent()) {
						throw new BadCredentialsException("BANNED");
					}
					if (user.getLockedUntil() != null && user.getLockedUntil().isAfter(LocalDateTime.now())) {
						throw new BadCredentialsException("LOCKED");
					}
					String role = user.getRole();
					if (!role.startsWith("ROLE_"))
						role = "ROLE_" + role;

					return org.springframework.security.core.userdetails.User
							.withUsername(user.getEmail())
							.password(user.getPassword())
							.authorities(role)
							.disabled(!user.isEnabled())
							.build();
				})
				.orElseThrow(() -> new UsernameNotFoundException("User not found"));
	}

	@Bean
	public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
		http
				.csrf(csrf -> csrf.ignoringRequestMatchers("/h2-console/**"))
				.authorizeHttpRequests(auth -> auth
						.requestMatchers("/login", "/register/**", "/css/**", "/js/**", "/images/**", "/inquiry")
						.permitAll()
						.requestMatchers("/admin/**").hasRole("ADMIN")
						.anyRequest().authenticated())
				.formLogin(form -> form
						.loginPage("/login")
						.successHandler((request, response, authentication) -> {
							String email = authentication.getName();
							User user = userRepository.findByEmail(email).orElseThrow();
							if ("ROLE_ADMIN".equals(user.getRole())) {
								response.sendRedirect("/admin/dashboard");
							} else {
								response.sendRedirect("/items/list");
							}
						})
						.failureHandler((request, response, exception) -> {

							String errorFlag = "INVALID";
							long remainMinutes = 0;

							String email = request.getParameter("username");

							if (email != null) {
								var userOpt = userRepository.findByEmail(email);

								if (userOpt.isPresent()) {
									User user = userOpt.get();

									// BANチェック
									if (bannedRepository.findByUser(user).isPresent()) {
										errorFlag = "BANNED";
									}
									// ロックチェック
									else if (user.getLockedUntil() != null
											&& user.getLockedUntil().isAfter(LocalDateTime.now())) {

										errorFlag = "LOCKED";

										remainMinutes = java.time.Duration
												.between(LocalDateTime.now(), user.getLockedUntil())
												.toMinutes();
									}
								}
							}

							// URLに渡す（LOCKEDのときだけ remain を付ける）
							if ("LOCKED".equals(errorFlag)) {
								response.sendRedirect("/login?error=LOCKED&remain=" + remainMinutes);
							} else {
								response.sendRedirect("/login?error=" + errorFlag);
							}
						})

						.permitAll())
				.logout(logout -> logout
						.logoutUrl("/logout")
						.logoutSuccessUrl("/login?logout")
						.permitAll());

		return http.build();
	}
}