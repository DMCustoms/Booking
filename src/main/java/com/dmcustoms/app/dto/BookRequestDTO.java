package com.dmcustoms.app.dto;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.format.annotation.DateTimeFormat.ISO;

import com.dmcustoms.app.interfaces.DateRange;
import com.dmcustoms.app.validation.ValidBookingDates;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
@ValidBookingDates
public class BookRequestDTO implements DateRange {

	@NotNull(message = "Room number is required")
	private final Integer roomNumber;
	
	@NotNull(message = "Checkin date is required")
	@FutureOrPresent(message = "Checkin date could not be in past")
	@DateTimeFormat(iso = ISO.DATE)
	private final LocalDate checkInDate;
	
	@NotNull(message = "Checkout date is required")
	@Future(message = "Checkout date must be in future")
	@DateTimeFormat(iso = ISO.DATE)
	private final LocalDate checkOutDate;
	
	@NotNull(message = "Breakfast is required")
	private final Boolean breakfast;
	
	private final String comment;
	
	@NotBlank(message = "Surname is required")
	private final String surName;
	
	@NotBlank(message = "Name is required")
	private final String name;
	
	private final String lastName;
	
	@NotBlank(message = "Phone number is required")
	@Pattern(regexp = "^8-\\d{3}-\\d{3}-\\d{2}-\\d{2}$", message = "Incorrect number format, use 8-888-888-88-88")
	private final String phoneNumber;
	
}