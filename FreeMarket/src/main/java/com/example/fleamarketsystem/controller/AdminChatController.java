package com.example.fleamarketsystem.controller;

import java.util.List;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import com.example.fleamarketsystem.entity.Chat;
import com.example.fleamarketsystem.entity.ChatRoom;
import com.example.fleamarketsystem.entity.User;
import com.example.fleamarketsystem.service.ChatService;
import com.example.fleamarketsystem.service.UserService;

@Controller
@RequestMapping("/admin")
public class AdminChatController {

	private final ChatService chatService;
	private final UserService userService;

	public AdminChatController(ChatService chatService, UserService userService) {
		this.chatService = chatService;
		this.userService = userService;
	}

	/**
	 * 管理者用：全チャット一覧
	 */
	@GetMapping("/chats")
	public String showAdminChatList(@AuthenticationPrincipal UserDetails userDetails, Model model) {
		if (userDetails == null) {
			return "redirect:/login";
		}

		User currentUser = userService.getUserByEmail(userDetails.getUsername())
				.orElseThrow(() -> new RuntimeException("ユーザーが見つかりません"));

		// 管理者チェック
		if (!"ADMIN".equals(currentUser.getRole()) && !"ROLE_ADMIN".equals(currentUser.getRole())) {
			return "redirect:/";
		}

		List<ChatRoom> allChatRooms = chatService.getAllChatRooms();

		model.addAttribute("chatRooms", allChatRooms);

		return "admin_chat_list";
	}

	/**
	 * 管理者用：チャット内容閲覧
	 */
	@GetMapping("/chats/{chatRoomId}")
	public String showAdminChatRoom(@PathVariable Long chatRoomId,
			@AuthenticationPrincipal UserDetails userDetails,
			Model model) {
		if (userDetails == null) {
			return "redirect:/login";
		}

		User currentUser = userService.getUserByEmail(userDetails.getUsername())
				.orElseThrow(() -> new RuntimeException("ユーザーが見つかりません"));

		// 管理者チェック
		if (!"ADMIN".equals(currentUser.getRole()) && !"ROLE_ADMIN".equals(currentUser.getRole())) {
			return "redirect:/";
		}

		ChatRoom chatRoom = chatService.getChatRoom(chatRoomId);
		List<Chat> messages = chatService.getMessages(chatRoomId);

		model.addAttribute("chatRoom", chatRoom);
		model.addAttribute("messages", messages);
		model.addAttribute("isAdmin", true);

		return "admin_chat_room";
	}
}