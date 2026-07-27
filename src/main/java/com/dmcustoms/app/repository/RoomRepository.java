package com.dmcustoms.app.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.dmcustoms.app.entity.Room;

public interface RoomRepository extends JpaRepository<Room, Long> {
}
