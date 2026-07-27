package com.dmcustoms.app.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.dmcustoms.app.entity.Booking;

public interface BookingRepository extends JpaRepository<Booking, Long> {
}
