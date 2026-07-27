package com.dmcustoms.app.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.dmcustoms.app.entity.Customer;

public interface CustomerRepository extends JpaRepository<Customer, Long> {
}
