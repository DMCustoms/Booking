package com.dmcustoms.app;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;

import org.springframework.context.ApplicationContext;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithUserDetails;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import com.dmcustoms.app.dto.BookRequestDTO;
import com.dmcustoms.app.dto.ChangeBookingDateDTO;

import jakarta.transaction.Transactional;
import tools.jackson.databind.ObjectMapper;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class BookingApplicationTests {
	
	@Autowired
	private ObjectMapper objectMapper;
	
	private MockMvc mockMvc;
	
	@BeforeEach
	void setUp(ApplicationContext applicationContext) {
		this.mockMvc = applicationContext.getBean(MockMvc.class);
	}

	@Test
	void test_customer_searchRooms_tooManyGuests() throws Exception {
		this.mockMvc.perform(get("/api/customer/search?guestCount=5&checkInDate=2026-08-05&checkOutDate=2026-08-10")).andExpect(status().isBadRequest());
	}
	
	@Test
	void test_customer_searchRooms_uncorrectDateFormat() throws Exception {
		this.mockMvc.perform(get("/api/customer/search?guestCount=2&checkInDate=05.08.2026&checkOutDate=2026-08-10")).andExpect(status().isBadRequest());
	}
	
	@Test
	void test_customer_searchRooms_checkInDateInPast() throws Exception {
		this.mockMvc.perform(get("/api/customer/search?guestCount=2&checkInDate=2026-07-05&checkOutDate=2026-08-10")).andExpect(status().isBadRequest());
	}
	
	@Test
	void test_customer_searchRooms_checkInDateIsAfterThanCheckOutDate() throws Exception {
		this.mockMvc.perform(get("/api/customer/search?guestCount=2&checkInDate=2026-08-10&checkOutDate=2026-08-05")).andExpect(status().isBadRequest());
	}
	
	@Test
	void test_customer_searchRooms_ok() throws Exception {
		this.mockMvc.perform(get("/api/customer/search?guestCount=2&checkInDate=2026-08-05&checkOutDate=2026-08-10")).andExpect(status().isOk());
	}
	
	@Test
	void test_customer_bookRoom_roomIsAlreadyBooked() throws Exception {
		BookRequestDTO object = new BookRequestDTO(310, LocalDate.parse("2026-08-05"), LocalDate.parse("2026-08-10"), true, "", "Семенов", "Сергей", "Петрович", "8-928-112-13-07");
		this.mockMvc.perform(post("/api/customer/book").contentType(MediaType.APPLICATION_JSON)
				.content(this.objectMapper.writeValueAsString(object)).accept(MediaType.APPLICATION_JSON))
				.andExpect(status().isConflict());
	}
	
	@Test
	void test_customer_bookRoom_incorrectPhoneNumberFormat() throws Exception {
		BookRequestDTO object = new BookRequestDTO(102, LocalDate.parse("2026-08-05"), LocalDate.parse("2026-08-10"), true, "", "Семенов", "Сергей", "Петрович", "89281121307");
		this.mockMvc.perform(post("/api/customer/book").contentType(MediaType.APPLICATION_JSON)
				.content(this.objectMapper.writeValueAsString(object)).accept(MediaType.APPLICATION_JSON))
				.andExpect(status().isBadRequest());
	}
	
	@Test
	void test_customer_bookRoom_blankRequiredFields() throws Exception {
		BookRequestDTO object = new BookRequestDTO(102, LocalDate.parse("2026-08-05"), LocalDate.parse("2026-08-10"), true, "", "", "", "Петрович", "");
		this.mockMvc.perform(post("/api/customer/book").contentType(MediaType.APPLICATION_JSON)
				.content(this.objectMapper.writeValueAsString(object)).accept(MediaType.APPLICATION_JSON))
				.andExpect(status().isBadRequest());
	}
	
	@Test
	void test_customer_bookRoom_checkInDateIsAfterThanCheckOutDate() throws Exception {
		BookRequestDTO object = new BookRequestDTO(102, LocalDate.parse("2026-08-10"), LocalDate.parse("2026-08-05"), true, "", "Семенов", "Сергей", "Петрович", "8-928-112-13-07");
		this.mockMvc.perform(post("/api/customer/book").contentType(MediaType.APPLICATION_JSON)
				.content(this.objectMapper.writeValueAsString(object)).accept(MediaType.APPLICATION_JSON))
				.andExpect(status().isBadRequest());
	}
	
	@Test
	void test_customer_bookRoom_ok_existingUser() throws Exception {
		BookRequestDTO object = new BookRequestDTO(102, LocalDate.parse("2026-08-05"), LocalDate.parse("2026-08-10"), true, "", "Мещеряков", "Дмитрий", "Игоревич", "8-951-822-64-54");
		this.mockMvc.perform(post("/api/customer/book").contentType(MediaType.APPLICATION_JSON)
				.content(this.objectMapper.writeValueAsString(object)).accept(MediaType.APPLICATION_JSON))
				.andExpect(status().isOk());
	}

	
	@Test
	void test_customer_bookRoom_ok_newUser() throws Exception {
		BookRequestDTO object = new BookRequestDTO(102, LocalDate.parse("2026-08-05"), LocalDate.parse("2026-08-10"), true, "", "Семенов", "Сергей", "Петрович", "8-928-112-13-07");
		this.mockMvc.perform(post("/api/customer/book").contentType(MediaType.APPLICATION_JSON)
				.content(this.objectMapper.writeValueAsString(object)).accept(MediaType.APPLICATION_JSON))
				.andExpect(status().isOk());
	}
	
	@Test
	void test_admin_getBookings_unauthorized() throws Exception {
		this.mockMvc.perform(get("/api/admin/bookings")).andExpect(status().isForbidden());
	}
	
	@Test
	@WithUserDetails("admin@booking.com")
	void test_admin_getbookings_isOk() throws Exception {
		this.mockMvc.perform(get("/api/admin/bookings")).andExpect(status().isOk());
	}
	
	@Test
	void test_admin_changeBookingDates_unauthorized() throws Exception {
		ChangeBookingDateDTO object = new ChangeBookingDateDTO(1L, LocalDate.parse("2026-08-15"), LocalDate.parse("2026-08-25"));
		this.mockMvc.perform(patch("/api/admin/change").contentType(MediaType.APPLICATION_JSON)
				.content(this.objectMapper.writeValueAsString(object)).accept(MediaType.APPLICATION_JSON))
				.andExpect(status().isForbidden());
	}
	
	@Test
	@WithUserDetails("admin@booking.com")
	void test_admin_changeBookingDates_authorized_checkInDateIsAfterThanCheckOutDate() throws Exception {
		ChangeBookingDateDTO object = new ChangeBookingDateDTO(1L, LocalDate.parse("2026-08-25"), LocalDate.parse("2026-08-15"));
		this.mockMvc.perform(patch("/api/admin/change").contentType(MediaType.APPLICATION_JSON)
				.content(this.objectMapper.writeValueAsString(object)).accept(MediaType.APPLICATION_JSON))
				.andExpect(status().isBadRequest());
	}
	
	@Test
	@WithUserDetails("admin@booking.com")
	void test_admin_changeBookingDates_authorized_isOk() throws Exception {
		ChangeBookingDateDTO object = new ChangeBookingDateDTO(1L, LocalDate.parse("2026-08-15"), LocalDate.parse("2026-08-25"));
		this.mockMvc.perform(patch("/api/admin/change").contentType(MediaType.APPLICATION_JSON)
				.content(this.objectMapper.writeValueAsString(object)).accept(MediaType.APPLICATION_JSON))
				.andExpect(status().isOk());
	}

}






















