package com.dmcustoms.app.service;

import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

import org.springframework.stereotype.Service;

import com.dmcustoms.app.entity.Booking;
import com.dmcustoms.app.entity.Customer;
import com.dmcustoms.app.entity.Room;
import com.dmcustoms.app.exception.RoomAlreadyBookedException;
import com.dmcustoms.app.repository.BookingRepository;
import com.dmcustoms.app.repository.CustomerRepository;
import com.dmcustoms.app.repository.RoomRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class BookingService {

	private final RoomRepository roomRepository;
	private final CustomerRepository customerRepository;
	private final BookingRepository bookingRepository;
	
	public List<Room> searchRooms(Integer guestCount, LocalDate checkInDate, LocalDate checkOutDate) {
		return roomRepository.findAvailableRooms(guestCount, checkInDate, checkOutDate);
	}
	
	@Transactional
	public Booking bookRoom(Integer roomNumber, LocalDate checkInDate, LocalDate checkOutDate, Boolean breakfast, 
			String comment, String surName, String name, String lastName, String phoneNumber) {
		Room room = roomRepository.findRoomAndCheckIsAvailableYet(roomNumber, checkInDate, checkOutDate).orElseThrow(() -> new RoomAlreadyBookedException());
		Customer customer = customerRepository.findCustomerByPhoneNumber(phoneNumber).orElseGet(() -> customerRepository.save(new Customer(surName, name, lastName, phoneNumber, Instant.now())));
		Booking booking = new Booking(checkInDate, checkOutDate, room, customer, (int) ChronoUnit.DAYS.between(checkInDate, checkOutDate), breakfast, Instant.now(), comment);
		return bookingRepository.save(booking);
	}
	
}
