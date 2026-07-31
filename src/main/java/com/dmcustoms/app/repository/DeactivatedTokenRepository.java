package com.dmcustoms.app.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.dmcustoms.app.entity.DeactivatedToken;

public interface DeactivatedTokenRepository extends JpaRepository<DeactivatedToken, UUID> {
}
