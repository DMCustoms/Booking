package com.dmcustoms.app.dto;

import java.time.Instant;
import java.time.LocalDate;

public record BookingDTO(Long id, LocalDate checkInDate, LocalDate checkOutDate, Integer number, Double cost, Integer numberOfDays, Boolean breakfast, Instant timestamp,
		String comment, String surName, String name, String lastName, String phoneNumber) {
}
