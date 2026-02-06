package com.example.fleamarketsystem.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.fleamarketsystem.entity.Purchase;

public interface PurchaseRepository extends JpaRepository<Purchase, Long> {
}