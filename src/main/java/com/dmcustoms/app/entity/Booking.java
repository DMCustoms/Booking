package com.dmcustoms.app.entity;

import java.time.Instant;
import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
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
public class Booking {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	
	@NonNull
	@Column(nullable = false)
	private LocalDate arrival;
	
	@NonNull
	@Column(nullable = false)
	private LocalDate checkout;
	
	@NonNull
	@ManyToOne
	@JoinColumn(name = "room_id", referencedColumnName = "id")
	private Room room;
	
	@NonNull
	@ManyToOne
	@JoinColumn(name = "customer_id", referencedColumnName = "id")
	private Customer customer;
	
	@NonNull
	@Column(nullable = false)
	private Integer numberOfDays;
	
	@NonNull
	@Column(nullable = false)
	private Boolean breakfast;
	
	@NonNull
	@Column(nullable = false)
	private Instant timestamp;
	
	@NonNull
	@Column(nullable = false, length = 128)
	private String comment;

}
