package com.example.fleamarketsystem.controller;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.fleamarketsystem.entity.Item;
import com.example.fleamarketsystem.entity.User;
import com.example.fleamarketsystem.service.FavoriteService;
import com.example.fleamarketsystem.service.ItemService;
import com.example.fleamarketsystem.service.NotificationService;
import com.example.fleamarketsystem.service.UserService;

@Controller
@RequestMapping("/items")
public class ItemController {

	@Autowired
	private ItemService itemService;

	@Autowired
	private UserService userService;

	@Autowired
	private FavoriteService favoriteService;

	@Autowired
	private NotificationService notificationService;

	// ========== 新規出品 ==========

	@GetMapping("/new")
	public String showItemForm(Model model, @AuthenticationPrincipal UserDetails userDetails) {
		if (userDetails == null) {
			return "redirect:/login";
		}

		User currentUser = userService.getUserByEmail(userDetails.getUsername())
				.orElseThrow(() -> new RuntimeException("ユーザーが見つかりません"));

		if (!currentUser.isEnabled()) {
			throw new RuntimeException("BANされたユーザーは出品できません");
		}

		if (currentUser.getLockedUntil() != null &&
				currentUser.getLockedUntil().isAfter(LocalDateTime.now())) {
			throw new RuntimeException("アカウントがロック中のため出品できません");
		}

		model.addAttribute("item", new Item());
		return "item_form";
	}

	@PostMapping("/save")
	public String saveItem(
			@ModelAttribute Item item,
			@RequestParam(value = "imageFiles", required = false) MultipartFile[] imageFiles,
			@AuthenticationPrincipal UserDetails userDetails,
			RedirectAttributes redirectAttributes) throws IOException {

		if (userDetails == null) {
			return "redirect:/login";
		}

		User seller = userService.getUserByEmail(userDetails.getUsername())
				.orElseThrow(() -> new RuntimeException("ユーザーが見つかりません"));

		if (!seller.isEnabled()) {
			redirectAttributes.addFlashAttribute("errorMessage", "BANされたユーザーは出品できません");
			return "redirect:/items/list";
		}

		if (seller.getLockedUntil() != null &&
				seller.getLockedUntil().isAfter(LocalDateTime.now())) {
			redirectAttributes.addFlashAttribute("errorMessage", "アカウントがロック中のため出品できません");
			return "redirect:/items/list";
		}

		item.setSeller(seller);

		if (item.getStatus() == null || item.getStatus().isEmpty()) {
			item.setStatus("出品中");
		}

		itemService.saveItem(item, imageFiles);

		redirectAttributes.addFlashAttribute("successMessage", "商品を出品しました");
		return "redirect:/items/list";
	}

	// ========== 商品一覧（検索機能付き） ==========

	@GetMapping("/list")
	public String showItemList(
			Model model,
			@RequestParam(value = "page", defaultValue = "0") int page,
			@RequestParam(value = "keyword", required = false) String keyword,
			@RequestParam(value = "condition", required = false) String condition,
			@RequestParam(value = "minPrice", required = false) Integer minPrice,
			@RequestParam(value = "maxPrice", required = false) Integer maxPrice,
			@AuthenticationPrincipal UserDetails userDetails) {

		int pageSize = 10;
		PageRequest pageRequest = PageRequest.of(page, pageSize);

		Page<Item> itemPage;

		// 検索条件がある場合
		if ((keyword != null && !keyword.trim().isEmpty()) ||
				(condition != null && !condition.trim().isEmpty()) ||
				minPrice != null || maxPrice != null) {
			itemPage = itemService.searchWithFilters(keyword, condition, minPrice, maxPrice, pageRequest);
		} else {
			itemPage = itemService.getVisibleItems(pageRequest);
		}

		List<Long> favoriteItemIds = null;
		if (userDetails != null) {
			User loginUser = userService.getUserByEmail(userDetails.getUsername()).orElse(null);
			if (loginUser != null) {
				favoriteItemIds = favoriteService.getFavoriteItemIds(loginUser);
				model.addAttribute("notifications", notificationService.getUnreadNotifications(loginUser));
				model.addAttribute("unreadNotificationCount", notificationService.getUnreadCount(loginUser));
			}
		}
		if (!model.containsAttribute("notifications")) {
			model.addAttribute("notifications", Collections.emptyList());
			model.addAttribute("unreadNotificationCount", 0L);
		}

		model.addAttribute("items", itemPage);
		model.addAttribute("favoriteItemIds", favoriteItemIds);
		model.addAttribute("keyword", keyword);
		model.addAttribute("condition", condition);
		model.addAttribute("minPrice", minPrice);
		model.addAttribute("maxPrice", maxPrice);

		return "item_list";
	}

	// ========== 商品詳細 ==========

	@GetMapping("/{id}")
	public String showItemDetail(
			@PathVariable Long id,
			@AuthenticationPrincipal UserDetails userDetails,
			Model model) {

		Item item = itemService.getItemById(id)
				.orElseThrow(() -> new RuntimeException("商品が見つかりません"));

		User seller = item.getSeller();

		boolean sellerBanned = !seller.isEnabled();
		boolean sellerLocked = seller.getLockedUntil() != null
				&& seller.getLockedUntil().isAfter(LocalDateTime.now());

		boolean isSeller = false;
		boolean isAdmin = false;
		boolean isFavorited = false;
		User currentUser = null;

		if (userDetails != null) {
			User loginUser = userService.getUserByEmail(userDetails.getUsername())
					.orElse(null);
			if (loginUser != null) {
				currentUser = loginUser;
				isSeller = seller.getId().equals(loginUser.getId());
				isAdmin = "ADMIN".equals(loginUser.getRole()) || "ROLE_ADMIN".equals(loginUser.getRole());
				isFavorited = favoriteService.isFavorite(loginUser, id);
			}
		}

		model.addAttribute("item", item);
		model.addAttribute("currentUser", currentUser);
		model.addAttribute("sellerBanned", sellerBanned);
		model.addAttribute("sellerLocked", sellerLocked);
		model.addAttribute("isSeller", isSeller);
		model.addAttribute("isAdmin", isAdmin);
		model.addAttribute("isFavorited", isFavorited);

		return "item_detail";
	}

	// ========== 商品削除 ==========

	@PostMapping("/{id}/delete")
	public String deleteItem(
			@PathVariable Long id,
			@AuthenticationPrincipal UserDetails userDetails,
			RedirectAttributes redirectAttributes) {

		if (userDetails == null) {
			return "redirect:/login";
		}

		Item item = itemService.getItemById(id)
				.orElseThrow(() -> new RuntimeException("商品が見つかりません"));

		User currentUser = userService.getUserByEmail(userDetails.getUsername())
				.orElseThrow(() -> new RuntimeException("ユーザーが見つかりません"));

		boolean isOwner = item.getSeller().getId().equals(currentUser.getId());
		boolean isAdmin = "ADMIN".equals(currentUser.getRole()) || "ROLE_ADMIN".equals(currentUser.getRole());

		if (!isOwner && !isAdmin) {
			redirectAttributes.addFlashAttribute("errorMessage", "この商品は削除できません。");
			return "redirect:/items/list";
		}

		itemService.deleteItem(id);
		redirectAttributes.addFlashAttribute("successMessage", "商品を削除しました。");

		return "redirect:/items/list";
	}

	// ========== 商品一覧（管理者用） ==========

	@GetMapping("/admin/list")
	public String showAdminItemList(
			Model model,
			@RequestParam(value = "page", defaultValue = "0") int page) {

		int pageSize = 10;
		PageRequest pageRequest = PageRequest.of(page, pageSize);

		Page<Item> itemPage = itemService.getAllItemsForAdmin(pageRequest);

		model.addAttribute("items", itemPage);

		return "admin_item_list";
	}

	// ========== お気に入り機能 ==========

	@PostMapping("/favorites/toggle/{itemId}")
	@ResponseBody
	public ResponseEntity<Map<String, Object>> toggleFavorite(
			@PathVariable Long itemId,
			@AuthenticationPrincipal UserDetails userDetails) {

		Map<String, Object> response = new HashMap<>();

		if (userDetails == null) {
			response.put("success", false);
			response.put("message", "ログインが必要です");
			return ResponseEntity.ok(response);
		}

		User user = userService.getUserByEmail(userDetails.getUsername())
				.orElseThrow(() -> new RuntimeException("ユーザーが見つかりません"));

		boolean isFavorited = favoriteService.toggleFavorite(user, itemId);

		response.put("success", true);
		response.put("isFavorited", isFavorited);
		return ResponseEntity.ok(response);
	}

	// ========== 商品編集機能 ==========

	@GetMapping("/{id}/edit")
	public String showEditForm(@PathVariable Long id,
			@AuthenticationPrincipal UserDetails userDetails,
			Model model) {
		if (userDetails == null) {
			return "redirect:/login";
		}

		User currentUser = userService.getUserByEmail(userDetails.getUsername())
				.orElseThrow(() -> new RuntimeException("ユーザーが見つかりません"));

		Item item = itemService.getItemById(id)
				.orElseThrow(() -> new RuntimeException("商品が見つかりません"));

		// 出品者本人かチェック
		if (!item.getSeller().getId().equals(currentUser.getId())) {
			return "redirect:/items/list";
		}

		model.addAttribute("item", item);
		return "item_edit";
	}

	@PostMapping("/{id}/edit")
	public String editItem(@PathVariable Long id,
			@ModelAttribute Item updatedItem,
			@AuthenticationPrincipal UserDetails userDetails,
			RedirectAttributes redirectAttributes) {
		if (userDetails == null) {
			return "redirect:/login";
		}

		User currentUser = userService.getUserByEmail(userDetails.getUsername())
				.orElseThrow(() -> new RuntimeException("ユーザーが見つかりません"));

		Item existingItem = itemService.getItemById(id)
				.orElseThrow(() -> new RuntimeException("商品が見つかりません"));

		// 出品者本人かチェック
		if (!existingItem.getSeller().getId().equals(currentUser.getId())) {
			return "redirect:/items/list";
		}

		// 値上げチェック
		if (updatedItem.getPrice().compareTo(existingItem.getPrice()) > 0) {
			redirectAttributes.addFlashAttribute("errorMessage", "値上げはできません");
			return "redirect:/items/" + id + "/edit";
		}

		// 価格変更チェック（値下げの場合）
		boolean priceDropped = updatedItem.getPrice().compareTo(existingItem.getPrice()) < 0;

		// 更新
		existingItem.setName(updatedItem.getName());
		existingItem.setPrice(updatedItem.getPrice());
		existingItem.setCondition(updatedItem.getCondition());
		existingItem.setDescription(updatedItem.getDescription());
		existingItem.setStatus(updatedItem.getStatus());

		itemService.updateItem(existingItem);

		// 価格が下がった & 購入者未決定 の場合、お気に入りユーザーに通知
		if (priceDropped && existingItem.getBuyer() == null) {
			List<User> favoriteUsers = favoriteService.getUsersWhoFavoritedItem(id);
			String message = String.format(
					"お気に入りの商品「%s」の価格が下がりました！\n新価格: %s円",
					existingItem.getName(),
					updatedItem.getPrice());

			for (User user : favoriteUsers) {
				notificationService.createNotification(user, "PRICE_DROP", message, existingItem);
			}
		}

		redirectAttributes.addFlashAttribute("successMessage", "商品を更新しました");
		return "redirect:/items/" + id;
	}

	// ========== 購入者指定機能 ==========

	@GetMapping("/{id}/designate-buyer")
	public String showDesignateBuyerForm(@PathVariable Long id,
			@AuthenticationPrincipal UserDetails userDetails,
			Model model) {
		if (userDetails == null) {
			return "redirect:/login";
		}

		User currentUser = userService.getUserByEmail(userDetails.getUsername())
				.orElseThrow(() -> new RuntimeException("ユーザーが見つかりません"));

		Item item = itemService.getItemById(id)
				.orElseThrow(() -> new RuntimeException("商品が見つかりません"));

		// 出品者本人かチェック
		if (!item.getSeller().getId().equals(currentUser.getId())) {
			return "redirect:/items/list";
		}

		// この商品についてチャットしたことがあるユーザーのリストを取得
		List<User> chatUsers = itemService.getChatUsersForItem(id);

		model.addAttribute("item", item);
		model.addAttribute("chatUsers", chatUsers);

		return "designate_buyer";
	}

	@PostMapping("/{id}/designate-buyer")
	public String designateBuyer(@PathVariable Long id,
			@RequestParam("buyerId") Long buyerId,
			@AuthenticationPrincipal UserDetails userDetails,
			RedirectAttributes redirectAttributes) {
		if (userDetails == null) {
			return "redirect:/login";
		}

		User currentUser = userService.getUserByEmail(userDetails.getUsername())
				.orElseThrow(() -> new RuntimeException("ユーザーが見つかりません"));

		Item item = itemService.getItemById(id)
				.orElseThrow(() -> new RuntimeException("商品が見つかりません"));

		// 出品者本人かチェック
		if (!item.getSeller().getId().equals(currentUser.getId())) {
			return "redirect:/items/list";
		}

		User buyer = userService.getUserById(buyerId)
				.orElseThrow(() -> new RuntimeException("ユーザーが見つかりません"));

		// 購入者を指定
		item.setDesignatedBuyer(buyer);
		itemService.updateItem(item);

		redirectAttributes.addFlashAttribute("successMessage", buyer.getName() + " さんを購入者に指定しました");
		return "redirect:/items/" + id + "/designate-buyer";
	}

	@PostMapping("/{id}/remove-designation")
	public String removeDesignation(@PathVariable Long id,
			@AuthenticationPrincipal UserDetails userDetails,
			RedirectAttributes redirectAttributes) {
		if (userDetails == null) {
			return "redirect:/login";
		}

		User currentUser = userService.getUserByEmail(userDetails.getUsername())
				.orElseThrow(() -> new RuntimeException("ユーザーが見つかりません"));

		Item item = itemService.getItemById(id)
				.orElseThrow(() -> new RuntimeException("商品が見つかりません"));

		// 出品者本人かチェック
		if (!item.getSeller().getId().equals(currentUser.getId())) {
			return "redirect:/items/list";
		}

		// 購入者指定を解除
		item.setDesignatedBuyer(null);
		itemService.updateItem(item);

		redirectAttributes.addFlashAttribute("successMessage", "購入者指定を解除しました");
		return "redirect:/items/" + id + "/designate-buyer";
	}
}