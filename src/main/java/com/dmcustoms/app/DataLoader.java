package com.dmcustoms.app;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Arrays;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.dmcustoms.app.entity.Booking;
import com.dmcustoms.app.entity.Customer;
import com.dmcustoms.app.entity.Room;
import com.dmcustoms.app.repository.BookingRepository;
import com.dmcustoms.app.repository.CustomerRepository;
import com.dmcustoms.app.repository.RoomRepository;
import com.dmcustoms.app.repository.UserRepository;

@Configuration
@Profile({"dev", "test"})
public class DataLoader {

	@Bean
	CommandLineRunner loadTestData(CustomerRepository customerRepository, BookingRepository bookingRepository, 
			RoomRepository roomRepository, UserRepository userRepository, PasswordEncoder passwordEncoder) {
		return args -> {
			
			Customer[] customers = new Customer[] {
				new Customer("Мещеряков", "Дмитрий", "Игоревич", "8-951-822-64-54", Instant.now()),
				new Customer("Иванов", "Сергей", "Петрович", "8-908-634-87-95", Instant.now()),
				new Customer("Картушев", "Виктор", "Александрович", "8-939-555-43-07", Instant.now())
			};
			
			Room room1 = roomRepository.getReferenceById(12L);
			Room room2 = roomRepository.getReferenceById(33L);
			Room room3 = roomRepository.getReferenceById(34L);
			
			Booking[] bookings = new Booking[] {
				new Booking(LocalDate.parse("2026-08-01"), LocalDate.parse("2026-08-05"), room1, customers[0], 4, true, Instant.now(), ""),
				new Booking(LocalDate.parse("2026-08-04"), LocalDate.parse("2026-08-14"), room2, customers[1], 10, true, Instant.now(), ""),
				new Booking(LocalDate.parse("2026-08-06"), LocalDate.parse("2026-08-07"), room3, customers[2], 1, true, Instant.now(), "")
			};
			
			customerRepository.saveAll(Arrays.asList(customers));
			
			bookingRepository.saveAll(Arrays.asList(bookings));

		};
	}
	
}
