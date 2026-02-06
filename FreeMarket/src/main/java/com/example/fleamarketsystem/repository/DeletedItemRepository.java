package com.example.fleamarketsystem.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.fleamarketsystem.entity.DeletedItem;

@Repository
public interface DeletedItemRepository
		extends JpaRepository<DeletedItem, Long> {
}