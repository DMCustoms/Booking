package com.dmcustoms.app.dto;

import java.time.LocalDate;

public record BookResponseDTO(LocalDate checkInDate, LocalDate checkOutDate, Integer roomNumber, Integer numberOfDays, Boolean breakfast, String comment) {
}
