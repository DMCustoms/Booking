package com.dmcustoms.app.service;

import java.time.LocalDate;
import java.util.List;

import com.dmcustoms.app.entity.Booking;
import com.dmcustoms.app.entity.Room;

public interface BookingService {

	public List<Room> searchRooms(Integer guestCount, LocalDate checkInDate, LocalDate checkOutDate);
	
	public Booking bookRoom(Integer roomNumber, LocalDate checkInDate, LocalDate checkOutDate, Boolean breakfast, 
			String comment, String surName, String name, String lastName, String phoneNumber);
	
	public List<Booking> getBookings();
	
	public Booking changeBookingDate(Long id, LocalDate checkInDate, LocalDate checkOutDate);
	
}
