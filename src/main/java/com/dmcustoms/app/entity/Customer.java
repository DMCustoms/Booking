package com.dmcustoms.app.entity;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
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
public class Customer {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	
	@NonNull
	@Column(nullable = false, length = 50)
	private String surName;

	@NonNull
	@Column(nullable = false, length = 50)
	private String name;

	@NonNull
	@Column(length = 50)
	private String lastName;

	@NonNull
	@Column(nullable = false, length = 50)
	private String phoneNumber;
	
	@NonNull
	@Column(nullable = false)
	private Instant timestamp;

}
