package com.example.fleamarketsystem.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import com.example.fleamarketsystem.entity.Item;
import com.example.fleamarketsystem.entity.User;

public interface ItemRepository
		extends JpaRepository<Item, Long>, JpaSpecificationExecutor<Item> {

	// 出品者ごとの商品
	Page<Item> findBySeller(User seller, Pageable pageable);

	// ===== ユーザー用（表示可能な商品）=====
	@Query("""
			    SELECT i FROM Item i
			    WHERE i.deleted = false
			      AND i.seller.enabled = true
			      AND i.seller.id NOT IN (
			          SELECT b.user.id FROM BannedUser b
			      )
			    ORDER BY i.createdAt DESC
			""")
	Page<Item> findVisibleItems(Pageable pageable);

	// ===== 管理者用（全件）=====
	@Query("""
			    SELECT i FROM Item i
			    ORDER BY i.createdAt DESC
			""")
	Page<Item> findAllItemsForAdmin(Pageable pageable);

	// ===== AdminItemServiceで使用：作成日時降順でページング =====
	@Query("""
			    SELECT i FROM Item i
			    ORDER BY i.createdAt DESC
			""")
	List<Item> findAllByOrderByCreatedAtDesc(Pageable pageable);

	// ===== 最新商品10件取得（管理者ダッシュボード用）=====
	@Query("""
			    SELECT i FROM Item i
			    ORDER BY i.createdAt DESC
			""")
	List<Item> findTop10ByOrderByCreatedAtDesc();

	// ===== 出品者による商品一覧（全件）=====
	List<Item> findBySeller(User seller);

	// ===== 出品者の削除されていない商品のみ取得 =====
	@Query("""
			    SELECT i FROM Item i
			    WHERE i.seller = :seller
			      AND i.deleted = false
			    ORDER BY i.createdAt DESC
			""")
	List<Item> findBySellerAndNotDeleted(User seller);

	// ===== ステータスで検索 =====
	List<Item> findByStatus(String status);

	// ===== 出品者とステータスで検索 =====
	List<Item> findBySellerAndStatus(User seller, String status);

	// ===== 検索機能（商品名のみ - カタカナ・ひらがな対応） =====
	@Query("""
			SELECT i FROM Item i
			WHERE i.deleted = false
			  AND i.seller.enabled = true
			  AND i.seller.id NOT IN (
			      SELECT b.user.id FROM BannedUser b
			  )
			  AND (LOWER(CAST(i.name AS string)) LIKE LOWER(CONCAT('%', CAST(:keyword AS string), '%'))
			    OR LOWER(CAST(i.name AS string)) LIKE LOWER(CONCAT('%', CAST(:keywordAlt AS string), '%')))
			ORDER BY i.createdAt DESC
			""")
	Page<Item> searchByKeyword(String keyword, String keywordAlt, Pageable pageable);

	// ===== 条件付き検索（商品名 + 状態 + 価格範囲 - カタカナ・ひらがな対応） =====
	@Query("""
			SELECT i FROM Item i
			WHERE i.deleted = false
			  AND i.seller.enabled = true
			  AND i.seller.id NOT IN (
			      SELECT b.user.id FROM BannedUser b
			  )
			  AND (:keyword IS NULL
			    OR LOWER(CAST(i.name AS string)) LIKE LOWER(CONCAT('%', CAST(:keyword AS string), '%'))
			    OR LOWER(CAST(i.name AS string)) LIKE LOWER(CONCAT('%', CAST(:keywordAlt AS string), '%')))
			  AND (:condition IS NULL OR i.condition = :condition)
			  AND (:minPrice IS NULL OR i.price >= :minPrice)
			  AND (:maxPrice IS NULL OR i.price <= :maxPrice)
			ORDER BY i.createdAt DESC
			""")
	Page<Item> searchWithFilters(String keyword, String keywordAlt, String condition,
			Integer minPrice, Integer maxPrice,
			Pageable pageable);
}