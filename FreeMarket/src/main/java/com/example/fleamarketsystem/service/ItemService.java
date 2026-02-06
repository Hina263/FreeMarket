package com.example.fleamarketsystem.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.example.fleamarketsystem.entity.ChatRoom;
import com.example.fleamarketsystem.entity.Item;
import com.example.fleamarketsystem.entity.ItemImage;
import com.example.fleamarketsystem.entity.User;
import com.example.fleamarketsystem.repository.ChatRoomRepository;
import com.example.fleamarketsystem.repository.ItemImageRepository;
import com.example.fleamarketsystem.repository.ItemRepository;
import com.example.fleamarketsystem.repository.UserRepository;

@Service
public class ItemService {

	private final ItemRepository itemRepository;
	private final UserRepository userRepository;
	private final ItemImageRepository itemImageRepository;
	private final ChatRoomRepository chatRoomRepository;
	private final NotificationService notificationService;

	public ItemService(ItemRepository itemRepository, UserRepository userRepository,
			ItemImageRepository itemImageRepository, ChatRoomRepository chatRoomRepository,
			NotificationService notificationService) {
		this.itemRepository = itemRepository;
		this.userRepository = userRepository;
		this.itemImageRepository = itemImageRepository;
		this.chatRoomRepository = chatRoomRepository;
		this.notificationService = notificationService;
	}

	// 一覧（ユーザー用）
	public Page<Item> getVisibleItems(PageRequest pageRequest) {
		return itemRepository.findVisibleItems(pageRequest);
	}

	// 一覧（管理者用）
	public Page<Item> getAllItemsForAdmin(PageRequest pageRequest) {
		return itemRepository.findAllItemsForAdmin(pageRequest);
	}

	// 全商品取得（管理者ダッシュボード用）
	public List<Item> getAllItems() {
		return itemRepository.findAll();
	}

	// 最新商品取得（管理者ダッシュボード用）
	public List<Item> getRecentItems() {
		return itemRepository.findTop10ByOrderByCreatedAtDesc();
	}

	// 出品者による商品一覧取得
	public List<Item> getItemsBySeller(User seller) {
		return itemRepository.findBySeller(seller);
	}

	// 商品取得（論理削除除外）
	public Optional<Item> getItemById(Long id) {
		return itemRepository.findById(id)
				.filter(item -> !item.isDeleted());
	}

	// 商品保存（複数画像対応）
	@Transactional
	public void saveItem(Item item, MultipartFile[] imageFiles) throws IOException {
		// まず商品を保存（IDを生成するため）
		Item savedItem = itemRepository.save(item);

		// 画像ファイルがある場合
		if (imageFiles != null && imageFiles.length > 0) {
			int displayOrder = 0;

			for (MultipartFile imageFile : imageFiles) {
				if (imageFile != null && !imageFile.isEmpty()) {
					// ファイル保存
					String originalFilename = imageFile.getOriginalFilename();
					String fileName = System.currentTimeMillis() + "_" + displayOrder + "_" + originalFilename;

					Path uploadDir = Paths.get("src/main/resources/static/uploads");
					if (!Files.exists(uploadDir)) {
						Files.createDirectories(uploadDir);
					}

					Path filePath = uploadDir.resolve(fileName);
					Files.copy(imageFile.getInputStream(), filePath);

					// ItemImage エンティティを作成
					ItemImage itemImage = new ItemImage();
					itemImage.setItem(savedItem);
					itemImage.setImageUrl("/uploads/" + fileName);
					itemImage.setDisplayOrder(displayOrder);

					itemImageRepository.save(itemImage);

					// 最初の画像をメイン画像として item.imageUrl にも保存
					if (displayOrder == 0) {
						savedItem.setImageUrl("/uploads/" + fileName);
						itemRepository.save(savedItem);
					}

					displayOrder++;
				}
			}
		}
	}

	// 商品保存（単一画像・互換性用）
	@Transactional
	public void saveItem(Item item, MultipartFile imageFile) throws IOException {
		if (imageFile != null && !imageFile.isEmpty()) {
			saveItem(item, new MultipartFile[] { imageFile });
		} else {
			itemRepository.save(item);
		}
	}

	// 論理削除
	@Transactional
	public void deleteItem(Long itemId) {
		Item item = findById(itemId);
		item.setDeleted(true);
		itemRepository.save(item);
	}

	// IDで取得（内部用）
	public Item findById(Long itemId) {
		return itemRepository.findById(itemId)
				.orElseThrow(() -> new RuntimeException("商品が見つかりません id=" + itemId));
	}

	// 購入処理
	@Transactional
	public void completePurchase(Long itemId, Long buyerId) {
		Item item = findById(itemId);

		User buyer = userRepository.findById(buyerId)
				.orElseThrow(() -> new RuntimeException("購入者が見つかりません id=" + buyerId));

		if (item.getBuyer() != null) {
			throw new RuntimeException("すでに購入済みの商品です");
		}

		item.setBuyer(buyer);
		item.setPurchasedAt(LocalDateTime.now());
		item.setStatus("売却済み");

		itemRepository.save(item);
		String message = String.format(
				"商品「%s」が購入されました！\n購入者: %s",
				item.getName(),
				buyer.getName());
		notificationService.createNotification(item.getSeller(), "PURCHASE", message, item);
	}

	// 商品を売却済みにマーク（AppOrderService連携用）
	@Transactional
	public void markItemAsSold(Long itemId) {
		Item item = findById(itemId);
		item.setStatus("売却済み");
		itemRepository.save(item);

	}

	/**
	 * 商品を更新
	 */
	@Transactional
	public Item updateItem(Item item) {
		return itemRepository.save(item);
	}

	/**
	 * この商品についてチャットしたことがあるユーザーのリストを取得
	 */
	public List<User> getChatUsersForItem(Long itemId) {
		Item item = itemRepository.findById(itemId)
				.orElseThrow(() -> new IllegalArgumentException("商品が見つかりません"));

		// この商品に関連するチャットルームを取得
		List<ChatRoom> chatRooms = chatRoomRepository.findByItemOrderByUpdatedAtDesc(item);

		// チャットルームから購入希望者（buyer）のリストを抽出
		return chatRooms.stream()
				.map(ChatRoom::getBuyer)
				.distinct()
				.collect(Collectors.toList());
	}

	/**
	 * キーワード検索（商品名のみ - カタカナ・ひらがな対応）
	 */
	public Page<Item> searchByKeyword(String keyword, PageRequest pageRequest) {
		if (keyword == null || keyword.trim().isEmpty()) {
			return getVisibleItems(pageRequest);
		}

		String cleanKeyword = keyword.trim();
		// カタカナ・ひらがな変換
		String alternativeKeyword = convertKanaForSearch(cleanKeyword);

		return itemRepository.searchByKeyword(cleanKeyword, alternativeKeyword, pageRequest);
	}

	/**
	 * 条件付き検索（キーワード + フィルター - カタカナ・ひらがな対応）
	 */
	public Page<Item> searchWithFilters(String keyword, String condition,
			Integer minPrice, Integer maxPrice,
			PageRequest pageRequest) {
		// 空文字列をnullに変換
		String cleanKeyword = (keyword != null && !keyword.trim().isEmpty()) ? keyword.trim() : null;
		String cleanCondition = (condition != null && !condition.trim().isEmpty()) ? condition : null;

		// カタカナ・ひらがな変換
		String alternativeKeyword = cleanKeyword != null ? convertKanaForSearch(cleanKeyword) : null;

		return itemRepository.searchWithFilters(
				cleanKeyword,
				alternativeKeyword,
				cleanCondition,
				minPrice,
				maxPrice,
				pageRequest);
	}

	/**
	 * 購入した商品一覧を取得
	 */
	public List<Item> getPurchasedItemsByBuyer(User buyer) {
		return itemRepository.findAll().stream()
				.filter(item -> item.getBuyer() != null && item.getBuyer().getId().equals(buyer.getId()))
				.filter(item -> !item.isDeleted())
				.sorted((a, b) -> b.getPurchasedAt().compareTo(a.getPurchasedAt()))
				.collect(Collectors.toList());
	}

	/**
	 * 販売した商品一覧を取得（売却済みのみ）
	 */
	public List<Item> getSoldItemsBySeller(User seller) {
		return itemRepository.findBySeller(seller).stream()
				.filter(item -> item.getBuyer() != null)
				.filter(item -> !item.isDeleted())
				.sorted((a, b) -> b.getPurchasedAt().compareTo(a.getPurchasedAt()))
				.collect(Collectors.toList());
	}

	/**
	 * カタカナ・ひらがな変換（検索用）
	 * カタカナで検索 → ひらがなに変換
	 * ひらがなで検索 → カタカナに変換
	 */
	private String convertKanaForSearch(String str) {
		if (str == null) {
			return null;
		}

		StringBuilder sb = new StringBuilder();
		for (char c : str.toCharArray()) {
			if (c >= 0x30A1 && c <= 0x30F6) {
				// カタカナ → ひらがな
				sb.append((char) (c - 0x60));
			} else if (c >= 0x3041 && c <= 0x3096) {
				// ひらがな → カタカナ
				sb.append((char) (c + 0x60));
			} else {
				sb.append(c);
			}
		}
		return sb.toString();
	}
}