package com.example.fleamarketsystem.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.example.fleamarketsystem.entity.AppOrder;
import com.example.fleamarketsystem.entity.User;

public interface AppOrderRepository extends JpaRepository<AppOrder, Long> {
	List<AppOrder> findAllByOrderByCreatedAtDesc(Pageable pageable);

	Optional<AppOrder> findByPaymentIntentId(String paymentIntentId);

	List<AppOrder> findByBuyer(User buyer);

	List<AppOrder> findByItem_Seller(User seller);

	long countByCreatedAtBetween(
			LocalDate startDate,
			LocalDate endDate);

	long countByStatusAndCreatedAtBetween(
			String status,
			LocalDate startDate,
			LocalDate endDate);
}