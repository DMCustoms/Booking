package com.dmcustoms.app.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import com.dmcustoms.app.entity.Room;

import jakarta.persistence.LockModeType;

public interface RoomRepository extends JpaRepository<Room, Long> {
	
	@Query("SELECT r FROM Room r WHERE r.id IN (SELECT MIN(sub.id) FROM "
			+ "Room sub WHERE sub.capacity >= :guestCount AND sub.id NOT IN (SELECT b.room.id FROM Booking b "
			+ "WHERE b.checkIn < :checkOut AND b.checkOut > :checkIn) GROUP BY sub.roomType)")
	public List<Room> findAvailableRooms(Integer guestCount, LocalDate checkIn, LocalDate checkOut);
	
	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("SELECT r FROM Room r WHERE r.number = :roomNumber AND r.id NOT IN (SELECT b.room.id FROM Booking b WHERE b.checkIn < :checkOut AND b.checkOut > :checkIn)")
	public Optional<Room> findRoomAndCheckIsAvailableYet(Integer roomNumber, LocalDate checkIn, LocalDate checkOut);
	
}
