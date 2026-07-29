package com.dmcustoms.app.entity;

import com.dmcustoms.app.types.RoomType;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor
@RequiredArgsConstructor
public class Room {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	
	@NonNull
	@Column(nullable = false)
	private Integer number;
	
	@NonNull
	@Column(nullable = false)
	private Integer capacity;
	
	@NonNull
	@Column(nullable = false)
	private Double cost;
	
	@NonNull
	@Enumerated(EnumType.STRING)
	private RoomType roomType;
	
	@NonNull
	@Column(nullable = false)
	private Integer numberOfRooms;
	
	@NonNull
	@Column(nullable = false, length = 1000)
	private String description;

}
