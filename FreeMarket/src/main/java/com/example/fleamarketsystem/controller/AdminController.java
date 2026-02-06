package com.example.fleamarketsystem.controller;

import java.io.PrintWriter;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

import jakarta.servlet.http.HttpServletResponse;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.fleamarketsystem.entity.BannedUser;
import com.example.fleamarketsystem.entity.Inquiry;
import com.example.fleamarketsystem.entity.Item;
import com.example.fleamarketsystem.entity.User;
import com.example.fleamarketsystem.repository.InquiryRepository;
import com.example.fleamarketsystem.repository.UserRepository;
import com.example.fleamarketsystem.service.AdminItemService;
import com.example.fleamarketsystem.service.AppOrderService;
import com.example.fleamarketsystem.service.ItemService;
import com.example.fleamarketsystem.service.UserAdminService;

@Controller
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

	private static final Logger logger = LoggerFactory.getLogger(AdminController.class);

	private final ItemService itemService;
	private final AdminItemService adminItemService;
	private final AppOrderService appOrderService;
	private final UserAdminService userAdminService;
	private final UserRepository userRepository;
	private final InquiryRepository inquiryRepository;

	public AdminController(
			ItemService itemService,
			AdminItemService adminItemService,
			AppOrderService appOrderService,
			UserAdminService userAdminService,
			UserRepository userRepository,
			InquiryRepository inquiryRepository) {

		this.itemService = itemService;
		this.adminItemService = adminItemService;
		this.appOrderService = appOrderService;
		this.userAdminService = userAdminService;
		this.userRepository = userRepository;
		this.inquiryRepository = inquiryRepository;
	}

	// ====== ダッシュボード ======
	@GetMapping("/dashboard")
	public String dashboard(Model model) {
		model.addAttribute("recentItems", itemService.getRecentItems());
		model.addAttribute("recentOrders",
				appOrderService.getRecentOrders(5));
		return "admin_dashboard";
	}

	// ====== 商品管理 ======
	@GetMapping("/items")
	public String adminItems(Model model, Authentication auth) {
		logger.info("【ADMIN ACCESS】 商品管理 管理者={}", auth.getName());

		List<Item> items = itemService.getAllItems();
		model.addAttribute("items", items);

		return "admin_items";
	}

	// ====== 商品削除 ======
	@PostMapping("/items/{id}/delete")
	public String deleteItem(
			@PathVariable Long id,
			@RequestParam String reason,
			Authentication auth,
			RedirectAttributes redirectAttributes) {

		User admin = userRepository.findByEmail(auth.getName())
				.orElseThrow(() -> new RuntimeException("管理者ユーザーが見つかりません"));

		adminItemService.deleteItemByAdmin(id, admin, reason);

		redirectAttributes.addFlashAttribute(
				"successMessage", "商品を削除しました");

		return "redirect:/admin/items";
	}

	// ====== ユーザー管理 ======
	@GetMapping("/users")
	public String manageUsers(Model model) {

		List<User> allUsers = userAdminService.getAllUsers();
		List<BannedUser> bannedUsers = userAdminService.getAllBannedUsers();

		List<User> activeUsers = allUsers.stream()
				.filter(u -> bannedUsers.stream()
						.noneMatch(b -> b.getUser().getId().equals(u.getId())))
				.collect(Collectors.toList());

		model.addAttribute("users", activeUsers);
		return "admin_users";
	}

	// ====== アカウントロック ======
	@PostMapping("/users/{id}/lock")
	public String lockUser(
			@PathVariable Long id,
			@RequestParam int minutes,
			RedirectAttributes redirectAttributes) {

		userAdminService.lockUser(id, minutes);
		redirectAttributes.addFlashAttribute(
				"successMessage", "アカウントをロックしました");

		return "redirect:/admin/users";
	}

	@PostMapping("/users/{id}/unlock")
	public String unlockUser(
			@PathVariable Long id,
			RedirectAttributes redirectAttributes) {

		userAdminService.unlockUser(id);
		redirectAttributes.addFlashAttribute(
				"successMessage", "アカウントロックを解除しました");

		return "redirect:/admin/users";
	}

	// ====== BANユーザー ======
	@GetMapping("/users/banned")
	public String bannedUsers(Model model) {
		model.addAttribute(
				"bannedUsers",
				userAdminService.getAllBannedUsers());
		return "admin-banusers";
	}

	@PostMapping("/users/{id}/ban")
	public String banUser(@PathVariable Long id) {
		userAdminService.banUser(id);
		return "redirect:/admin/users";
	}

	@PostMapping("/users/{id}/unban")
	public String unbanUser(@PathVariable Long id) {
		userAdminService.unbanUser(id);
		return "redirect:/admin/users/banned";
	}

	// ====== お問い合わせ一覧（表示のみ） ======
	@GetMapping("/inquiries")
	public String showInquiries(Model model) {

		List<Inquiry> inquiries = inquiryRepository.findAllByOrderByCreatedAtDesc();
		model.addAttribute("inquiries", inquiries);

		return "admin-inquirylist";
	}

	// ====== 統計 ======
	@GetMapping("/statistics")
	public String showStatistics(
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,

			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,

			Model model) {

		if (startDate == null) {
			startDate = LocalDate.now().minusMonths(1);
		}
		if (endDate == null) {
			endDate = LocalDate.now();
		}

		model.addAttribute("startDate", startDate);
		model.addAttribute("endDate", endDate);
		model.addAttribute(
				"totalSales",
				appOrderService.getTotalSales(startDate, endDate));
		model.addAttribute(
				"orderCountByStatus",
				appOrderService.getOrderCountByStatus(startDate, endDate));

		return "admin_statistics";
	}

	// ====== 統計CSVエクスポート ======
	@GetMapping("/statistics/csv")
	public void exportStatisticsCsv(
			@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,

			@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,

			HttpServletResponse response) {

		try {
			response.setContentType("text/csv; charset=UTF-8");
			response.setHeader(
					"Content-Disposition",
					"attachment; filename=statistics_"
							+ startDate + "_to_" + endDate + ".csv");

			PrintWriter writer = response.getWriter();

			writer.println("項目,値");

			BigDecimal totalSales = appOrderService.getTotalSales(startDate, endDate);
			long orderCount = appOrderService.getOrderCount(startDate, endDate);
			long completedCount = appOrderService.getCompletedOrderCount(startDate, endDate);
			long canceledCount = appOrderService.getCanceledOrderCount(startDate, endDate);
			long shippingWaitingCount = appOrderService.getShippingWaitingCount(startDate, endDate);

			writer.println("総売上," + totalSales);
			writer.println("注文数," + orderCount);
			writer.println("購入完了," + completedCount);
			writer.println("キャンセル," + canceledCount);
			writer.println("発送待ち," + shippingWaitingCount);

			writer.flush();
			writer.close();

		} catch (Exception e) {
			throw new RuntimeException(
					"CSVエクスポートに失敗しました", e);
		}
	}
}