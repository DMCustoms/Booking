package com.dmcustoms.app.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.dmcustoms.app.dto.BookRequestDTO;
import com.dmcustoms.app.dto.BookResponseDTO;
import com.dmcustoms.app.dto.RoomsRequestDTO;
import com.dmcustoms.app.dto.RoomsResponseDTO;
import com.dmcustoms.app.entity.Booking;
import com.dmcustoms.app.entity.Room;
import com.dmcustoms.app.service.BookingService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping(path = "/api/customer", produces = "application/json")
@RequiredArgsConstructor
public class CustomerController {
	
	private final BookingService bookingService;

	@GetMapping("/search")
	public ResponseEntity<List<RoomsResponseDTO>> searchRooms(@Valid RoomsRequestDTO roomsRequestDTO) {
		List<Room> availableRooms = bookingService.searchRooms(roomsRequestDTO.getGuestCount(), roomsRequestDTO.getCheckInDate(), roomsRequestDTO.getCheckOutDate());
		List<RoomsResponseDTO> roomsToResponse = availableRooms.stream().map(room -> new RoomsResponseDTO(room.getNumber(), 
				room.getCapacity(), room.getCost(), room.getRoomType().toString(), room.getNumberOfRooms(), room.getDescription())).toList();
		return ResponseEntity.status(HttpStatus.OK).body(roomsToResponse);
	}
	
	@PostMapping("/book")
	public ResponseEntity<BookResponseDTO> bookRoom(@Valid @RequestBody BookRequestDTO bookRequestDTO) {
		Booking book = bookingService.bookRoom(bookRequestDTO.getRoomNumber(), bookRequestDTO.getCheckInDate(), bookRequestDTO.getCheckOutDate(), bookRequestDTO.getBreakfast(), 
				bookRequestDTO.getComment(), bookRequestDTO.getSurName(), bookRequestDTO.getName(), bookRequestDTO.getLastName(), bookRequestDTO.getPhoneNumber());
		BookResponseDTO bookToResponse = new BookResponseDTO(book.getRoom().getNumber(), book.getCheckIn(), book.getCheckOut(), 
				book.getNumberOfDays(), book.getBreakfast(), book.getComment());
		return ResponseEntity.status(HttpStatus.OK).body(bookToResponse);
	}
	
}
