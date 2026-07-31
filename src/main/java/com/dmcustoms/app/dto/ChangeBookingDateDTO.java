package com.dmcustoms.app.dto;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.format.annotation.DateTimeFormat.ISO;

import com.dmcustoms.app.interfaces.DateRange;
import com.dmcustoms.app.validation.ValidBookingDates;import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
@ValidBookingDates
public class ChangeBookingDateDTO implements DateRange {
	
	@NotNull(message = "Book id is required")
	private final Long id;

	@NotNull(message = "Checkin date is required")
	@FutureOrPresent(message = "Checkin date could not be in past")
	@DateTimeFormat(iso = ISO.DATE)
	private final LocalDate checkInDate;
	
	@NotNull(message = "Checkout date is required")
	@Future(message = "Checkout date must be in future")
	@DateTimeFormat(iso = ISO.DATE)
	private final LocalDate checkOutDate;
	
}
