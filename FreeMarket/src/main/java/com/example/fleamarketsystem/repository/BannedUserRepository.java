package com.example.fleamarketsystem.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.fleamarketsystem.entity.BannedUser;
import com.example.fleamarketsystem.entity.User;

public interface BannedUserRepository extends JpaRepository<BannedUser, Long> {
	Optional<BannedUser> findByUser(User user);
}
