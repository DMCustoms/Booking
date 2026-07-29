package com.dmcustoms.app.validation;

import com.dmcustoms.app.interfaces.DateRange;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class BookingDatesValidator implements ConstraintValidator<ValidBookingDates, DateRange> {

	@Override
	public boolean isValid(DateRange value, ConstraintValidatorContext context) {
		if (value.getCheckInDate() == null || value.getCheckOutDate() == null)
			return true;
		return value.getCheckOutDate().isAfter(value.getCheckInDate());
	}

}
