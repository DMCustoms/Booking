package com.dmcustoms.app.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.dmcustoms.app.entity.User;

public interface UserRepository extends JpaRepository<User, Long> {
	
	public Optional<User> findUserByEmail(String email);

}
