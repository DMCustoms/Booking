package com.dmcustoms.app.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.dmcustoms.app.entity.Customer;

public interface CustomerRepository extends JpaRepository<Customer, Long> {
	
	public Optional<Customer> findCustomerByPhoneNumber(String phoneNumber);
	
}
