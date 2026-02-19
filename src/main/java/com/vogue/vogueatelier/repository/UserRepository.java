package com.vogue.vogueatelier.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vogue.vogueatelier.model.User;

public interface UserRepository extends JpaRepository<User, Long> {

	Optional<User> findByEmail(String email);

}
