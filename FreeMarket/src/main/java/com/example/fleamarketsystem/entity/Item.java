package com.example.fleamarketsystem.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

@Entity
@Table(name = "items")
public class Item {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false)
	private String name;

	@Column(nullable = false)
	private BigDecimal price;

	// 出品状況タグ
	@Column(nullable = false)
	private String status; // 出品中, 売却済み など

	// 商品の状態（String型に変更）
	@Column(nullable = false)
	private String condition;

	@ManyToOne
	@JoinColumn(name = "user_id", nullable = false)
	private User seller;

	@ManyToOne
	@JoinColumn(name = "buyer_id")
	private User buyer;

	// 購入者指定（この人だけが購入可能）
	@ManyToOne
	@JoinColumn(name = "designated_buyer_id")
	private User designatedBuyer;

	private LocalDateTime purchasedAt;

	@Column(nullable = false, updatable = false)
	private LocalDateTime createdAt;

	@Column(nullable = false)
	private boolean deleted = false;

	@Column(nullable = false, columnDefinition = "TEXT")
	private String description;

	@Column(name = "image_url")
	private String imageUrl;

	// 複数画像対応
	@OneToMany(mappedBy = "item", cascade = CascadeType.ALL, orphanRemoval = true)
	private List<ItemImage> images = new ArrayList<>();

	@PrePersist
	public void onCreate() {
		this.createdAt = LocalDateTime.now();
	}

	// 商品状態 enum
	public static enum Condition {
		NEW("新品"), LIKE_NEW("ほぼ新品"), USED("中古"), BAD("傷あり"), 新品("新品"), ほぼ新品("ほぼ新品"), 中古("中古"), 傷あり("傷あり");

		private final String displayName;

		Condition(String displayName) {
			this.displayName = displayName;
		}

		public String getDisplayName() {
			return displayName;
		}
	}

	// getter / setter
	public Long getId() {
		return id;
	}

	public String getName() {
		return name;
	}

	public BigDecimal getPrice() {
		return price;
	}

	public String getStatus() {
		return status;
	}

	public String getCondition() {
		return condition;
	}

	public User getSeller() {
		return seller;
	}

	public User getBuyer() {
		return buyer;
	}

	public LocalDateTime getPurchasedAt() {
		return purchasedAt;
	}

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}

	public boolean isDeleted() {
		return deleted;
	}

	public String getDescription() {
		return description;
	}

	public String getImageUrl() {
		return imageUrl;
	}

	public List<ItemImage> getImages() {
		return images;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public void setName(String name) {
		this.name = name;
	}

	public void setPrice(BigDecimal price) {
		this.price = price;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public void setCondition(String condition) {
		this.condition = condition;
	}

	public void setSeller(User seller) {
		this.seller = seller;
	}

	public void setBuyer(User buyer) {
		this.buyer = buyer;
	}

	public User getDesignatedBuyer() {
		return designatedBuyer;
	}

	public void setDesignatedBuyer(User designatedBuyer) {
		this.designatedBuyer = designatedBuyer;
	}

	public void setPurchasedAt(LocalDateTime purchasedAt) {
		this.purchasedAt = purchasedAt;
	}

	public void setCreatedAt(LocalDateTime createdAt) {
		this.createdAt = createdAt;
	}

	public void setDeleted(boolean deleted) {
		this.deleted = deleted;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public void setImageUrl(String imageUrl) {
		this.imageUrl = imageUrl;
	}

	public void setImages(List<ItemImage> images) {
		this.images = images;
	}
}