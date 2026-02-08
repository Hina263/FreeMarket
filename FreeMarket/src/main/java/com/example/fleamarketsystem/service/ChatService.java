package com.example.fleamarketsystem.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.fleamarketsystem.entity.Chat;
import com.example.fleamarketsystem.entity.ChatRoom;
import com.example.fleamarketsystem.entity.Item;
import com.example.fleamarketsystem.entity.User;
import com.example.fleamarketsystem.repository.ChatRepository;
import com.example.fleamarketsystem.repository.ChatRoomRepository;
import com.example.fleamarketsystem.repository.ItemRepository;

@Service
public class ChatService {

	private final ChatRepository chatRepository;
	private final ChatRoomRepository chatRoomRepository;
	private final ItemRepository itemRepository;
	private final NotificationService notificationService;

	public ChatService(ChatRepository chatRepository, ChatRoomRepository chatRoomRepository,
			ItemRepository itemRepository, NotificationService notificationService) {
		this.chatRepository = chatRepository;
		this.chatRoomRepository = chatRoomRepository;
		this.itemRepository = itemRepository;
		this.notificationService = notificationService;
	}

	/**
	 * チャットルームを取得または作成
	 */
	@Transactional
	public ChatRoom getOrCreateChatRoom(Long itemId, User buyer) {
		Item item = itemRepository.findById(itemId)
				.orElseThrow(() -> new IllegalArgumentException("商品が見つかりません"));

		// 既存のチャットルームを検索
		Optional<ChatRoom> existingRoom = chatRoomRepository.findByItemAndBuyer(item, buyer);

		if (existingRoom.isPresent()) {
			return existingRoom.get();
		}

		// 新規チャットルーム作成
		ChatRoom chatRoom = new ChatRoom();
		chatRoom.setItem(item);
		chatRoom.setBuyer(buyer);
		chatRoom.setSeller(item.getSeller());

		return chatRoomRepository.save(chatRoom);
	}

	/**
	 * メッセージ送信
	 */
	@Transactional
	public Chat sendMessage(Long chatRoomId, User sender, String message) {
		ChatRoom chatRoom = chatRoomRepository.findById(chatRoomId)
				.orElseThrow(() -> new IllegalArgumentException("チャットルームが見つかりません"));

		// メッセージ作成
		Chat chat = new Chat();
		chat.setChatRoom(chatRoom);
		chat.setSender(sender);
		chat.setMessage(message);
		chat.setRead(false);

		Chat savedChat = chatRepository.save(chat);

		// チャットルームの更新日時を更新
		chatRoom.updateTimestamp();
		chatRoomRepository.save(chatRoom);

		// 相手ユーザーに通知（アプリ内＋メール）
		User receiver = sender.getId().equals(chatRoom.getBuyer().getId())
				? chatRoom.getSeller()
				: chatRoom.getBuyer();

		String notificationMessage = String.format(
				"商品「%s」に関する新しいメッセージが届きました。\n送信者: %s\nメッセージ: %s",
				chatRoom.getItem().getName(),
				sender.getName(),
				message);

		notificationService.createNotification(receiver, "CHAT", notificationMessage, chatRoom.getItem());

		return savedChat;
	}

	/**
	 * チャットルーム内のメッセージ取得
	 */
	public List<Chat> getMessages(Long chatRoomId) {
		ChatRoom chatRoom = chatRoomRepository.findById(chatRoomId)
				.orElseThrow(() -> new IllegalArgumentException("チャットルームが見つかりません"));

		return chatRepository.findByChatRoomOrderByCreatedAtAsc(chatRoom);
	}

	/**
	 * ユーザーのチャットルーム一覧取得
	 */
	public List<ChatRoom> getUserChatRooms(User user) {
		return chatRoomRepository.findByUserOrderByUpdatedAtDesc(user);
	}

	/**
	 * チャットルーム取得
	 */
	public ChatRoom getChatRoom(Long chatRoomId) {
		return chatRoomRepository.findById(chatRoomId)
				.orElseThrow(() -> new IllegalArgumentException("チャットルームが見つかりません"));
	}

	/**
	 * メッセージを既読にする
	 */
	@Transactional
	public void markMessagesAsRead(Long chatRoomId, User user) {
		ChatRoom chatRoom = chatRoomRepository.findById(chatRoomId)
				.orElseThrow(() -> new IllegalArgumentException("チャットルームが見つかりません"));

		List<Chat> messages = chatRepository.findByChatRoomOrderByCreatedAtAsc(chatRoom);

		for (Chat message : messages) {
			// 自分が送信したメッセージ以外を既読にする
			if (!message.getSender().getId().equals(user.getId()) && !message.isRead()) {
				message.setRead(true);
				chatRepository.save(message);
			}
		}
	}

	/**
	 * 未読メッセージ数取得
	 */
	public long getUnreadCount(Long chatRoomId, User user) {
		ChatRoom chatRoom = chatRoomRepository.findById(chatRoomId)
				.orElseThrow(() -> new IllegalArgumentException("チャットルームが見つかりません"));

		return chatRepository.countUnreadMessages(chatRoom, user);
	}

	/**
	 * チャットルームの最新メッセージ取得
	 */
	public Optional<Chat> getLastMessage(Long chatRoomId) {
		ChatRoom chatRoom = chatRoomRepository.findById(chatRoomId).orElse(null);
		if (chatRoom == null) {
			return Optional.empty();
		}
		return Optional.ofNullable(chatRepository.findFirstByChatRoomOrderByCreatedAtDesc(chatRoom));
	}

	/**
	 * 管理者用：全チャットルーム取得
	 */
	public List<ChatRoom> getAllChatRooms() {
		return chatRoomRepository.findAllByOrderByUpdatedAtDesc();
	}
}