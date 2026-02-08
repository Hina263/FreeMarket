package com.example.fleamarketsystem.controller;

import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.fleamarketsystem.entity.Chat;
import com.example.fleamarketsystem.entity.ChatRoom;
import com.example.fleamarketsystem.entity.User;
import com.example.fleamarketsystem.service.ChatService;
import com.example.fleamarketsystem.service.ItemService;
import com.example.fleamarketsystem.service.UserService;

@Controller
@RequestMapping("/chat")
public class ChatController {

	private final ChatService chatService;
	private final ItemService itemService;
	private final UserService userService;

	public ChatController(ChatService chatService, ItemService itemService, UserService userService) {
		this.chatService = chatService;
		this.itemService = itemService;
		this.userService = userService;
	}

	/**
	 * チャットルーム一覧
	 */
	@GetMapping("/list")
	public String showChatList(@AuthenticationPrincipal UserDetails userDetails, Model model) {
		if (userDetails == null) {
			return "redirect:/login";
		}

		User currentUser = userService.getUserByEmail(userDetails.getUsername())
				.orElseThrow(() -> new RuntimeException("ユーザーが見つかりません"));

		List<ChatRoom> chatRooms = chatService.getUserChatRooms(currentUser);

		Map<Long, Chat> lastMessageByRoom = new HashMap<>();
		Map<Long, Long> unreadCountByRoom = new HashMap<>();
		for (ChatRoom room : chatRooms) {
			chatService.getLastMessage(room.getId()).ifPresent(m -> lastMessageByRoom.put(room.getId(), m));
			unreadCountByRoom.put(room.getId(), chatService.getUnreadCount(room.getId(), currentUser));
		}

		model.addAttribute("chatRooms", chatRooms);
		model.addAttribute("currentUser", currentUser);
		model.addAttribute("lastMessageByRoom", lastMessageByRoom);
		model.addAttribute("unreadCountByRoom", unreadCountByRoom);

		return "chat_list";
	}

	/**
	 * チャットルーム作成または開く（商品詳細から）
	 */
	@GetMapping("/item/{itemId}")
	public String openChatFromItem(@PathVariable Long itemId,
			@AuthenticationPrincipal UserDetails userDetails,
			RedirectAttributes redirectAttributes) {
		if (userDetails == null) {
			return "redirect:/login";
		}

		User currentUser = userService.getUserByEmail(userDetails.getUsername())
				.orElseThrow(() -> new RuntimeException("ユーザーが見つかりません"));

		// チャットルームを取得または作成
		ChatRoom chatRoom = chatService.getOrCreateChatRoom(itemId, currentUser);

		return "redirect:/chat/room/" + chatRoom.getId();
	}

	/**
	 * チャット画面
	 */
	@GetMapping("/room/{chatRoomId}")
	public String showChatRoom(@PathVariable Long chatRoomId,
			@AuthenticationPrincipal UserDetails userDetails,
			Model model) {
		if (userDetails == null) {
			return "redirect:/login";
		}

		User currentUser = userService.getUserByEmail(userDetails.getUsername())
				.orElseThrow(() -> new RuntimeException("ユーザーが見つかりません"));

		ChatRoom chatRoom = chatService.getChatRoom(chatRoomId);

		// アクセス権限チェック
		if (!chatRoom.getBuyer().getId().equals(currentUser.getId()) &&
				!chatRoom.getSeller().getId().equals(currentUser.getId())) {
			return "redirect:/chat/list";
		}

		List<Chat> messages = chatService.getMessages(chatRoomId);

		// メッセージを既読にする
		chatService.markMessagesAsRead(chatRoomId, currentUser);

		model.addAttribute("chatRoom", chatRoom);
		model.addAttribute("messages", messages);
		model.addAttribute("currentUser", currentUser);

		return "chat_room";
	}

	/**
	 * メッセージ送信（AJAXの場合はJSON返却、通常の場合はリダイレクト）
	 */
	@PostMapping("/room/{chatRoomId}/send")
	public Object sendMessage(@PathVariable Long chatRoomId,
			@RequestParam("message") String message,
			@RequestHeader(value = "Accept", defaultValue = "") String accept,
			@AuthenticationPrincipal UserDetails userDetails,
			RedirectAttributes redirectAttributes) {
		if (userDetails == null) {
			return "redirect:/login";
		}

		if (message == null || message.trim().isEmpty()) {
			redirectAttributes.addFlashAttribute("errorMessage", "メッセージを入力してください");
			return "redirect:/chat/room/" + chatRoomId;
		}

		User currentUser = userService.getUserByEmail(userDetails.getUsername())
				.orElseThrow(() -> new RuntimeException("ユーザーが見つかりません"));

		Chat savedChat = chatService.sendMessage(chatRoomId, currentUser, message);

		if (accept.contains("application/json")) {
			Map<String, Object> body = new HashMap<>();
			body.put("id", savedChat.getId());
			body.put("message", savedChat.getMessage());
			body.put("senderName", savedChat.getSender().getName());
			body.put("createdAt", savedChat.getCreatedAt().format(DateTimeFormatter.ofPattern("MM/dd HH:mm")));
			body.put("isCurrentUser", true);
			return ResponseEntity.ok(body);
		}

		return "redirect:/chat/room/" + chatRoomId;
	}
}