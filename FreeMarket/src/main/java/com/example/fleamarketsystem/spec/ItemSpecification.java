package com.example.fleamarketsystem.spec;

import java.math.BigDecimal;

import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Path;

import org.springframework.data.jpa.domain.Specification;

import com.example.fleamarketsystem.entity.Item;

public class ItemSpecification {

	public static Specification<Item> keyword(String kw) {
		return (root, query, cb) -> {
			if (kw == null || kw.isBlank())
				return null;
			String like = "%" + kw.trim().toLowerCase() + "%";
			Expression<String> name = cb.lower(root.get("name"));
			Expression<String> desc = cb.lower(root.get("description"));
			Expression<String> brand = cb.lower(root.get("brand"));
			return cb.or(cb.like(name, like), cb.like(desc, like), cb.like(brand, like));
		};
	}

	public static Specification<Item> category(String category) {
		return (root, query, cb) -> {
			if (category == null || category.isBlank())
				return null;
			return cb.equal(root.get("category").get("name"), category);
		};
	}

	public static Specification<Item> priceBetween(BigDecimal min, BigDecimal max) {
		return (root, query, cb) -> {
			if (min == null && max == null)
				return null;
			Path<BigDecimal> price = root.get("price");
			if (min != null && max != null) {
				return cb.between(price, min, max);
			} else if (min != null) {
				return cb.greaterThanOrEqualTo(price, min);
			} else {
				return cb.lessThanOrEqualTo(price, max);
			}
		};
	}

	public static Specification<Item> condition(String condition) {
		return (root, query, cb) -> {
			if (condition == null || condition.isBlank())
				return null;
			return cb.equal(root.get("condition"), condition);
		};
	}

	public static Specification<Item> brand(String brand) {
		return (root, query, cb) -> {
			if (brand == null || brand.isBlank())
				return null;
			return cb.like(cb.lower(root.get("brand")), "%" + brand.toLowerCase().trim() + "%");
		};
	}

	public static Specification<Item> color(String color) {
		return (root, query, cb) -> {
			if (color == null || color.isBlank())
				return null;
			return cb.like(cb.lower(root.get("color")), "%" + color.toLowerCase().trim() + "%");
		};
	}
}