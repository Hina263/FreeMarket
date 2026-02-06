package com.example.fleamarketsystem.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.fleamarketsystem.entity.Item;
import com.example.fleamarketsystem.entity.User;
import com.example.fleamarketsystem.service.ItemService;
import com.example.fleamarketsystem.service.UserService;
import com.stripe.Stripe;
import com.stripe.exception.StripeException;
import com.stripe.model.checkout.Session;
import com.stripe.param.checkout.SessionCreateParams;

@Controller
public class PurchaseController {

	@Value("${stripe.api.secretKey}")
	private String stripeSecretKey;

	private final ItemService itemService;
	private final UserService userService;

	public PurchaseController(ItemService itemService, UserService userService) {
		this.itemService = itemService;
		this.userService = userService;
	}

	@PostMapping("/purchase/{itemId}")
	public String createCheckoutSession(
			@PathVariable Long itemId,
			@AuthenticationPrincipal UserDetails userDetails) throws StripeException {

		if (userDetails == null) {
			return "redirect:/login";
		}

		Stripe.apiKey = stripeSecretKey;

		Item item = itemService.findById(itemId);

		SessionCreateParams params = SessionCreateParams.builder()
				.setMode(SessionCreateParams.Mode.PAYMENT)
				.setSuccessUrl("http://localhost:8080/purchase/success?itemId=" + itemId)
				.setCancelUrl("http://localhost:8080/items/" + itemId)
				.addLineItem(
						SessionCreateParams.LineItem.builder()
								.setQuantity(1L)
								.setPriceData(
										SessionCreateParams.LineItem.PriceData.builder()
												.setCurrency("jpy")
												.setUnitAmount(item.getPrice().longValue())
												.setProductData(
														SessionCreateParams.LineItem.PriceData.ProductData.builder()
																.setName(item.getName())
																.build())
												.build())
								.build())
				.build();

		Session session = Session.create(params);
		return "redirect:" + session.getUrl();
	}

	@GetMapping("/purchase/success")
	public String purchaseSuccess(
			@RequestParam Long itemId,
			@AuthenticationPrincipal UserDetails userDetails) {

		if (userDetails == null) {
			return "redirect:/login";
		}

		User buyer = userService.getUserByEmail(userDetails.getUsername())
				.orElseThrow(() -> new RuntimeException("ユーザーが見つかりません"));

		itemService.completePurchase(itemId, buyer.getId());

		return "redirect:/items/list";
	}
}