package com.example.fleamarketsystem.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.fleamarketsystem.entity.Inquiry;
import com.example.fleamarketsystem.repository.InquiryRepository;

@Service
public class InquiryService {

	private final InquiryRepository inquiryRepository;

	public InquiryService(InquiryRepository inquiryRepository) {
		this.inquiryRepository = inquiryRepository;
	}

	public void save(Inquiry inquiry) {
		inquiryRepository.save(inquiry);
	}

	public List<Inquiry> findAllOrderByCreatedAtDesc() {
		return inquiryRepository.findAllByOrderByCreatedAtDesc();
	}
}