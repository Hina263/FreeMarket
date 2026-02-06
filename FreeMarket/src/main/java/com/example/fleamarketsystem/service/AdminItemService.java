package com.example.fleamarketsystem.service;

import java.util.List;

import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.fleamarketsystem.entity.Item;
import com.example.fleamarketsystem.entity.User;
import com.example.fleamarketsystem.repository.ItemRepository;

@Service
public class AdminItemService {

	private final ItemRepository itemRepository;
	private final DeletedItemService deletedItemService;

	public AdminItemService(ItemRepository itemRepository,
			DeletedItemService deletedItemService) {
		this.itemRepository = itemRepository;
		this.deletedItemService = deletedItemService;
	}

	/**
	 * 管理者用 商品一覧
	 * 1ページ15件（5×3）
	 */
	public List<Item> getItems(int page) {

		if (page < 0) {
			page = 0;
		}

		return itemRepository.findAllByOrderByCreatedAtDesc(
				PageRequest.of(page, 15));
	}

	/**
	 * 商品ID指定取得（管理者用）
	 */
	public Item getItem(Long id) {
		return itemRepository.findById(id)
				.orElseThrow(() -> new RuntimeException("商品が見つかりません"));
	}

	/**
	 * 管理者による商品削除
	 */
	@Transactional
	public void deleteItemByAdmin(Long itemId, User adminUser, String reason) {

		Item item = getItem(itemId);

		// DeletedItem に退避してから削除
		deletedItemService.deleteItem(item, adminUser, reason);
	}
}