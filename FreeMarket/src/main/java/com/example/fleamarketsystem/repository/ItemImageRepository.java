package com.example.fleamarketsystem.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.fleamarketsystem.entity.Item;
import com.example.fleamarketsystem.entity.ItemImage;

@Repository
public interface ItemImageRepository extends JpaRepository<ItemImage, Long> {

	// 商品IDで画像一覧を取得（表示順でソート）
	List<ItemImage> findByItemOrderByDisplayOrderAsc(Item item);

	// 商品IDで画像一覧を取得
	List<ItemImage> findByItem(Item item);

	// 商品の画像を全削除
	void deleteByItem(Item item);
}