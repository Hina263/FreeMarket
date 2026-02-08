package com.example.fleamarketsystem.controller;

import java.util.List;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import com.example.fleamarketsystem.entity.Item;
import com.example.fleamarketsystem.entity.User;
import com.example.fleamarketsystem.service.ItemService;
import com.example.fleamarketsystem.service.UserService;

@Controller
@RequestMapping("/users")
public class UserProfileController {

	private final UserService userService;
	private final ItemService itemService;

	public UserProfileController(UserService userService, ItemService itemService) {
		this.userService = userService;
		this.itemService = itemService;
	}

	@GetMapping("/{id}")
	public String showUserProfile(
			@PathVariable Long id,
			@AuthenticationPrincipal UserDetails userDetails,
			Model model) {

		User profileUser = userService.getUserById(id)
				.orElseThrow(() -> new RuntimeException("ユーザーが見つかりません"));

		User currentUser = null;
		if (userDetails != null) {
			currentUser = userService.getUserByEmail(userDetails.getUsername()).orElse(null);
		}

		// 出品中の商品（最大6件）
		List<Item> sellingItems = itemService.getItemsBySeller(profileUser).stream()
				.filter(i -> "出品中".equals(i.getStatus()))
				.limit(6)
				.toList();

		model.addAttribute("profileUser", profileUser);
		model.addAttribute("currentUser", currentUser);
		model.addAttribute("sellingItems", sellingItems);

		return "user_profile";
	}
}
