package com.example.fleamarketsystem.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.fleamarketsystem.entity.Inquiry;

public interface InquiryRepository extends JpaRepository<Inquiry, Long> {
	List<Inquiry> findAllByOrderByCreatedAtDesc();
}