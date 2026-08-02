package com.dmcustoms.app.dto;

import java.time.LocalDate;

public record BookResponseDTO(Integer roomNumber, LocalDate checkInDate, LocalDate checkOutDate, Integer numberOfDays, Boolean breakfast, String comment) {
}
