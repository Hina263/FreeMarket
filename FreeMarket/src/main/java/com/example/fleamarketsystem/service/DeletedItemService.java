package com.example.fleamarketsystem.service;

import java.time.LocalDateTime;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.fleamarketsystem.entity.DeletedItem;
import com.example.fleamarketsystem.entity.Item;
import com.example.fleamarketsystem.entity.User;
import com.example.fleamarketsystem.repository.DeletedItemRepository;
import com.example.fleamarketsystem.repository.ItemRepository;

@Service
public class DeletedItemService {

	private final ItemRepository itemRepository;
	private final DeletedItemRepository deletedItemRepository;

	public DeletedItemService(ItemRepository itemRepository,
			DeletedItemRepository deletedItemRepository) {
		this.itemRepository = itemRepository;
		this.deletedItemRepository = deletedItemRepository;
	}

	/**
	 * 管理者がアイテムを削除したときの処理
	 *
	 * @param item 削除対象の Item
	 * @param deletedBy 削除したユーザー（管理者）
	 * @param reason 削除理由
	 */
	@Transactional
	public void deleteItem(Item item, User deletedBy, String reason) {
		// DeletedItem にコピー
		DeletedItem deletedItem = new DeletedItem();
		deletedItem.setName(item.getName());
		deletedItem.setDescription(item.getDescription());
		deletedItem.setPrice(item.getPrice());
		deletedItem.setCreatedAt(item.getCreatedAt());
		deletedItem.setSeller(item.getSeller());

		// 削除情報をセット
		deletedItem.setDeletedAt(LocalDateTime.now());
		deletedItem.setDeletedBy(deletedBy);
		deletedItem.setReason(reason);

		// 保存
		deletedItemRepository.save(deletedItem);

		// 元の Item を削除
		itemRepository.delete(item);
	}
}