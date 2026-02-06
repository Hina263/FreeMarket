package com.example.fleamarketsystem.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.fleamarketsystem.entity.Favorite;
import com.example.fleamarketsystem.entity.Item;
import com.example.fleamarketsystem.entity.User;
import com.example.fleamarketsystem.repository.FavoriteRepository;
import com.example.fleamarketsystem.repository.ItemRepository;

@Service
public class FavoriteService {

	private final FavoriteRepository favoriteRepository;
	private final ItemRepository itemRepository;

	public FavoriteService(FavoriteRepository favoriteRepository, ItemRepository itemRepository) {
		this.favoriteRepository = favoriteRepository;
		this.itemRepository = itemRepository;
	}

	// お気に入り追加
	@Transactional
	public void addFavorite(User user, Long itemId) {
		Item item = itemRepository.findById(itemId)
				.orElseThrow(() -> new RuntimeException("商品が見つかりません"));

		// 既にお気に入りに追加済みかチェック
		if (favoriteRepository.existsByUserAndItem(user, item)) {
			return; // 既に追加済みなら何もしない
		}

		Favorite favorite = new Favorite();
		favorite.setUser(user);
		favorite.setItem(item);
		favoriteRepository.save(favorite);
	}

	// お気に入り削除
	@Transactional
	public void removeFavorite(User user, Long itemId) {
		Item item = itemRepository.findById(itemId)
				.orElseThrow(() -> new RuntimeException("商品が見つかりません"));

		favoriteRepository.findByUserAndItem(user, item)
				.ifPresent(favoriteRepository::delete);
	}

	// お気に入りトグル（追加/削除を切り替え）
	@Transactional
	public boolean toggleFavorite(User user, Long itemId) {
		Item item = itemRepository.findById(itemId)
				.orElseThrow(() -> new RuntimeException("商品が見つかりません"));

		if (favoriteRepository.existsByUserAndItem(user, item)) {
			// 既にお気に入りなら削除
			favoriteRepository.findByUserAndItem(user, item)
					.ifPresent(favoriteRepository::delete);
			return false; // お気に入り解除
		} else {
			// お気に入りに追加
			Favorite favorite = new Favorite();
			favorite.setUser(user);
			favorite.setItem(item);
			favoriteRepository.save(favorite);
			return true; // お気に入り追加
		}
	}

	// ユーザーのお気に入り商品一覧を取得
	public List<Item> getFavoriteItemsByUser(User user) {
		return favoriteRepository.findByUserOrderByCreatedAtDesc(user)
				.stream()
				.map(Favorite::getItem)
				.collect(Collectors.toList());
	}

	// 特定の商品がお気に入りかどうか確認
	public boolean isFavorite(User user, Long itemId) {
		Item item = itemRepository.findById(itemId).orElse(null);
		if (item == null) {
			return false;
		}
		return favoriteRepository.existsByUserAndItem(user, item);
	}

	// ユーザーのお気に入り商品IDリストを取得
	public List<Long> getFavoriteItemIds(User user) {
		return favoriteRepository.findItemIdsByUser(user);
	}

	public List<User> getUsersWhoFavoritedItem(Long itemId) {
		Item item = itemRepository.findById(itemId)
				.orElseThrow(() -> new RuntimeException("商品が見つかりません"));

		return favoriteRepository.findByItem(item)
				.stream()
				.map(Favorite::getUser)
				.collect(Collectors.toList());
	}
}