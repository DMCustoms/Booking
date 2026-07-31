package com.dmcustoms.app.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.dmcustoms.app.dto.BookingDTO;
import com.dmcustoms.app.dto.ChangeBookingDateDTO;
import com.dmcustoms.app.entity.Booking;
import com.dmcustoms.app.service.BookingService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping(path = "/api/admin", produces = "application/json")
@RequiredArgsConstructor
public class AdminController {
	
	private final BookingService bookingService;
	
	@GetMapping("/bookings")
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<List<BookingDTO>> getBookings() {
		List<Booking> bookings = bookingService.getBookings();
		List<BookingDTO> bookingDTOs = bookings.stream().map(booking -> 
			new BookingDTO(booking.getId(), booking.getCheckIn(), booking.getCheckOut(), booking.getRoom().getNumber(), booking.getRoom().getCost(), 
					booking.getNumberOfDays(), booking.getBreakfast(), booking.getTimestamp(), booking.getComment(), 
					booking.getCustomer().getSurName(), booking.getCustomer().getName(), booking.getCustomer().getLastName(), booking.getCustomer().getPhoneNumber()))
				.toList();
		return ResponseEntity.status(HttpStatus.OK).body(bookingDTOs);
	}
	
	@PatchMapping("/change")
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<BookingDTO> changeBookingDate(@RequestBody @Valid ChangeBookingDateDTO changeBookingDateDTO) {
		Booking booking = bookingService.changeBookingDate(changeBookingDateDTO.getId(), changeBookingDateDTO.getCheckInDate(), changeBookingDateDTO.getCheckOutDate());
		return ResponseEntity.status(HttpStatus.OK).body(new BookingDTO(booking.getId(), booking.getCheckIn(), booking.getCheckOut(), booking.getRoom().getNumber(), booking.getRoom().getCost(), 
					booking.getNumberOfDays(), booking.getBreakfast(), booking.getTimestamp(), booking.getComment(), 
					booking.getCustomer().getSurName(), booking.getCustomer().getName(), booking.getCustomer().getLastName(), booking.getCustomer().getPhoneNumber()));
	}

}
